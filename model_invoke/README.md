# Smart Serve API

HuggingFace Space 语音生成服务的 FastAPI 封装。

## 功能特性

- **语音设计 (Voice Design)**: 根据文本描述生成语音
- **语音克隆 (Voice Clone)**: 从参考音频文件克隆语音
- **自定义语音 (Custom Voice)**: 使用预设说话人生成语音

## 安装

1. 安装依赖：
```bash
pip install -r requirements.txt
```

2. 在 `.env` 文件中配置环境变量：
```env
HF_TOKEN=your_huggingface_token_here
HF_SPACE_ID=smartwang/smart_serve
DEFAULT_LANGUAGE=Chinese
DEFAULT_MODEL_SIZE=1.7B
```

## 运行服务器

启动 FastAPI 服务器：
```bash
python main.py
```

或者直接使用 uvicorn：
```bash
uvicorn main:app --host 0.0.0.0 --port 8000
```

API 将在 `http://localhost:8000` 上可用

## API 文档

服务器启动后，访问：
- Swagger UI: `http://localhost:8000/docs`
- ReDoc: `http://localhost:8000/redoc`

## API 接口

### 健康检查
```
GET /
```

### 语音设计
根据文本描述生成语音。

```
POST /api/voice-design
Content-Type: application/json

{
  "text": "你好，这是通过 API 生成的语音。",
  "language": "Chinese",
  "voice_description": "一个年轻女性的声音，语气温柔且专业。"
}
```

**响应：**
```json
{
  "success": true,
  "audio_path": "/path/to/audio.wav",
  "message": "Voice design generated successfully"
}
```

### 语音克隆
从参考音频文件克隆语音。

```
POST /api/voice-clone
Content-Type: multipart/form-data

ref_audio: [audio file]
ref_text: "今天的天气真的很好，对吧"
target_text: "我想用这个克隆的声音说这一句话。"
language: "Chinese"
use_xvector_only: false
model_size: "1.7B"
```

**响应：**
```json
{
  "success": true,
  "audio_path": "/path/to/audio.wav",
  "message": "Voice clone generated successfully"
}
```

### 自定义语音
使用预设说话人生成语音。

```
POST /api/custom-voice
Content-Type: application/json

{
  "text": "欢迎使用 Qwen TTS 系统。",
  "language": "Chinese",
  "speaker": "Serena",
  "instruct": "Speak in a happy tone",
  "model_size": "1.7B"
}
```

**响应：**
```json
{
  "success": true,
  "audio_path": "/path/to/audio.wav",
  "message": "Custom voice generated successfully"
}
```

## Java 后端集成

由于 API 在同一服务器区域运行，可以直接从 Java 后端调用，无需身份验证。

### 请求/响应类定义

在使用以下示例之前，需要定义以下 Java 类：

**VoiceDesignRequest.java**
```java
public class VoiceDesignRequest {
    private String text;
    private String language;
    private String voice_description;
    
    // Getters and Setters
    public String getText() { return text; }
    public void setText(String text) { this.text = text; }
    
    public String getLanguage() { return language; }
    public void setLanguage(String language) { this.language = language; }
    
    public String getVoice_description() { return voice_description; }
    public void setVoice_description(String voice_description) { this.voice_description = voice_description; }
}
```

**CustomVoiceRequest.java**
```java
public class CustomVoiceRequest {
    private String text;
    private String language;
    private String speaker;
    private String instruct;
    private String model = "1.7B";
    
    // Getters and Setters
    public String getText() { return text; }
    public void setText(String text) { this.text = text; }
    
    public String getLanguage() { return language; }
    public void setLanguage(String language) { this.language = language; }
    
    public String getSpeaker() { return speaker; }
    public void setSpeaker(String speaker) { this.speaker = speaker; }
    
    public String getInstruct() { return instruct; }
    public void setInstruct(String instruct) { this.instruct = instruct; }
    
    public String getModel() { return model; }
    public void setModel(String model) { this.model = model; }
}
```

**VoiceResponse.java**
```java
public class VoiceResponse {
    private boolean success;
    private String audioPath;
    private String message;
    
    // Getters and Setters
    public boolean isSuccess() { return success; }
    public void setSuccess(boolean success) { this.success = success; }
    
    public String getAudioPath() { return audioPath; }
    public void setAudioPath(String audioPath) { this.audioPath = audioPath; }
    
    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }
}
```

### 使用 Spring RestTemplate 的示例

```java
@RestController
public class VoiceController {
    
    private final RestTemplate restTemplate = new RestTemplate();
    private final String API_BASE_URL = "http://localhost:8000/api";
    
    // 语音设计
    @PostMapping("/voice-design")
    public ResponseEntity<String> voiceDesign(@RequestBody VoiceDesignRequest request) {
        String url = API_BASE_URL + "/voice-design";
        VoiceResponse response = restTemplate.postForObject(url, request, VoiceResponse.class);
        return ResponseEntity.ok(response.getAudioPath());
    }
    
    // 语音克隆
    @PostMapping("/voice-clone")
    public ResponseEntity<String> voiceClone(
            @RequestParam("ref_audio") MultipartFile refAudio,
            @RequestParam("ref_text") String refText,
            @RequestParam("target_text") String targetText,
            @RequestParam(value = "language", defaultValue = "Chinese") String language,
            @RequestParam(value = "use_xvector_only", defaultValue = "false") boolean useXvectorOnly,
            @RequestParam(value = "model_size", defaultValue = "1.7B") String modelSize) {
        
        MultiValueMap<String, Object> body = new LinkedMultiValueMap<>();
        body.add("ref_audio", new FileSystemResource(convertToFile(refAudio)));
        body.add("ref_text", refText);
        body.add("target_text", targetText);
        body.add("language", language);
        body.add("use_xvector_only", useXvectorOnly);
        body.add("model_size", modelSize);
        
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.MULTIPART_FORM_DATA);
        
        HttpEntity<MultiValueMap<String, Object>> requestEntity = new HttpEntity<>(body, headers);
        
        String url = API_BASE_URL + "/voice-clone";
        VoiceResponse response = restTemplate.postForObject(url, requestEntity, VoiceResponse.class);
        return ResponseEntity.ok(response.getAudioPath());
    }
    
    // 自定义语音
    @PostMapping("/custom-voice")
    public ResponseEntity<String> customVoice(@RequestBody CustomVoiceRequest request) {
        String url = API_BASE_URL + "/custom-voice";
        VoiceResponse response = restTemplate.postForObject(url, request, VoiceResponse.class);
        return ResponseEntity.ok(response.getAudioPath());
    }
    
    // 辅助方法：将 MultipartFile 转换为 File
    private File convertToFile(MultipartFile multipartFile) throws IOException {
        File convFile = new File(multipartFile.getOriginalFilename());
        convFile.createNewFile();
        FileOutputStream fos = new FileOutputStream(convFile);
        fos.write(multipartFile.getBytes());
        fos.close();
        return convFile;
    }
}
```

### 使用 OkHttp 的示例

```java
public class VoiceService {
    private final OkHttpClient client = new OkHttpClient();
    private final String API_BASE_URL = "http://localhost:8000/api";
    
    public String voiceDesign(String text, String voiceDescription) throws IOException {
        String json = String.format("{\"text\":\"%s\",\"voice_description\":\"%s\"}", 
            text, voiceDescription);
        
        RequestBody body = RequestBody.create(
            json, MediaType.parse("application/json"));
        
        Request request = new Request.Builder()
            .url(API_BASE_URL + "/voice-design")
            .post(body)
            .build();
        
        try (Response response = client.newCall(request).execute()) {
            JSONObject jsonResponse = new JSONObject(response.body().string());
            return jsonResponse.getString("audio_path");
        }
    }
    
    public String customVoice(String text, String speaker) throws IOException {
        String json = String.format("{\"text\":\"%s\",\"speaker\":\"%s\"}", 
            text, speaker);
        
        RequestBody body = RequestBody.create(
            json, MediaType.parse("application/json"));
        
        Request request = new Request.Builder()
            .url(API_BASE_URL + "/custom-voice")
            .post(body)
            .build();
        
        try (Response response = client.newCall(request).execute()) {
            JSONObject jsonResponse = new JSONObject(response.body().string());
            return jsonResponse.getString("audio_path");
        }
    }
}
```

## 注意事项

- API 不包含身份验证，因为它是为同服务器使用设计的
- 音频文件以路径形式返回；可能需要实现文件服务或返回 base64 编码的音频
- 语音克隆操作后会自动清理临时文件