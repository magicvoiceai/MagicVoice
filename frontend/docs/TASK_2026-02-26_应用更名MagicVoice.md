# 任务记录：应用更名为 MagicVoice  
  
## 任务描述  
将页脚下的文字 "AnyVoice" 修改为 "MagicVoice"，并同步变更所有的国际化配置。  
  
## 修改内容  
### 1. 前端模板修改 (src/App.vue)  
- 将页脚 Logo 处的硬编码文字 AnyVoice 替换为国际化调用 {{ t('common.appName') }}。  
- 将顶部 Header Logo 和页脚 Logo 的图片 alt 属性从 alt="AnyVoice" 统一修改为 :alt="t('common.appName')"。  
  
### 2. 国际化配置检查 (src/locales/*.js)  
- 确认了所有语言包（zh, en, ja, ko, fr, de, es, pt, ru）中的 common.appName 均已设置为 MagicVoice。  
- 经全局搜索，业务代码中不再包含硬编码的 AnyVoice 字符串。  
  
## 验证结果  
- 页脚文字现在由 i18n 变量控制，默认显示为 MagicVoice。  
- 切换语言时，Logo 处的文字和图片提示语将保持同步。  
  
## 当次任务 Prompt  
> 页脚下的文字”AnyVoice“ 要改成”MagicVoice“, 同步也要变更所有的国际化 
