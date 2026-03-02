"""
GPT-SoVITS TTS 使用示例

这个脚本展示了如何使用 TTS 服务生成音频
"""
import os
from services.tts_service import TTSService


def example_1_basic_usage():
    """示例1：基本使用"""
    print("\n" + "=" * 60)
    print("示例1：基本使用")
    print("=" * 60)
    
    # 初始化服务
    tts = TTSService(device="cuda")
    
    # 生成音频
    result = tts.generate_audio(
        text="你好，欢迎使用GPT-SoVITS语音合成系统",
        reference_audio_path="data/reference.wav",
        reference_text="这是参考音频对应的文本"
    )
    
    if result['success']:
        print(f"✅ 音频生成成功！")
        print(f"   文件路径: {result['audio_path']}")
        print(f"   采样率: {result['sample_rate']}")
    else:
        print(f"❌ 音频生成失败: {result['message']}")


def example_2_batch_generation():
    """示例2：批量生成"""
    print("\n" + "=" * 60)
    print("示例2：批量生成")
    print("=" * 60)
    
    # 初始化服务
    tts = TTSService(device="cuda")
    
    # 准批量的文本
    texts = [
        "大家好，欢迎收听今天的节目",
        "今天我们要讨论的主题是人工智能",
        "AI技术正在改变我们的生活",
        "感谢大家的收听，我们下期再见"
    ]
    
    # 批量生成
    results = tts.batch_generate(
        texts=texts,
        reference_audio_path="data/reference.wav",
        reference_text="这是参考音频对应的文本"
    )
    
    print(f"\n批量生成结果:")
    for i, result in enumerate(results):
        if result['success']:
            print(f"✅ 文本{i+1}: {result['audio_path']}")
        else:
            print(f"❌ 文本{i+1}: {result['message']}")


def example_3_custom_parameters():
    """示例3：自定义参数"""
    print("\n" + "=" * 60)
    print("示例3：自定义参数")
    print("=" * 60)
    
    # 初始化服务
    tts = TTSService(device="cuda")
    
    # 使用自定义参数生成音频
    result = tts.generate_audio(
        text="这是一段使用自定义参数生成的音频",
        reference_audio_path="data/reference.wav",
        reference_text="这是参考音频对应的文本",
        temperature=0.5,    # 降低随机性，提高稳定性
        top_p=0.8,          # 调整核采样参数
        top_k=40,           # 调整 top-k 参数
        output_dir="custom_outputs"  # 自定义输出目录
    )
    
    if result['success']:
        print(f"✅ 音频生成成功！")
        print(f"   文件路径: {result['audio_path']}")
    else:
        print(f"❌ 音频生成失败: {result['message']}")


def example_4_multiple_characters():
    """示例4：多角色配音"""
    print("\n" + "=" * 60)
    print("示例4：多角色配音")
    print("=" * 60)
    
    # 初始化服务
    tts = TTSService(device="cuda")
    
    # 不同角色的台词
    characters = {
        "主持人": {
            "ref_audio": "data/host_reference.wav",
            "ref_text": "我是主持人",
            "lines": [
                "大家好，欢迎来到今天的节目",
                "让我们开始今天的讨论"
            ]
        },
        "嘉宾A": {
            "ref_audio": "data/guest_a_reference.wav",
            "ref_text": "我是嘉宾A",
            "lines": [
                "很高兴来到这里",
                "我认为这个话题很有意义"
            ]
        },
        "嘉宾B": {
            "ref_audio": "data/guest_b_reference.wav",
            "ref_text": "我是嘉宾B",
            "lines": [
                "我同意您的观点",
                "让我们深入探讨一下"
            ]
        }
    }
    
    # 为每个角色生成音频
    all_results = {}
    for char_name, char_data in characters.items():
        print(f"\n生成 {char_name} 的语音...")
        results = tts.batch_generate(
            texts=char_data['lines'],
            reference_audio_path=char_data['ref_audio'],
            reference_text=char_data['ref_text'],
            output_dir=f"outputs/{char_name}"
        )
        all_results[char_name] = results
        
        success_count = sum(1 for r in results if r['success'])
        print(f"✅ {char_name}: {success_count}/{len(results)} 音频生成成功")


def example_5_model_info():
    """示例5：获取模型信息"""
    print("\n" + "=" * 60)
    print("示例5：获取模型信息")
    print("=" * 60)
    
    # 初始化服务
    tts = TTSService(device="cuda")
    
    # 获取模型信息
    info = tts.get_model_info()
    
    print(f"服务信息:")
    print(f"  - 服务名称: {info['service']}")
    print(f"  - 模型已加载: {info['model_loaded']}")
    print(f"  - 模型路径: {info['model_path']}")
    print(f"  - 设备: {info['device']}")
    print(f"\n配置参数:")
    for key, value in info['config'].items():
        print(f"  - {key}: {value}")


def main():
    """主函数"""
    print("\n" + "=" * 60)
    print("  GPT-SoVITS TTS 使用示例")
    print("=" * 60)
    print("\n注意：运行这些示例需要准备参考音频文件")
    print("请确保 data/reference.wav 等文件存在")
    
    # 运行示例
    try:
        # 示例1：基本使用
        example_1_basic_usage()
        
        # 示例2：批量生成
        # example_2_batch_generation()
        
        # 示例3：自定义参数
        # example_3_custom_parameters()
        
        # 示例4：多角色配音
        # example_4_multiple_characters()
        
        # 示例5：获取模型信息
        example_5_model_info()
        
    except Exception as e:
        print(f"\n❌ 运行示例时出错: {str(e)}")
        print("\n提示：请确保参考音频文件存在，或者取消注释运行其他示例")


if __name__ == "__main__":
    main()