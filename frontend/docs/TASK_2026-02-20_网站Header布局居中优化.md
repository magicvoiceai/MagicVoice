# 网站 Header 布局居中优化

## 任务描述
将网站顶部的导航栏（标题栏）内容限制在与 Footer 相同的宽度（1200px）内，并水平居中显示，避免在高分辨率屏幕上内容过于分散。

## 修改内容

### src/App.vue
- 在 `<el-header class="app-header">` 内部添加了 `<div class="header-content">` 容器。
- 将 Logo、Menu 和 Right Menu 全部移动到 `.header-content` 中。
- 调整了 `.app-header` 和 `.header-content` 的 CSS 样式。

```css
.app-header {
  background: #fff;
  border-bottom: 1px solid #e0e0e0;
  padding: 0;
}

.header-content {
  max-width: 1200px;
  margin: 0 auto;
  display: flex;
  align-items: center;
  height: 100%;
  padding: 0 40px;
}
```

## 任务状态
- [x] 调整 App.vue Header 结构，添加 header-content 容器
- [x] 更新 Header 相关的 CSS 样式以实现居中布局
