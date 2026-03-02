export default {
  common: {
    appName: 'MagicVoice',
    close: '閉じる',
    subtitle: 'インテリジェントカスタマーサービスシステム',
    backHome: 'ホームに戻る',
    delete: '削除',
    cancel: 'キャンセル',
    confirm: '確定',
    save: '保存',
    warning: '警告',
    tips: 'ヒント',
    loginRequired: '続行するにはログインしてください',
    deleteSuccess: '削除に成功しました',
    deleteFailed: '削除に失敗しました',
    saveSuccess: '保存に成功しました',
    saveFailed: '保存に失敗しました',
    index: '番号',
    cookieDisabledTitle: 'Cookieが無効です',
    cookieDisabledMessage: 'ブラウザでCookieが無効になっています。このウェブサイトを正常に動作させる（ログイン機能など）にはCookieが必要です。ブラウザの設定でCookieを有効にして、ページを更新してください。'
  },
  nav: {
    home: 'ホーム',
    audioTTS: 'オーディオ制作',
    myVoiceModels: 'マイボイスモデル',
    modelPlaza: 'モデルプラザ',
    knowledgeBase: 'ナレッジベース',
    customerService: 'サービス',
    tasks: 'タスク管理',
    login: 'ログイン',
    logout: 'ログアウト',
    logoutSuccess: 'ログアウトに成功しました',
    language: '言語',
    userProfile: 'プロフィール',
    recharge: 'チャージ'
  },
  home: {
    welcome: 'MagicVoice',
    subtitle: '音の無限の可能性を再定義する',
    promotion: '新規ユーザーはログインで300クレジットを獲得、有効期限なし！',
    description: 'MagicVoiceは、音声技術の境界を探求することに専念しています。世界で最も高度なAI大規模モデルを継続的に統合し、音声合成、音声クローニング、およびオーディオ処理の最先端のアプリケーションに焦点を当てています。ディープラーニングアルゴリズムと洗練された音声エンジニアリングを通じて、クリエイター、開発者、および企業ユーザーに優れたオーディオソリューションを提供し、すべての音を質感豊かにし、高品質のオーディオ体験を提供します。パーソナライズされた音声カスタマイズであれ、プロフェッショナルグレードのオーディオ制作であれ、MagicVoiceは信頼できるインテリジェントな音声パートナーです。'
  },
  login: {
    title: 'ログイン',
    email: 'メールアドレス',
    emailPlaceholder: "you{'@'}example.com",
    loginBtn: 'ログインリンクを取得',
    linkSent: 'リンクを送信しました',
    or: 'または',
    loginWithGoogle: 'Googleでログイン',
    loginWithGitHub: 'GitHubでログイン',
    loginSuccess: 'ログインに成功しました',
    magicLinkSent: 'ログインリンクをメールで送信しました。リンクをクリックして直接ログインしてください',
    fail: 'ログインに失敗しました',
    newUserWelcome: 'ようこそ！300初期クレジットが発行されました。',
    googleLoginNotImplemented: 'Googleログインは実装されていません',
    githubLoginNotImplemented: 'GitHubログインは実装されていません',
    useEmailLogin: 'メールでログイン',
    collapseEmailLogin: 'メールログインを閉じる'
  },
  emailVerify: {
    verifying: 'ログインリンクを検証中...',
    pleaseWait: 'しばらくお待ちください',
    success: 'ログインに成功しました',
    redirecting: 'ホームページにリダイレクト中...',
    failed: '検証に失敗しました',
    invalidOrExpired: 'ログインリンクが無効であるか期限切れです。新しいリンクを取得してください',
    backToLogin: 'ログインページに戻る'
  },
  register: {
    title: 'ユーザー登録',
    subtitle: '新しいアカウントを作成',
    username: 'ユーザー名',
    usernamePlaceholder: 'ユーザー名を入力',
    email: 'メールアドレス',
    emailPlaceholder: 'メールアドレスを入力',
    password: 'パスワード',
    passwordPlaceholder: 'パスワードを入力',
    confirmPassword: 'パスワード（確認）',
    confirmPasswordPlaceholder: 'パスワードを再入力',
    agreement: '私は以下を読み、同意します：',
    terms: '利用規約',
    privacy: 'プライバシーポリシー',
    registerBtn: '登録',
    loginLink: 'すでにアカウントをお持ちですか？',
    loginBtn: '今すぐログイン',
    success: '登録に成功しました',
    fail: '登録に失敗しました',
    passwordMismatch: 'パスワードが一致しません'
  },
  audioTTS: {
    title: 'オーディオ制作',
    subtitle: '音声クローニングとボイスデザイン',
    download: 'オーディオをダウンロード',
    downloadSuccess: 'ダウンロードに成功しました',
    preview: '再生',
    noAudioToPreview: '再生するオーディオがありません',
    playingAudio: 'オーディオを再生中',
    audioCleared: 'オーディオをクリアしました',
    language: {
      auto: '自動検出',
      chinese: '中国語',
      english: '英語',
      japanese: '日本語',
      korean: '韓国語',
      french: 'フランス語',
      german: 'ドイツ語',
      spanish: 'スペイン語',
      portuguese: 'ポルトガル語',
      russian: 'ロシア語'
    },
    tab: {
      voiceCloning: '音声クローニング',
      voiceDesign: 'ボイスデザイン',
      voiceConvert: 'ボイスチェンジャー'
    },
    polling: {
      generating: '生成中...'
    },
    voiceCloning: {
      description: '現在利用可能なAI音声クローニング技術の中で最も高速で正確な技術。わずか3秒のオーディオで高品質なAI音声クローニングを体験してください！',
      refSource: 'リファレンスソース',
      refSourceDesc: 'クローンしたい音声をアップロードまたは録音してください',
      genTarget: 'ターゲットテキスト',
      genTargetDesc: '生成したいテキスト内容を入力してください',
      refAudio: '参照オーディオ',
      dragDropOrClick: 'オーディオファイルをここにドラッグ＆ドロップするか、下のボタンをクリックしてください',
      browseFiles: 'ファイルを閲覧',
      record: '録音開始',
      stopRecord: '録音停止',
      recording: '録音中',
      clear: 'クリア',
      supportedFormats: '対応形式: WAV, MP3, OGG, M4A',
      recordedAudio: '録音されたオーディオ',
      refText: '参照テキスト',
      refTextPlaceholder: '参照テキストを入力（任意）',
      language: '言語',
      targetText: 'ターゲットテキスト',
      targetTextPlaceholder: '生成するテキストを入力（最大1000文字）',
      generate: '音声を生成',
      generateSuccess: '生成に成功しました',
      generateFailed: '生成に失敗しました',
      invalidFormat: 'オーディオファイル形式のみ対応しています',
      pleaseSelectAudio: '参照オーディオを選択するか、録音してください',
      pleaseEnterTargetText: 'ターゲットテキストを入力してください',
      recordingStarted: '録音を開始しました',
      recordingStopped: '録音を停止しました',
      recordingFailed: '録音に失敗しました。マイクの権限を確認してください',
      fileSelected: 'ファイルが選択されました',
      cleared: 'オーディオをクリアしました',
      play: '再生',
      pause: '一時停止',
      stop: '停止',
      start: '開始時間(秒)',
      end: '終了時間(秒)',
      trimmed: 'トリミング済み',
      resetTrim: 'トリミングをリセット',
      applyTrim: 'トリミングを適用',
      trimApplied: 'トリミングが適用されました',
      trimFailed: 'トリミングに失敗しました',
      trimReset: 'トリミングがリセットされました'
    },
    audioComponent: {
      recording: '録音中...',
      stopRecording: '録音停止',
      audioReady: 'オーディオサンプル準備完了',
      tips: {
        quality: 'バックグラウンドノイズのない高品質な音声を使用してください',
        duration: '時間: {min}-{max}秒 (最適 {optimal}秒)',
        speech: '通常のペースで自然に話してください',
        format: '対応形式: MP3, WAV, M4A, OGG (最大10MB)'
      },
      error: {
        duration: '音声の長さが要件を満たしていません。{min}〜{max}秒の音声をアップロードしてください。現在: {current}秒',
        readFailed: '音声ファイルの読み込みに失敗しました',
        microphoneAccess: 'マイクにアクセスできません'
      }
    },
    voiceDesign: {
      description: '録音は不要です。想像する声を説明するだけで、AIがあなただけのユニークな専用ボイスを作成します！',
      language: '言語',
      voiceDesc: '声の説明',
      genContent: '生成内容',
      voiceDescription: '声の説明',
      voiceDescriptionPlaceholder: '希望する声の特徴を説明してください。例：若い女性の声、優しい、明瞭、魅力的な声など',
      targetText: 'ターゲットテキスト',
      targetTextPlaceholder: '生成するテキストを入力（最大1000文字）',
      generate: '音声を生成',
      generateSuccess: '生成に成功しました',
      generateFailed: '生成に失敗しました',
      pleaseEnterTargetText: 'ターゲットテキストを入力してください',
      pleaseEnterVoiceDescription: '声の説明を入力してください',
      taskSubmitted: 'タスクが送信されました。バックグラウンドで処理中です',
      submitFailed: 'タスクの送信に失敗しました',
      checkTasks: 'タスク管理ページで進捗を確認できます'
    },
    voiceConvert: {
      description: 'ソースオーディオの声のスタイルをリファレンスオーディオの音色に変換します。',
      sourceAudio: 'ソースオーディオ',
      sourceAudioDesc: '声を変えたい元のオーディオをアップロードしてください（最大30秒）',
      targetAudio: 'リファレンスオーディオ',
      targetAudioDesc: '真似したいターゲット音色のオーディオをアップロードしてください（3〜20秒）',
      convertStyle: '変換スタイル',
      convertStyleDesc: 'ソースオーディオの感情とスタイルを保持するかどうか（オンにするとスタイル変換を試みます）',
      generate: '変換開始',
      generateSuccess: '変換成功',
      submitFailed: '送信失敗',
      pleaseSelectSourceAudio: 'ソースオーディオをアップロードしてください',
      pleaseSelectTargetAudio: 'リファレンスオーディオをアップロードしてください',
      creditsCost: '変換の予想コスト: {cost} クレジット'
    },
    viewTasks: 'タスクを表示'
  },
  taskManager: {
    title: 'タスク管理',
    refresh: '更新',
    all: 'すべてのタスク',
    empty: 'タスクはありません',
    taskId: 'タスクID',
    speechText: '音声テキスト',
    createdAt: '作成日時',
    startedAt: '開始日時',
    completedAt: '完了日時',
    progress: '進捗',
    error: 'エラー',
    viewResult: '結果を表示',
    download: 'ダウンロード',
    retry: '再試行',
    copyId: 'IDをコピー',
    taskTypes: {
      voiceClone: '音声クローニング',
      voiceDesign: 'ボイスデザイン',
      modelGenerate: 'モデル生成',
      voiceConvert: 'ボイスチェンジャー'
    },
    status: {
      pending: '実行中',
      running: '実行中',
      completed: '完了',
      failed: '失敗'
    },
    viewResultFailed: '結果の表示に失敗しました',
    downloadSuccess: 'ダウンロードに成功しました',
    downloadFailed: 'ダウンロードに失敗しました',
    retryNotImplemented: '再試行機能はまだ実装されていません',
    copySuccess: 'コピーに成功しました',
    copyFailed: 'コピーに失敗しました',
    creditsUsed: '{amount} クレジット消費',
    generatedAudio: '生成されたオーディオ'
  },
  knowledgeBase: {
    title: 'ナレッジベース構築',
    subtitle: 'ドキュメントをアップロードして企業ナレッジベースを構築する',
    tab: {
      upload: 'ドキュメントアップロード',
      manage: 'ナレッジベース管理',
      vectorize: 'ベクトル化設定'
    }
  },
  customerService: {
    title: 'カスタマーサービス統合',
    subtitle: 'インテリジェントカスタマーサービス統合を設定・管理する',
    tab: {
      channels: 'チャネル設定',
      ai: 'AI設定',
      sessions: 'セッション管理',
      monitor: 'リアルタイムモニター'
    }
  },
  userProfile: {
    title: 'ユーザープロフィール',
    tabs: {
      info: '情報',
      pointsHistory: 'クレジット履歴',
      orders: '注文',
      orderHistory: '注文履歴'
    },
    userInfo: {
      title: '基本情報',
      username: 'ユーザー名',
      email: 'メールアドレス',
      registerDate: '登録日',
      lastLogin: '最終ログイン'
    },
    points: {
      title: '現在のクレジット',
      unit: 'クレジット',
      totalEarned: '累計獲得',
      totalUsed: '累計使用',
      estimated: '予想消費',
      insufficient: 'クレジットが不足しています。必要: {required}, 利用可能: {current}',
      activeTaskExists: '現在処理中のタスクがあります。完了するまで新しいタスクの送信をお待ちください。',
      recharge: 'チャージ'
    },
    pointsHistory: {
      id: 'ID',
      type: 'タイプ',
      earn: '獲得',
      use: '使用',
      amount: '数量',
      description: '説明',
      createdAt: '日時'
    },
    orders: {
      orderNo: '注文番号',
      productName: '商品名',
      amount: '金額',
      status: 'ステータス',
      createdAt: '作成日時',
      action: '操作',
      viewDetail: '詳細を表示'
    },
    orderHistory: {
      orderNo: '注文番号',
      productName: '商品名',
      amount: '金額',
      status: 'ステータス',
      paidAt: '支払日時',
      completedAt: '完了日時',
      action: '操作',
      viewDetail: '詳細を表示'
    },
    orderStatus: {
      pending: '支払い待ち',
      paid: '支払い済み',
      processing: '処理中',
      completed: '完了',
      cancelled: 'キャンセル済み',
      refunded: '返金済み',
      failed: '失敗',
      expired: '期限切れ'
    },
    messages: {
      fetchPointsFailed: 'クレジット情報の取得に失敗しました',
      fetchHistoryFailed: '履歴の取得に失敗しました',
      fetchOrdersFailed: '注文记录の取得に失敗しました',
      viewDetailNotImplemented: '詳細表示機能はまだ実装されていません'
    }
  },
  modelPlaza: {
    title: 'モデルプラザ',
    subtitle: '公開ボイスモデルを探索・使用する',
    noModels: '公開モデルが見つかりません',
    fetchFailed: 'モデルリストの取得に失敗しました',
    playError: 'オーディオの再生に失敗しました',
    usageCount: '回の使用'
  },
  myVoiceModels: {
    title: 'マイボイスモデル',
    subtitle: 'カスタムボイスモデルを管理する',
    all: 'すべて',
    temporary: '一時的',
    custom: 'カスタム',
    noModels: 'ボイスモデルが見つかりません',
    use: '使用する',
    fetchFailed: 'ボイスモデルの取得に失敗しました',
    noPreview: 'このモデルにはプレビューオーディオがありません',
    playError: 'オーディオの再生に失敗しました',
    deleteConfirm: 'このボイスモデルを削除してもよろしいですか？',
    public: '公開',
    private: '非公開',
    viewDescription: '説明を表示',
    voiceDescription: '声の説明',
    saveModel: 'モデルとして保存',
    modelName: 'モデル名',
    modelNamePlaceholder: 'モデル名を入力',
    modelDesc: 'モデルの説明',
    modelDescPlaceholder: 'モデルの説明を入力（任意）',
    saveModelCost: 'このモデルの保存には約 {cost} クレジットが必要です',
    saveSuccess: '保存に成功しました',
    saveFailed: '保存に失敗しました',
    sourceType: 'ソースタイプ',
    sourceCLONE: '音声クローニング',
    sourceDESIGN: 'ボイスデザイン',
    createModel: 'モデルを作成',
    generateSpeech: '音声生成',
    upgradePro: 'Proにアップグレード',
    limitInfo: '1回の生成につき1000文字まで。利用可能：1000文字。',
    enterPlaceholder: 'あなたの声で言いたいことを入力してください...',
    editModel: 'モデルを編集',
    publishTitle: 'ボイスモデルを編集',
    publishSubtitle: '詳細を入力してボイスモデルを共有する',
    visibility: '公开設定',
    publicDesc: '誰でもあなたのボイスモデルを検索・使用できます',
    unlisted: '非公開',
    unlistedDesc: 'あなただけがこのモデルを使用できます',
    onlyCloneCanBePublic: '音声クローニングモデルのみ公開可能です',
    privateDesc: 'あなただけがこのボイスモデルにアクセスできます',
    coverImage: 'カバー画像',
    coverDesc: '正方形の画像（1:1）を推奨します。画像は512x512ピクセルにリサイズされます。',
    addTags: 'タグを追加',
    tagPlaceholder: 'タグを追加し、Enterで確定',
    recommendedTags: '推奨タグ',
    nextStep: '次へ',
    prevStep: '戻る',
    cropTitle: 'カバーをトリミング',
    cropConfirm: 'トリミング完了',
    clickToUpload: 'クリックしてアップロード',
    usageCount: '使用回数',
    voiceGenerator: '音声ジェネレーター',
    originalVoice: '元の声',
    usageCountFormat: '{count} 回の使用',
    tempModel: '一時モデル',
    unknownUser: '不明なユーザー',
    enterPlaceholder: 'あなたの声で言いたいことを入力してください...'
  },
  recharge: {
    title: 'チャージ',
    subtitle: 'クレジットを購入',
    currentCredits: '現在のクレジット',
    selectPlan: 'プランを選択',
    plans: {
      basic: 'ベーシック',
      standard: 'スタンダード',
      premium: 'プレミアム'
    },
    buy: '今すぐ購入',
    success: '購入に成功しました',
    failed: '購入に失敗しました',
    mockSuccess: '（シミュレーション）チャージに成功しました！クレジットが追加されました。',
    paymentDesc: '${amount}を支払って{credits}クレジットを取得',
    mostPopular: '一番人気',
    bestValue: 'お得',
    vipTip: 'Recharge any amount to become a permanent VIP and unlock up to 1000 characters for text-to-speech generation.'
  },
  payment: {
    success: {
      title: '支払いに成功しました',
      description: '支払いが完了しました。クレジットは数分以内にアカウントに加算されます。',
      checking: '支払い結果を確認中...',
      backToDashboard: 'ダッシュボードに戻る'
    }
  },
  userLevel: {
    normal: 'Normal User',
    vip: 'VIP User'
  },
  footer: {
    slogan: '最も人間らしいAI音声',
    recharge: 'チャージ',
    privacy: 'プライバシーポリシー',
    terms: '利用規約',
    refund: '返金ポリシー',
    contact: 'お問い合わせ',
    contactDialog: {
      title: 'お問い合わせ',
      content: "タスクに関する質問がある場合は、こちらまでご連絡ください：support{'@'}magicvoice.online"
    }
  },
  faq: {
    title: 'よくある質問',
    subtitle: 'AI音声クローン技術に関する最も一般的な質問への回答',
    questions: [
      {
        q: 'AI音声クローンの使い方は？',
        a: "AI音声クローンページ (https://magicvoice.online) にアクセスし、オーディオファイルをアップロードするか、ブラウザで直接3秒のサンプルを録音します。数秒以内に、AIがカスタム音声クローンを生成します。"
      },
      {
        q: '生成された音声を商用利用できますか？',
        a: '有料ユーザーのみ、生成された音声を商用プロジェクトに使用できます。無料ユーザーは個人の非商用利用に限定されます。他人の声をクローンする場合は、関連法規を遵守し、適切な許可を得てください。'
      },
      {
        q: 'どの言語がサポートされていますか？',
        a: '当社のAI音声クローンモデルは、英語、中国語（標準語）、日本語、韓国語をサポートしており、自然な発音とイントネーションを実現するように訓練されています。'
      },
      {
        q: 'オーディオサンプルの要件は何ですか？',
        a: 'クリアで、一人の話し手、通常の話速、最小限の背景ノイズの3〜10秒の録音を推奨します。標準的なスマートフォンの録音で十分です。'
      },
      {
        q: '使用制限はありますか？',
        a: 'なりすまし、詐欺、ヘイトスピーチ、スパムには使用しないでください。他人の声をクローンする前に、著作権を尊重し、同意を得てください。'
      },
      {
        q: '将来、AI音声クローンAPIは提供されますか？',
        a: '現在、AI音声クローンAPIはありませんが、近いうちにAI音声クローンサービスのプログラムによるアクセスインターフェースをリリースする予定です。'
      },
      {
        q: 'サポートへの連絡方法は？',
        a: "ヘルプが必要な場合は、サポートチーム support{'@'}magicvoice.online までメールでお問い合わせください。1営業日以内の返信を目指しています。"
      }
    ]
  },
  privacyPolicy: {
    title: 'プライバシーポリシー',
    updateDate: 'Last Updated: February 20, 2026',
    intro: 'Welcome to <strong>MagicVoice.online</strong> (hereinafter referred to as "Company", "we", "us" or "our")! We operate the website <a href="https://magicvoice.online">https://magicvoice.online</a> (hereinafter referred to as "Website" or "Site"). This page aims to explain our policies regarding the collection, use, and disclosure of personal data when you use our Website, as well as the rights you have regarding this data.',
    sections: {
      collection: {
        title: '1. Information Collection',
        content: 'We collect various types of information from and about users of our Website, including:',
        list: [
          '<strong>Personal Information:</strong> While using our Website, we may ask you to provide certain personally identifiable information that can be used to contact or identify you. This may include, but is not limited to: your email address, name, phone number, and postal address.',
          '<strong>Usage Data:</strong> We may also collect information on how the Website is accessed and used. This includes your IP address, browser type, browser version, pages visited, time and date of your visit, time spent on pages, unique device identifiers, and other diagnostic data.',
          '<strong>Cookies and Tracking Technologies:</strong> We use cookies, web beacons, and related tracking technologies to understand your activity on our Website. This helps us optimize user experience and continuously improve our services.'
        ]
      },
      usage: {
        title: '2. Information Usage',
        content: 'The information we collect will be used for the following purposes:',
        list: [
          'To provide, maintain, and improve our Website and services;',
          'To respond to your requests and provide customer support;',
          'To send you notifications about products, services, offers, promotions, and events;',
          'To monitor and analyze trends, usage, and activities related to our Website;',
          'To detect, investigate, and prevent fraudulent transactions and other illegal activities;',
          'To comply with legal obligations and enforce our Terms of Service;',
          'To fulfill other specific purposes as informed when collecting the information.'
        ]
      },
      disclosure: {
        title: '3. Information Disclosure',
        content: 'We may share your information in the following circumstances:',
        list: [
          '<strong>Third-Party Service Providers:</strong> Shared with vendors who provide services on our behalf (e.g., payment processors, cloud hosting providers, email service providers).',
          '<strong>Partners:</strong> Shared with our affiliates, partners, and other third parties for marketing and advertising purposes.',
          '<strong>Legal Requirements:</strong> If we believe that disclosing information is necessary to comply with applicable laws, regulations, legal processes, or government requests, or to investigate and prevent potential illegal activities, fraud, or security issues.'
        ]
      },
      security: {
        title: '4. Data Security',
        content: 'While we take reasonable commercial measures to ensure the security of your information, please note that no method of transmission over the Internet or method of electronic storage is 100% secure. We cannot guarantee the absolute security of your information.'
      },
      thirdParty: {
        title: '5. Third-Party Website Links',
        content: 'This Website may contain links to third-party websites not operated by us. If you click on such a link, you will be directed to that third party\'s site. We strongly advise you to review the Privacy Policy of every site you visit. We assume no responsibility for the content, privacy policies, or practices of any third-party sites or services.'
      },
      children: {
        title: '6. Children\'s Privacy',
        content: 'Our Website is not intended for individuals <strong>under the age of 13</strong>. We do not knowingly collect personal information from children under 13. If you are a parent or guardian and you are aware that your child has provided us with personal information, please contact us immediately so that we can take necessary actions to remove such information.'
      },
      changes: {
        title: '7. Changes to Privacy Policy',
        content: 'We may update this Privacy Policy from time to time. Any changes will be posted directly on this page. We advise you to review this Privacy Policy periodically to stay informed about how we are protecting your personal information.'
      },
      contact: {
        title: '8. Contact Us',
        content: 'If you have any questions, concerns, or feedback about this Privacy Policy, please contact us via:',
        emailLabel: 'Email'
      }
    }
  }
}
