<template>
  <div class="login-container">
    <el-button class="back-home-btn" text @click="$router.push('/')">
      <el-icon><arrow-left /></el-icon>
      {{ t('common.backHome') }}
    </el-button>
    
    <div class="login-card">
      <h1 class="title">{{ t('login.title') }}</h1>

      <div class="social-login">
        <div class="google-login-wrapper">
          <el-button class="social-btn google-btn">
            <svg class="social-icon" viewBox="0 0 24 24" width="18" height="18">
              <path fill="#4285F4" d="M22.56 12.25c0-.78-.07-1.53-.2-2.25H12v4.26h5.92c-.26 1.37-1.04 2.53-2.21 3.31v2.77h3.57c2.08-1.92 3.28-4.74 3.28-8.09z"/>
              <path fill="#34A853" d="M12 23c2.97 0 5.46-.98 7.28-2.66l-3.57-2.77c-.98.66-2.23 1.06-3.71 1.06-2.86 0-5.29-1.93-6.16-4.53H2.18v2.84C3.99 20.53 7.7 23 12 23z"/>
              <path fill="#FBBC05" d="M5.84 14.09c-.22-.66-.35-1.36-.35-2.09s.13-1.43.35-2.09V7.07H2.18C1.43 8.55 1 10.22 1 12s.43 3.45 1.18 4.93l3.66-2.84z"/>
              <path fill="#EA4335" d="M12 5.38c1.62 0 3.06.56 4.21 1.64l3.15-3.15C17.45 2.09 14.97 1 12 1 7.7 1 3.99 3.47 2.18 7.07l3.66 2.84c.87-2.6 3.3-4.53 6.16-4.53z"/>
            </svg>
            {{ t('login.loginWithGoogle') }}
          </el-button>
          <div id="google-signin-button" class="google-official-btn"></div>
        </div>
        <el-button class="social-btn github-btn" @click="handleGithubLogin">
          <svg class="social-icon" viewBox="0 0 24 24" width="18" height="18">
            <path fill="currentColor" d="M12 .297c-6.63 0-12 5.373-12 12 0 5.303 3.438 9.8 8.205 11.385.6.113.82-.258.82-.577 0-.285-.01-1.04-.015-2.04-3.338.724-4.042-1.61-4.042-1.61C4.422 18.07 3.633 17.7 3.633 17.7c-1.087-.744.084-.729.084-.729 1.205.084 1.838 1.236 1.838 1.236 1.07 1.835 2.809 1.305 3.495.998.108-.776.417-1.305.76-1.605-2.665-.3-5.466-1.332-5.466-5.93 0-1.31.465-2.38 1.235-3.22-.135-.303-.54-1.523.105-3.176 0 0 1.005-.322 3.3 1.23.96-.267 1.98-.399 3-.405 1.02.006 2.04.138 3 .405 2.28-1.552 3.285-1.23 3.285-1.23.645 1.653.24 2.873.12 3.176.765.84 1.23 1.91 1.23 3.22 0 4.61-2.805 5.625-5.475 5.92.42.36.81 1.096.81 2.22 0 1.606-.015 2.896-.015 3.286 0 .315.21.69.825.57C20.565 22.092 24 17.592 24 12.297c0-6.627-5.373-12-12-12"/>
          </svg>
          {{ t('login.loginWithGitHub') }}
        </el-button>
      </div>

      <el-button class="toggle-email-btn" @click="toggleEmailLogin">
        {{ showEmailLogin ? t('login.collapseEmailLogin') : t('login.useEmailLogin') }}
        <el-icon class="toggle-icon" :class="{ 'is-expanded': showEmailLogin }">
          <arrow-down />
        </el-icon>
      </el-button>

      <transition name="fade-slide">
        <div v-if="showEmailLogin" class="email-login-section">
          <div class="divider">
            <span class="divider-text">{{ t('login.or') }}</span>
          </div>

          <el-form ref="loginFormRef" :model="loginForm" :rules="loginRules" label-position="top" class="login-form" @submit.prevent>
            <el-form-item :label="t('login.email')" prop="email">
              <el-input 
                v-model="loginForm.email" 
                :placeholder="t('login.emailPlaceholder')" 
                size="large"
                @keyup.enter="handleLogin"
              />
            </el-form-item>

            <el-form-item>
              <el-button 
                type="primary" 
                size="large" 
                class="login-btn" 
                :loading="logining" 
                :disabled="isEmailSent"
                @click="handleLogin"
              >
                {{ isEmailSent ? t('login.linkSent') : t('login.loginBtn') }}
              </el-button>
            </el-form-item>
          </el-form>
        </div>
      </transition>
    </div>

    <el-dropdown trigger="click" @command="handleLanguageChange" class="lang-dropdown">
      <el-button text class="lang-switch-btn">
        <el-icon>
          <svg viewBox="0 0 24 24" fill="none" xmlns="http://www.w3.org/2000/svg">
            <path d="M5 8l6 6M4 14l6-6 2-3M2 5h12M7 2h1M22 22l-5-10-5 10M14 18h6" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"/>
          </svg>
        </el-icon>
        {{ currentLanguage }}
      </el-button>
      <template #dropdown>
        <el-dropdown-item command="zh">中文</el-dropdown-item>
        <el-dropdown-item command="en">English</el-dropdown-item>
        <el-dropdown-item command="ja">日本語</el-dropdown-item>
        <el-dropdown-item command="ko">한국어</el-dropdown-item>
        <el-dropdown-item command="fr">Français</el-dropdown-item>
        <el-dropdown-item command="de">Deutsch</el-dropdown-item>
        <el-dropdown-item command="es">Español</el-dropdown-item>
        <el-dropdown-item command="pt">Português</el-dropdown-item>
        <el-dropdown-item command="ru">Русский</el-dropdown-item>
      </template>
    </el-dropdown>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted, onUnmounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { useI18n } from 'vue-i18n'
import { ElMessage, ElNotification } from 'element-plus'
import { ArrowLeft, ArrowDown } from '@element-plus/icons-vue'
import { sendMagicLink, googleLogin as googleLoginApi, githubLogin as githubLoginApi } from '@/api/auth'
import { useAuthStore } from '@/stores/auth'

const authStore = useAuthStore()
const GOOGLE_CLIENT_ID = import.meta.env.VITE_GOOGLE_CLIENT_ID
const GITHUB_CLIENT_ID = import.meta.env.VITE_GITHUB_CLIENT_ID

const router = useRouter()
const route = useRoute()
const { t, locale } = useI18n()

const logining = ref(false)
const isEmailSent = ref(false)
const showEmailLogin = ref(false)

const toggleEmailLogin = () => {
  showEmailLogin.value = !showEmailLogin.value
}

const localeMap = {
  zh: '中文',
  en: 'English',
  ja: '日本語',
  ko: '한국어',
  fr: 'Français',
  de: 'Deutsch',
  es: 'Español',
  pt: 'Português',
  ru: 'Русский'
}

const savedLang = localStorage.getItem('lang') || 'zh'
locale.value = savedLang
const currentLanguage = ref(localeMap[locale.value] || '中文')

const loginFormRef = ref()

const loginForm = reactive({
  email: ''
})

const loginRules = {
  email: [
    { required: true, message: computed(() => t('login.emailPlaceholder')), trigger: 'blur' },
    { type: 'email', message: '请输入正确的邮箱格式', trigger: 'blur' }
  ]
}

const handleLogin = async () => {
  if (!loginFormRef.value || logining.value || isEmailSent.value) return
  loginFormRef.value.validate(async (valid) => {
    if (valid) {
      logining.value = true
      try {
        await sendMagicLink(loginForm.email)
        isEmailSent.value = true
        ElMessage.success(t('login.magicLinkSent'))
      } catch (error) {
        console.error('登录请求失败:', error)
        ElMessage.error(error.message || t('login.fail'))
      } finally {
        logining.value = false
      }
    }
  })
}

window.handleGoogleSignIn = async (response) => {
  try {
    const res = await googleLoginApi(response.credential)
    authStore.setUser(res)
    
    if (res.isNewUser) {
      ElNotification({
        title: t('common.tips'),
        message: t('login.newUserWelcome'),
        type: 'success',
        duration: 5000
      })
    }
    
    ElMessage.success(`${t('login.loginSuccess')} - ${res.username}`)
    const redirect = route.query.redirect || '/'
    router.push(redirect)
  } catch (error) {
    console.error('Google登录失败:', error)
    ElMessage.error(error.message || t('login.fail'))
  }
}

const renderGoogleButton = () => {
  try {
    if (window.google) {
      window.google.accounts.id.initialize({
        client_id: GOOGLE_CLIENT_ID,
        callback: window.handleGoogleSignIn,
        auto_select: false,
        cancel_on_tap_outside: true
      })
      
      window.google.accounts.id.renderButton(
        document.getElementById('google-signin-button'),
        {
          theme: 'outline',
          size: 'large',
          text: 'signin_with',
          width: 320,
          logo_alignment: 'left'
        }
      )
    }
  } catch (error) {
    console.error('Google按钮渲染错误:', error)
  }
}

const loadGoogleScript = () => {
  const script = document.createElement('script')
  script.src = 'https://accounts.google.com/gsi/client'
  script.async = true
  script.defer = true
  script.onload = () => renderGoogleButton()
  document.head.appendChild(script)
}

onMounted(async () => {
  loadGoogleScript()
  
  // 处理 GitHub OAuth 回调
  const code = route.query.code
  if (code) {
    logining.value = true
    try {
      const res = await githubLoginApi(code)
      authStore.setUser(res)
      
      if (res.isNewUser) {
        ElNotification({
          title: t('common.tips'),
          message: t('login.newUserWelcome'),
          type: 'success',
          duration: 5000
        })
      }
      
      ElMessage.success(`${t('login.loginSuccess')} - ${res.username}`)
      
      // 清除 URL 中的 code 参数
      const redirect = route.query.redirect || '/'
      router.replace(redirect)
    } catch (error) {
      console.error('GitHub 登录失败:', error)
      ElMessage.error(error.message || t('login.fail'))
      // 清除错误的 code
      router.replace('/login')
    } finally {
      logining.value = false
    }
  }
})

onUnmounted(() => {
  if (window.google && window.google.accounts) {
    try {
      window.google.accounts.id.cancel()
    } catch (e) {
      console.warn('Google SDK清理失败:', e)
    }
  }
})

const handleGithubLogin = () => {
  if (!GITHUB_CLIENT_ID) {
    ElMessage.error('GitHub Client ID 未配置')
    return
  }
  
  const redirectUri = window.location.origin + '/login'
  const githubUrl = `https://github.com/login/oauth/authorize?client_id=${GITHUB_CLIENT_ID}&redirect_uri=${encodeURIComponent(redirectUri)}&scope=read:user user:email`
  
  window.location.href = githubUrl
}

const handleLanguageChange = (lang) => {
  locale.value = lang
  localStorage.setItem('lang', lang)
  currentLanguage.value = localeMap[lang]
}
</script>

<style scoped>
.login-container {
  min-height: 100vh;
  background-color: var(--el-bg-color);
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 20px;
  position: relative;
}

.back-home-btn {
  position: absolute;
  top: 20px;
  left: 20px;
  color: var(--el-text-color-regular);
}

.lang-dropdown {
  position: absolute;
  top: 20px;
  right: 20px;
}

.login-card {
  background: var(--el-bg-color-overlay);
  border: 1px solid var(--el-border-color);
  border-radius: 8px;
  padding: 40px;
  width: 100%;
  max-width: 400px;
  box-shadow: none;
  text-align: center;
}

.title {
  font-size: 32px;
  font-weight: 700;
  color: var(--el-text-color-primary);
  margin: 0 0 8px 0;
}

.social-login {
  display: flex;
  flex-direction: column;
  gap: 12px;
  margin-bottom: 24px;
}

.google-login-wrapper {
  position: relative;
  width: 100%;
}

.google-official-btn {
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 40px;
  opacity: 0.01;
  overflow: hidden;
  z-index: 2;
}

.google-official-btn :deep(iframe) {
  width: 100% !important;
  height: 40px !important;
  cursor: pointer;
}

.social-btn {
  height: 40px;
  border: 1px solid var(--el-border-color);
  color: var(--el-text-color-primary);
  background-color: transparent;
  font-weight: 500;
  font-size: 14px;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 12px;
  width: 100%;
  margin-left: 0 !important;
}

.social.social-btn:hover {
  background-color: var(--el-fill-color);
  border-color: var(--el-text-color-primary);
}

.social-icon {
  flex-shrink: 0;
}

.toggle-email-btn {
  height: 40px;
  border: 1px dashed var(--el-border-color);
  color: var(--el-text-color-primary);
  background-color: transparent;
  font-weight: 500;
  font-size: 14px;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 8px;
  width: 100%;
  margin: 8px 0 16px 0;
}

.toggle-email-btn:hover {
  background-color: var(--el-fill-color-light);
  border-color: var(--el-text-color-primary);
}

.toggle-icon {
  transition: transform 0.3s ease;
}

.toggle-icon.is-expanded {
  transform: rotate(180deg);
}

.divider {
  position: relative;
  text-align: center;
  margin: 24px 0;
}

.divider::before {
  content: "";
  position: absolute;
  top: 50%;
  left: 0;
  right: 0;
  height: 1px;
;
  background: var(--el-border-color);
  z-index: 1;
}

.divider-text {
  position: relative;
  background-color: var(--el-bg-color-overlay);
  padding: 0 12px;
  color: var(--el-text-color-secondary);
  font-size: 12px;
  font-weight: 500;
  z-index: 2;
}

.email-login-section {
  overflow: hidden;
}

.login-form {
  text-align: left;
}

:deep(.el-form-item__label) {
  padding: 0;
  line-height: 24px;
  font-weight: 600;
  color: var(--el-text-color-primary);
  margin-bottom: 8px;
}

.login-btn {
  width: 100%;
  height: 44px;
  font-weight: 600;
  font-size: 16px;
}

:deep(.el-input__wrapper) {
  box-shadow: 0 0 0 1px var(--el-border-color) inset;
  padding: 4px 12px;
  background-color: var(--el-bg-color);
}

:deep(.el-input__wrapper.is-focus) {
  box-shadow: 0 0 0 1px var(--el-color-primary) inset !important;
}

:deep(.el-input__inner::placeholder) {
  color: var(--el-text-color-placeholder);
}

.fade-slide-enter-active,
.fade-slide-leave-active {
  transition: all 0.3s ease;
}

.fade-slide-enter-from,
.fade-slide-leave-to {
  opacity: 0;
  transform: translateY(-10px);
}
</style>