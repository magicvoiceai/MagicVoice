# 任务日志 2026-02-10: 增加音频转换功能

## 任务描述
参考现有的音频克隆方法，增加一个功能模型：前端传入源音频、参考音频、convert_style（boolean形），后端调用 model invoke 来实现。

Prompt:
```
public SeedVCResponse convertVoice(File sourceAudio, File targetAudio) {
        String url = "http://localhost:8000/api/seedvc-convert";

        // 1. 设置请求头
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.MULTIPART_FORM_DATA);

        // 2. 构建表单数据
        MultiValueMap<String, Object> body = new LinkedMultiValueMap<>();
        
        // 添加文件参数 (必须使用 FileSystemResource 或 ByteArrayResource)
        body.add("source_audio", new FileSystemResource(sourceAudio));
        body.add("target_audio", new FileSystemResource(targetAudio));

        // 添加可选参数 (根据需要添加)
        body.add("diffusion_steps", 30);
        body.add("length_adjust", 1.0);
        body.add("similarity_cfg_rate", 0.7);
        // ... 其他参数可以按需添加

        // 3. 发送请求
        HttpEntity<MultiValueMap<String, Object>> requestEntity = new HttpEntity<>(body, headers);

        try {
            ResponseEntity<SeedVCResponse> response = restTemplate.postForEntity(url, requestEntity, SeedVCResponse.class);
            return response.getBody();
        } catch (Exception e) {
            e.printStackTrace();
            throw new RuntimeException("调用 SeedVC 接口失败: " + e.getMessage());
        }
    }
参考上方音频转音频的方法， 增加一个功能模型， 就是前端传入源音频、参考音频、 convert_style（boolean形）， 后端通过以上的方法调用 model invoke 来实现 ， 具体实现参照现在的音频克隆
```

## 变更内容

### 1. 新增 DTO
- `src/main/java/com/smart/serve/dto/SeedVCResponse.java`: 用于接收外部模型 API 的响应，包含 `success`, `stream_audio_path`, `full_audio_path`, `message`。

### 2. 控制层变更 (`VoiceController.java`)
- 新增接口: `POST /api/voice/voice-convert`
- 参数:
    - `source_audio` (MultipartFile): 源音频文件
    - `target_audio` (MultipartFile): 参考音频文件 (目标音色)
    - `convert_style` (boolean): 转换风格 (默认 false)
- 逻辑:
    - 校验用户登录和任务状态。
    - 校验信用点 (仅检查 > 0)。
    - 将上传的文件保存到临时目录。
    - 创建 `voice-convert` 类型的异步任务。

### 3. 业务逻辑变更 (`VoiceTaskProcessor.java`)
- 在 `processTask` 中增加 `voice-convert` 任务类型的处理分支。
- 新增 `processVoiceConvert` 方法:
    - 读取任务参数 (`source_audio_path`, `target_audio_path`, `convert_style`)。
    - 构建请求体，包含文件和默认参数 (`diffusion_steps=30`, `length_adjust=1.0`, `similarity_cfg_rate=0.7`)。
    - 调用外部 API `${llm.api.base-url}/seedvc-convert`。
    - 解析响应 (`SeedVCResponse`) 并转换为系统通用的 `VoiceResponse` (使用 `full_audio_path` 作为资产路径)。
    - 完成后清理临时文件。
