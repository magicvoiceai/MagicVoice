// 多语言 SEO 关键词配置
export const seoKeywords = {
  // 英语 (English)
  en: [
    'AI Voice Generator',
    'Text to Speech',
    'Voice Cloning',
    'MagicVoice',
    'Free Text to Speech',
    'AI Voice Changer',
    'Online Voice Generator',
    'Realistic Text to Speech'
  ],
  // 中文 (Chinese)
  zh: [
    'AI语音生成',
    '文字转语音',
    '声音克隆',
    'MagicVoice',
    '免费配音',
    'AI变声器',
    '在线语音生成',
    '逼真语音合成'
  ],
  // 德语 (German)
  de: [
    'KI-Stimmengenerator',
    'Text-zu-Sprache',
    'Stimmenklonen',
    'MagicVoice',
    'Kostenlose Text-zu-Sprache',
    'KI-Stimmenwechsler',
    'Online-Stimmengenerator'
  ],
  // 西班牙语 (Spanish)
  es: [
    'Generador de voz AI',
    'Texto a voz',
    'Clonación de voz',
    'MagicVoice',
    'Texto a voz gratis',
    'Cambiador de voz AI',
    'Generador de voz online'
  ],
  // 法语 (French)
  fr: [
    'Générateur de voix IA',
    'Texte à parole',
    'Clonage de voix',
    'MagicVoice',
    'Texte à parole gratuit',
    'Changeur de voix IA',
    'Synthèse vocale en ligne'
  ],
  // 日语 (Japanese)
  ja: [
    'AI音声生成',
    'テキスト読み上げ',
    '声のクローン',
    'MagicVoice',
    '無料テキスト読み上げ',
    'AIボイスチェンジャー',
    'オンライン音声生成',
    'リアルな音声合成'
  ],
  // 韩语 (Korean)
  ko: [
    'AI 음성 생성기',
    '텍스트 음성 변환',
    '음성 복제',
    'MagicVoice',
    '무료 텍스트 음성 변환',
    'AI 음성 변조기',
    '온라인 음성 생성'
  ],
  // 葡萄牙语 (Portuguese)
  pt: [
    'Gerador de voz IA',
    'Texto para fala',
    'Clonagem de voz',
    'MagicVoice',
    'Texto para fala gratuito',
    'Modificador de voz IA',
    'Sintetizador de voz online'
  ],
  // 俄语 (Russian)
  ru: [
    'Генератор голоса ИИ',
    'Текст в речь',
    'Клонирование голоса',
    'MagicVoice',
    'Бесплатный текст в речь',
    'Изменитель голоса ИИ',
    'Озвучка текста онлайн'
  ]
}

// 获取组合后的所有语言关键词字符串
export const getAllKeywordsString = () => {
  const allKeywords = Object.values(seoKeywords).flat()
  // 去重并用逗号连接
  return [...new Set(allKeywords)].join(', ')
}

// 获取特定语言的关键词字符串
export const getKeywordsString = (lang = 'en') => {
  const keywords = seoKeywords[lang] || seoKeywords.en
  return keywords.join(', ')
}
