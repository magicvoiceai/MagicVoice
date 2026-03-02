# Task Log: 集成 JAVE2 解决 AudioUtil 不支持格式问题

**日期**: 2026-02-28
**作者**: Cline

## 1. 任务背景
在用户上传音频文件用于克隆模型时，后端抛出了 `javax.sound.sampled.UnsupportedAudioFileException` 异常。
这通常是因为 JDK 自带的 `AudioSystem` 对某些音频格式（如特定编码的 WAV 或 MP3）支持有限。

**报错堆栈**:
```
javax.sound.sampled.UnsupportedAudioFileException: File of unsupported format
	at java.desktop/javax.sound.sampled.AudioSystem.getAudioInputStream(Unknown Source)
	at com.smart.serve.util.AudioUtil.getDurationSeconds(AudioUtil.java:41)
    ...
```

**用户需求**: 建议使用 JAVE2 (Java Audio Video Encoder) 来替代原有的音频处理逻辑。

## 2. 变更内容

### 2.1 添加依赖 (pom.xml)
引入了 `jave-all-deps` 依赖，以支持跨平台（Windows, Linux, macOS）的音频处理。

```xml
<!-- JAVE2 for audio processing -->
<dependency>
    <groupId>ws.schild</groupId>
    <artifactId>jave-all-deps</artifactId>
    <version>3.3.1</version>
</dependency>
```

### 2.2 重构 AudioUtil (AudioUtil.java)
完全重写了 `getDurationSeconds` 方法，移除了 `javax.sound.sampled` 的实现，改用 JAVE2 的 `MultimediaObject`。

**变更前**:
使用 `AudioSystem.getAudioFileFormat(file)` 和 `AudioSystem.getAudioInputStream(file)`。

**变更后**:
```java
public static int getDurationSeconds(File file) {
    if (file == null || !file.exists()) {
        return 0;
    }
    try {
        MultimediaObject instance = new MultimediaObject(file);
        MultimediaInfo result = instance.getInfo();
        long durationMs = result.getDuration();
        return (int) Math.ceil(durationMs / 1000.0);
    } catch (Exception e) {
        LOGGER.error("Failed to calculate audio duration for file: {}", file.getAbsolutePath(), e);
    }
    return 0;
}
```

## 3. 影响范围
- **VoiceModelService**: `saveCloneModel` 方法中调用 `AudioUtil.getDurationSeconds` 来计算上传音频的时长，用于扣除用户信用点。
- 该修改解决了上传特定格式音频文件失败的问题，提高了系统的兼容性。

## 4. 后续建议
- 前端无需修改，但用户可以上传更多格式的音频文件。
- 如果部署镜像体积过大，可以考虑将 `jave-all-deps` 替换为特定平台的依赖（如 `jave-core` + `jave-nativebin-linux64`）。
