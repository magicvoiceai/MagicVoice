# 前端同步指南：音频转换功能

## 新增接口
- **路径**: `POST /api/voice/voice-convert`
- **功能**: 提交音频转换任务 (SeedVC)
- **请求类型**: `multipart/form-data`

## 请求参数
| 参数名 | 类型 | 必填 | 说明 |
| :--- | :--- | :--- | :--- |
| `source_audio` | File | 是 | 源音频文件 (被转换的语音) |
| `target_audio` | File | 是 | 参考音频文件 (目标音色) |
| `convert_style` | boolean | 否 | 转换风格开关 (默认 false) |

## 响应
- **成功**: HTTP 200, 返回任务 ID (String)
- **失败**: HTTP 400/401/500, 返回错误信息

## 交互流程
1.  用户上传源音频和参考音频。
2.  用户可选择开启/关闭 `convert_style`。
3.  前端调用 `/api/voice/voice-convert` 接口提交任务。
4.  获取返回的任务 ID。
5.  轮询 `/api/voice/task/{taskId}` 查询任务状态 (与现有逻辑一致)。
6.  任务完成后，`resultAssetId` 可用于获取生成结果。

## 前端变更建议
1.  新增 "音频转换" (Voice Convert) 页面或模块。
2.  包含两个文件上传控件：
    - 源音频 (Source Audio)
    - 参考音频 (Target Audio / Reference Audio)
3.  包含一个开关控件：
    - 转换风格 (Convert Style)
4.  提交按钮，点击后调用上述接口。
5.  复用现有的任务状态轮询和结果展示组件。
