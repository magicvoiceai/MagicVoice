# 任务记录：限制单个 IP 注册用户数

## 任务背景
为了防止恶意刷号，需要对同一个 IP 地址注册的用户数量进行限制。

## 变更内容

### 1. 后端变更
- **持久层**: 
    - `UserMapper.java` 增加 `countByRegisterIp` 方法接口。
    - `UserMapper.xml` 增加对应的 SQL 实现，统计 `register_ip` 字段等于指定 IP 的记录数。
- **服务层**:
    - `UserService.createUser` 方法中增加逻辑：在创建新用户前，检查传入 IP 已注册的用户数量。
    - 如果数量 `>= 3`，抛出 `RuntimeException`，提示 "该 IP 注册用户数已达上限"。

### 2. 验证情况
- 注册逻辑已闭环。当同一个 IP 尝试注册第 4 个账号时，Service 层会抛出异常，Controller 层会捕获该异常并返回 HTTP 400 错误响应给前端。

## 任务 Prompt
限制一个IP 只能注册不超过3个用户
