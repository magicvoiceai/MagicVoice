# 任务日志 2026-02-16: 用户详细信息接口

## 任务描述
增加接口，以供前端获取当前用户的最新信息，包括注册时间与最后登录时间。

## 变更内容

### 1. 后端变更
- **UserController.java**: 
  - 新增 `GET /api/user/profile` 接口。
  - 该接口返回当前登录用户的详细信息，字段包括：
    - `id`: 用户ID
    - `email`: 邮箱
    - `username`: 用户名
    - `credits`: 积分
    - `userLevel`: 用户等级
    - `picture`: 头像
    - `createdAt`: 注册时间
    - `lastLoginAt`: 最后登录时间
    - `authenticated`: 认证状态

## 测试验证
- 调用 `GET /api/user/profile` 需携带有效 Token。
- 返回结果应包含所有上述字段。
