# GPT-SoVITS 少样本语音合成服务

一个基于GPT-SoVITS的可运行少样本文本转语音（TTS）服务模块，提供RESTful API和Python SDK。

## 🌟 特性

- ✅ **少样本学习**：仅需少量参考音频即可生成高质量语音
- ✅ **RESTful API**：完整的HTTP接口，易于集成
- ✅ **批量处理**：支持批量生成音频，提高效率
- ✅ **灵活配置**：支持多种生成参数调整
- ✅ **易于使用**：提供Python SDK和API两种使用方式
- ✅ **完整文档**：详细的使用文档和示例代码

## 📦 快速开始

### 1. 安装依赖

```bash
pip install -r requirements.txt
```

### 2. 运行演示

```bash
python run_demo.py
```

### 3. 启动API服务

```bash
python api/app_simple.py
```

服务将在 `http://localhost:5000` 启动。

## 📁 项目结构

```
llm/
├── services/
│   └── tts_service_simple.py    # TTS服务核心实现
├── api/
│   └── app_simple.py             # Flask API服务
├── docs/
│   └── TTS_USAGE.md              # 详细使用文档
├── run_demo.py                   # 演示演示脚本
├── QUICKSTART.md                 # 快速启动指南
├── README_TTS.md                 # 本文件
└── requirements.txt               # 依赖列表
```

## 🚀 使用示例

### Python SDK

```python
from services.tts_service_simple import SimpleTTSService

# 初始化服务
tts = SimpleTTSService(device="cpu")

# 生成音频
result = tts.generate_audio(
    text="你好，欢迎使用GPT-SoVITS",
    reference_audio_path="test_data/reference.wav",
    reference_text="这是参考文本"
)

if result['success']:
    print(f"音频已生成: {result['audio_path']}")
```

### REST API

```bash
# 生成音频
curl -X POST http://localhost:5000/api/tts/generate \
  -H "Content-Type: application/json" \
  -d '{
    "text": "你好，欢迎使用GPT-SoVITS",
    "reference_audio_path": "test_data/reference.wav",
    "reference_text": "这是参考文本"
  }'
```

## 📚 API文档

### 主要接口

| 接口 | 方法 | 描述 |
|------|------|------|
| `/api/health` | GET | 基础健康检查 |
| `/api/tts/health` | GET | TTS服务健康检查 |
| `/api/tts/model-info` | GET | 获取模型信息 |
| `/api/tts/generate` | POST | 生成单个音频 |
| `/api/tts/batch-generate` | POST | 批量生成音频 |
| `/api/tts/audio/<filename>` | GET | 下载音频文件 |

详细API文档请参考 [`docs/TTS_USAGE.md`](docs/TTS_USAGE.md)

## 🔧 参数说明

### 生成主要参数

- `text` (必需): 要合成的文本
- `reference_audio_path` (必需): 参考音频文件路径
- `reference_text` (必需): 参考音频对应的文本
- `temperature` (可选): 控制随机性，默认0.7
- `top_p` (可选): 核采样参数，默认0.9
- `top_k` (可选): Top-K采样参数，默认50
- `output_dir` (可选): 输出目录，默认"outputs/audio"

## 📖 文档

- **快速启动**: [`QUICKSTART.md`](QUICKSTART.md)
- **详细文档**: [`docs/TTS_USAGE.md`](docs/TTS_USAGE.md)
- **演示脚本**: [`run`_demo.py`](run_demo.py)

## 💡 使用场景

1. **语音助手**：构建智能语音助手
2. **有声读物**：将文本转换为有声读物
3. **配音生成**：为视频自动生成配音
4. **语音克隆**：基于少量样本克隆特定声音
5. **无障碍服务**：为视障用户提供语音服务

## ⚠️ 注意事项

1. **当前版本**：这是一个可运行的演示版本，使用简化的音频合成
2. **参考音频**：首次使用时需要创建参考音频（run_demo.py会自动创建）
3. **真实模型**：要获得高质量输出，需要集成真实的GPT-SoVITS模型
4. **音频格式**：目前支持WAV格式，推荐24kHz采样率

## 🛠️ 集成真实模型

要集成真实的GPT-SoVITS模型，请参考 [`docs/TTS_USAGE.md`](docs/TTS_USAGE.md) 中的[集成真实模型](docs/TTS_USAGE.md#集成真实模型)章节。

主要步骤：
1. 下载GPT-SoVITS模型文件
2. 修改 `services/tts_service_simple.py` 中的实现
3. 集成实际的GPT-SoVITS推理代码

## 🔒 安全建议

1. 添加API密钥认证
2. 实现速率限制
3. 验证输入参数
4. 使用HTTPS
5. 限制文件大小

## 📊 性能优化

- 使用GPU加速
- 合理设置批量大小
- 实现缓存策略
- 监控资源使用

## 🤝 贡献

欢迎提交Issue和Pull Request！

## 📝 许可证

MIT License

## 🙏 致谢

感谢 [GPT-SoVITS](https://github.com/RVC-Boss/GPT-SoVITS) 项目的开源贡献者。

## 📞 技术支持

- 查看文档：[`docs/TTS_USAGE.md`](docs/TTS_USAGE.md)
- 快速入门：[`QUICKSTART.md`](QUICKSTART.md)
- 运行演示：`python run_demo.py`

---

**版本**: v1.0.0  
**最后更新**: 2026-02-02