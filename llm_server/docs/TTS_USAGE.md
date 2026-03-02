# GPT-SoVITS TTS 服务使用文档

## 📋 目录

1. [概述](#概述)
2. [快速开始](#快速开始)
3. [核心功能](#核心功能)
4. [API接口文档](#api接口文档)
5. [Python SDK使用](#python-sdk使用)
6. [参数说明](#参数说明)
7. [进阶用法](#进阶用法)
8. [集成真实模型](#集成真实模型)
9. [常见问题](#常见问题)

---

## 概述

本项目提供了一个基于GPT-SoVITS的少样本文本转语音（TTS）服务模块。当前版本为可运行的演示版本，使用简化的音频合成来模拟TTS功能。

### 特性

- ✅ **少样本学习**：仅需要少量参考音频即可生成高质量语音
- ✅ **RESTful API**：提供完整的HTTP接口
- ✅ **批量处理**：支持批量生成音频
- ✅ **灵活配置**：支持多种生成参数调整
- ✅ **易于集成**：提供Python SDK和API两种使用方式

### 项目结构

```
llm/
├── services/
│   └── tts_service_simple.py    # TTS服务核心实现
├── api/
│   └── app_simple.py             # Flask API服务
├── docs/
│   └── TTS_USAGE.md              # 本文档
├── run_demo.py                   # 演示脚本
├── QUICKSTART.md                 # 快速启动指南
├── README_TTS.md                 # 项目说明
└── requirements.txt               # 依赖列表
```

---

## 快速开始

### 1. 安装依赖

```bash
pip install -r requirements.txt
```

主要依赖：
- `flask` - Web框架
- `flask-cors` - 跨域支持
- `numpy` - 数值计算
- `soundfile` 或 `scipy` - 音频文件读写

### 2. 运行演示

```bash
python run_demo.py
```

这将自动创建测试数据并生成示例音频。

### 3. 启动API服务

```bash
python api/app_simple.py
```

服务将在 `http://localhost:5000` 启动。

---

## 核心功能

### 1. 单个文本转语音

将一段文本转换为语音音频。

### 2. 批量文本转语音

一次性转换多段文本，提高处理效率。

### 3. 健康检查

检查服务状态和模型加载情况。

### 4. 模型信息查询

获取当前使用的模型配置信息。

---

## API接口文档

### 基础信息

- **Base URL**: `http://localhost:5000`
- **Content-Type**: `application/json`
- **字符编码**: `UTF-8`

### 接口列表

#### 1. 健康检查

**接口**: `GET /api/health`

**描述**: 检查API服务基础状态

**请求示例**:
```bash
curl http://localhost:5000/api/health
```

**响应示例**:
```json
{
  "status": "healthy",
  "service": "api-server"
}
```

#### 2. TTS服务健康检查

**接口**: `GET /api/tts/health`

**描述**: 检查TTS服务和模型状态

**请求示例**:
```bash
curl http://localhost:5000/api/tts/health
```

**响应示例**:
```json
{
  "status": "healthy",
  "service": "tts-service",
  "model_info": {
    "model_loaded": true,
    "model_path": "simple_synthesis_model",
    "device": "cpu",
    "config": {...}
  }
}
```

#### 3. 获取模型信息

**接口**: `GET /api/tts/model-info`

**描述**: 获取详细的模型配置信息

**请求示例**:
```bash
curl http://localhost:5000/api/tts/model-info
```

**响应示例**:
```json
{
  "model_loaded": true,
  "model_path": "simple_synthesis_model",
  "device": "cpu",
  "config": {
    "default_sample_rate": 24000,
    "max_audio_length": 30,
    "temperature": 0.7,
    "top_p": 0.9,
    "top_k": 50
  },
  "service": "Simple TTS Synthesis Service"
}
```

#### 4. 生成单个音频

**接口**: `POST /api/tts/generate`

**描述**: 将文本转换为语音

**请求参数**:

| 参数名 | 类型 | 必需 | 说明 |
|--------|------|------|------|
| text | string | 是 | 要合成的文本 |
| reference_audio_path | string | 是 | 参考音频文件路径 |
| reference_text | string | 是 | 参考音频对应的文本 |
| temperature | float | 否 | 控制随机性 (0-1)，默认0.7 |
| top_p | float | 否 | 核采样参数 (0-1)，默认0.9 |
| top_k | int | 否 | Top-K采样参数，默认50 |
| output_dir | string | 否 | 输出目录，默认"outputs/audio" |

**请求示例**:
```bash
curl -X POST http://localhost:5000/api/tts/generate \
  -H "Content-Type: application/json" \
  -d '{
    "text": "你好，欢迎使用GPT-SoVITS语音合成系统",
    "reference_audio_path": "test_data/reference.wav",
    "reference_text": "这是参考音频对应的文本",
    "temperature": 0.7,
    "top_p": 0.9,
    "top_k": 50
  }'
```

**成功响应** (200):
```json
{
  "success": true,
  "audio_path": "outputs/audio/generated_abc12345.wav",
  "audio_data": [0.1, 0.2, ...],
  "sample_rate": 24000,
  "duration": 3.45,
  "message": "Audio generated successfully"
}
```

**失败响应** (400):
```json
{
  "success": false,
  "message": "错误信息"
}
```

#### 5. 批量生成音频

**接口**: `POST /api/tts/batch-generate`

**描述**: 批量将多个文本转换为语音

**请求参数**:

| 参数名 | 类型 | 必需 | 说明 |
|--------|------|------|------|
| texts | array | 是 | 要合成的文本列表 |
| reference_audio_path | string | 是 | 参考音频文件路径 |
| reference_text | string | 是 | 参考音频对应的文本 |
| temperature | float | 否 | 控制随机性，默认0.7 |
| top_p | float | 否 | 核采样参数，默认0.9 |
| top_k | int | 否 | Top-K采样参数，默认50 |
| output_dir | string | 否 | 输出目录，默认"outputs/audio" |

**请求示例**:
```bash
curl -X POST http://localhost:5000/api/tts/batch-generate \
  -H "Content-Type: application/json" \
  -d '{
    "texts": [
      "大家好，欢迎收听今天的节目",
      "今天我们要讨论的主题是人工智能",
      "AI技术正在改变我们的生活"
    ],
    "reference_audio_path": "test_data/reference.wav",
    "reference_text": "这是参考音频对应的文本"
  }'
```

**响应示例** (200):
```json
{
  "success": true,
  "results": [
    {
      "success": true,
      "audio_path": "outputs/audio/generated_001.wav",
      ...
    },
    {
      "success": true,
      "audio_path": "outputs/audio/generated_002.wav",
      ...
    }
  ],
  "total": 3,
  "successful": 3,
  "failed": 0
}
```

#### 6. 下载音频文件

**接口**: `GET /api/tts/audio/<filename>`

**描述**: 下载生成的音频文件

**查询参数**:
- `output_dir` (可选): 音频文件所在目录，默认"outputs/audio"

**请求示例**:
```bash
curl http://localhost:5000/api/tts/audio/generated_abc12345.wav \
  -o output.wav
```

---

## Python SDK使用

### 导入服务

```python
from services.tts_service_simple import SimpleTTSService, get_tts_service
```

### 方式1：直接实例化

```python
# 创建服务实例
tts = SimpleTTSService(device="cpu")

# 生成音频
result = tts.generate_audio(
    text="你好，这是一个测试",
    reference_audio_path="test_data/reference.wav",
    reference_text="这是参考文本"
)

if result['success']:
    print(f"音频已生成: {result['audio_path']}")
    print(f"时长: {result['duration']} 秒")
```

### 方式2：单例模式

```python
# 获取单例实例
tts = get_tts_service(device="cpu")

# 使用相同的实例
result = tts.generate_audio(...)
```

### 批量生成

```python
texts = ["文本1", "文本2", "文本3"]

results = tts.batch_generate(
    texts=texts,
    reference_audio_path="test_data/reference.wav",
    reference_text="这是参考文本",
    output_dir="outputs"
)

for i, result in enumerate(results):
    if result['success']:
']:
        print(f"音频 {i+1}: {result['audio_path']}")
```

### 获取模型信息

```python
info = tts.get_model_info()
print(f"服务名称: {info['service']}")
print(f"设备: {info['device']}")
print(f"配置: {info['config']}")
```

### 健康检查

```python
health = tts.health_check()
print(f"状态: {health['status']}")
```

---

## 参数说明

### 生成参数

#### text
- **类型**: string
- **必需**: 是
- **说明**: 要转换为语音的文本
- **限制**: 最大500字符
- **示例**: "你好，欢迎使用GPT-SoVITS"

#### reference_audio_path
- **类型**: string
- **必需**: 是
- **说明**: 参考音频文件的路径
- **格式**: WAV文件
- **建议**: 2-10秒的清晰语音音频
- **示例**: "test_data/reference.wav"

#### reference_text
- **类型**: string
- **必需**: 是
- **说明**: 参考音频对应的文本内容
- **说明**: 用于对齐和学习发音特征
- **示例**: "这是参考音频对应的文本"

#### temperature
- **类型**: float
- **必需**: 否
- **默认值**: 0.7
- **范围**: 0.0 - 1.0
- **说明**: 
  - 控制生成过程的随机性
  - 值越大，输出越多样化
  - 值越小，输出越稳定
- **建议**: 
  - 0.5-0.7: 稳定输出
  - 0.7-0.9: 平衡模式
  - 0.9-1.0: 创造性输出

#### top_p
- **类型**: float
- **必需**: 否
- **默认值**: 0.9
- **范围**: 0.0 - 1.0
- **说明**: 核采样参数
- **作用**: 限制累积概率阈值

#### top_k
- **类型**: int
- **必需**: 否
- **默认值**: 50
- **说明**: Top-K采样参数
- **作用**: 只从概率最高的K个候选中选择

#### output_dir
- **类型**: string
- **必需**: 否
- **默认值**: "outputs/audio"
- **说明**: 生成的音频文件保存目录
- **注意**: 目录不存在时会自动创建

---

## 进阶用法

### 1. 自定义参数优化

```python
# 稳定输出 - 适合正式场景
result = tts.generate_audio(
    text="正式播报文本",
    reference_audio_path="ref.wav",
    reference_text="参考文本",
    temperature=0.5,  # 降低随机性
    top_p=0.8,
    top_k=40
)

# 创造性输出 - 适合艺术创作
result = tts.generate_audio(
    text="创意文本",
    reference_audio_path="ref.wav",
    reference_text="参考文本",
    temperature=0.9,  # 增加随机性
    top_p=0.95,
    top_k=100
)
```

### 2. 错误处理

```python
result = tts.generate_audio(
    text="测试文本",
    reference_audio_path="ref.wav",
    reference_text="参考文本"
)

if not result['success']:
    print(f"生成失败: {result['message']}")
    
    # 处理常见错误
    if "不能为空" in result['message']:
        print("请检查必需参数")
    elif "过长" in result['message']:
        print("文本长度超过限制")
    elif "不存在" in result['message']:
        print("参考音频文件不存在")
```

### 3. 批量处理优化

```python
import time
from concurrent.futures import ThreadPoolExecutor

def process_text(text):
    result = tts.generate_audio(
        text=text,
        reference_audio_path="ref.wav",
        reference_text="参考文本"
    )
    return result

texts = ["文本1", "文本2", "文本3"]

# 并行处理（注意：实际使用时要考虑GPU/CPU资源限制）
with ThreadPoolExecutor(max_workers=2) as executor:
    results = list(executor.map(process_text, texts))

for i, result in enumerate(results):
    print(f"文本{i+1}: {'成功' if result['success'] else '失败'}")
```

### 4. 音频后处理

```python
import numpy as np

result = tts.generate_audio(...)

if result['success']:
    # 获取音频数据
    audio_data = np.array(result['audio_data'])
    sample_rate = result['sample_rate']
    
    # 音频后处理示例
    # 1. 音量调整
    audio_data = audio_data * 1.5
    
    # 2. 添加淡入淡出
    fade_samples = int(0.1 * sample_rate)  # 100ms
    audio_data[:fade_samples] *= np.linspace(0, 1, fade_samples)
    audio_data[-fade_samples:] *= np.linspace(1, 0, fade_samples)
    
    # 3. 归一化
    max_val = np.max(np.abs(audio_data))
    if max_val > 1.0:
        audio_data = audio_data / max_val * 0.95
```

---

## 集成真实模型

当前版本使用简化的音频合成。要集成真实的GPT-SoVITS模型：

### 1. 准备模型文件

```bash
# 下载GPT-SoVITS模型
# 将模型文件放在 models/ 目录下
models/
├── gpt_sovits_model.pth
├── config.json
└── ...
```

### 2. 修改服务实现

在 `services/tts_service_simple.py` 中修改 `_synthesize_audio` 方法：

```python
import torch
from gpt_sovits import GPTSoVITSModel

class SimpleTTSService:
    def __init__(self, device: str = "cpu"):
        # 加载真实模型
        self.model = GPTSoVITSModel.load_from_checkpoint(
            "models/gpt_sovits_model.pth",
            device=device
        )
        self.model_loaded = True
        
    def _synthesize_audio(self, text: str, sample_rate: int = 24000):
        # 使用真实模型推理
        audio = self.model.synthesize(
            text=text,
            reference_audio=self.reference_audio,
            reference_text=self.reference_text,
            sample_rate=sample_rate,
            temperature=self.config['temperature'],
            top_p=self.config['top_p'],
            top_k=self.config['top_k']
        )
        return audio
```

### 3. 模型配置

```python
self.config = {
    "model_path": "models/gpt_sovits_model.pth",
    "device": "cuda" if torch.cuda.is_available() else "cpu",
    "default_sample_rate": 24000,
    "max_audio_length": 30,
    "temperature": 0.7,
    "top_p": 0.9,
    "top_k": 50
}
```

### 4. GPU加速

```python
# 使用GPU
tts = SimpleTTSService(device="cuda")

# 检查GPU是否可用
import torch
if torch.cuda.is_available():
    print(f"GPU: {torch.cuda.get_device_name(0)}")
    print(f"CUDA版本: {torch.version.cuda}")
```

---

## 常见问题

### Q1: 提示"未安装音频库"

**问题**: 运行时提示需要安装音频库

**解决方案**:
```bash
pip install soundfile scipy
```

### Q2: 参考音频文件不存在

**问题**: `reference_audio_path` 指定的文件不存在

**解决方案**:
1. 运行 `python run_demo.py` 自动创建测试音频
2. 或手动准备WAV格式的参考音频
3. 确保路径正确（使用绝对路径或相对路径）

### Q3: 生成的音频质量不高

**原因**: 当前是演示版本，使用简单合成

**解决方案**:
1. 集成真实的GPT-SoVITS模型（参考[集成真实模型](#集成真实模型)）
2. 调整生成参数（temperature, top_p, top_k）
3. 使用更高质量的参考音频

### Q4: 批量生成速度慢

**解决方案**:
1. 使用GPU加速
2. 减少音频长度限制
3. 调整并发参数
4. 考虑异步处理

### Q5: 内存占用过高

**解决方案**:
1. 减少批量处理数量
2. 使用CPU模式（如果GPU内存不足）
3. 及时清理已处理的音频数据
4. 减小音频缓冲区大小

### Q6: API服务无法启动

**可能原因**:
1. 端口5000被占用
2. 依赖未安装

**解决方案**:
```bash
# 检查端口占用
netstat -ano | findstr :5000

# 安装依赖
pip install -r requirements.txt

# 使用其他端口
# 修改 api/app_simple.py 中的 port 参数
app.run(host='0.0.0.0', port=8000)
```

### Q7: 如何在生产环境部署

**解决方案**:
1. 使用生产级Web服务器（如Gunicorn）
2. 配置反向代理（如Nginx）
3. 启用HTTPS
4. 添加身份验证
5. 配置日志和监控

**Gunicorn示例**:
```bash
pip install gunicorn
gunicorn -w 4 -b 0.0.0.0:5000 api.app_simple:app
```

---

## 性能优化建议

### 1. 批量处理
- 使用批量API减少网络开销
- 合理设置批量大小（建议10-50）

### 2. 缓存策略
- 缓存常用文本的音频结果
- 使用Redis等缓存服务

### 3. 并发控制
- 根据硬件资源调整并发数
- GPU模式下建议1-2个并发
- CPU模式下建议2-4个并发

### 4. 资源管理
- 定期清理临时文件
- 监控内存和GPU使用率
- 设置超时机制

---

## 安全建议

1. **输入验证**
   - 限制文本长度
   - 过滤特殊字符
   - 验证文件路径

2. **访问控制**
   - 添加API密钥认证
   - 实现速率限制
   - 使用HTTPS

3. **文件安全**
   - 验证上传文件类型
   - 限制文件大小
   - 扫描恶意文件

---

## 技术支持

### 文档资源
- [GPT-SoVITS官方文档](https://github.com/RVC-Boss/GPT-SoVITS)
- [Flask官方文档](https://flask.palletsprojects.com/)
- [NumPy文档](https://numpy.org/doc/)

### 问题反馈
如有问题，请提供以下信息：
1. 操作系统版本
2. Python版本
3. 依赖版本
4. 错误信息和堆栈跟踪
5. 复现步骤

---

## 更新日志

### v1.0.0 (当前版本)
- ✅ 实现基础TTS服务
- ✅ 提供RESTful API
- ✅ 支持单个和批量生成
- ✅ 完整的使用文档
- ✅ 演示脚本和测试

### 未来计划
- 🔄 集成真实GPT-SoVITS模型
- 🔄 添加更多音频格式支持
- 🔄 实现实时流式生成
- 🔄 添加语音克隆功能
- 🔄 支持多语言

---

## 许可证

本项目遵循MIT许可证。

---

## 致谢

感谢GPT-SoVITS项目的开源贡献者。

---

**文档最后更新**: 2026-02-02
**文档版本**: v1.0.0
