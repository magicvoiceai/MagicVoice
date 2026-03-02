from fastapi import FastAPI, HTTPException, UploadFile, File,Depends,Form
from gradio_client import Client, handle_file
from dotenv import load_dotenv
import os
import tempfile
import shutil
import time
import traceback
import re
import wave

from pydantic import BaseModel, ConfigDict
from logger import main_logger, voice_design_logger, voice_clone_logger, custom_voice_logger, api_logger, seedvc_logger

# Load environment variables
load_dotenv()
main_logger.info("已从 .env 文件加载环境变量")

# Initialize FastAPI
app = FastAPI(
    title="Smart Serve API",
    description="API for HuggingFace Space voice generation services",
    version="1.0.0"
)
main_logger.info("FastAPI 应用程序已初始化")

# Initialize HuggingFace client
HF_TOKENS_STR = os.getenv("HF_TOKEN")
HF_SPACE_ID = os.getenv("HF_SPACE_ID")
SEEDVC_SPACE_ID = os.getenv("SEEDVC_SPACE_ID", "smartwang/seedvc")
DEFAULT_LANGUAGE = os.getenv("DEFAULT_LANGUAGE", "Chinese")
DEFAULT_MODEL_SIZE = os.getenv("DEFAULT_MODEL_SIZE", "1.7B")

main_logger.info(f"配置已加载 - 默认语言: {DEFAULT_LANGUAGE}, 默认模型大小: {DEFAULT_MODEL_SIZE}")

if not HF_TOKENS_STR or not HF_SPACE_ID:
    main_logger.error("在环境变量中未找到 HF_TOKEN 或 HF_SPACE_ID")
    raise ValueError("HF_TOKEN and HF_SPACE_ID must be set in .env file")

# Parse multiple tokens
HF_TOKENS = [t.strip() for t in HF_TOKENS_STR.split(',') if t.strip()]
main_logger.info(f"已加载 {len(HF_TOKENS)} 个 HuggingFace Token")

class ClientManager:
    def __init__(self, tokens, space_id, seedvc_space_id):
        self.tokens = tokens
        self.current_token_idx = 0
        self.space_id = space_id
        self.seedvc_space_id = seedvc_space_id
        self.client = None
        self.seedvc_client = None
        self._init_clients()

    def _init_clients(self):
        token = self.get_current_token()
        main_logger.info(f"正在使用第 {self.current_token_idx + 1}/{len(self.tokens)} 个 Token 初始化客户端...")
        
        try:
            self.client = Client(self.space_id, token=token)
            main_logger.info(f"HuggingFace 客户端初始化成功，空间 ID: {self.space_id}")
        except Exception as e:
            main_logger.error(f"初始化 HuggingFace 客户端失败: {str(e)}")
            # Don't raise here, we might try next token if this one is invalid during init
            # But for simplicity, we'll let the caller handle switch if init fails? 
            # Ideally init should succeed if token is valid format. Network errors might happen.
            # Let's propagate error for now or maybe just log.
            # If init fails, client is None.
            pass

        try:
            self.seedvc_client = Client(self.seedvc_space_id, token=token)
            main_logger.info(f"SeedVC 客户端初始化成功，空间 ID: {self.seedvc_space_id}")
        except Exception as e:
            main_logger.error(f"初始化 SeedVC 客户端失败: {str(e)}")
            pass

    def get_current_token(self):
        return self.tokens[self.current_token_idx]

    def switch_token(self):
        if len(self.tokens) <= 1:
            main_logger.warning("只有一个 Token，无法切换")
            return False
        
        self.current_token_idx = (self.current_token_idx + 1) % len(self.tokens)
        main_logger.info(f"切换到第 {self.current_token_idx + 1} 个 Token")
        self._init_clients()
        return True

    def get_client(self):
        if self.client is None:
             self._init_clients() # Try init if failed before
        return self.client

    def get_seedvc_client(self):
        if self.seedvc_client is None:
            self._init_clients()
        return self.seedvc_client

client_manager = ClientManager(HF_TOKENS, HF_SPACE_ID, SEEDVC_SPACE_ID)

def execute_with_retry(client_type, api_name, **kwargs):
    """
    Execute client prediction with retry and token rotation logic.
    client_type: 'main' or 'seedvc'
    """
    max_retries = 3 # Retries per token
    tokens_tried = 0
    
    while tokens_tried < len(client_manager.tokens):
        # Get appropriate client
        if client_type == 'main':
            current_client = client_manager.get_client()
        else:
            current_client = client_manager.get_seedvc_client()
            
        if current_client is None:
            # If client init failed, try switching token immediately
            main_logger.warning(f"{client_type} 客户端未初始化，尝试切换 Token...")
            if not client_manager.switch_token():
                raise Exception("无法初始化客户端且无可用 Token")
            tokens_tried += 1
            continue

        # Try with current token
        for attempt in range(max_retries):
            try:
                if attempt > 0:
                    time.sleep(1)
                    
                result = current_client.predict(api_name=api_name, **kwargs)
                
                # Check result for specific error messages that don't raise exceptions
                # Gradio client sometimes returns (None, error_message) instead of raising
                if isinstance(result, (list, tuple)) and len(result) >= 1:
                    # Check if first element is None (audio path usually)
                    if result[0] is None:
                        # Check second element for error message if available
                        error_msg = str(result[1]) if len(result) > 1 else "Unknown error"
                        if "ZeroGPU quotas" in error_msg or "Quota exceeded" in error_msg:
                            raise Exception(f"Quota exceeded in response: {error_msg}")
                            
                return result
                
            except Exception as e:
                error_str = str(e)
                # Check for specific errors that warrant token switching
                # 429: Too Many Requests (Quota exceeded or rate limited)
                # 401: Unauthorized (Invalid token)
                # "Quota exceeded" string match
                is_quota_error = "429" in error_str or "Quota exceeded" in error_str or "401" in error_str or "ZeroGPU quotas" in error_str
                
                if is_quota_error:
                    main_logger.warning(f"检测到额度/权限错误 (Token {client_manager.current_token_idx + 1}): {error_str}")
                    break # Break retry loop to switch token
                
                # For other errors, just retry or raise if last attempt
                if attempt == max_retries - 1:
                    main_logger.warning(f"当前 Token 重试 {max_retries} 次失败: {error_str}")
                    break # Break retry loop to maybe switch token (or just fail?)
                    # If it's a model error (not quota), switching token might not help.
                    # But for robustness, we can try switching if we have more tokens.
                    # Let's assume persistent errors might be solved by switching (e.g. node issues)
        
        # If we broke out of the retry loop, it means we failed with this token
        tokens_tried += 1
        if tokens_tried < len(client_manager.tokens):
            main_logger.info("尝试切换到下一个 Token 重试...")
            client_manager.switch_token()
        else:
            main_logger.error("所有 Token 均已尝试，操作失败")
            raise Exception(f"All tokens failed. Last error: {error_str if 'error_str' in locals() else 'Unknown'}")
    
    # Should be unreachable if logic is correct, but for safety
    raise Exception("Unexpected error in execute_with_retry")

def split_text(text, max_length=50):
    """
    Split text into segments.
    1. Prefer splitting at punctuation and whitespace: [,，。.!！?？:：;；]
    2. Try to keep segment length <= max_length.
    3. If a segment without punctuation exceeds 1.2 * max_length, force split it.
    """
    if not text:
        return []
    
    # 1. Split by extended punctuation including whitespace
    # Using capturing group to keep the separator
    segments = re.split(r'([,，。.!！?？:：;；、\s])', text)
    
    # Reassemble [text, sep, text, sep...] into [text+sep, text+sep...]
    temp_segments = []
    for i in range(0, len(segments) - 1, 2):
        temp_segments.append(segments[i] + segments[i+1])
    if len(segments) % 2 == 1:
        if segments[-1]:
            temp_segments.append(segments[-1])
            
    # print(f"Debug: temp_segments = {temp_segments}")

    result = []
    current_chunk = ""
    
    limit_length = int(max_length * 1.2)

    for segment in temp_segments:
        # Check if the individual segment is extremely long
        if len(segment) > limit_length:
            # If current_chunk has content, save it first
            if current_chunk:
                result.append(current_chunk)
                current_chunk = ""
            
            # Force split the long segment
            # We split it into chunks of max_length
            for i in range(0, len(segment), max_length):
                chunk = segment[i:i + max_length]
                if len(chunk) > 0:
                     # Check if this chunk can be a start of new current_chunk or just added to result
                     # Since it came from a very long segment, we likely just add it to result
                     # But the last piece might be short, so we could set it as current_chunk?
                     # To be safe and simple: just add fully filled chunks to result, 
                     # and if the last one is short, maybe keep it?
                     # Let's just treat them as independent chunks for now to ensure they are split.
                     if len(chunk) == max_length:
                         result.append(chunk)
                     else:
                         # Last piece, set as current_chunk for next iteration
                         current_chunk = chunk
            continue

        # Normal merge logic
        if len(current_chunk) + len(segment) <= max_length:
            current_chunk += segment
        else:
            if current_chunk:
                result.append(current_chunk)
            current_chunk = segment
                
    if current_chunk:
        result.append(current_chunk)
        
    return result

def merge_wav_files(file_paths, output_path):
    """
    Merge multiple WAV files into a single WAV file.
    """
    if not file_paths:
        return None
        
    data = []
    params = None
    
    # Create silence frame (50ms) to avoid clicking sound between segments
    silence_frames = b''
    
    for i, file_path in enumerate(file_paths):
        try:
            with wave.open(file_path, 'rb') as w:
                if params is None:
                    params = w.getparams()
                    # Calculate silence frames based on parameters
                    # frame_rate * channels * sample_width * duration
                    silence_duration = 0.05 # 50ms
                    num_frames = int(params.framerate * silence_duration)
                    
                    if params.sampwidth == 1:
                        # 8-bit unsigned PCM, silence is 128 (0x80)
                        silence_value = b'\x80'
                    else:
                        # 16/24/32-bit signed PCM, silence is 0
                        silence_value = b'\x00'
                        
                    silence_frames = silence_value * (num_frames * params.nchannels * params.sampwidth)
                else:
                    # Ensure parameters match
                    current_params = w.getparams()
                    # We accept if channels, sampwidth, framerate match. nframes will differ.
                    if (params.nchannels != current_params.nchannels or
                        params.sampwidth != current_params.sampwidth or
                        params.framerate != current_params.framerate):
                        main_logger.warning(f"Audio parameters mismatch for {file_path}, skipping.")
                        continue
                
                frames = w.readframes(w.getnframes())
                data.append(frames)
                
                # Add silence between segments (not after the last one)
                if i < len(file_paths) - 1:
                    data.append(silence_frames)
                    
        except Exception as e:
            main_logger.error(f"Error reading {file_path}: {str(e)}")
            continue

    if not data or params is None:
        return None

    try:
        with wave.open(output_path, 'wb') as w:
            w.setparams(params)
            for frame in data:
                w.writeframes(frame)
        return output_path
    except Exception as e:
        main_logger.error(f"Error writing merged file {output_path}: {str(e)}")
        return None

# Pydantic models for request/response
class VoiceDesignRequest(BaseModel):
    model_config = ConfigDict(protected_namespaces=()) 
    text: str
    language: str = DEFAULT_LANGUAGE
    voice_description: str

class VoiceCloneRequest(BaseModel):
    model_config = ConfigDict(protected_namespaces=()) 
    ref_text: str
    target_text: str
    language: str = DEFAULT_LANGUAGE
    use_xvector_only: bool = False
    model_size: str = DEFAULT_MODEL_SIZE

class VoiceCloneFromPromptRequest(BaseModel):
    model_config = ConfigDict(protected_namespaces=())
    prompt_file_path: str
    target_text: str
    language: str = "Auto"

class CustomVoiceRequest(BaseModel):
    model_config = ConfigDict(protected_namespaces=()) 
    text: str
    language: str = DEFAULT_LANGUAGE
    speaker: str = "Serena"
    instruct: str = "Speak in a happy tone"
    model_size: str = DEFAULT_MODEL_SIZE


class VoiceResponse(BaseModel):
    model_config = ConfigDict(protected_namespaces=()) 
    success: bool
    audioPath: str
    message: str

class VoicePromptResponse(BaseModel):
    model_config = ConfigDict(protected_namespaces=()) 
    success: bool
    prompt_file_path: str
    message: str

class SeedVCResponse(BaseModel):
    model_config = ConfigDict(protected_namespaces=()) 
    success: bool
    stream_audio_path: str
    full_audio_path: str
    message: str

@app.get("/")
async def root():
    """Health check endpoint"""
    main_logger.info("健康检查端点被调用")
    return {
        "status": "running",
        "service": "Smart Serve API",
        "version": "1.0.0"
    }

@app.post("/api/voice-design", response_model=VoiceResponse)
async def voice_design(request: VoiceDesignRequest):
    """
    Generate voice based on text description
    
    Parameters:
    - text: The text to convert to speech
    - language: Language (default: Chinese)
    - voice_description: Description of the desired voice characteristics
    """
    request_id = f"voice_design_{int(time.time() * 1000)}"
    start_time = time.time()
    
    voice_design_logger.info(f"[{request_id}] 收到语音设计请求")
    voice_design_logger.info(f"[{request_id}] 参数 - 文本长度: {len(request.text)}, 语言: '{request.language}', 语音描述: '{request.voice_description}'")
    
    try:
        text_segments = split_text(request.text, max_length=100)
        voice_design_logger.info(f"[{request_id}] 文本已分割为 {len(text_segments)} 段")
        
        audio_segments = []
        
        for idx, segment in enumerate(text_segments):
            # Log the exact repr of the segment to catch invisible characters
            voice_design_logger.info(f"[{request_id}] 正在处理第 {idx+1}/{len(text_segments)} 段 (repr): {repr(segment)}")
            
            try:
                # 使用 execute_with_retry 自动处理重试和 Token 切换
                result = execute_with_retry(
                    'main',
                    "/generate_voice_design",
                    text=segment,
                    language=request.language,
                    voice_description=request.voice_description
                )
                
                if not result or result[0] is None:
                    error_msg = result[1] if result and len(result) > 1 else "Unknown error"
                    raise Exception(f"API returned error: {error_msg}")
                    
                # 返回值是一个元组：(音频文件路径, 状态信息)
                audio_path = result[0]
                audio_segments.append(audio_path)
            except Exception as e:
                error_msg = f"第 {idx+1} 段处理失败: {str(e)}"
                voice_design_logger.error(f"[{request_id}] {error_msg}")
                raise Exception(error_msg)

        if len(audio_segments) == 1:
            final_audio_path = audio_segments[0]
        else:
            voice_design_logger.info(f"[{request_id}] 正在合并 {len(audio_segments)} 个音频片段...")
            # Create a temp file for the merged audio
            with tempfile.NamedTemporaryFile(delete=False, suffix=".wav") as temp_file:
                merged_path = temp_file.name
            
            final_audio_path = merge_wav_files(audio_segments, merged_path)
            if not final_audio_path:
                raise Exception("Failed to merge audio files")
            
            # Clean up segment files if they are temp files (gradio usually creates temp files)
            # But we might want to keep them if debugging... defaulting to keeping gradio's management usually safe
            # but here we created new files? client.predict returns paths managed by gradio cache usually.
            
        elapsed_time = time.time() - start_time
        
        voice_design_logger.info(f"[{request_id}] 语音生成成功 - 音频路径: {final_audio_path}")
        voice_design_logger.info(f"[{request_id}] 请求完成，耗时 {elapsed_time:.2f} 秒")

        return VoiceResponse(
            success=True,
            audioPath=final_audio_path,
            message="Voice design generated successfully"
        )
    except Exception as e:
        elapsed_time = time.time() - start_time
        voice_design_logger.error(f"[{request_id}] 语音设计失败，耗时 {elapsed_time:.2f} 秒 - 错误: {str(e)}")
        raise HTTPException(status_code=500, detail=f"Voice design failed: {str(e)}")

@app.post("/api/voice-clone", response_model=VoiceResponse)
async def voice_clone(
    ref_text: str = Form(...),
    target_text: str = Form(...),
    language: str = Form(...),
    model_size: str = Form(...),
    use_xvector_only: bool = Form(...),
    # request: VoiceCloneRequest =Depends(),
    ref_audio: UploadFile = File(...)
):
    """
    Clone voice from reference audio file
    
    Parameters:
    - ref_audio: Reference audio file (upload)
    - ref_text: Text corresponding to the reference audio
    - target_text: Text to generate with cloned voice
    - language: Language (default: Chinese)
    - use_xvector_only: Whether to use only x-vector (default: False)
    - model_size: Model size (default: 1.7B)
    """
    request_id = f"voice_clone_{int(time.time() * 1000)}"
    start_time = time.time()
    
    voice_clone_logger.info(f"[{request_id}] 收到语音克隆请求")
    voice_clone_logger.info(f"[{request_id}] 参数 - 参考文本: '{ref_text}', 目标文本: '{target_text}'")
    voice_clone_logger.info(f"  语言: '{language}', 模型大小: '{model_size}', 仅使用x-vector: {use_xvector_only}")
    voice_clone_logger.info(f"[{request_id}] 收到音频文件 - 文件名: '{ref_audio.filename}', 内容类型: '{ref_audio.content_type}'")
    
    try:
        # Save uploaded file to temporary location
        voice_clone_logger.info(f"[{request_id}] 正在保存上传文件到临时位置...")
        with tempfile.NamedTemporaryFile(delete=False, suffix=".wav") as temp_file:
            shutil.copyfileobj(ref_audio.file, temp_file)
            temp_path = temp_file.name
        
        voice_clone_logger.info(f"[{request_id}] 文件已保存到临时路径: {temp_path}")
        voice_clone_logger.info(f"[{request_id}] 文件大小: {os.path.getsize(temp_path)} 字节")
        
        try:
            # Step 1: Extract voice clone prompt
            voice_clone_logger.info(f"[{request_id}] 正在提取语音克隆提示词...")
            prompt_result = execute_with_retry(
                'main',
                "/extract_voice_clone_prompt",
                ref_audio=handle_file(temp_path),
                ref_text=ref_text,
                use_xvector_only=use_xvector_only
            )
            
            if not prompt_result:
                 raise Exception("Failed to extract voice clone prompt (empty result)")
                 
            prompt_file_path = prompt_result
            voice_clone_logger.info(f"[{request_id}] 提示词提取成功: {prompt_file_path}")

            # Step 2: Split text and generate audio segments using the prompt
            text_segments = split_text(target_text, max_length=50)
            voice_clone_logger.info(f"[{request_id}] 目标文本已分割为 {len(text_segments)} 段")
            
            audio_segments = []
            
            for idx, segment in enumerate(text_segments):
                # Log the exact repr of the segment to catch invisible characters
                voice_clone_logger.info(f"[{request_id}] 正在处理第 {idx+1}/{len(text_segments)} 段 (repr): {repr(segment)}")
                
                try:
                    # Use the new API /generate_voice_clone_from_prompt
                    # Note: model_size is not used here as it's implied by the prompt extraction or default
                    result = execute_with_retry(
                        'main',
                        "/generate_voice_clone_from_prompt",
                        prompt_file_path=handle_file(prompt_file_path),
                        target_text=segment,
                        language=language
                    )
                    voice_clone_logger.info(f"[{request_id}] 第 {idx+1} 段结果: {result}")
                    
                    if not result or result[0] is None:
                        error_msg = result[1] if result and len(result) > 1 else "Unknown error"
                        raise Exception(f"API returned error: {error_msg}")

                    audio_path = result[0]
                    audio_segments.append(audio_path)
                except Exception as e:
                    error_msg = f"第 {idx+1} 段处理失败: {str(e)}"
                    voice_clone_logger.error(f"[{request_id}] {error_msg}")
                    raise Exception(error_msg)
            
            if len(audio_segments) == 1:
                final_audio_path = audio_segments[0]
            else:
                voice_clone_logger.info(f"[{request_id}] 正在合并 {len(audio_segments)} 个音频片段...")
                with tempfile.NamedTemporaryFile(delete=False, suffix=".wav") as temp_out:
                    merged_path = temp_out.name
                
                final_audio_path = merge_wav_files(audio_segments, merged_path)
                if not final_audio_path:
                    raise Exception("Failed to merge audio files")

            elapsed_time = time.time() - start_time
            
            voice_clone_logger.info(f"[{request_id}] 语音克隆成功 - 音频路径: {final_audio_path}")
            voice_clone_logger.info(f"[{request_id}] 请求完成，耗时 {elapsed_time:.2f} 秒")
            
            return VoiceResponse(
                success=True,
                audioPath=final_audio_path,
                message="Voice clone generated successfully"
            )
        finally:
            # Clean up temporary file
            voice_clone_logger.info(f"[{request_id}] 正在清理临时文件...")
            if os.path.exists(temp_path):
                os.unlink(temp_path)
                voice_clone_logger.info(f"[{request_id}] 临时文件已删除: {temp_path}")
                
    except Exception as e:
        elapsed_time = time.time() - start_time
        voice_clone_logger.error(f"[{request_id}] 语音克隆失败，耗时 {elapsed_time:.2f} 秒 - 错误: {str(e)}")
        raise HTTPException(status_code=500, detail=f"Voice clone failed: {str(e)}")

@app.post("/api/custom-voice", response_model=VoiceResponse)
async def custom_voice(request: CustomVoiceRequest):
    """
    Generate voice using preset speaker
    
    Parameters:
    - text: The text to convert to speech
    - language: Language (default: Chinese)
    - speaker: Preset speaker name (default: Serena)
    - instruct: Style instruction (default: Speak in a happy tone)
    - model_size: Model size (default: 1.7B)
    """
    request_id = f"custom_voice_{int(time.time() * 1000)}"
    start_time = time.time()
    
    custom_voice_logger.info(f"[{request_id}] 收到自定义语音请求")
    custom_voice_logger.info(f"[{request_id}] 参数 - 文本: '{request.text}', 语言: '{request.language}'")
    custom_voice_logger.info(f"  说话人: '{request.speaker}', 指令: '{request.instruct}', 模型大小: '{request.model_size}'")
    
    try:
        custom_voice_logger.info(f"[{request_id}] 正在调用 HuggingFace API /generate_custom_voice...")
        
        result = execute_with_retry(
            'main',
            "/generate_custom_voice",
            text=request.text,
            language=request.language,
            speaker=request.speaker,
            instruct=request.instruct,
            model_size=request.model_size
        )
        
        if not result or result[0] is None:
             raise Exception("Custom voice generation failed (empty result)")

        audioPath = result[0]
        elapsed_time = time.time() - start_time
        
        custom_voice_logger.info(f"[{request_id}] 语音生成成功 - 音频路径: {audioPath}")
        custom_voice_logger.info(f"[{request_id}] 请求完成，耗时 {elapsed_time:.2f} 秒")
        
        return VoiceResponse(
            success=True,
            audioPath=audioPath,
            message="Custom voice generated successfully"
        )
    except Exception as e:
        elapsed_time = time.time() - start_time
        custom_voice_logger.error(f"[{request_id}] 自定义语音生成失败，耗时 {elapsed_time:.2f} 秒 - 错误: {str(e)}")
        raise HTTPException(status_code=500, detail=f"Custom voice generation failed: {str(e)}")

@app.post("/api/extract-voice-clone-prompt", response_model=VoicePromptResponse)
async def extract_voice_clone_prompt(
    ref_text: str = Form(...),
    use_xvector_only: bool = Form(False),
    ref_audio: UploadFile = File(...)
):
    """
    Extract voice clone prompt from audio
    
    Parameters:
    - ref_audio: Reference audio file (upload)
    - ref_text: Text corresponding to the reference audio
    - use_xvector_only: Whether to use only x-vector (default: False)
    """
    request_id = f"extract_prompt_{int(time.time() * 1000)}"
    start_time = time.time()
    
    voice_clone_logger.info(f"[{request_id}] 收到提取语音克隆提示词请求")
    voice_clone_logger.info(f"[{request_id}] 参数 - 参考文本: '{ref_text}', 仅使用x-vector: {use_xvector_only}")
    voice_clone_logger.info(f"[{request_id}] 收到音频文件 - 文件名: '{ref_audio.filename}', 内容类型: '{ref_audio.content_type}'")
    
    temp_path = None
    try:
        # Save uploaded file to temporary location
        voice_clone_logger.info(f"[{request_id}] 正在保存上传文件到临时位置...")
        with tempfile.NamedTemporaryFile(delete=False, suffix=".wav") as temp_file:
            shutil.copyfileobj(ref_audio.file, temp_file)
            temp_path = temp_file.name
        
        voice_clone_logger.info(f"[{request_id}] 文件已保存到临时路径: {temp_path}")
        voice_clone_logger.info(f"[{request_id}] 文件大小: {os.path.getsize(temp_path)} 字节")
        
        try:
            voice_clone_logger.info(f"[{request_id}] 正在调用 HuggingFace API /extract_voice_clone_prompt...")
            
            result = execute_with_retry(
                'main',
                "/extract_voice_clone_prompt",
                ref_audio=handle_file(temp_path),
                ref_text=ref_text,
                use_xvector_only=use_xvector_only
            )
            
            if not result:
                raise Exception("Voice prompt extraction failed (empty result)")

            # The result is the filepath of the generated .pt file
            prompt_file_path = result
            
            elapsed_time = time.time() - start_time
            
            voice_clone_logger.info(f"[{request_id}] 提示词提取成功 - 文件路径: {prompt_file_path}")
            voice_clone_logger.info(f"[{request_id}] 请求完成，耗时 {elapsed_time:.2f} 秒")
            
            return VoicePromptResponse(
                success=True,
                prompt_file_path=prompt_file_path,
                message="Voice clone prompt extracted successfully"
            )
        finally:
            # Clean up temporary file
            voice_clone_logger.info(f"[{request_id}] 正在清理临时文件...")
            if temp_path and os.path.exists(temp_path):
                os.unlink(temp_path)
                voice_clone_logger.info(f"[{request_id}] 临时文件已删除: {temp_path}")
                
    except Exception as e:
        elapsed_time = time.time() - start_time
        voice_clone_logger.error(f"[{request_id}] 提示词提取失败，耗时 {elapsed_time:.2f} 秒 - 错误: {str(e)}")
        raise HTTPException(status_code=500, detail=f"Voice prompt extraction failed: {str(e)}")

@app.post("/api/voice-clone-from-prompt", response_model=VoiceResponse)
async def voice_clone_from_prompt(request: VoiceCloneFromPromptRequest):
    """
    Generate voice clone from prompt file
    
    Parameters:
    - prompt_file_path: Path to the prompt file (.pt)
    - target_text: Text to generate with cloned voice
    - language: Language (default: Auto)
    """
    request_id = f"voice_clone_prompt_{int(time.time() * 1000)}"
    start_time = time.time()
    
    voice_clone_logger.info(f"[{request_id}] 收到从提示词生成语音克隆请求")
    voice_clone_logger.info(f"[{request_id}] 参数 - 提示词文件路径: '{request.prompt_file_path}', 目标文本: '{request.target_text}'")
    voice_clone_logger.info(f"  语言: '{request.language}'")
    
    try:
        if not os.path.exists(request.prompt_file_path):
            raise FileNotFoundError(f"Prompt file not found: {request.prompt_file_path}")
            
        # Split text and generate audio segments
        text_segments = split_text(request.target_text, max_length=50)
        voice_clone_logger.info(f"[{request_id}] 目标文本已分割为 {len(text_segments)} 段")
        
        audio_segments = []
        status_message = ""
        
        for idx, segment in enumerate(text_segments):
            # Log the exact repr of the segment to catch invisible characters
            voice_clone_logger.info(f"[{request_id}] 正在处理第 {idx+1}/{len(text_segments)} 段 (repr): {repr(segment)}")
            
            try:
                voice_clone_logger.info(f"[{request_id}] 正在调用 HuggingFace API /generate_voice_clone_from_prompt...")
                
                result = execute_with_retry(
                    'main',
                    "/generate_voice_clone_from_prompt",
                    prompt_file_path=handle_file(request.prompt_file_path),
                    target_text=segment,
                    language=request.language
                )
                
                if not result or result[0] is None:
                    error_msg = result[1] if result and len(result) > 1 else "Unknown error"
                    raise Exception(f"API returned error: {error_msg}")
                
                # Result is a tuple: (audio_path, status_message)
                audio_path = result[0]
                # Keep the last status message or concatenate them? usually just logging is enough
                if len(result) > 1:
                    status_message = result[1]
                
                audio_segments.append(audio_path)
                voice_clone_logger.info(f"[{request_id}] 第 {idx+1} 段生成成功: {audio_path}")
                
            except Exception as e:
                error_msg = f"第 {idx+1} 段处理失败: {str(e)}"
                voice_clone_logger.error(f"[{request_id}] {error_msg}")
                raise Exception(error_msg)
        
        if len(audio_segments) == 0:
            raise Exception("No audio generated from text segments")
            
        if len(audio_segments) == 1:
            final_audio_path = audio_segments[0]
        else:
            voice_clone_logger.info(f"[{request_id}] 正在合并 {len(audio_segments)} 个音频片段...")
            with tempfile.NamedTemporaryFile(delete=False, suffix=".wav") as temp_out:
                merged_path = temp_out.name
            
            final_audio_path = merge_wav_files(audio_segments, merged_path)
            if not final_audio_path:
                raise Exception("Failed to merge audio files")
        
        elapsed_time = time.time() - start_time
        
        voice_clone_logger.info(f"[{request_id}] 语音克隆成功 - 音频路径: {final_audio_path}")
        voice_clone_logger.info(f"[{request_id}] 状态信息: {status_message}")
        voice_clone_logger.info(f"[{request_id}] 请求完成，耗时 {elapsed_time:.2f} 秒")
        
        return VoiceResponse(
            success=True,
            audioPath=final_audio_path,
            message="Voice clone from prompt generated successfully"
        )
    except Exception as e:
        elapsed_time = time.time() - start_time
        voice_clone_logger.error(f"[{request_id}] 语音克隆失败，耗时 {elapsed_time:.2f} 秒 - 错误: {str(e)}")
        raise HTTPException(status_code=500, detail=f"Voice clone from prompt failed: {str(e)}")

@app.post("/api/seedvc-convert", response_model=SeedVCResponse)
async def seedvc_convert(
    source_audio: UploadFile = File(...),
    target_audio: UploadFile = File(...),
    diffusion_steps: float = Form(30),
    length_adjust: float = Form(1),
    intelligebility_cfg_rate: float = Form(0),
    similarity_cfg_rate: float = Form(0.7),
    top_p: float = Form(0.9),
    temperature: float = Form(1),
    repetition_penalty: float = Form(1),
    convert_style: bool = Form(False),
    anonymization_only: bool = Form(False)
):
    """
    Convert voice using SeedVC model
    
    Parameters:
    - source_audio: Source audio file (upload) - 源音频
    - target_audio: Reference audio file (upload) - 参考音频
    - diffusion_steps: Diffusion steps (default: 30) - 扩散步数
    - length_adjust: Length adjustment factor (default: 1) - 长度调整
    - intelligebility_cfg_rate: Intelligibility CFG rate (default: 0)
    - similarity_cfg_rate: Similarity CFG rate (default: 0.7)
    - top_p: Top-p sampling parameter (default: 0.9)
    - temperature: Temperature parameter (default: 1)
    - repetition_penalty: Repetition penalty (default: 1)
    - convert_style: Convert style/emotion/accent (default: False)
    - anonymization_only: Anonymization only mode (default: False)
    """
    request_id = f"seedvc_convert_{int(time.time() * 1000)}"
    start_time = time.time()
    
    seedvc_logger.info(f"[{request_id}] 收到 SeedVC 转换请求")
    seedvc_logger.info(f"[{request_id}] 参数 - 扩散步数: {diffusion_steps}, 长度调整: {length_adjust}")
    seedvc_logger.info(f"  可理解性CFG率: {intelligebility_cfg_rate}, 相似度CFG率: {similarity_cfg_rate}")
    seedvc_logger.info(f"  Top-p: {top_p}, 温度: {temperature}, 重复惩罚: {repetition_penalty}")
    seedvc_logger.info(f"  转换风格: {convert_style}, 仅匿名化: {anonymization_only}")
    seedvc_logger.info(f"[{request_id}] 源音频 - 文件名: '{source_audio.filename}', 内容类型: '{source_audio.content_type}'")
    seedvc_logger.info(f"[{request_id}] 目标音频 - 文件名: '{target_audio.filename}', 内容类型: '{target_audio.content_type}'")
    
    source_temp_path = None
    target_temp_path = None
    
    try:
        # Save source audio file to temporary location
        seedvc_logger.info(f"[{request_id}] 正在保存源音频文件到临时位置...")
        with tempfile.NamedTemporaryFile(delete=False, suffix=".wav") as temp_file:
            shutil.copyfileobj(source_audio.file, temp_file)
            source_temp_path = temp_file.name
        seedvc_logger.info(f"[{request_id}] 源音频已保存到: {source_temp_path} ({os.path.getsize(source_temp_path)} 字节)")
        
        # Save target audio file to temporary location
        seedvc_logger.info(f"[{request_id}] 正在保存目标音频文件到临时位置...")
        with tempfile.NamedTemporaryFile(delete=False, suffix=".wav") as temp_file:
            shutil.copyfileobj(target_audio.file, temp_file)
            target_temp_path = temp_file.name
        seedvc_logger.info(f"[{request_id}] 目标音频已保存到: {target_temp_path} ({os.path.getsize(target_temp_path)} 字节)")
        
        try:
            seedvc_logger.info(f"[{request_id}] 正在调用 SeedVC API /convert_v2...")
            
            result = execute_with_retry(
                'seedvc',
                "/convert_v2",
                source_audio_path=handle_file(source_temp_path),
                target_audio_path=handle_file(target_temp_path),
                diffusion_steps=int(diffusion_steps),
                length_adjust=float(length_adjust),
                intelligebility_cfg_rate=float(intelligebility_cfg_rate),
                similarity_cfg_rate=float(similarity_cfg_rate),
                top_p=float(top_p),
                temperature=float(temperature),
                repetition_penalty=float(repetition_penalty),
                convert_style=bool(convert_style),
                anonymization_only=bool(anonymization_only)
            )
            
            if not result or len(result) < 2:
                 raise Exception("SeedVC conversion failed (invalid result)")

            # 返回值是一个元组：(stream_audio_path, full_audio_path)
            stream_audio_path = result[0]
            full_audio_path = result[1]
            elapsed_time = time.time() - start_time
            
            seedvc_logger.info(f"[{request_id}] 语音转换成功完成")
            seedvc_logger.info(f"[{request_id}] 流式音频路径: {stream_audio_path}")
            seedvc_logger.info(f"[{request_id}] 完整音频路径: {full_audio_path}")
            seedvc_logger.info(f"[{request_id}] 请求完成，耗时 {elapsed_time:.2f} 秒")
            
            return SeedVCResponse(
                success=True,
                stream_audio_path=stream_audio_path,
                full_audio_path=full_audio_path,
                message="SeedVC voice conversion completed successfully"
            )
        finally:
            # Clean up temporary files
            seedvc_logger.info(f"[{request_id}] 正在清理临时文件...")
            if source_temp_path and os.path.exists(source_temp_path):
                os.unlink(source_temp_path)
                seedvc_logger.info(f"[{request_id}] 源临时文件已删除: {source_temp_path}")
            if target_temp_path and os.path.exists(target_temp_path):
                os.unlink(target_temp_path)
                seedvc_logger.info(f"[{request_id}] 目标临时文件已删除: {target_temp_path}")
                
    except Exception as e:
        elapsed_time = time.time() - start_time
        seedvc_logger.error(f"[{request_id}] SeedVC 转换失败，耗时 {elapsed_time:.2f} 秒 - 错误: {str(e)}")
        seedvc_logger.error(traceback.format_exc())
        
        # Clean up temporary files in case of error
        if source_temp_path and os.path.exists(source_temp_path):
            os.unlink(source_temp_path)
        if target_temp_path and os.path.exists(target_temp_path):
            os.unlink(target_temp_path)
            
        raise HTTPException(status_code=500, detail=f"SeedVC conversion failed: {str(e)}")

if __name__ == "__main__":
    import uvicorn
    main_logger.info("=" * 60)
    main_logger.info("正在启动 Smart Serve API 服务器...")
    main_logger.info(f"Host: 0.0.0.0, Port: 8000")
    main_logger.info("=" * 60)
    uvicorn.run(app, host="0.0.0.0", port=8000)
