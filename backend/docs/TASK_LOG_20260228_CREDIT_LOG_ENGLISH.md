# 任务日志：信用点记录说明改为英文

## 任务描述
所有写入信用点记录表的说明字段，都使用英文。

## 变更文件
- `src/main/java/com/smart/serve/service/UserService.java`
- `src/main/java/com/smart/serve/task/VoiceTaskProcessor.java`
- `src/main/java/com/smart/serve/service/VoiceModelService.java`

## 详细变更
1. **UserService.java**:
   - `createUser`: "新用户注册赠送" -> "New user registration bonus"
   - `recharge`: "用户充值" -> "User recharge", "升级VIP" -> "VIP Upgrade"

2. **VoiceTaskProcessor.java**:
   - `processTask`: "语音任务消费: " + type + " (任务ID: " + id + ")" -> "Voice task consumption: " + type + " (Task ID: " + id + ")"

3. **VoiceModelService.java**:
   - `saveCloneModel`: "创建克隆模型: " + name -> "Create Clone Model: " + name

## Prompt
所有写入信用点记录表的说明字段，都使用英文
