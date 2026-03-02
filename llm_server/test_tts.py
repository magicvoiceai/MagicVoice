"""
测试脚本：验证GPT-SoVITS TTS服务功能
"""
import os
import sys
import json
import requests

# 配置
BASE_URL = "http://localhost:5000"
TEST_OUTPUT_DIR = "test_outputs"


def print_section(title):
    """打印分隔线"""
    print("\n" + "=" * 60)
    print(f"  {title}")
    print("=" *60 + "\n")


def test_health_check():
    """测试健康检查接口"""
    print_section("测试1：健康检查接口")
    
    try:
        response = requests.get(f"{BASE_URL}/api/tts/health")
        data = response.json()
        
        print(f"状态码: {response.status_code}")
        print(f"响应数据:")
        print(json.dumps(data, indent=2, ensure_ascii=False))
        
        if response.status_code == 200:
            print("✅ 健康检查接口测试通过")
            return True
        else:
            print("❌ 健康检查接口测试失败")
            return False
    except Exception as e:
        print(f"❌ 错误: {str(e)}")
        return False


def test_model_info():
    """测试模型信息接口"""
    print_section("测试2：模型信息接口")
    
    try:
        response = requests.get(f"{BASE_URL}/api/tts/model-info")
        data = response.json()
        
        print(f"状态码: {response.status_code}")
        print(f"响应数据:")
        print(json.dumps(data, indent=2, ensure_ascii=False))
        
        if response.status_code == 200:
            print("✅ 模型信息接口测试通过")
            return True
        else:
            print("❌ 模型信息接口测试失败")
            return False
    except Exception as e:
        print(f"❌ 错误: {str(e)}")
        return False


def create_test_reference_audio():
    """创建测试用的参考音频"""
    print_section("创建测试参考音频")
    
    try:
        import numpy as np
        from scipy.io import wavfile
        
        # 创建一个简单的正弦波作为测试音频
        duration = 2.0  # 2秒
        sample_rate = 24000
        frequency = 440.0  # A4 note
        
        t = np.linspace(0, duration, int(duration * sample_rate), endpoint=False)
        audio_data = np.sin(2 * np.pi * frequency * t) * 0.3
        
        # 保存音频
        ref_dir = "test_data"
        os.makedirs(ref_dir, exist_ok=True)
        ref_audio_path = os.path.join(ref_dir, "reference.wav")
        
        wavfile.write(ref_audio_path, sample_rate, audio_data.astype(np.float32))
        
        print(f"✅ 测试参考音频已创建: {ref_audio_path}")
        return ref_audio_path
        
    except ImportError:
        print("⚠️  未安装 scipy，跳过创建测试音频")
        return None
    except Exception as e:
        print(f"❌ 创建测试音频失败: {str(e)}")
        return None


def test_generate_audio(ref_audio_path=None):
    """测试生成音频接口"""
    print_section("测试3：生成音频接口")
    
    if not ref_audio_path:
        ref_audio_path = "test_data/reference.wav"
    
    payload = {
        "text": "你好，这是一个测试文本",
        "reference_audio_path": ref_audio_path,
        "reference_text": "这是参考音频对应的文本",
        "temperature": 0.7,
        "output_dir": TEST_OUTPUT_DIR
    }
    
    print(f"请求数据:")
    print(json.dumps(payload, indent=2, ensure_ascii=False))
    
    try:
        response = requests.post(
            f"{BASE_URL}/api/tts/generate",
            json=payload,
            timeout=30
        )
        data = response.json()
        
        print(f"\n状态码: {response.status_code}")
        print(f"响应数据:")
        print(json.dumps(data, indent=2, ensure_ascii=False))
        
        if response.status_code == 200 and data.get('success'):
            print(f"\n✅ 音频生成接口测试通过")
            print(f"   音频路径: {data.get('audio_path')}")
            print(f"   采样率: {data.get('sample_rate')}")
            return data.get('audio_path')
        else:
            print(f"\n❌ 音频生成接口测试失败")
            return None
    except Exception as e:
        print(f"\n❌ 错误: {str(e)}")
        return None


def test_batch_generate(ref_audio_path=None):
    """测试批量生成音频接口"""
    print_section("测试4：批量生成音频接口")
    
    if not ref_audio_path:
        ref_audio_path = "test_data/reference.wav"
    
    texts = [
        "这是第一段测试文本",
        "这是第二段测试文本",
        "这是第三段测试文本"
    ]
    
    payload = {
        "texts": texts,
        "reference_audio_path": ref_audio_path,
        "reference_text": "这是参考音频对应的文本",
        "temperature": 0.7,
        "output_dir": TEST_OUTPUT_DIR
    }
    
    print(f"请求数据:")
    print(json.dumps(payload, indent=2, ensure_ascii=False))
    
    try:
        response = requests.post(
            f"{BASE_URL}/api/tts/batch-generate",
            json=payload,
            timeout=60
        )
        data = response.json()
        
        print(f"\n状态码: {response.status_code}")
        print(f"响应数据:")
        print(json.dumps(data, indent=2, ensure_ascii=False))
        
        if response.status_code == 200:
            total = data.get('total', 0)
            successful = data.get('successful', 0)
            failed = data.get('failed', 0)
            
            print(f"\n✅ 批量生成接口测试通过")
            print(f"   总数: {total}")
            print(f"   成功: {successful}")
            print(f"   失败: {failed}")
            return successful > 0
        else:
            print(f"\n❌ 批量生成接口测试失败")
            return False
    except Exception as e:
        print(f"\n❌ 错误: {str(e)}")
        return False


def test_get_audio(filename):
    """测试获取音频文件接口"""
    print_section("测试5：获取音频文件接口")
    
    try:
        url = f"{BASE_URL}/api/tts/audio/{filename}?output_dir={TEST_OUTPUT_DIR}"
        print(f"请求URL: {url}")
        
        response = requests.get(url, timeout=30)
        
        print(f"状态码: {response.status_code}")
        
        if response.status_code == 200:
            # 保存下载的音频
            output_file = f"test_downloaded_{filename}"
            with open(output_file, 'wb') as f:
                f.write(response.content)
            
            print(f"✅ 音频文件下载成功")
            print(f"   保存到: {output_file}")
            print(f"   文件大小: {len(response.content)} bytes")
            return True
        else:
            print(f"❌ 音频文件下载失败")
            return False
    except Exception as e:
        print(f"❌ 错误: {str(e)}")
        return False


def run_all_tests():
    """运行所有测试"""
    print("\n" + "=" * 60)
    print("  GPT-SoVITS TTS 服务测试套件")
    print("=" * 60)
    
    results = []
    
    # 测试1：健康检查
    results.append(("健康检查", test_health_check()))
    
    # 测试2：模型信息
    results.append(("模型信息", test_model_info()))
    
    # 创建测试音频
    ref_audio_path = create_test_reference_audio()
    
    # 测试3：生成单个音频
    audio_path = None
    if ref_audio_path or os.path.exists("test_data/reference.wav"):
        audio_path = test_generate_audio(ref_audio_path)
        results.append(("生成音频", audio_path is not None))
    else:
        print("\n⚠️  跳过音频生成测试（缺少参考音频）")
        results.append(("生成音频", None))
    
    # 测试4：批量生成音频
    if ref_audio_path or os.path.exists("test_data/reference.wav"):
        batch_success = test_batch_generate(ref_audio_path)
        results.append(("批量生成", batch_success))
    else:
        print("\n⚠️  跳过批量生成测试（缺少参考音频）")
        results.append(("批量生成", None))
    
    # 测试5：获取音频文件
    if audio_path:
        filename = os.path.basename(audio_path)
        results.append(("获取音频", test_get_audio(filename)))
    else:
        print("\n⚠️  跳过获取音频测试（无生成的音频）")
        results.append(("获取音频", None))
    
    # 打印测试摘要
    print_section("测试摘要")
    
    passed = sum(1 for _, result in results if result is True)
    failed = sum(1 for _, result in results if result is False)
    skipped = sum(1 for _, result in results if result is None)
    
    for test_name, result in results:
        if result is True:
            status = "✅ 通过"
        elif result is False:
            status = "❌ 失败"
        else:
            status = "⚠️  跳过"
        print(f"{test_name:20} {status}")
    
    print(f"\n总计: {len(results)} 个测试")
    print(f"通过: {passed}")
    print(f"失败: {failed}")
    print(f"跳过: {skipped}")
    
    print("\n" + "=" * 60)
    if failed == 0:
        print("  🎉 所有测试通过！")
    else:
        print(f"  ⚠️  有 {failed} 个测试失败")
    print("=" * 60 + "\n")


if __name__ == "__main__":
    # 检查服务是否运行
    try:
        print("检查服务状态...")
        response = requests.get(f"{BASE_URL}/api/health", timeout=5)
        if response.status_code == 200:
            print("✅ 服务运行正常\n")
            run_all_tests()
        else:
            print(f"❌ 服务返回异常状态: {response.status_code}")
            print("请确保服务已启动: python api/app.py")
    except requests.exceptions.ConnectionError:
        print("❌ 无法连接到服务")
        print("请确保服务已启动: python api/app.py")
        print(f"服务地址: {BASE_URL}")
    except Exception as e:
        print(f"❌ 错误: {str(e)}")