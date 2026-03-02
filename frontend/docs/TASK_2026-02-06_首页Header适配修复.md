# 任务记录: 首页 Header 适配修复

**日期**: 2026-02-06
**任务 Prompt**: "首页显示，在浏览器缩小时候， 最右侧的中英文切换与用户名称会出框了， 请修复"

## 1. 问题分析
用户反馈在浏览器窗口缩小时，首页顶部的右侧元素（中英文切换按钮和用户名称）会被挤出可视区域（出框）。

通过分析 `src/App.vue` 代码，发现 Header 布局使用了 Flexbox：
- 左侧：Logo
- 中间：导航菜单 (`.nav-menu`)，设置为 `flex: 1`
- 右侧：功能区 (`.right-menu`)，设置为 `flex-shrink: 0`

**根本原因**:
Flex 项目默认的最小宽度 (`min-width`) 是 `auto` (即内容的最小宽度)。当窗口缩小，且导航菜单的内容宽度较大时，虽然它有 `flex: 1`，但因为默认不小于内容宽度，它拒绝收缩，从而导致父容器总宽度超出视口，挤出了右侧不可收缩的元素。

## 2. 解决方案
1.  **修复 Flex 收缩问题**: 给中间的 `.nav-menu` 添加 `min-width: 0`。这允许 Flex 子项收缩到小于其内容宽度的尺寸。结合 Element Plus `el-menu` (Horizontal模式) 默认开启的 `ellipsis` 功能，菜单项在空间不足时会自动收入 "..." 菜单中。
2.  **响应式优化**: 为了在更小的屏幕（如平板或窄窗口）上保持良好的显示效果，添加了媒体查询 (`@media (max-width: 768px)`):
    - 减小 Header 的左右 Padding。
    - 减小 Logo 的字号和边距。
    - 隐藏用户名称文本，仅显示用户图标，节省空间。

## 3. 修改文件
- `src/App.vue`

### 具体修改内容

**Template**:
将用户名称文本包裹在 `span.user-name-text` 中，以便通过 CSS 控制显示隐藏。
```html
<span class="user-name">
  <el-icon><user-icon /></el-icon>
  <span class="user-name-text">{{ user?.username || 'User' }}</span>
</span>
```

**CSS**:
```css
.nav-menu {
  /* ...原有样式... */
  min-width: 0; /* 新增: 允许收缩 */
}

/* 新增媒体查询 */
@media (max-width: 768px) {
  .app-header {
    padding: 0 15px; /* 减小内边距 */
  }

  .logo h2 {
    margin-right: 10px;
    font-size: 20px;
  }

  .right-menu {
    gap: 10px;
    margin-left: 10px;
  }

  .user-name-text {
    display: none; /* 小屏幕隐藏用户名文本 */
  }
}
```
