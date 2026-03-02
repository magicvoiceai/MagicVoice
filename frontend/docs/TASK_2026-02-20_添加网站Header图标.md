# 添加网站 Header 图标

## 任务描述
在网站的左上角，添加网站的图标在 MagicVoice (AnyVoice) 标题的左边。

## 修改内容

### src/App.vue
- 在 Header 的 Logo 区域添加了网站图标 (`/favicon.ico`)。
- 调整了 Logo 区域的 CSS 样式，使用 Flex 布局使图标和标题居中对齐。

```html
<div class="logo">
  <img src="/favicon.ico" alt="AnyVoice" class="header-logo-img" />
  <h2>{{ t('common.appName') }}</h2>
</div>
```

```css
.logo {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-right: 20px;
}

.header-logo-img {
  width: 32px;
  height: 32px;
}

.logo h2 {
  color: #000;
  font-weight: 600;
  margin: 0;
  white-space: nowrap;
}
```

## 任务状态
- [x] 在 App.vue 头部添加 Logo 图标
- [x] 调整 Logo 样式
