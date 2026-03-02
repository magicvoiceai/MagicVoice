"""
演示脚本 - 展示如何使用TTS服务
"""
import os
import sys
import numpy as np

# 确保能导入服务模块
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))

from services.tts_service_simple import SimpleTTSService


def create_reference_audio():
    """创建测试用的参考音频"""
    print("\n" + "=" * 60)
    print("步骤1：创建测试参考音频")
    print("=" * 60)
    
    # 尝试使用 soundfile 或 scipy
    wavfile_lib = None
    try:
        import soundfile as sf
        wavfile_lib = sf
        print("使用 soundfile 库")
    except ImportError:
        try:
            from scipy.io import wavfile
            wavfile_lib = wavfile
            print("使用 scipy 库")
        except ImportError:
            print("❌ 未安装音频库，请运行: pip install soundfile scipy")
            return None
    
    # 创建一个简单的正弦波音频
    duration = 2.0  # 2秒
    sample_rate = 24000
    frequency = 440.0  # A4 note
    
    # 生成正弦波
    t = np.linspace(0, duration, int(duration * sample_rate), endpoint=False)
    audio_data = np.sin(2 * np.pi * frequency * t) * 0.3
    
    # 添加一些和声使声音更丰富
    audio_data += 0.2 * np.sin(2 * np.pi * frequency * 2 * t)
    audio_data += 0.1 * np.sin(2 * np.pi * frequency * 3 * t)
    
    # 归一化
    audio_data = audio_data / np.max(np.abs(audio_data)) * 0.5
    
    # 保存音频
    ref_dir = "test_data"
    os.makedirs(ref_dir, exist_ok=True)
    ref_audio_path = os.path.join(ref_dir, "reference.wav")
    
    if hasattr(wavfile_lib, 'write'):  # soundfile
        wavfile_lib.write(ref_audio_path, audio_data, sample_rate)
    else:  # scipy
        wavfile_lib.write(ref_audio_path, sample_rate, audio_data.astype(np.float32))
    
    print(f"✅ 参考音频已创建: {ref_audio_path}")
    print(f"   时长: {duration} 秒")
    print(f"   采样率: {sample_rate} Hz")
    print(f"   频率: {frequency} Hz")
    
    return ref_audio_path


def demo_single_generation(tts_service, ref_audio_path):
    """演示单个文本生成"""
    print("\n" + "=" * 60)
    print("步骤2：生成单个音频")
    print("=" * 60)
    
    text = "你好，欢迎使用GPT-SoVITS语音合成系统"
    
    print(f"\n输入文本: {text}")
    print(f"参考音频: {ref_audio_path}")
    
    result = tts_service.generate_audio(
        text=text,
        reference_audio_path=ref_audio_path,
        reference_text="这是参考音频对应的文本",
        output_dir="demo_outputs"
    )
    
    if result['success']:
        print(f"\n✅ 音频生成成功！")
        print(f"   文件路径: {result['audio_path']}")
        print(f"   采样率: {result['sample_rate']} Hz")
        print(f"   时长: {result['duration']:.2f} 秒")
        print(f"   音频数据长度: {len(result['audio_data'])} 个采样点")
    else:
        print(f"\n❌ 音频生成失败: {result['message']}")


def demo_batch_generation(tts_service, ref_audio_path):
    """演示批量生成"""
    print("\n" + "=" * 60)
    print("步骤3：批量生成音频")
    print("=" * 60)
    
    texts = [
        "大家好，欢迎收听今天的节目",
        "今天我们要讨论的主题是人工智能",
        "AI技术正在改变我们的生活"
    ]
    
    print(f"\n将生成 {len(texts)} 个音频:")
    for i, text in enumerate(texts, 1):
        print(f"  {i}. {text}")
    
    results = tts_service.batch_generate(
        texts=texts,
        reference_audio_path=ref_audio_path,
        reference_text="这是参考音频对应的文本",
        output_dir="demo_outputs"
    )
    
    print(f"\n生成结果:")
    successful = 0
    for i, result in enumerate(results, 1):
        if result['success']:
            successful += 1
            print(f"  ✅ {i}. {result['audio_path']}")
        else:
            print(f"  ❌ {i}. {result['message']}")
    
    print(f"\n总计: {len(results)} 个音频")
    print(f"成功: {successful} 个")
    print(f"失败: {len(results) - successful} 个")


def demo_model_info(tts_service):
    """演示获取模型信息"""
    print("\n" + "=" * 60)
    print("步骤4：查看模型信息")
    print("=" * 60)
    
    info = tts_service.get_model_info()
    
    print(f"\n服务名称: {info['service']}")
    print(f"模型已加载: {info['model_loaded']}")
    print(f"模型路径: {info['model_path']}")
    print(f"设备: {info['device']}")
    
    print(f"\n配置参数:")
    for key, value in info['config'].items():
        print(f"  - {key}: {value}")


def demo_custom_parameters(tts_service, ref_audio_path):
    """演示自定义参数"""
    print("\n" + "=" * 60)
    print("步骤5：使用自定义参数生成")
    print("=" * 60)
    
    text = "这是一段使用自定义参数生成的音频"
    
    print(f"\n输入文本: {text}")
    print("使用参数:")
    print("  - temperature: 0.5 (降低随机性)")
    print("  - top_p: 0.8")
    print("  - top_k: 40")
    
    result = tts_service.generate_audio(
        text=text,
        reference_audio_path=ref_audio_path,
        reference_text="这是参考音频对应的文本",
        temperature=0.5,
        top_p=0.8,
        top_k=40,
        output_dir="demo_outputs"
    )
    
    if result['success']:
        print(f"\n✅ 音频生成成功！")
        print(f"   文件路径: {result['audio_path']}")


def main():
    """主函数"""
    print("\n" + "=" * 60)
    print("  GPT-SoVITS TTS 服务演示")
    print("=" * 60)
    print("\n这个演示将展示如何使用TTS服务生成音频")
    print("注意：这是一个简化的演示版本，使用简单的音频合成")
    print("实际使用时需要集成真实的GPT-SoVITS模型")
    
    try:
        # 初始化TTS服务
        print("\n正在初始化TTS服务...")
        tts_service = SimpleTTSService(device="cpu")
        
        # 创建参考音频
        ref_audio_path = create_reference_audio()
        if not ref_audio_path:
            print("\n❌ 无法创建参考音频，演示终止")
            return
        
        # 演示1：单个文本生成
        demo_single_generation(tts_service, ref_audio_path)
        
        # 演示2：批量生成
        demo_batch_generation(tts_service, ref_audio_path)
        
        # 演示3：查看模型信息
        demo_model_info(tts_service)
        
        # 演示4：自定义参数
        demo_custom_parameters(tts_service, ref_audio_path)
        
        # 总结
        print("\n" + "=" * 60)
        print("演示完成！")
        print("=" * 60)
        print(f"\n生成的音频文件保存在: demo_outputs/")
        print(f"参考音频保存在: test_data/reference.wav")
        
        # 统计生成的文件
        if os.path.exists("demo_outputs"):
            files = os.listdir("demo_outputs")
            print(f"\n共生成了 {len(files)} 个音频文件:")
            for f in files:
                print(f"  - {f}")
        
        print("\n💡 提示:")
        print("  - 可以使用播放器播放生成的WAV文件")
        print("  - 要启动API服务，运行: python api/app_simple.py")
        print("  - 查看详细文档: docs/TTS_USAGE.md")
        
    except Exception as e:
        print(f"\n❌ 演示过程中出错: {str(e)}")
        import traceback
        traceback.print_exc()


if __name__ == "__main__":
    main()