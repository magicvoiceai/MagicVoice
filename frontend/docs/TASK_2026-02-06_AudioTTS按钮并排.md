# 任务记录: AudioTTS 页面按钮布局调整

**日期**: 2026-02-06
**任务 Prompt**: "view Tasks 按钮放到与Generate Voice 平排"

## 1. 问题分析
在 `src/views/AudioTTS.vue` 页面中，"Generate Voice"（生成）按钮和 "View Tasks"（查看任务）按钮原本分别位于两个独立的 `el-form-item` 中。
由于 `el-form-item` 默认占据一行，导致这两个按钮在页面上垂直排列（上下各一行）。
用户希望这两个按钮能够并排显示（在同一行）。

## 2. 解决方案
将两个按钮放置在同一个 `el-form-item` 容器内。
为了保持视觉美观，在第二个按钮（"View Tasks"）上添加左侧外边距 (`margin-left: 15px`)。

## 3. 修改文件
- `src/views/AudioTTS.vue`

### 具体修改内容

**Voice Cloning Tab**:
```html
<el-form-item>
  <el-button type="primary" size="large" @click="generateVoiceCloning" :loading="generating">
    <el-icon><magic-stick /></el-icon>
    {{ t('audioTTS.voiceCloning.generate') }}
  </el-button>
  <!-- 将 View Tasks 按钮移入此 form-item，并添加 margin -->
  <el-button type="info" size="large" @click="goToTaskPage" style="margin-left: 15px;">
    <el-icon><view /></el-icon>
    {{ t('audioTTS.viewTasks') }}
  </el-button>
</el-form-item>
```

**Voice Design Tab**:
同样的操作应用于 "Voice Design" 标签页的按钮区域。
