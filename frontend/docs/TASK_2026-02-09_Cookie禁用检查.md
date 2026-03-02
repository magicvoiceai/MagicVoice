# 任务记录：Cookie 禁用检查功能

## 任务背景
用户在访问页面时，需要检查浏览器是否禁用了 Cookie。如果禁用了，弹出提示用户页面登录需要使用 Cookie，否则无法正常使用网站。

## 实施方案
1.  **多语言支持**：在 `src/locales/` 目录下更新语言文件，添加 Cookie 相关的提示文本。
2.  **全局检查**：在根组件 `src/App.vue` 的 `onMounted` 生命周期中，利用 `navigator.cookieEnabled` 进行检测。
3.  **UI 提示**：使用 Element Plus 的 `ElMessageBox.alert` 弹出非强制关闭的警告框。

## 变更内容
- **src/locales/zh.js**: 添加中文提示。
- **src/locales/en.js**: 添加英文提示。
- **src/App.vue**: 引入 `ElMessageBox` 并实现 `checkCookieEnabled` 方法。

## 附录：任务当次 Prompt
用户在访问页面时， 检查用户是否有禁用cookie ,如果用户禁用了，弹出提示用户页面登录需要使用cookie .  如禁用cookie, 无法正常使用网站

## 验证
1.  正常开启 Cookie 时，页面无弹窗。
2.  禁用浏览器 Cookie 后刷新页面，应弹出警告框提示。
