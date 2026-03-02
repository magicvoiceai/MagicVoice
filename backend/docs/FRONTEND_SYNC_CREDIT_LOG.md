# 前端同步 Prompt: 信用点记录接口 (/credits/logs)

## 1. 接口描述
获取当前登录用户的信用点（积分）变动记录，支持分页。

- **URL**: `/api/user/credits/logs`
- **Method**: `GET`
- **Authentication**: 需要 Cookie 认证 (`smart_serve_token`)
- **Query Parameters**:
  - `page` (number, default: 1): 页码
  - `limit` (number, default: 20): 每页条数

## 2. 前端实现参考 Prompt

```markdown
请根据以下后端接口定义，在前端项目中实现信用点记录功能：

### 1. 数据类型定义 (TypeScript)
export interface CreditLog {
  id: number;
  userId: number;
  changeAmount: number;    // 变动数值，正数为增加，负数为扣除
  balanceAfter: number;    // 变动后的余额
  reason: string;          // 变动原因
  createdAt: string;       // 创建时间 (ISO 8601 格式)
}

export interface CreditLogsResponse {
  logs: CreditLog[];
  total: number;
  page: number;
  limit: number;
}

### 2. API 请求函数
// 示例使用 axios
export const getCreditLogs = (page: number = 1, limit: number = 20) => {
  return axios.get<CreditLogsResponse>('/api/user/credits/logs', {
    params: { page, limit },
    withCredentials: true // 必须携带 cookie
  });
};

### 3. 实现要求
1. **列表展示**: 展示记录的变动时间、原因、变动金额（建议正数显示绿色并加'+'，负数显示红色）以及变动后的余额。
2. **分页**: 使用响应中的 `total` 处理分页逻辑。
3. **认证处理**: 如果接口返回 `error: "用户未登录"`，应重定向至登录页面。
4. **时间格式化**: 将 `createdAt` 转换为用户友好的显示格式（如 YYYY-MM-DD HH:mm:ss）。
```

## 3. 示例返回数据
```json
{
  "logs": [
    {
      "id": 10,
      "userId": 1,
      "changeAmount": -10,
      "balanceAfter": 90,
      "reason": "使用语音克隆服务",
      "createdAt": "2026-02-15T10:00:00"
    },
    {
      "id": 9,
      "userId": 1,
      "changeAmount": 100,
      "balanceAfter": 100,
      "reason": "注册赠送",
      "createdAt": "2026-02-15T09:00:00"
    }
  ],
  "total": 2,
  "page": 1,
  "limit": 20
}
```
