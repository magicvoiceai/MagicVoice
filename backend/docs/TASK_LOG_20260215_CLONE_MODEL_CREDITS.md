# 任务日志：克隆模型保存扣除信用点

**日期**: 2026-02-15
**作者**: Cline

## 任务描述
修改用户在保存模型的逻辑，如果保存模型是来源于音频克隆的， 保存后需要扣除相应的信用点， 扣除的点数就是参考音频的时长（秒数）。

## 变更内容

### 后端 (Backend)

1.  **新增工具类 `AudioUtil`**
    - 位置: `src/main/java/com/smart/serve/util/AudioUtil.java`
    - 功能: 提供 `getDurationSeconds(File file)` 方法，用于计算音频文件时长（秒），向上取整。

2.  **修改 `VoiceModelService`**
    - 位置: `src/main/java/com/smart/serve/service/VoiceModelService.java`
    - 变更:
        - 注入 `UserService`。
        - 在 `saveCloneModel` 方法中添加逻辑：
            - 保存上传文件后，调用 `AudioUtil.getDurationSeconds` 计算时长。
            - 检查用户信用点余额是否充足。如果不充足，删除文件并抛出异常。
            - 在模型保存入库前，调用 `UserService.addCredits` 扣除信用点（扣除量 = 音频时长秒数）。

## 验证方法

1.  **正常流程**:
    - 用户上传音频文件进行克隆。
    - 系统计算时长（例如 5 秒）。
    - 检查用户余额（例如 100 点）。
    - 余额充足，继续提取特征。
    - 保存模型，用户余额减少 5 点（剩余 95 点）。

2.  **余额不足**:
    - 用户上传音频文件（例如 10 秒）。
    - 用户余额仅 5 点。
    - 系统抛出异常 "信用点不足..."。
    - 上传的临时文件被删除。
    - 数据库未发生变更。

## 涉及文件
- `src/main/java/com/smart/serve/util/AudioUtil.java` (New)
- `src/main/java/com/smart/serve/service/VoiceModelService.java` (Modified)
