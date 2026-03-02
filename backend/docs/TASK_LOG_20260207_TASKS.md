# 任务过程记录 - 2026-02-07

## 任务目标
提供查询任务列表的接口，支持按状态（全部、运行中、已完成、失败）筛选，并支持分页查询。

## 执行过程
1.  **分析需求**：确定需要修改 Mapper、Service 和 Controller 层以支持分页和状态筛选。
2.  **修改 Mapper 层**：
    *   在 `VoiceTaskMapper.java` 中添加 `findByStatusAndPage` 方法。
    *   在 `VoiceTaskMapper.xml` 中实现对应的 SQL，支持可选的状态筛选和分页（LIMIT/OFFSET）。
3.  **修改 Service 层**：
    *   在 `VoiceTaskService.java` 中增加 `getTasks` 方法，负责计算偏移量并调用 Mapper。
4.  **修改 Controller 层**：
    *   在 `VoiceController.java` 中暴露 `GET /api/voice/tasks` 接口。
    *   接口支持 `status`、`page`、`size` 参数。
    *   集成了 `UserContext` 以确保用户只能查询自己的任务。

## Prompt
"提供查询任务列表的接口，分别提供查询所有任务， 查询运行中的任务， 查询已完成的任务， 查询失败的任务， 支持分页查询。"

## 变更总结
*   `src/main/java/com/smart/serve/mapper/VoiceTaskMapper.java`: 增加分页查询方法。
*   `src/main/resources/mapper/VoiceTaskMapper.xml`: 增加分页查询 SQL 逻辑。
*   `src/main/java/com/smart/serve/service/VoiceTaskService.java`: 增加获取任务列表业务逻辑。
*   `src/main/java/com/smart/serve/controller/VoiceController.java`: 暴露分页查询接口。
