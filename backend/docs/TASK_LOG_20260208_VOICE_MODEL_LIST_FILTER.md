# 任务日志 - 2026-02-08 声音模型列表增加公开过滤

## 任务描述
在 `voice/models/list` 接口中增加可选参数 `isPublic`，用于过滤用户模型。如果不传，则返回用户的所有模型。

## 修改内容

### 1. Mapper 层变更
- **接口**: `VoiceModelMapper.java` 中的 `selectByUserId` 和 `countByUserId` 增加了 `@Param("isPublic") Boolean isPublic` 参数。
- **XML**: `VoiceModelMapper.xml` 更新了对应的 SQL，使用 `<if test="isPublic != null">` 动态拼接 `AND is_public = #{isPublic}` 条件。

### 2. Service 层变更
- **文件**: `VoiceModelService.java`
- **操作**: 修改 `getUserModels` 签名，接收 `Boolean isPublic` 并传递给 Mapper。

### 3. Controller 层变更
- **文件**: `VoiceModelController.java`
- **操作**: 修改 `getMyModels` 接口，新增 `@RequestParam(value = "isPublic", required = false) Boolean isPublic`。

## 验证建议
1. 访问 `GET /api/voice/models/list`：确认返回该用户所有的模型。
2. 访问 `GET /api/voice/models/list?isPublic=true`：确认仅返回该用户标记为公开的模型。
3. 访问 `GET /api/voice/models/list?isPublic=false`：确认仅返回该用户私有的模型。

## Prompt 记录
> voice/models/list 这个接口，增加一个查询参数： 是否公开。 如果不传就是全部
