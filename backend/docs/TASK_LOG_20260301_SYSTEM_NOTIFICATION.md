# 任务记录 2026-03-01: 新用户注册系统通知

## 任务描述
当有新用户注册时，向系统邮箱发送通知， 系统邮箱的地址通过配置文件进行配置

## 变更内容

### 后端
1.  **MailConfigProperties**: 新增 `systemNotificationEmail` 属性，用于存储系统通知接收邮箱。
2.  **配置文件**:
    *   `application-dev.properties`: 添加 `mail.system-notification-email=smart.wang3330@gmail.com`。
    *   `application-prd.properties`: 添加 `mail.system-notification-email=smart.wang3330@gmail.com`。
3.  **EmailService**: 新增 `sendSystemNotification(String subject, String content)` 方法，封装发送给系统通知邮箱的逻辑。
4.  **UserService**: 在 `createUser` 方法中调用 `emailService.sendSystemNotification`，在用户成功注册后发送包含用户基本信息的通知邮件。

## 数据库变更
无

## 前端变更建议
无（后端内部通知，前端无感知）

## 验证
- 配置了 `mail.system-notification-email` 后，新用户注册时系统会尝试发送邮件。
- 邮件发送逻辑包含在 try-catch 块中，发送失败不影响用户注册流程。
