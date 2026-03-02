# 任务日志: 生成 /credits/logs 接口前端同步 Prompt

## 任务背景
为了让前端开发者能够快速集成信用点记录查询功能，需要根据后端 `/api/user/credits/logs` 接口的实现，生成一份包含详细描述和实现建议的 Prompt。

## 完成内容
1. **接口调研**：分析了 `UserController.java` 中的 `getCreditLogs` 方法及其返回的数据结构 `CreditLog` 实体。
2. **生成文档**：创建了 `docs/FRONTEND_SYNC_CREDIT_LOG.md`，其中包含：
    - 接口路径、方法、认证方式及参数。
    - 供前端使用的 TypeScript 类型定义。
    - API 请求函数参考。
    - 前端 UI 实现的建议（变动数值颜色区分、分页处理等）。
    - 示例返回 JSON 数据。

## Prompt (任务输入)
> 把这个接口/credits/logs 的接口描述，做一个给前端使用的prompt

## 相关文件
- `src/main/java/com/smart/serve/controller/UserController.java` (源码参考)
- `src/main/java/com/smart/serve/entity/CreditLog.java` (源码参考)
- `docs/FRONTEND_SYNC_CREDIT_LOG.md` (生成的文档)
