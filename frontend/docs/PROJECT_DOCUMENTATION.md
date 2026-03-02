# MagicVoice Frontend 项目技术文档

## 1. 项目概述

MagicVoice Frontend 是一个基于 Vue 3 的现代化 Web 应用，专注于提供智能语音服务，包括音色克隆（Voice Cloning） e 音色设计（Voice Design）。项目采用响应式设计，支持多语言（中文/英文/日文/韩文/法文/德文/西班牙文/葡萄牙文/俄文），并实现了复杂的异步任务管理系统来处理耗时的语音生成请求。

## 2. 技术栈 (Tech Stack)

### 核心框架
- **Framework**: [Vue 3](https://vuejs.org/) (使用 Composition API, `<script setup>`)
- **Build Tool**: [Vite 5](https://vitejs.dev/) - 高性能构建工具
- **Language**: JavaScript (ES Modules)

### 状态管理与路由
- **State Management**: [Pinia 2](https://pinia.vuejs.org/) - 模块化状态管理 (Auth, Task)
- **Router**: [Vue Router 4](https://router.vuejs.org/) - 单页应用路由管理

### UI 与交互
- **UI Library**: [Element Plus](https://element-plus.org/) - 基于 Vue 3 的组件库
- **Icons**: @element-plus/icons-vue
- **Internationalization**: [vue-i18n](https://vue-i18n.intlify.dev/) - 多语言支持 (zh/en)
- **Audio Visualization**: [wavesurfer.js](https://wavesurfer-js.org/) - 音频波形渲染与播放
- **HTTP Client**: [Axios](https://axios-http.com/) - 网络请求库

## 3. 系统架构 (Architecture)

项目采用典型的分层架构，确保代码的可维护性和扩展性。

### 3.1 目录结构
```
src/
├── api/             # API 接口定义层 (按模块分类)
├── components/      # 公共组件 (如 AudioPlayer, TaskList)
├── composables/     # 组合式函数 (如 useTaskPolling)
├── locales/         # 国际化资源文件
├── router/          # 路由配置
├── stores/          # Pinia 状态管理
├── styles/          # 全局样式与主题
├── utils/           # 工具函数 (如 request.js 封装)
├── views/           # 页面视图组件
├── App.vue          # 根组件
└── main.js          # 应用入口
```

### 3.2 关键层级说明
1.  **视图层 (View Layer)**:
    *   位于 `src/views`，负责页面布局 and 交互。
    *   **品牌更名**: 全站应用名称已从 `AnyVoice` 统一更名为 `MagicVoice`。
    *   主要页面：`AudioTTS` (语音生成核心), `TaskManager` (管理异步任务), `UserProfile` (个人信息), `MyVoiceModels` (管理私有及公开模型), `ModelPlaza` (模型广场)。
    *   **UserProfile (个人信息)**: 进入页面时会自动调用接口拉取最新的用户信息，包括注册时间 (`createdAt`) 等。
    *   **页面新增**:
        *   `TermsOfService` (条款与条件): 展示服务条款，内容支持国际化，链接已添加至页脚。
    *   **组件优化**: 
        *   `App.vue`: 在 Header 区域添加了网站图标 (`/favicon.ico`)，并将导航栏内容限制在 1200px 宽度内居中显示，优化了大屏显示效果。
        *   `TaskList` 组件经过简化，隐藏了技术性 ID 和错误详细信息，仅保留核心操作（下载/重试），以提供更简洁的用户体验。
        *   `VoiceModelEdit` 页面中的“模型描述”字数限制已提升至 500 字，文本框高度增加至 7 行，以支持更丰富的内容描述。
        *   `MyVoiceModels` 和 `ModelPlaza` 页面统一了模型卡片的视觉样式，采用堆叠式布局，并支持高度自适应，能够完整显示较长的描述内容。
        *   `MyVoiceModels` 页面现在会在“是否公开”标签旁显示模型的“来源类型”（如音色克隆/音色设计），并以不同颜色区分。
        *   `VoiceModelEdit` 页面中，只有“音色克隆”来源的模型允许设置为公开，其他来源的模型“公开”选项将被禁用。
        *   `TaskList` 组件中的任务类型标签根据任务类型（如音色克隆、音色设计、声音变换）显示不同的颜色，增强视觉识别度。
        *   `ModelPlaza` 页面已移除模型卡片的整体点击事件，改为仅能通过“去使用”按钮进行跳转，以防止用户误触。
        *   **性能优化**: 任务卡片中的所有音频播放器（源音频、目标音频、结果音频等）均改为“点击加载”模式，初次渲染时不请求音频资源，点击后动态加载并播放。
        *   **文本框优化**: 任务卡片内的文本框（如音色描述、目标文本）统一修改为单行截断显示（超出显示省略号），并支持点击弹出 Dialog 查看全文，从而大幅缩小了卡片高度。
        *   **界面简化**: 移除了语音生成器（声音模型使用页面）中的“升级专业版”按钮，以简化操作流程。
        *   **字数限制扩展**: 音色克隆、音色设计以及声音模型生成页面的目标文本字数限制均从 150 字扩展到了 1000 字，以支持更长内容的语音合成。
        *   **路由滚动优化**: 配置了 Vue Router 的 `scrollBehavior`，确保在页面跳转（如隐私政策、条款页面）时自动滚动到顶部，同时保留浏览器后退时的滚动位置。
        *   **支付成功页面优化**: 移除了多余的“返回控制台”按钮，并将信用点到账提示由“几秒钟”调整为“几分钟”；优化了页面容器样式，确保页脚在内容较少时也能触底显示，保持全站一致。同时修复了页面在尝试刷新用户信息时因方法名引用错误导致崩溃的问题。
        *   **国际化修复**: 补充了 `userProfile.orderStatus.failed` 在所有 9 种语言中的缺失翻译，确保订单历史中的失败状态能正确显示。
        *   **时间转换优化**: 优化了全站的时间显示逻辑，包括订单历史 (`OrderHistory.vue`)、任务列表 (`TaskList.vue`)、声音模型页面 (`MyVoiceModels.vue`, `ModelPlaza.vue`) 以及用户信息与信用点记录 (`UserProfile.vue`)。现在系统能够自动识别接口返回的各种 UTC 时间格式（包括带 T 标识但缺少时区偏移的情况），并统一转换为用户本地时区显示，增强了全球化体验。
        *   **信用点记录表格优化**: 在 `UserProfile.vue` 的信用点使用记录表格中，移除了“ID”列，并新增了“序号”列，支持跨页连续递增显示，提升了界面的可读性。
        *   **响应式 Header 优化**: 在 `App.vue` 中，针对小屏幕（宽度 <= 768px）进行了适配，现在会自动隐藏右上角用户头像旁的“等级标签”、“用户名文本”以及“语言切换文字”，仅保留图标，从而腾出更多空间确保 Header 在移动端不发生换行。
        *   **页脚布局响应式优化**: 针对移动端（宽度 <= 768px）深度优化了页脚布局。将原本垂直堆叠的模式改为水平平铺并允许换行 (`flex-wrap: wrap`)，品牌信息占据首行，链接组紧随其后并排显示。大幅缩减了垂直间距，优化了超小屏幕下的字体与 Logo 大小，显著减少了移动端的纵向空间占用，使界面更加紧凑专业。
        *   **语言选择图标优化**: 将标题栏及登录页面的语言切换图标由 `Operation` (滑块样式) 更换为更专业的 `Translate` (翻译样式) SVG 图标。新的图标更能直观地传达“语言选择”地功能语义，$并保持了全站视觉的一致性。
        *   **首页推广栏**: 在首页针对未登录用户添加了一个醒目的推广横幅，提示新用户登录即可获得 300 信用点的奖励。该功能完整实现了 9 种语言的国际化支持，并采用了渐变背景与淡入动画效果。
        *   **生产环境修复**: 修复了页脚“联系我们”链接 en 生产环境下报 `SyntaxError` 的问题。该问题是由 `vue-i18n` 解析未转义的 `@` 符号引起的，已通过在所有语言文件中将邮箱地址中的 `@` 替换为 `{'@'}` 解决。
        *   **FAQ 页面创建与页脚优化**: 根据设计图片创建了全新的“常见问题解答” (`FAQ.vue`) 页面，涵盖了 AI 语音克隆技术的 10 个核心问答。该页面支持 9 种语言的国际化，具备响应式布局，并能自动识别文本中的链接与邮箱进行高亮跳转。同时，将页脚原有的 GitHub 链接替换为指向该 FAQ 页面的内部路由链接，提升了产品信息的闭环展示。
2.  **业务逻辑层 (Business Layer)**:
    *   **Stores**: `src/stores` 管理全局状态。`auth.js` 处理用户登录/登出；`task.js` 管理任务队列。
    *   **Composables**: `src/composables` 封装复用逻辑。例如 `useTaskPolling.js` 封装了任务轮询机制，解耦视图与轮询逻辑。
3.  **数据访问层 (Data Access Layer)**:
    *   `src/api` 目录将后端接口按功能模块（auth, user, voice, task, file）进行封装，对外暴露 Promise 接口。
4.  **网络层 (Network Layer)**:
    *   `src/utils/request.js` 封装 Axios 实例。
    *   **拦截器**: 统一处理请求头（Token/Cookie）、响应错误（401跳转登录）、全局错误提示。

## 4. 关键功能实现

### 4.1 异步语音生成与轮询机制
由于语音生成耗时较长，系统采用“提交-轮询”模式：
1.  **提交任务**: 用户在 `AudioTTS` 页面提交表单，调用 `voiceClone` 或 `voiceDesign` 接口。
2.  **获取 TaskID**: 接口立即返回任务 ID。
3.  **启动轮询**: 使用 `useTaskPolling` Hook 开始轮询 `/tasks/{id}` 接口。
4.  **状态更新**: 轮询直到状态变为 `COMPLETED` 或 `FAILED`。
5.  **结果获取**: 成功后，使用 `resultAssetId` 通过 `getAudioUrl` 获取音频地址并播放。

### 4.2 身份认证 (Authentication)
*   **机制**: 基于 Cookie 的 Session 认证 (`withCredentials: true`)。
*   **方式**: 支持用户名/密码登录，以及 OAuth (Google, GitHub) 和 Magic Link（邮件链接）。
*   **守卫**: `request.js` 响应拦截器监听 401 状态码，自动执行登出并重定向至登录页。
*   **交互优化**: 登录页面邮箱输入框支持回车键触发登录；新用户首次登录成功后将收到“发放 600 初始信用点”的欢迎通知。

### 4.3 音频处理
*   **上传**: 使用 `GradioAudio` 组件封装文件上传与录音功能。
*   **回显**: 生成的音频通过后端 `/asset/download/{sha256}` 接口流式传输，前端直接播放或下载。

## 5. 接口调用情况 (API Reference)

后端基础路径由 `VITE_API_BASE_URL` 环境变量定义，开发环境默认为 `/api` (经 Vite 代理至本地后端)。

### 5.1 Auth (`src/api/auth.js`)
*   `POST /auth/login`: 用户名密码登录
*   `POST /auth/google`: Google OAuth 登录
*   `POST /auth/github`: GitHub OAuth 登录
*   `POST /auth/email/send-link`: 发送登录邮件
*   `GET /auth/email/verify`: 验证邮件 Token
*   `POST /auth/register`: 用户注册
*   `POST /auth/logout`: 登出
*   `GET /auth/user`: 获取当前用户信息

### 5.2 Voice (`src/api/voice.js`)
*   `POST /voice/voice-design`: 音色设计 (同步/异步触发)
*   `POST /voice/voice-clone`: 音色克隆 (Multipart/form-data)
*   `POST /voice/voice-design-async`: 音色设计 (异步任务)
*   `POST /voice/voice-clone-async`: 音色克隆 (异步任务)
*   `GET /voice/task/{taskId}`: 查询语音任务状态 (轮询用)
*   `GET /voice/models/list`: 获取我的声音模型
*   `GET /voice/models/public`: 获取公开声音模型 (模型广场)

### 5.3 Task (`src/api/task.js`)
*   `GET /tasks`: 获取任务列表
*   `GET /tasks/{taskId}`: 获取任务详情
*   `POST /tasks/{taskId}/cancel`: 取消任务
*   `DELETE /tasks/{taskId}`: 删除任务

### 5.4 User (`src/api/user.js`)
*   `GET /user/profile`: 获取当前用户完整资料（包含注册时间等）
*   `GET /user/credits`: 获取用户信用点
*   `GET /user/orders`: 获取订单记录

### 5.5 File (`src/api/file.js`)
*   `GET /asset/download/{audioSha256}`: 下载/播放音频资源

## 6. 环境配置

### 开发环境 (.env.development)
*   `VITE_API_BASE_URL`: 通常为空或指向本地代理
*   `vite.config.js`: 配置了 Proxy 将 `/api` 转发至 `http://localhost:8080`

### 生产环境 (.env.production)
*   `VITE_API_BASE_URL`: 指向生产环境 API 地址

## 7. 部署与构建

### 7.1 本地开发
*   `npm run dev`: 启动开发服务器 (Port 3000)

### 7.2 Docker 部署 (推荐)
项目已实现完整的 Docker 容器化支持，采用 Nginx 多阶段构建方案。

*   **配置文件**: `Dockerfile`, `nginx.conf`
*   **详细指南**: 参见 [Docker 部署操作文档](./DOCKER_DEPLOY_GUIDE.md)
*   **快速启动**:
    ```bash
    # 构建
    docker build -t magic-voice-frontend .
    # 运行
    docker run -d -p 3000:80 --name magic-voice-frontend magic-voice-frontend
    ```

### 7.3 传统构建
*   `npm run build`: 构建生产代码 (输出至 `dist/`)
