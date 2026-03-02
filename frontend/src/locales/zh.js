export default {
  common: {
    appName: 'MagicVoice',
    close: '关闭',
    subtitle: '智能客服 system',
    backHome: '返回首页',
    delete: '删除',
    cancel: '取消',
    confirm: '确定',
    save: '保存',
    warning: '警告',
    tips: '提示',
    loginRequired: '请先登录以继续操作',
    deleteSuccess: '删除成功',
    deleteFailed: '删除失败',
    saveSuccess: '保存成功',
    saveFailed: '保存失败',
    index: '序号',
    cookieDisabledTitle: 'Cookie 已禁用',
    cookieDisabledMessage: '您的浏览器已禁用 Cookie。本网站需要 Cookie 才能正常运行（如登录功能）。请在浏览器设置中启用 Cookie 并刷新页面。'
  },
  nav: {
    home: '首页',
    audioTTS: '音频创作',
    myVoiceModels: '我的声音模型',
    modelPlaza: '模型广场',
    knowledgeBase: '知识库',
    customerService: '客服',
    tasks: '任务管理',
    login: '登录',
    logout: '退出',
    logoutSuccess: '退出成功',
    language: '语言',
    userProfile: '个人信息',
    recharge: '充值中心',
    orderHistory: '订单历史'
  },
  home: {
    welcome: 'MagicVoice',
    title: 'MagicVoice - AI 语音生成器与即时音色克隆',
    subtitle: '通过 AI 音色克隆与文本转语音，重新定义声音的无限可能',
    promotion: '新用户，登录即送300信用点，永不过期！',
    description: 'MagicVoice 致力于探索声音技术的边界。我们持续集成全球最先进的 AI 大模型，专注于语音合成、音色克隆与音频处理的前沿应用。通过深度学习算法与精细化的声音工程，我们为创作者、开发者及企业用户提供卓越的音频解决方案，让每一次发声都充满质感，为您创造高质量的音频体验。无论是个性化语音定制，还是专业级音频生产，MagicVoice 都是您值得信赖的智能声音伙伴。'
  },
  login: {
    title: '登录',
    email: '邮箱',
    emailPlaceholder: "you{'@'}example.com",
    loginBtn: '获取登录链接',
    linkSent: '链接已发送',
    or: '或',
    loginWithGoogle: '使用 Google 登录',
    loginWithGitHub: '使用 GitHub 登录',
    loginSuccess: '登录成功',
    magicLinkSent: '已发送登录链接到您邮箱，点击链接直接登录',
    fail: '登录失败',
    newUserWelcome: '欢迎加入！已为您发放 300 初始信用点',
    googleLoginNotImplemented: 'Google 登录功能暂未实现',
    useEmailLogin: '使用邮箱登录',
    collapseEmailLogin: '收起邮箱登录'
  },
  emailVerify: {
    verifying: '正在验证登录链接...',
    pleaseWait: '请稍候',
    success: '登录成功',
    redirecting: '正在跳转到首页...',
    failed: '验证失败',
    invalidOrExpired: '登录链接无效或已过期，请重新获取',
    backToLogin: '返回登录页'
  },
  register: {
    title: '用户注册',
    subtitle: '创建新账号',
    username: '用户名',
    usernamePlaceholder: '请输入用户名',
    email: '邮箱',
    emailPlaceholder: '请输入邮箱',
    password: '密码',
    passwordPlaceholder: '请输入密码',
    confirmPassword: '确认密码',
    confirmPasswordPlaceholder: '请再次输入密码',
    agreement: '我已阅读并同意',
    terms: '用户协议',
    privacy: '隐私政策',
    registerBtn: '注册',
    loginLink: '已有账号？',
    loginBtn: '立即登录',
    success: '注册成功',
    fail: '注册失败',
    passwordMismatch: '两次输入的密码不一致'
  },
  audioTTS: {
    title: 'AI 音频创作 - 音色克隆与文本转语音',
    subtitle: '专业的 AI 音色克隆与音色设计工具',
    download: '下载音频',
    downloadSuccess: '下载成功',
    preview: '播放',
    noAudioToPreview: '没有可播放的音频',
    playingAudio: '正在播放音频',
    audioCleared: '音频已清除',
    language: {
      auto: '自动检测',
      chinese: '中文',
      english: '英文',
      japanese: '日语',
      korean: '韩语',
      french: '法语',
      german: '德语',
      spanish: '西班牙语',
      portuguese: '葡萄牙语',
      russian: '俄语'
    },
    tab: {
      voiceCloning: '音色克隆',
      voiceDesign: '音色设计',
      voiceConvert: '声音变换'
    },
    polling: {
      generating: '正在生成中...'
    },
    voiceCloning: {
      description: '当今可用最先进的AI语音克隆技术，体验优质AI语音克隆，仅需 3 秒音频！',
      refSource: '参考源',
      refSourceDesc: '上传或录制您想要克隆的声音',
      genTarget: '目标文本',
      genTargetDesc: '输入您想要生成的文本内容',
      refAudio: '参考音频',
      dragDropOrClick: '拖拽音频文件到此处，或点击下方按钮',
      browseFiles: '浏览文件',
      record: '开始录音',
      stopRecord: '停止录音',
      recording: '正在录音',
      clear: '清除',
      supportedFormats: '支持的格式: WAV, MP3, OGG, M4A',
      recordedAudio: '已录制的音频',
      refText: '参考文本',
      refTextPlaceholder: '请输入参考文本（可选）',
      language: '语言',
      targetText: '目标文本',
      targetTextPlaceholder: '请输入要生成的文本（最多1000字）',
      generate: '生成语音',
      generateSuccess: '生成成功',
      generateFailed: '生成失败',
      invalidFormat: '只支持音频文件格式',
      pleaseSelectAudio: '请选择参考音频或录制音频',
      pleaseEnterTargetText: '请输入目标文本',
      recordingStarted: '开始录音',
      recordingStopped: '录音已停止',
      recordingFailed: '录音失败，请检查麦克风权限',
      fileSelected: '文件已选择',
      cleared: '音频已清除',
      play: '播放',
      pause: '暂停',
      stop: '停止',
      start: '开始时间(秒)',
      end: '结束时间(秒)',
      trimmed: '已裁剪',
      resetTrim: '重置裁剪',
      applyTrim: '应用裁剪',
      trimApplied: '裁剪已应用',
      trimFailed: '裁剪失败',
      trimReset: '裁剪已重置'
    },
    audioComponent: {
      recording: '正在录音...',
      stopRecording: '停止录音',
      audioReady: '音频样本已就绪',
      tips: {
        quality: '使用清晰无背景噪音的高质量音频',
        duration: '时长要求: {min}-{max}秒 (最佳{optimal}秒左右)',
        speech: '以正常语速自然说话',
        format: '支持 MP3、WAV、M4A、OGG (最大10MB)'
      },
      error: {
        duration: '音频时长不满足要求，请上传 {min} 到 {max} 秒的音频。当前：{current}秒',
        readFailed: '无法读取音频文件',
        microphoneAccess: '无法访问麦克风'
      }
    },
    voiceDesign: {
      description: '无需录音 — 只需描述你想象中的声音，让 AI 为你量身打造独一无二的专属音色！',
      language: '语言',
      voiceDesc: '音色描述',
      genContent: '生成内容',
      voiceDescription: '音色描述',
      voiceDescriptionPlaceholder: '请描述想要的音色特点，例如：年轻女声、温柔、清晰、有磁性等',
      targetText: '目标文本',
      targetTextPlaceholder: '请输入要生成的文本（最多1000字）',
      generate: '生成语音',
      generateSuccess: '生成成功',
      generateFailed: '生成失败',
      pleaseEnterTargetText: '请输入目标文本',
      pleaseEnterVoiceDescription: '请输入音色描述',
      taskSubmitted: '任务已提交，正在后台处理',
      submitFailed: '任务提交失败',
      checkTasks: '您可以在任务管理页面查看进度'
    },
    voiceConvert: {
      description: '将一段源音频的声音风格转换成参考音频的音色。',
      sourceAudio: '源音频',
      sourceAudioDesc: '上传您想要改变声音的原始音频 (最长 30 秒)',
      targetAudio: '参考音频',
      targetAudioDesc: '上传您想要模仿的目标音色音频 (3~20 秒)',
      convertStyle: '转换风格',
      convertStyleDesc: '是否保留源音频的情感和风格（开启则尝试转换风格）',
      generate: '开始转换',
      generateSuccess: '转换成功',
      submitFailed: '提交失败',
      pleaseSelectSourceAudio: '请上传源音频',
      pleaseSelectTargetAudio: '请上传参考音频',
      creditsCost: '转换预计消耗 {cost} 信用点'
    },
    viewTasks: '查看任务'
  },
  taskManager: {
    title: '任务管理',
    refresh: '刷新',
    all: '全部任务',
    empty: '暂无任务',
    taskId: '任务ID',
    speechText: '语音文本',
    createdAt: '创建时间',
    startedAt: '开始时间',
    completedAt: '完成时间',
    progress: '进度',
    error: '错误信息',
    viewResult: '查看结果',
    download: '下载',
    retry: '重试',
    copyId: '复制ID',
    taskTypes: {
      voiceClone: '音色克隆',
      voiceDesign: '音色设计',
      modelGenerate: '模型生成',
      voiceConvert: '声音变换'
    },
    status: {
      pending: '运行中',
      running: '运行中',
      completed: '已完成',
      failed: '失败'
    },
    viewResultFailed: '查看结果失败',
    downloadSuccess: '下载成功',
    downloadFailed: '下载失败',
    retryNotImplemented: '重试功能暂未实现',
    copySuccess: '复制成功',
    copyFailed: '复制失败',
    creditsUsed: '消耗 {amount} 点',
    generatedAudio: '生成音频'
  },
  knowledgeBase: {
    title: '知识库构建',
    subtitle: '上传文档并构建企业知识库',
    tab: {
      upload: '文档上传',
      manage: '知识库管理',
      vectorize: '向量化配置'
    }
  },
  customerService: {
    title: '客服接入',
    subtitle: '配置和管理智能客服接入',
    tab: {
      channels: '渠道配置',
      ai: 'AI配置',
      sessions: '会话管理',
      monitor: '在线监控'
    }
  },
  userProfile: {
    title: '用户信息',
    tabs: {
      info: '基本信息',
      pointsHistory: '信用点记录',
      orders: '订单记录',
      orderHistory: '订单历史'
    },
    userInfo: {
      title: '基本信息',
      username: '用户名',
      email: '邮箱',
      registerDate: '注册日期',
      lastLogin: '最后登录'
    },
    points: {
      title: '当前信用点',
      unit: '信用点',
      totalEarned: '累计获得',
      totalUsed: '累计使用',
      estimated: '预计消耗',
      insufficient: '信用点不足，预计需要 {required} 点，当前剩余 {current} 点',
      activeTaskExists: '您当前有正在处理的任务，请等待完成后再提交新任务',
      recharge: '充值'
    },
    pointsHistory: {
      id: 'ID',
      type: '类型',
      earn: '获得',
      use: '使用',
      amount: '数量',
      balanceAfter: '变动后余额',
      description: '说明',
      createdAt: '时间'
    },
    orders: {
      orderNo: '订单号',
      productName: '商品名称',
      amount: '金额',
      status: '状态',
      createdAt: '创建时间',
      action: '操作',
      viewDetail: '查看详情'
    },
    orderHistory: {
      orderNo: '订单号',
      creemOrderId: 'Creem订单号',
      productName: '商品名称',
      amount: '金额',
      status: '状态',
      createdAt: '创建时间',
      paidAt: '支付时间',
      completedAt: '完成时间',
      action: '操作',
      viewDetail: '查看详情'
    },
    orderStatus: {
      pending: '待支付',
      paid: '已支付',
      processing: '处理中',
      completed: '已完成',
      cancelled: '已取消',
      refunded: '已退款',
      failed: '支付失败',
      expired: '已过期'
    },
    messages: {
      fetchPointsFailed: '获取信用点信息失败',
      fetchHistoryFailed: '获取历史记录失败',
      fetchOrdersFailed: '获取订单记录失败',
      viewDetailNotImplemented: '查看详情功能暂未实现'
    }
  },
  modelPlaza: {
    title: 'AI 声音模型广场 - 探索公开 AI 音色',
    subtitle: '探索并使用高质量的公开 AI 声音模型，助力您的创作项目',
    noModels: '暂无公开模型',
    fetchFailed: '获取模型列表失败',
    playError: '播放音频失败',
    usageCount: '次使用'
  },
  myVoiceModels: {
    title: '我的声音模型',
    subtitle: '管理您的自定义声音模型',
    all: '全部',
    temporary: '临时',
    custom: '自定义',
    noModels: '暂无声音模型',
    use: '去使用',
    fetchFailed: '获取模型列表失败',
    noPreview: '该模型没有预览音频',
    playError: '播放失败',
    deleteConfirm: '确定要删除这个声音模型吗？',
    public: '公开',
    private: '私密',
    viewDescription: '查看描述',
    voiceDescription: '音色描述',
    saveModel: '保存为模型',
    modelName: '模型名称',
    modelNamePlaceholder: '请输入模型名称',
    modelDesc: '模型描述',
    modelDescPlaceholder: '请输入模型描述（可选）',
    saveModelCost: '保存该模型预计消耗 {cost} 信用点',
    saveSuccess: '保存成功',
    saveFailed: '保存失败',
    sourceType: '来源类型',
    sourceCLONE: '音色克隆',
    sourceDESIGN: '音色设计',
    createModel: '创建模型',
    generateSpeech: '生成语音',
    upgradePro: '升级专业版',
    limitInfo: '每次生成限制 1000 个字符。',
    enterPlaceholder: '输入您想用您的声音说的话...',
    editModel: '编辑模型',
    publishTitle: '编辑声音模型',
    publishSubtitle: '填写详细信息以与他人分享您的声音模型',
    visibility: '可见性',
    public: '公开',
    publicDesc: '任何人都可以找到并使用您的声音模型',
    unlisted: '私密',
    unlistedDesc: '只有本人能使用',
    onlyCloneCanBePublic: '只有音色克隆模型可以公开',
    private: '私有',
    privateDesc: '只有您可以访问此声音模型',
    coverImage: '封面图片',
    coverDesc: '我们推荐使用方形图片（1:1 宽高比）。图片将被调整为 512x512 像素。',
    addTags: '添加标签',
    tagPlaceholder: '添加标签，按 Enter 确认',
    recommendedTags: '推荐标签',
    nextStep: '下一步',
    prevStep: '上一步',
    cropTitle: '裁剪封面',
    cropConfirm: '完成裁剪',
    clickToUpload: '点击上传',
    usageCount: '使用次数',
    voiceGenerator: '语音生成器',
    originalVoice: '原声',
    usageCountFormat: '{count} 次使用',
    tempModel: '临时模型',
    unknownUser: '未知用户',
    enterPlaceholder: '输入您想用您的声音说的话...'
  },
  recharge: {
    title: '充值中心',
    subtitle: '购买信用点',
    currentCredits: '当前信用点',
    selectPlan: '选择充值套餐',
    plans: {
      basic: '基础版',
      standard: '标准版',
      premium: '高级版'
    },
    buy: '立即购买',
    success: '购买成功',
    failed: '购买失败',
    mockSuccess: '（模拟）充值成功！信用点已增加',
    paymentDesc: '支付 ${amount} 获取 {credits} 信用点',
    mostPopular: '最受欢迎',
    bestValue: '超值推荐',
    vipTip: '任意充值，即可成为永久VIP ，即可解锁成最高1000字的文本语音生成能力',
    invalidProduct: '无效的产品 ID'
  },
  payment: {
    success: {
      title: '支付成功',
      description: '您的支付已完成，信用点将在几分钟内充值到您的账户。',
      checking: '正在确认支付结果...',
      backToDashboard: '返回控制台'
    }
  },
  userLevel: {
    normal: '普通用户',
    vip: 'VIP 用户'
  },
  footer: {
    slogan: '最像人声的 AI 语音',
    recharge: '充值',
    privacy: '隐私政策',
    terms: '条款与条件',
    refund: '退款政策',
    contact: '联系我们',
    contactDialog: {
      title: '联系我们',
      content: "如果有任务问题，请联系我们：support{'@'}magicvoice.online"
    }
  },
  privacyPolicy: {
    title: '隐私政策 (Privacy Policy)',
    updateDate: '最后更新日期：2026年2月20日',
    intro: '欢迎访问 <strong>MagicVoice.online</strong>（以下简称“公司”、“我们”或“我们的”）！我们是网站 <a href="https://magicvoice.online">https://magicvoice.online</a>（以下简称“本网站”或“站点”）的运营方。本页面旨在阐明我们在您使用本网站时，关于个人数据的收集、使用和披露的相关政策，以及您针对这些数据所享有的权利。',
    sections: {
      collection: {
        title: '一、 信息收集',
        content: '我们收集来自及关于本网站用户的多种类型信息，包括：',
        list: [
          '<strong>个人信息：</strong> 在使用本网站期间，我们可能会要求您提供某些可用于联系或识别您身份的个人身份信息。这包括但不限于：您的电子邮件地址、姓名、电话号码及邮寄地址。',
          '<strong>使用数据：</strong> 我们还可能收集有关网站访问和使用方式的信息。这包括您的 IP 地址、浏览器类型、浏览器版本、访问页面、访问时间与日期、停留时间、唯一 device 标识符及其他诊断数据。',
          '<strong>Cookie 与追踪技术：</strong> 我们使用 Cookie、网络信标及相关追踪技术来了解您在本网站的活动。这有助于我们优化用户体验并持续改进服务。'
        ]
      },
      usage: {
        title: '二、 信息使用',
        content: '我们收集的信息将用于以下用途：',
        list: [
          '提供、维护并改进我们的网站与服务；',
          '响应您的请求并提供客户支持；',
          '向您发送有关产品、服务、优惠、促销及活动的通知；',
          '监控并分析与本网站相关的趋势、用量和活动；',
          '检测、调查并预防欺诈交易及其他非法行为；',
          '履行法律义务并执行我们的服务条款；',
          '实现收集信息时所告知的其他特定目的。'
        ]
      },
      disclosure: {
        title: '三、 信息披露',
        content: '我们可能会在以下情况下共享您的信息：',
        list: [
          '<strong>第三方服务商：</strong> 与代表我们提供服务的供应商（如支付处理方、云托管服务商、邮件服务商）共享。',
          '<strong>合作伙伴：</strong> 与我们的关联公司、合作伙伴及其他第三方共享，用于营销和广告目的。',
          '<strong>法律要求：</strong> 如果我们认为披露信息对于遵守适用法律、法规、法律程序或政府要求是必要的，或者为了调查和防止潜在的非法活动、欺诈或安全问题。'
        ]
      },
      security: {
        title: '四、 数据安全',
        content: '虽然我们采取了合理的商业措施来确保您信息的安全，但请注意，任何互联网传输或电子存储系统都不是 100% 安全的。我们无法保证您信息的绝对安全性。'
      },
      thirdParty: {
        title: '五、 第三方网站链接',
        content: '本网站可能包含指向非我们运营的第三方网站的链接。如果您点击此类链接，将被导向该第三方站点。我们强烈建议您查看所访问的每个站点的隐私政策。我们对任何第三方网站的内容或行为不承担任何责任。'
      },
      children: {
        title: '六、 儿童隐私',
        content: '本网站不面向 <strong>13 岁以下</strong>的个人。我们不会故意收集 13 岁以下儿童的个人信息。如果您是家长或监护人，并发现您的孩子向我们提供了个人信息，请立即联系我们，我们将采取措施删除此类信息。'
      },
      changes: {
        title: '七、 隐私政策的变更',
        content: '我们可能会不定期更新本隐私政策。任何变更都将直接发布在本页面上。我们建议您定期查看本政策，以了解我们如何保护您的个人信息。'
      },
      contact: {
        title: '八、 联系我们',
        content: '如果您对本隐私政策有任何疑问、疑虑或反馈，请通过以下方式联系我们：',
        emailLabel: '电子邮箱'
      }
    }
  },
  terms: {
    title: '服务条款 (Terms and Conditions)',
    updateDate: '最后更新日期：2026年2月20日',
    intro: '欢迎使用 <strong>MagicVoice.online</strong>！在您开始体验我们的服务之前，请务必仔细阅读并理解以下条款与条件。这些条款（以下简称“协议”）适用于您对 <a href="https://magicvoice.online">https://magicvoice.online</a> 网站的使用。',
    importantNotice: '<strong>重要提示：</strong> 访问或使用我们的服务即表示您已阅读、理解并同意受本协议及我们的隐私政策（<a href="https://magicvoice.online/privacy">magicvoice.online/privacy</a>）的约束。如果您不同意 these 条款，请停止使用本服务。',
    sections: {
      communications: {
        title: '一、 通讯声明',
        content: "当您在我们的平台上创建账户时，即表示您同意订阅我们的市场营销信息、促销材料及其他相关资讯。如果您希望取消订阅，可通过邮件末尾的选择退出链接 or 发送邮件至 <a href=\"mailto:support{'@'}magicvoice.online\">support{'@'}magicvoice.online</a> 告知我们。"
      },
      purchases: {
        title: '二、 购买与支付',
        content: '如果您希望购买本平台提供的任何产品或服务（“购买”），您可能需要提供支付相关信息，包括信用卡号、有效期、账单地址等。',
        list: [
          '您保证您拥有使用所提供支付方式的合法权利，且信息真实、准确、完整。',
          '我们可能使用第三方支付处理服务。提交信息即表示您授权我们将此类信息提供给第三方。',
          '我们保留因产品缺货、描述错误、价格错误或其他原因拒绝或取消订单的权利。',
          '<strong>动态调整：</strong> 为了保障服务质量和公平访问，我们保留根据模型负载随时调整额度计费规则或限制每小时使用量的权利。'
        ]
      },
      trial: {
        title: '三、 免费试用',
        content: '我们可能自行决定提供限时免费试用。如果您在注册试用时输入了账单信息，在试用期结束前不会扣费。若未在试用期截止前取消，则会按选定方案自动扣款。'
      },
      refund: {
        title: '四、 退款政策',
        content: '基于数字虚拟产品的特殊性及数据处理成本，一旦支付完成，即视为用户认可服务内容。除非法律另有规定，否则无论因个人原因（如提前终止、未使用、需求变更等）或非平台技术故障原因，<strong>已支付的订阅费用概不退还</strong>。'
      },
      accounts: {
        title: '五、 账户管理',
        list: [
          '您必须年满 18 周岁方可创建账户。',
          '您有责任保护账户及密码的机密性。',
          '严禁将账户分享给他人使用，未经授权的账户共享可能导致账户被暂停或终止。'
        ]
      },
      prohibited: {
        title: '六、 禁止行为',
        content: '您不得利用本服务进行任何非法、有害或滥用行为，包括但不限于：',
        list: [
          '使用自动化脚本或程序恶意调用接口或规避系统限制。',
          '通过本服务侵犯他人的知识产权或合法权利。',
          '尝试对我们的模型、算法或系统进行反向工程、反编译。'
        ]
      },
      intellectual: {
        title: '七、 知识产权',
        content: 'MagicVoice.online 及其许可方保留对服务的所有权利、所有权和权益（不包括用户提供的内容）。本服务受新加坡及其他国家的版权法、商标法保护。未经事先书面许可，不得使用我们的商标。若有版权侵权申诉，请通过邮件发送至我们的版权代理人。'
      },
      disclaimer: {
        title: '八、 免责声明与责任限制',
        content: '我们的服务按“现状（As Is）”和“可用性（As Available）”提供，不提供任何明示或暗示的保证。在法律允许的范围内，MagicVoice.online 及其管理人员不对任何间接、惩罚性或后果性损害承担责任。'
      },
      termination: {
        title: '九、 终止与管辖法律',
        content: '我们保留因违规行为随时终止或暂停您账户的权利。本条款受<strong>新加坡法律</strong>管辖。如果我们未能执行某项权利，不视为对该权利的放弃。'
      }
    },
    contact: {
      title: '十、 联系我们',
      intro: '如对本服务条款有任何疑问，或需要技术支持，请联系我们：',
      emailLabel: '电子邮箱'
    }
  },
  refundPolicy: {
    title: '退款政策 (Refund Policy)',
    updateDate: '最后更新日期：2026年2月20日',
    intro: '感谢您选择 <strong>MagicVoice.online</strong> 的订阅服务。由于我们提供的产品属于数字化虚拟服务，在购买前，请您务必仔细阅读以下退款政策。',
    corePrinciple: {
      title: '核心原则：所有销售均为最终交易',
      content: '鉴하여数字服务在支付后立即交付且无法退回的特殊性，一旦充值支付完成，即视为最终交易。'
    },
    sections: {
      nonRefundable: {
        title: '一、 不予退款的情形',
        content: '在以下情况下（包括但不限于），我们不接受任何形式的退款申请：',
        list: [
          '<strong>充值信用积点长时间未使用：</strong> 用户因个人原因未能在有效期内充分使用订阅额度。',
          '<strong>账户利用率低：</strong> 订阅期内因用户操作频率低或无需使用该功能。',
          '<strong>预期不符：</strong> 服务功能与官方描述一致，但未能达到用户个人的主观审美或特殊业务预期。'
        ]
      },
      compensation: {
        title: '二、 服务中断的补偿方案',
        content: '若因本平台技术故障（不包括不可抗力因素）导致重大服务中断，且持续时间<strong>超过 72 小时</strong>：',
        list: [
          '用户可申请延长等价值的服务时长作为补偿。',
          '该补偿是本平台提供的唯一补救措施，<strong>不涉及任何形式的现金退款</strong>。'
        ]
      },
      dispute: {
        title: '三、 争议处理流程',
        content: '如果您对账户扣费存在任何疑问，请在扣费发生的 <strong>7 个工作日内</strong> 联系我们，并提供以下资料：',
        list: [
          '交易单号 (Transaction ID)',
          '支付凭证或账单截图',
          '问题详细说明'
        ],
        footer: '我们将进行内部核实，并在 15 个工作日内给出书面答复。'
      },
      changes: {
        title: '四、 政策变更权利',
        content: 'MagicVoice.online 保留随时修改本政策的权利。修订后的政策一旦在本网站公布即视为生效。持续使用我们的服务代表您接受最新的退款政策。',
        footer: ''
      }
    },
    contact: {
      title: '五、 条款认可',
      intro: '通过支付订阅费用，即表示您：',
      list: [
        '已充分阅读、理解并自愿接受本政策的所有内容；',
        '确认并知晓数字服务的特殊性；',
        '<strong>明确同意放弃要求退款的权利。</strong>'
      ],
      emailLabel: '如有疑问请致函：',
      email: "support{'@'}magicvoice.online"
    }
  },
  faq: {
    title: '常见问题',
    subtitle: '我们收集了关于 AI 语言克隆技术最常见问题的答案',
    questions: [
      {
        q: '如何开始使用 AI 语音克隆？',
        a: "访问我们的 AI 声音克隆页面 (https://magicvoice.online) 并上传音频文件或直接在浏览器中录制 3 秒样本。几秒钟内，我们的 AI 将生成您的自定义声音克隆。"
      },
      {
        q: '我能将生成的声音用于商业用途吗？',
        a: '只有付费用户可以将生成的声音用于商业项目。免费用户仅限于个人非商业用途。在克隆他人声音时，请遵守相关法律并获得适当许可。'
      },
      {
        q: '支持哪些语言？',
        a: '我们的 AI 语音克隆模型支持英语、中文（普通话）、日语和韩语，并经过训练以实现自然发音和语调。'
      },
      {
        q: '音频样本有什么要求？',
        a: '我们建议使用 3-10 秒的录音，要求清晰、单一说话人、语速正常、背景噪音最小。标准的智能手机录音即可。'
      },
      {
        q: '是否有任何使用限制？',
        a: '请勿用于模仿、欺诈、仇恨言论或垃圾信息。在克隆他人声音前，请尊重版权并获得同意。'
      },
      {
        q: 'AI 语音克隆 API 将来会有吗？',
        a: '目前还没有 AI 语音克隆 API，但我们计划很快发布我们 AI 语音克隆服务的程序化访问接口。'
      },
      {
        q: '如何联系支持？',
        a: "如需帮助，请发送邮件至我们的支持团队 support{'@'}magicvoice.online。我们的目标是在一个工作日内回复。"
      }
    ]
  }
}
