# 任务日志 2026-02-28：克隆声音模型增加标签和公开选项

## 1. 任务描述
- 保存克隆声音模型的接口，增加输入模型标签、是否公开 这两个可选输入，并写入数据库。

## 2. 修改内容

### 后端修改
1.  **VoiceModelService.java**
    - 修改 `saveCloneModel` 方法签名，增加 `tags` (String) 和 `isPublic` (Boolean) 参数。
    - 在创建 `VoiceModel` 对象时设置这两个属性。
    - `isPublic` 默认为 `false`，`tags` 默认为 `null`。

2.  **VoiceModelController.java**
    - 修改 `saveCloneModel` 接口，增加 `@RequestParam(value = "tags", required = false) String tags` 和 `@RequestParam(value = "isPublic", required = false) Boolean isPublic`。
    - 调用 `voiceModelService.saveCloneModel` 时传递新增参数。

## 3. 验证
- 检查了 `VoiceModel` 实体类，确认已有 `tags` 和 `isPublic` 字段。
- 检查了 `VoiceModelMapper.xml`，确认 `insert` 语句已包含这两个字段。
- 确认代码逻辑能够正确处理可选参数。

## 4. 前端同步建议
- 在克隆声音模型的表单中增加“模型标签”输入框（文本输入或标签选择器）。
- 在克隆声音模型的表单中增加“是否公开”复选框或开关。
- 调用 `POST /api/voice/models/save-clone` 接口时，将这两个字段包含在 FormData 中。
  - `tags`: 字符串
  - `isPublic`:布尔值 (true/false) 或 0/1

## 5. 备注
- 数据库表结构无需修改，因为字段已存在。
