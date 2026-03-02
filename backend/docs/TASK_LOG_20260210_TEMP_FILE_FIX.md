# 修复 VoiceTaskProcessor 临时文件过早删除问题

## 任务描述
用户报告了 `java.io.FileNotFoundException`，原因是在 `voice-convert` 任务处理过程中，如果第一次尝试失败（例如网络问题），临时文件会在 `finally` 块中被立即删除。这导致后续的重试尝试因找不到文件而失败。

## 变更内容
### 后端
1.  **修改 `src/main/java/com/smart/serve/task/VoiceTaskProcessor.java`**:
    -   移除了 `processVoiceClone` 和 `processVoiceConvert` 方法中删除临时文件的 `try-finally` 块。
    -   新增了 `cleanupTempFiles(VoiceTask task)` 方法，用于根据任务类型解析参数并删除相关的临时文件。
    -   修改了 `processTask` 方法，仅在以下两种情况下调用 `cleanupTempFiles`:
        -   任务处理成功并完成资产创建后。
        -   任务失败且重试次数已达到最大值（`task.getRetryCount() >= task.getMaxRetries()`）时。

## 影响范围
-   `voice-clone` 和 `voice-convert` 任务的处理逻辑。
-   任务重试机制（现在重试时文件应仍然存在）。

## 验证方法
-   提交一个 `voice-convert` 任务。
-   模拟第一次处理失败（或观察网络波动时的重试）。
-   确认任务在重试时能找到文件并最终成功（或在达到最大重试次数后才删除文件）。
