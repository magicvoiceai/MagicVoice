# 快速启动指南

这是一个可运行的GPT-SoVITS TTS演示版本。

## 📦 安装依赖

```bash
pip install -r requirements.txt
```

主要依赖：
- flask, flask-cors (API服务)
- numpy (音频处理)
- scipy (音频文件读写)
- soundfile (可选，音频文件读写)

## 🚀 运行演示

### 方式1：直接运行演示脚本

```bash
python run_demo.py
```

这将：
1. 创建测试参考音频
2. 生成单个音频
3. 批量生成音频
4. 显示模型信息
5. 使用自定义参数生成音频

生成的音频文件保存在 `demo_outputs/` 目录。

### 方式2：启动API服务

```bash
python api/app_simple.py
```

服务将在 `http://localhost:5000` 启动。

#### 测试API接口

在另一个终端运行：

```bash
# 健康检查
curl http://localhost:5000/api/tts/health

# 获取模型信息
curl http://localhost:5000/api/tts/model-info

# 生成音频（需要先创建参考音频）
curl -X POST http://localhost:5000/api/tts/generate \
  -H "Content-Type: application/json" \
  -d '{
    "text": "你好，欢迎使用GPT-SoVITS",
    "reference_audio_path": "test_data/reference.wav",
    "reference_text": "这是参考文本"
  }'
```

## 📁 文件说明

### 核心文件
- `services/tts_service_simple.py` - 简化版TTS服务实现
- `api/app_simple.py` - Flask API服务
- `run_demo.py` - 演示脚本

### 文档
- `docs/TTS_USAGE.md` - 详细使用文档
- `README_TTS.md` - 项目说明
- `QUICKSTART.md` - 本文件

### 测试
- `test_tts.py` - 完整测试套件（需要API服务运行）
- `example_tts_usage.py` - 使用示例

## 💡 使用示例

### Python代码示例

```python
from services.tts_service_simple import SimpleTTSService

# 初始化服务
tts = SimpleTTSService(device="cpu")

# 生成音频
result = tts.generate_audio(
    text="你好，这是一个测试",
    reference_audio_path="test_data/reference.wav",
    reference_text="这是参考文本",
    output_dir="outputs"
)

if result['success']:
    print(f"音频已生成: {result['audio_path']}")
    print(f"时长: {result['duration']} 秒")
```

### API调用示例

```bash
# 生成单个音频
curl -X POST http://localhost:5000/api/tts/generate \
  -H "Content-Type: application/json" \
  -d '{
    "text": "你好，这是一段测试文本",
    "reference_audio_path": "test_data/reference.wav",
    "reference_text": "这是参考文本"
  }'

# 批量生成
curl -X POST http://localhost:5000/api/tts/batch-generate \
  -H "Content-Type: application/json" \
  -d '{
    "texts": ["文本1", "文本2", "文本3"],
    "reference_audio_path": "test_data/reference.wav",
    "reference_text": "这是参考文本"
  }'
```

## 🔧 配置参数

### 生成参数
- `text` (必需): 要合成的文本
- `reference_audio_path` (必需): 参考音频文件路径
- `reference_text` (必需): 参考音频对应的文本
- `temperature` (可选): 控制随机性，默认0.7
- `top_p` (可选): 核采样参数，默认0.9
- `top_k` (可选): Top-K采样参数，默认50
- `output_dir` (可选): 输出目录，默认"outputs/audio"

## 📝 注意事项

1. **这是一个演示版本**：使用简单的音频合成模拟TTS功能
2. **参考音频**：首次使用时需要创建参考音频（run_demo.py会自动创建）
3. **实际使用**：需要集成真实的GPT-SoVITS模型
4. **音频格式**：支持WAV格式，推荐24kHz采样率

## 🛠️ 集成真实模型

要使用真实的GPT-SoVITS模型：

1. 下载GPT-SoVITS模型文件
2. 修改 `services/tts_service_simple.py` 中的 `_synthesize_audio` 方法
3. 集成实际的GPT-SoVITS推理代码

详细说明请参考 `docs/TTS_USAGE.md`

## 📚 更多信息

- 详细文档：`docs/TTS_USAGE.md`
- 项目说明：`README_TTS.md`
- API接口：启动服务后访问 `http://localhost:5000`

## ❓ 常见问题

**Q: 导入错误怎么办？**
A: 确保已安装所有依赖：`pip install -r requirements.txt`

**Q: 如何创建参考音频？**
A: 运行 `python run_demo.py` 会自动创建

**Q: 生成的音频质量如何？**
A: 这是演示版本，使用简单合成。集成真实模型后质量会大幅提升

**Q: 支持哪些音频格式？**
A: 目前只支持WAV格式

## 🎯 下一步

1. 运行演示：`python run_demo.py`
2. 启动API服务：`python api/app_simple.py`
3. 阅读详细文档：`docs/TTS_USAGE.md`
4. 集成真实模型（如需要）

---

**开始使用：**
```bash
# 1. 安装依赖
pip install -r requirements.txt

# 2. 运行演示
python run_demo.py

# 3. 启动API服务（可选）
python api/app_simple.py