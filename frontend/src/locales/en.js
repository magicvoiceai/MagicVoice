export default {
  common: {
    appName: 'MagicVoice',
    close: 'Close',
    subtitle: 'Intelligent Customer Service System',
    backHome: 'Back to Home',
    delete: 'Delete',
    cancel: 'Cancel',
    confirm: 'Confirm',
    save: 'Save',
    warning: 'Warning',
    tips: 'Tips',
    loginRequired: 'Please login to continue',
    deleteSuccess: 'Deleted successfully',
    deleteFailed: 'Delete failed',
    saveSuccess: 'Saved successfully',
    saveFailed: 'Save failed',
    index: 'No.',
    cookieDisabledTitle: 'Cookies Disabled',
    cookieDisabledMessage: 'Your browser has cookies disabled. This website requires cookies to function properly (e.g., for logging in). Please enable cookies in your browser settings and refresh the page.'
  },
  nav: {
    home: 'Home',
    audioTTS: 'Audio Creation',
    myVoiceModels: 'My Voice Models',
    modelPlaza: 'Model Plaza',
    knowledgeBase: 'Knowledge Base',
    customerService: 'Customer Service',
    tasks: 'Tasks',
    login: 'Login',
    logout: 'Logout',
    logoutSuccess: 'Logout Successful',
    language: 'Language',
    userProfile: 'Profile',
    recharge: 'Recharge Center',
    orderHistory: 'Order History'
  },
  home: {
    welcome: 'MagicVoice',
    title: 'MagicVoice - AI Voice Generator & Instant Voice Cloning',
    subtitle: 'Redefining the infinite possibilities of sound with AI Voice Cloning & Text to Speech',
    promotion: 'New users, log in to get 300 credits, never expires!',
    description: 'MagicVoice is committed to exploring the boundaries of voice technology. We continuously integrate the world\'s most advanced AI large models, focusing on cutting-edge applications in speech synthesis, voice cloning, and audio processing. Through deep learning algorithms and refined voice engineering, we provide excellent audio solutions for creators, developers, and corporate users, making every sound full of texture and creating a high-quality audio experience for you. Whether it\'s personalized voice customization or professional-grade audio production, MagicVoice is your trustworthy intelligent voice partner.'
  },
  login: {
    title: 'Login',
    email: 'Email',
    emailPlaceholder: "you{'@'}example.com",
    loginBtn: 'Get Login Link',
    linkSent: 'Link Sent',
    or: 'or',
    loginWithGoogle: 'Sign in with Google',
    loginWithGitHub: 'Sign in with GitHub',
    loginSuccess: 'Login successful',
    magicLinkSent: 'Login link sent to your email, click the link to login directly',
    fail: 'Login failed',
    newUserWelcome: 'Welcome! 300 initial credits have been issued to you.',
    googleLoginNotImplemented: 'Google login not implemented',
    githubLoginNotImplemented: 'GitHub login not implemented',
    useEmailLogin: 'Login with Email',
    collapseEmailLogin: 'Collapse Email Login'
  },
  emailVerify: {
    verifying: 'Verifying login link...',
    pleaseWait: 'Please wait',
    success: 'Login successful',
    redirecting: 'Redirecting to home page...',
    failed: 'Verification failed',
    invalidOrExpired: 'Login link is invalid or expired, please request a new one',
    backToLogin: 'Back to login page'
  },
  register: {
    title: 'User Registration',
    subtitle: 'Create new account',
    username: 'Username',
    usernamePlaceholder: 'Enter username',
    email: 'Email',
    emailPlaceholder: 'Enter email',
    password: 'Password',
    passwordPlaceholder: 'Enter password',
    confirmPassword: 'Confirm Password',
    confirmPasswordPlaceholder: 'Enter password again',
    agreement: 'I have read and agree to',
    terms: 'Terms of Service',
    privacy: 'Privacy Policy',
    registerBtn: 'Register',
    loginLink: 'Already have an account?',
    loginBtn: 'Login now',
    success: 'Registration successful',
    fail: 'Registration failed',
    passwordMismatch: 'Passwords do not match'
  },
  audioTTS: {
    title: 'AI Audio Creation - Voice Cloning & Text to Speech',
    subtitle: 'Professional AI Voice Cloning and Voice Design tools',
    download: 'Download Audio',
    downloadSuccess: 'Download successful',
    preview: 'Preview',
    noAudioToPreview: 'No audio to preview',
    playingAudio: 'Playing audio',
    audioCleared: 'Audio cleared',
    language: {
      auto: 'Auto Detect',
      chinese: 'Chinese',
      english: 'English',
      japanese: 'Japanese',
      korean: 'Korean',
      french: 'French',
      german: 'German',
      spanish: 'Spanish',
      portuguese: 'Portuguese',
      russian: 'Russian'
    },
    tab: {
      voiceCloning: 'Voice Cloning',
      voiceDesign: 'Voice Design',
      voiceConvert: 'Voice Conversion'
    },
    polling: {
      generating: 'Generating...'
    },
    voiceCloning: {
      description: 'The fastest and most accurate AI voice cloning technology available today. Experience high-quality AI voice cloning with just 3 seconds of audio!',
      refSource: 'Reference Source',
      refSourceDesc: 'Upload or record the voice you want to clone',
      genTarget: 'Target Text',
      genTargetDesc: 'Enter the text content you want to generate',
      refAudio: 'Reference Audio',
      dragDropOrClick: 'Drag and drop audio file here, or click button below',
      browseFiles: 'Browse Files',
      record: 'Start Recording',
      stopRecord: 'Stop Recording',
      recording: 'Recording',
      clear: 'Clear',
      supportedFormats: 'Supported formats: WAV, MP3, OGG, M4A',
      recordedAudio: 'Recorded Audio',
      refText: 'Reference Text',
      refTextPlaceholder: 'Enter reference text (optional)',
      language: 'Language',
      targetText: 'Target Text',
      targetTextPlaceholder: 'Enter text to generate (max 1000 characters)',
      generate: 'Generate Voice',
      generateSuccess: 'Generation successful',
      generateFailed: 'Generation failed',
      invalidFormat: 'Only audio file formats are supported',
      pleaseSelectAudio: 'Please select reference audio or record audio',
      pleaseEnterTargetText: 'Please enter target text',
      recordingStarted: 'Recording started',
      recordingStopped: 'Recording stopped',
      recordingFailed: 'Recording failed, please check microphone permissions',
      fileSelected: 'File selected',
      cleared: 'Audio cleared',
      play: 'Play',
      pause: 'Pause',
      stop: 'Stop',
      start: 'Start (seconds)',
      end: 'End (seconds)',
      trimmed: 'Trimmed',
      resetTrim: 'Reset Trim',
      applyTrim: 'Apply Trim',
      trimApplied: 'Trim applied',
      trimFailed: 'Trim failed',
      trimReset: 'Trim reset'
    },
    audioComponent: {
      recording: 'Recording...',
      stopRecording: 'Stop Recording',
      audioReady: 'Audio Sample Ready',
      tips: {
        quality: 'Use high-quality audio with no background noise',
        duration: 'Duration: {min}-{max}s (optimal {optimal}s)',
        speech: 'Speak naturally at a normal pace',
        format: 'Supported: MP3, WAV, M4A, OGG (Max 10MB)'
      },
      error: {
        duration: 'Audio duration not met. Please upload {min} to {max} seconds of audio. Current: {current}s',
        readFailed: 'Failed to read audio file',
        microphoneAccess: 'Cannot access microphone'
      }
    },
    voiceDesign: {
      description: 'No recording needed — just describe the voice you imagine, and let AI create a unique exclusive voice tailored for you!',
      language: 'Language',
      voiceDesc: 'Voice Description',
      genContent: 'Generation Content',
      voiceDescription: 'Voice Description',
      voiceDescriptionPlaceholder: 'Describe the desired voice characteristics, e.g., young female voice, gentle, clear, magnetic, etc.',
      targetText: 'Target Text',
      targetTextPlaceholder: 'Enter text to generate (max 1000 characters)',
      generate: 'Generate Voice',
      generateSuccess: 'Generation successful',
      generateFailed: 'Generation failed',
      pleaseEnterTargetText: 'Please enter target text',
      pleaseEnterVoiceDescription: 'Please enter voice description',
      taskSubmitted: 'Task submitted, processing in background',
      submitFailed: 'Task submission failed',
      checkTasks: 'You can view progress in Task Management page'
    },
    voiceConvert: {
      description: 'Convert the voice style of a source audio to a reference audio.',
      sourceAudio: 'Source Audio',
      sourceAudioDesc: 'Upload the original audio you want to change (max 30s)',
      targetAudio: 'Reference Audio',
      targetAudioDesc: 'Upload the target voice audio you want to mimic (3~20s)',
      convertStyle: 'Convert Style',
      convertStyleDesc: 'Whether to preserve the emotion and style of the source audio (enable to attempt style conversion)',
      generate: 'Start Conversion',
      generateSuccess: 'Conversion Successful',
      submitFailed: 'Submission Failed',
      pleaseSelectSourceAudio: 'Please upload source audio',
      pleaseSelectTargetAudio: 'Please upload reference audio',
      creditsCost: 'Conversion estimated cost: {cost} credits'
    },
    viewTasks: 'View Tasks'
  },
  taskManager: {
    title: 'Task Management',
    refresh: 'Refresh',
    all: 'All Tasks',
    empty: 'No tasks',
    taskId: 'Task ID',
    speechText: 'Speech Text',
    createdAt: 'Created At',
    startedAt: 'Started At',
    completedAt: 'Completed At',
    progress: 'Progress',
    error: 'Error',
    viewResult: 'View Result',
    download: 'Download',
    retry: 'Retry',
    copyId: 'Copy ID',
    taskTypes: {
      voiceClone: 'Voice Cloning',
      voiceDesign: 'Voice Design',
      modelGenerate: 'Model Generate',
      voiceConvert: 'Voice Conversion'
    },
    status: {
      pending: 'Running',
      running: 'Running',
      completed: 'Completed',
      failed: 'Failed'
    },
    viewResultFailed: 'Failed to view result',
    downloadSuccess: 'Download successful',
    downloadFailed: 'Download failed',
    retryNotImplemented: 'Retry feature not implemented yet',
    copySuccess: 'Copied successfully',
    copyFailed: 'Copy failed',
    creditsUsed: '{amount} credits used',
    generatedAudio: 'Generated Audio'
  },
  knowledgeBase: {
    title: 'Knowledge Base',
    subtitle: 'Upload documents and build enterprise knowledge base',
    tab: {
      upload: 'Document Upload',
      manage: 'KB Management',
      vectorize: 'Vectorization Config'
    }
  },
  customerService: {
    title: 'Customer Service',
    subtitle: 'Configure and manage intelligent customer service',
    tab: {
      channels: 'Channel Config',
      ai: 'AI Config',
      sessions: 'Session Management',
      monitor: 'Real-time Monitor'
    }
  },
  userProfile: {
    title: 'User Profile',
    tabs: {
      info: 'Info',
      pointsHistory: 'Credit History',
      orders: 'Orders',
      orderHistory: 'Order History'
    },
    userInfo: {
      title: 'User Info',
      username: 'Username',
      email: 'Email',
      registerDate: 'Register Date',
      lastLogin: 'Last Login'
    },
    points: {
      title: 'Current Credits',
      unit: 'credits',
      totalEarned: 'Total Earned',
      totalUsed: 'Total Used',
      estimated: 'Estimated Cost',
      insufficient: 'Insufficient credits. Estimated: {required}, Available: {current}',
      activeTaskExists: 'You have a task in progress. Please wait until it completes before submitting a new one.',
      recharge: 'Recharge'
    },
    pointsHistory: {
      id: 'ID',
      type: 'Type',
      earn: 'Earn',
      use: 'Use',
      amount: 'Amount',
      balanceAfter: 'Balance After',
      description: 'Description',
      createdAt: 'Time'
    },
    orders: {
      orderNo: 'Order No',
      productName: 'Product Name',
      amount: 'Amount',
      status: 'Status',
      createdAt: 'Created At',
      action: 'Action',
      viewDetail: 'View Detail'
    },
    orderHistory: {
      orderNo: 'Order No',
      creemOrderId: 'Creem Order ID',
      productName: 'Product Name',
      amount: 'Amount',
      status: 'Status',
      createdAt: 'Created At',
      paidAt: 'Paid At',
      completedAt: 'Completed At',
      action: 'Action',
      viewDetail: 'View Detail'
    },
    orderStatus: {
      pending: 'Pending',
      paid: 'Paid',
      processing: 'Processing',
      completed: 'Completed',
      cancelled: 'Cancelled',
      refunded: 'Refunded',
      failed: 'Failed',
      expired: 'Expired'
    },
    messages: {
      fetchPointsFailed: 'Failed to fetch credit info',
      fetchHistoryFailed: 'Failed to fetch history',
      fetchOrdersFailed: 'Failed to fetch orders',
      viewDetailNotImplemented: 'View detail feature not implemented yet'
    }
  },
  modelPlaza: {
    title: 'AI Voice Model Plaza - Explore Public AI Voices',
    subtitle: 'Explore and use high-quality public AI voice models for your projects',
    noModels: 'No public models found',
    fetchFailed: 'Failed to fetch model list',
    playError: 'Failed to play audio',
    usageCount: 'uses'
  },
  myVoiceModels: {
    title: 'My Voice Models',
    subtitle: 'Manage your custom voice models',
    all: 'All',
    temporary: 'Temporary',
    custom: 'Custom',
    noModels: 'No voice models found',
    use: 'Use',
    fetchFailed: 'Failed to fetch voice models',
    noPreview: 'No preview audio available for this model',
    playError: 'Failed to play audio',
    deleteConfirm: 'Are you sure you want to delete this voice model?',
    public: 'Public',
    private: 'Private',
    viewDescription: 'View Description',
    voiceDescription: 'Voice Description',
    saveModel: 'Save as Model',
    modelName: 'Model Name',
    modelNamePlaceholder: 'Enter model name',
    modelDesc: 'Model Description',
    modelDescPlaceholder: 'Enter model description (optional)',
    saveModelCost: 'Saving this model will cost {cost} credits',
    saveSuccess: 'Saved successfully',
    saveFailed: 'Save failed',
    sourceType: 'Source Type',
    sourceCLONE: 'Voice Clone',
    sourceDESIGN: 'Voice Design',
    createModel: 'Create Model',
    generateSpeech: 'Generate Speech',
    upgradePro: 'Upgrade Pro',
    limitInfo: 'Limit 1000 characters per generation.',
    enterPlaceholder: 'Enter what you want to say in your voice...',
    editModel: 'Edit Model',
    publishTitle: 'Edit Voice Model',
    publishSubtitle: 'Fill in details to share your voice model with others',
    visibility: 'Visibility',
    public: 'Public',
    publicDesc: 'Anyone can find and use your voice model',
    unlisted: 'Private',
    unlistedDesc: 'Only you can use this model',
    onlyCloneCanBePublic: 'Only voice clone models can be public',
    private: 'Private',
    privateDesc: 'Only you can access this voice model',
    coverImage: 'Cover Image',
    coverDesc: 'We recommend using square images (1:1 aspect ratio). Images will be resized to 512x512 pixels.',
    addTags: 'Add Tags',
    tagPlaceholder: 'Add tags, press Enter to confirm',
    recommendedTags: 'Recommended Tags',
    nextStep: 'Next',
    prevStep: 'Back',
    cropTitle: 'Crop Cover',
    cropConfirm: 'Finish Cropping',
    clickToUpload: 'Click to Upload',
    usageCount: 'uses',
    voiceGenerator: 'Voice Generator',
    originalVoice: 'Original Voice',
    usageCountFormat: '{count} uses',
    tempModel: 'Temp Model',
    unknownUser: 'Unknown User',
    enterPlaceholder: 'Enter what you want to say in your voice...'
  },
  recharge: {
    title: 'Recharge Center',
    subtitle: 'Purchase Credits',
    currentCredits: 'Current Credits',
    selectPlan: 'Select Plan',
    plans: {
      basic: 'Basic',
      standard: 'Standard',
      premium: 'Premium'
    },
    buy: 'Buy Now',
    success: 'Purchase Successful',
    failed: 'Purchase Failed',
    mockSuccess: '(Mock) Recharge successful! Credits added.',
    paymentDesc: 'Pay ${amount} to get {credits} credits',
    mostPopular: 'Most Popular',
    bestValue: 'Best Value',
    vipTip: 'Recharge any amount to become a permanent VIP and unlock up to 1000 characters for text-to-speech generation.',
    invalidProduct: 'Invalid Product ID'
  },
  payment: {
    success: {
      title: 'Payment Successful',
      description: 'Your payment has been completed. Credits will be added to your account in a few minutes.',
      checking: 'Checking payment result...',
      backToDashboard: 'Back to Dashboard'
    }
  },
  userLevel: {
    normal: 'Normal User',
    vip: 'VIP User'
  },
  footer: {
    slogan: 'Most Human-Like AI Voice',
    recharge: 'Recharge',
    privacy: 'Privacy Policy',
    terms: 'Terms & Conditions',
    refund: 'Refund Policy',
    contact: 'Contact Us',
    contactDialog: {
      title: 'Contact Us',
      content: "If you have any task questions, please contact us: support{'@'}magicvoice.online"
    }
  },
  privacyPolicy: {
    title: 'Privacy Policy',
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
  },
  terms: {
    title: 'Terms and Conditions',
    updateDate: 'Last Updated: February 20, 2026',
    intro: 'Welcome to <strong>MagicVoice.online</strong>! Before you start experiencing our services, please read and understand the following terms and conditions carefully. These terms (hereinafter referred to as "Agreement") apply to your use of the <a href="https://magicvoice.online">https://magicvoice.online</a> website.',
    importantNotice: '<strong>Important Notice:</strong> By accessing or using our services, you acknowledge that you have read, understood, and agree to be bound by this Agreement and our Privacy Policy (<a href="https://magicvoice.online/privacy">magicvoice.online/privacy</a>). If you do not agree to these terms, please stop using the service.',
    sections: {
      communications: {
        title: '1. Communications',
        content: "When you create an account on our platform, you agree to subscribe to our marketing information, promotional materials, and other related information. If you wish to unsubscribe, you can do so via the opt-out link at the end of the email or by sending an email to <a href=\"mailto:support{'@'}magicvoice.online\">support{'@'}magicvoice.online</a>."
      },
      purchases: {
        title: '2. Purchases and Payment',
        content: 'If you wish to purchase any products or services provided by this platform ("Purchase"), you may need to provide payment-related information, including credit card number, expiration date, billing address, etc.',
        list: [
          'You warrant that you have the legal right to use the payment method provided and that the information is true, accurate, and complete.',
          'We may use third-party payment processing services. Submitting information implies that you authorize us to provide such information to third parties.',
          'We reserve the right to refuse or cancel orders due to product unavailability, description errors, price errors, or other reasons.',
          '<strong>Dynamic Adjustment:</strong> To ensure service quality and fair access, we reserve the right to adjust quota billing rules or limit hourly usage at any time based on model load.'
        ]
      },
      trial: {
        title: '3. Free Trial',
        content: 'We may, at our sole discretion, offer a limited-time free trial. If you enter billing information when signing up for a trial, you will not be charged before the trial period ends. If you do not cancel before the trial period ends, you will be automatically charged according to the selected plan.'
      },
      refund: {
        title: '4. Refund Policy',
        content: 'Due to the special nature of digital virtual products and data processing costs, once payment is completed, it is deemed that the user approves the service content. Unless otherwise provided by law, <strong>paid subscription fees are non-refundable</strong> regardless of personal reasons (such as early termination, non-use, change of needs, etc.) or non-platform technical failure reasons.'
      },
      accounts: {
        title: '5. Accounts',
        list: [
          'You must be at least 18 years old to create an account.',
          'You are responsible for protecting the confidentiality of your account and password.',
          'Sharing accounts with others is strictly prohibited. Unauthorized account sharing may result in account suspension or termination.'
        ]
      },
      prohibited: {
        title: '6. Prohibited Activities',
        content: 'You may not use this service for any illegal, harmful, or abusive behavior, including but not limited to:',
        list: [
          'Using automated scripts or programs to maliciously call interfaces or circumvent system limits.',
          'Infringing on the intellectual property rights or legal rights of others through this service.',
          'Attempting to reverse engineer or decompile our models, algorithms, or systems.'
        ]
      },
      intellectual: {
        title: '7. Intellectual Property',
        content: 'MagicVoice.online and its licensors reserve all rights, title, and interest in the service (excluding user-provided content). This service is protected by copyright and trademark laws of Singapore and other countries. You may not use our trademarks without prior written permission. If there is a copyright infringement claim, please send it to our copyright agent via email.'
      },
      disclaimer: {
        title: '8. Disclaimer and Limitation of Liability',
        content: 'Our services are provided on an "As Is" and "As Available" basis without any express or implied warranties. To the extent permitted by law, MagicVoice.online and its officers shall not be liable for any indirect, punitive, or consequential damages.'
      },
      termination: {
        title: '9. Termination and Governing Law',
        content: 'We reserve the right to terminate or suspend your account at any time for violations. These terms are governed by the laws of <strong>Singapore</strong>. Failure to enforce any right shall not be deemed a waiver of such right.'
      }
    },
    contact: {
      title: '10. Contact Us',
      intro: 'If you have any questions about these Terms of Service or need technical support, please contact us:',
      emailLabel: 'Email'
    }
  },
  refundPolicy: {
    title: 'Refund Policy',
    updateDate: 'Last Updated: February 20, 2026',
    intro: 'Thank you for choosing <strong>MagicVoice.online</strong> subscription services. As the products we provide are digital virtual services, please carefully read the following refund policy before purchasing.',
    corePrinciple: {
      title: 'Core Principle: All Sales are Final',
      content: 'Given the nature of digital services which are delivered immediately upon payment and cannot be returned, once a recharge payment is completed, it is considered a final transaction.'
    },
    sections: {
      nonRefundable: {
        title: '1. Non-Refundable Circumstances',
        content: 'We do not accept any refund requests under the following circumstances (including but not limited to):',
        list: [
          '<strong>Unused Credit Points:</strong> User failed to fully use the subscription quota within the validity period due to personal reasons.',
          '<strong>Low Account Utilization:</strong> Low frequency of operation or no need to use the function during the subscription period.',
          '<strong>Expectation Mismatch:</strong> The service function is consistent with the official description, but failed to meet the user\'s subjective aesthetic or special business expectations.'
        ]
      },
      compensation: {
        title: '2. Compensation for Service Interruption',
        content: 'If a major service interruption is caused by technical failures of this platform (excluding force majeure factors) and lasts for <strong>more than 72 hours</strong>:',
        list: [
          'Users may apply for an extension of service time of equal value as compensation.',
          'This compensation is the sole remedy provided by this platform and <strong>does not involve any form of cash refund</strong>.'
        ]
      },
      dispute: {
        title: '3. Dispute Resolution Process',
        content: 'If you have any questions about account deductions, please contact us within <strong>7 business days</strong> of the deduction and provide the following information:',
        list: [
          'Transaction ID',
          'Payment receipt or bill screenshot',
          'Detailed description of the issue'
        ],
        footer: 'We will conduct an internal verification and provide a written response within 15 business days.'
      },
      changes: {
        title: '4. Policy Changes',
        content: 'MagicVoice.online reserves the right to modify this policy at any time. The revised policy is effective immediately upon posting on this website. Continued use of our services constitutes your acceptance of the latest refund policy.',
        footer: ''
      }
    },
    contact: {
      title: '5. Acceptance of Terms',
      intro: 'By paying the subscription fee, you indicate that you:',
      list: [
        'Have fully read, understood, and voluntarily accepted all the contents of this policy;',
        'Acknowledge and are aware of the special nature of digital services;',
        '<strong>Explicitly agree to waive the right to request a refund.</strong>'
      ],
      emailLabel: 'If you have any questions, please contact:',
      email: "support{'@'}magicvoice.online"
    }
  },
  faq: {
    title: 'FAQ',
    subtitle: 'Frequently Asked Questions about AI Voice Cloning',
    questions: [
      {
        q: 'How do I start using AI voice cloning?',
        a: "Visit our AI Voice Cloning page (https://magicvoice.online) and upload an audio file or record a 3-second sample directly in your browser. Within seconds, our AI will generate your custom voice clone."
      },
      {
        q: 'Can I use the generated voices for commercial purposes?',
        a: 'Only paid users can use the generated voices for commercial projects. Free users are limited to personal non-commercial use. When cloning others\' voices, please comply with relevant laws and obtain proper permission.'
      },
      {
        q: 'Which languages are supported?',
        a: 'Our AI voice cloning model supports English, Chinese (Mandarin), Japanese, and Korean, and is trained to achieve natural pronunciation and intonation.'
      },
      {
        q: 'What are the requirements for audio samples?',
        a: 'We recommend using a 3-10 second recording that is clear, featuring a single speaker, normal speech rate, and minimal background noise. Standard smartphone recordings are sufficient.'
      },
      {
        q: 'Are there any usage restrictions?',
        a: 'Do not use for impersonation, fraud, hate speech, or spam. Please respect copyright and obtain consent before cloning others\' voices.'
      },
      {
        q: 'Will there be an AI Voice Cloning API in the future?',
        a: 'Currently, there is no AI Voice Cloning API, but we plan to release a programmatic access interface for our AI voice cloning service soon.'
      },
      {
        q: 'How do I contact support?',
        a: "For help, please email our support team at support{'@'}magicvoice.online. We aim to respond within one business day."
      }
    ]
  }
}
