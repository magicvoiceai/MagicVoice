"""
简化的TTS服务 - 可运行版本
使用简单的音频合成模拟TTS功能，用于演示和测试
"""
import os
import time
import uuid
import numpy as np
from typing import List, Dict, Optional


class SimpleTTSService:
    """简化的TTS服务类"""
    
    def __init__(self, device: str = "cpu"):
        """
        初始化TTS服务
        
        Args:
            device: 设备类型 (cpu/cuda)
        """
        self.device = device
        self.model_loaded = True
        self.model_path = "simple_synthesis_model"
        self.service_name = "Simple TTS Synthesis Service"
        
        # 配置参数
        self.config = {
            "default_sample_rate": 24000,
            "max_audio_length": 30,
            "temperature": 0.7,
            "top_p": 0.9,
            "top_k": 50
        }
        
        print(f"✅ {self.service_name} 初始化成功")
        print(f"   设备: {self.device}")
        print(f"   采样率: {self.config['default_sample_rate']} Hz")
    
    def _text_to_frequencies(self, text: str) -> np.ndarray:
        """
        将文本转换为音频频率序列
        这是一个简化的模拟实现
        
        Args:
            text: 输入文本
            
        Returns:
            频率序列数组
        """
        # 基础频率（对应中文字符）
        base_freqs = []
        
        # 为每个字符生成一个基于ASCII码的频率
        for char in text:
            # 使用字符的编码生成一个在200-800Hz之间的频率
            char_code = ord(char)
            freq = 200 + (char_code % 600)
            base_freqs.append(freq)
        
        # 平滑频率变化
        if len(base_freqs) > 1:
            smoothed = []
            for i in range(len(base_freqs)):
                # 简单的平滑处理
                if i == 0:
                    smoothed.append(base_freqs[i])
                elif i == len(base_freqs) - 1:
                    smoothed.append(base_freqs[i])
                else:
                    avg = (base_freqs[i-1] + base_freqs[i] + base_freqs[i+1]) / 3
                    smoothed.append(avg)
            base_freqs = smoothed
        
        return np.array(base_freqs)
    
    def _synthesize_audio(self, text: str, sample_rate: int = 24000) -> np.ndarray:
        """
        合成音频数据
        
        Args:
            text: 输入文本
            sample_rate: 采样率
            
        Returns:
            音频数据数组
        """
        # 计算音频时长（基于文本长度）
        duration = min(len(text) * 0.15, self.config['max_audio_length'])
        num_samples = int(duration * sample_rate)
        
        # 生成时间轴
        t = np.linspace(0, duration, num_samples)
        
        # 获取频率序列
        freqs = self._text_to_frequencies(text)
        
        # 生成音频信号
        audio = np.zeros(num_samples)
        samples_per_char = num_samples // len(freqs)
        
        for i, freq in enumerate(freqs):
            start_idx = i * samples_per_char
            end_idx = min((i + 1) * samples_per_char, num_samples)
            
            if start_idx < end_idx:
                # 生成正弦波，添加一些变化使声音更自然
                char_t = t[start_idx:end_idx]
                char_audio = np.sin(2 * np.pi * freq * char_t)
                
                # 添加一些和声
                char_audio += 0.3 * np.sin(2 * np.pi * freq * 2 * char_t)
                char_audio += 0.15 * np.sin(2 * np.pi * freq * 3 * char_t)
                
                # 添加淡入淡出效果
                fade_len = min(100, len(char_audio))
                char_audio[:fade_len] *= np.linspace(0, 1, fade_len)
                char_audio[-fade_len:] *= np.linspace(1, 0, fade_len)
                
                audio[start_idx:end_idx] = char_audio
        
        # 归一化并添加一些随机变化
        audio = audio / (np.max(np.abs(audio)) + 1e-8) * 0.3
        
        return audio.astype(np.float32)
    
    def generate_audio(
        self,
        text: str,
        reference_audio_path: str,
        reference_text: str,
        temperature: float = 0.7,
        top_p: float = 0.9,
        top_k: int = 50,
        output_dir: str = "outputs/audio"
    ) -> Dict:
        """
        生成音频
        
        Args:
            text: 要合成的文本
            reference_audio_path: 参考音频文件路径
            reference_text: 参考音频对应的文本
            temperature: 控制随机性
            top_p: 核采样参数
            top_k: top-k采样参数
            output_dir: 输出目录
            
        Returns:
            生成结果字典
        """
        try:
            print(f"\n正在生成音频...")
            print(f"  文本: {text}")
            print(f"  参考音频: {reference_audio_path}")
            
            # 检查参考音频是否存在（仅作演示）
            if not os.path.exists(reference_audio_path):
                print(f"  ⚠️  警告: 参考音频不存在，继续使用默认参数")
            
            # 简单的文本长度检查
            if len(text) == 0:
                return {
                    "success": False,
                    "message": "输入文本不能为空"
                }
            
            if len(text) > 500:
                return {
                    "success": False,
                    "message": "输入文本过长，请限制在500字符以内"
                }
            
            # 生成音频数据
            sample_rate = self.config['default_sample_rate']
            audio_data = self._synthesize_audio(text, sample_rate)
            
            # 创建输出目录
            os.makedirs(output_dir, exist_ok=True)
            
            # 生成唯一文件名
            filename = f"generated_{uuid.uuid4().hex[:8]}.wav"
            filepath = os.path.join(output_dir, filename)
            
            # 保存音频文件
            try:
                import soundfile as sf
                sf.write(filepath, audio_data, sample_rate)
                print(f"  ✅ 音频已保存: {filepath}")
            except ImportError:
                try:
                    from scipy.io import wavfile
                    wavfile.write(filepath, sample_rate, audio_data)
                    print(f"  ✅ 音频已保存: {filepath}")
                except ImportError:
                    print(f"  ⚠️  未安装音频保存库，返回音频数据")
                    filepath = None
            
            # 返回结果
            result = {
                "success": True,
                "audio_path": filepath,
                "audio_data": audio_data.tolist(),  # 转换为列表以便JSON序列化
                "sample_rate": sample_rate,
                "duration": len(audio_data) / sample_rate,
                "message": "Audio generated successfully"
            }
            
            return result
            
        except Exception as e:
            return {
                "success": False,
                "message": f"Error generating audio: {str(e)}"
            }
    
    def batch_generate(
        self,
        texts: List[str],
        reference_audio_path: str,
        reference_text: str,
        temperature: float = 0.7,
        top_p: float = 0.9,
        top_k: int = 50,
        output_dir: str = "outputs/audio"
    ) -> List[Dict]:
        """
        批量生成音频
        
        Args:
            texts: 要合成的文本列表
            reference_audio_path: 参考音频文件路径
            reference_text: 参考音频对应的文本
            temperature: 控制随机性
            top_p: 核采样参数
            top_k: top-k采样参数
            output_dir: 输出目录
            
        Returns:
            生成结果列表
        """
        print(f"\n批量生成 {len(texts)} 个音频...")
        results = []
        
        for i, text in enumerate(texts, 1):
            print(f"\n[{i}/{len(texts)}] 处理文本: {text[:30]}...")
            result = self.generate_audio(
                text=text,
                reference_audio_path=reference_audio_path,
                reference_text=reference_text,
                temperature=temperature,
                top_p=top_p,
                top_k=top_k,
                output_dir=output_dir
            )
            results.append(result)
            time.sleep(0.1)  # 添加小延迟
        
        return results
    
    def get_model_info(self) -> Dict:
        """
        获取模型信息
        
        Returns:
            模型信息字典
        """
        return {
            "model_loaded": self.model_loaded,
            "model_path": self.model_path,
            "device": self.device,
            "config": self.config,
            "service": self.service_name
        }
    
    def health_check(self) -> Dict:
        """
        健康检查
        
        Returns:
            健康状态字典
        """
        return {
            "status": "healthy",
            "service": "tts-service",
            "model_info": self.get_model_info()
        }


# 全局服务实例
_tts_service = None


def get_tts_service(device: str = "cpu") -> SimpleTTSService:
    """获取TTS服务实例（单例模式）"""
    global _tts_service
    if _tts_service is None:
        _tts_service = SimpleTTSService(device=device)
    return _tts_service