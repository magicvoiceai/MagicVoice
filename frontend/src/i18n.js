import { createI18n } from 'vue-i18n'
import zh from './locales/zh.js'
import en from './locales/en.js'
import ja from './locales/ja.js'
import ko from './locales/ko.js'
import fr from './locales/fr.js'
import de from './locales/de.js'
import es from './locales/es.js'
import pt from './locales/pt.js'
import ru from './locales/ru.js'

const i18n = createI18n({
  legacy: false,
  locale: localStorage.getItem('lang') || 'zh',
  fallbackLocale: 'en', // Use English as fallback for incomplete translations
  messages: {
    zh,
    en,
    ja,
    ko,
    fr,
    de,
    es,
    pt,
    ru
  }
})

export default i18n
