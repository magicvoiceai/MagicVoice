# 前端同步指南：语音克隆模型增加参考文本

**日期**: 2026-02-14
**状态**: 已无需前端变更

## 变更概述

后端已调整逻辑，在创建“语音克隆”模型时会自动提取音频特征。**不需要前端传递参考文本 (`refText`)**。

## 接口说明

**接口地址**: `/api/voice/models/save-clone`
**请求方式**: `POST`
**Content-Type**: `multipart/form-data`

**参数维持不变**:
- `modelName`: String (必填)
- `modelDesc`: String (选填)
- `language`: String (必填)
- `file`: File (必填, 音频文件)

无需新增任何参数。
