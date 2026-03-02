<template>
  <el-config-provider :locale="elLocale">
    <div id="app">
      <el-container>
        <el-header class="app-header" v-if="!isLoginPage">
          <div class="header-content">
            <div class="logo">
              <img src="/favicon.ico" :alt="t('common.appName')" class="header-logo-img" />
              <h2>{{ t('common.appName') }}</h2>
            </div>
            
            <!-- 桌面端菜单 -->
            <el-menu mode="horizontal" :default-active="activeMenu" @select="handleMenuSelect" class="nav-menu desktop-menu">
              <el-menu-item index="/">
                <el-icon><home-filled /></el-icon>
                {{ t('nav.home') }}
              </el-menu-item>
              <el-menu-item index="/audio-tts">
                <el-icon><headset /></el-icon>
                {{ t('nav.audioTTS') }}
              </el-menu-item>
              <el-menu-item index="/my-voice-models">
                <el-icon><mic /></el-icon>
                {{ t('nav.myVoiceModels') }}
              </el-menu-item>
              <el-menu-item index="/explore">
                <el-icon><grid /></el-icon>
                {{ t('nav.modelPlaza') }}
              </el-menu-item>
              <el-menu-item index="/tasks">
                <el-icon><list /></el-icon>
                {{ t('nav.tasks') }}
              </el-menu-item>
            </el-menu>

            <div class="right-menu">
              <!-- 移动端菜单按钮 -->
              <el-button class="mobile-menu-btn" @click="isDrawerVisible = true" circle>
                <el-icon><menu-icon /></el-icon>
              </el-button>

              <el-dropdown trigger="click" @command="handleLanguageChange" class="lang-dropdown">
                <span class="lang-switch">
                  <el-icon>
                    <svg viewBox="0 0 24 24" fill="none" xmlns="http://www.w3.org/2000/svg">
                      <path d="M5 8l6 6M4 14l6-6 2-3M2 5h12M7 2h1M22 22l-5-10-5 10M14 18h6" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"/>
                    </svg>
                  </el-icon>
                  <span class="lang-text">{{ currentLanguage }}</span>
                </span>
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
              
              <el-dropdown trigger="click" v-if="isLoggedIn" class="user-dropdown">
                <span class="user-name">
                  <el-icon><user-icon /></el-icon>
                  <span class="user-name-text">{{ user?.username || 'User' }}</span>
                  <el-tag
                    class="user-level-tag"
                    size="small"
                    :type="Number(user?.userLevel) === 1 ? 'warning' : 'info'"
                    effect="light"
                    style="margin-left: 8px;"
                  >
                    {{ Number(user?.userLevel) === 1 ? t('userLevel.vip') : t('userLevel.normal') }}
                  </el-tag>
                </span>
                <template #dropdown>
                  <el-dropdown-item @click="router.push('/user-profile')">
                    <el-icon><user-icon /></el-icon>
                    {{ t('nav.userProfile') }}
                  </el-dropdown-item>
                  <el-dropdown-item @click="router.push('/recharge')">
                    <el-icon><coin /></el-icon>
                    {{ t('nav.recharge') }}
                  </el-dropdown-item>
                  <el-dropdown-item @click="router.push('/orders')">
                    <el-icon><tickets /></el-icon>
                    {{ t('nav.orderHistory') }}
                  </el-dropdown-item>
                  <el-dropdown-item divided @click="handleLogout">
                    <el-icon><switch-button /></el-icon>
                    {{ t('nav.logout') }}
                  </el-dropdown-item>
                </template>
              </el-dropdown>
              
              <el-button text type="primary" @click="$router.push('/login')" v-else class="action-btn">
                <el-icon><user-icon /></el-icon>
                {{ t('nav.login') }}
              </el-button>
            </div>
          </div>
        </el-header>

        <!-- 移动端抽屉菜单 -->
        <el-drawer
          v-model="isDrawerVisible"
          direction="ltr"
          size="250px"
          :with-header="false"
          class="mobile-drawer"
        >
          <div class="drawer-header">
            <img src="/favicon.ico" class="header-logo-img" />
            <h3>{{ t('common.appName') }}</h3>
          </div>
          <el-menu
            :default-active="activeMenu"
            @select="handleMenuSelect"
            class="mobile-nav-menu"
          >
            <el-menu-item index="/">
              <el-icon><home-filled /></el-icon>
              {{ t('nav.home') }}
            </el-menu-item>
            <el-menu-item index="/audio-tts">
              <el-icon><headset /></el-icon>
              {{ t('nav.audioTTS') }}
            </el-menu-item>
            <el-menu-item index="/my-voice-models">
              <el-icon><mic /></el-icon>
              {{ t('nav.myVoiceModels') }}
            </el-menu-item>
            <el-menu-item index="/explore">
              <el-icon><grid /></el-icon>
              {{ t('nav.modelPlaza') }}
            </el-menu-item>
            <el-menu-item index="/tasks">
              <el-icon><list /></el-icon>
              {{ t('nav.tasks') }}
            </el-menu-item>
          </el-menu>
        </el-drawer>

        <el-main :class="{ 'no-padding': isLoginPage }">
          <router-view />
        </el-main>

        <el-footer v-if="!isLoginPage" class="app-footer">
          <div class="footer-content">
            <div class="footer-section brand-section">
              <div class="footer-logo">
                <img src="/favicon.ico" :alt="t('common.appName')" class="logo-img" />
                <span class="logo-text">{{ t('common.appName') }}</span>
              </div>
              <p class="slogan">{{ t('footer.slogan') }}</p>
            </div>

            <div class="footer-section link-group">
              <router-link to="/recharge" class="footer-link">{{ t('footer.recharge') }}</router-link>
              <a href="#" @click.prevent="showContact" class="footer-link">{{ t('footer.contact') }}</a>
            </div>

            <div class="footer-section link-group">
              <router-link to="/privacy-policy" class="footer-link">{{ t('footer.privacy') }}</router-link>
              <router-link to="/terms-of-service" class="footer-link">{{ t('footer.terms') }}</router-link>
            </div>

            <div class="footer-section link-group">
              <router-link to="/refund-policy" class="footer-link">{{ t('footer.refund') }}</router-link>
              <router-link to="/faq" class="footer-link">{{ t('faq.title') }}</router-link>
            </div>
          </div>
        </el-footer>
      </el-container>
    </div>
  </el-config-provider>
</template>

<script setup>
import { ref, computed, onMounted, watch } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { useI18n } from 'vue-i18n'
import { useHead } from '@unhead/vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getAllKeywordsString } from '@/utils/seo-keywords'
import zhCn from 'element-plus/dist/locale/zh-cn.mjs'
import en from 'element-plus/dist/locale/en.mjs'
import ja from 'element-plus/dist/locale/ja.mjs'
import ko from 'element-plus/dist/locale/ko.mjs'
import fr from 'element-plus/dist/locale/fr.mjs'
import de from 'element-plus/dist/locale/de.mjs'
import es from 'element-plus/dist/locale/es.mjs'
import pt from 'element-plus/dist/locale/pt.mjs'
import ru from 'element-plus/dist/locale/ru.mjs'
import { HomeFilled, Headset, SwitchButton, User as UserIcon, List, Mic, Grid, Coin, Tickets, Menu as MenuIcon } from '@element-plus/icons-vue'
import { useAuthStore } from '@/stores/auth'

const router = useRouter()
const route = useRoute()
const { t, locale } = useI18n()
const authStore = useAuthStore()

const activeMenu = ref('/')
const isDrawerVisible = ref(false)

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

const currentLanguage = ref(localeMap[locale.value] || '中文')

const elLocaleMap = {
  zh: zhCn,
  en: en,
  ja: ja,
  ko: ko,
  fr: fr,
  de: de,
  es: es,
  pt: pt,
  ru: ru
}

const elLocale = computed(() => elLocaleMap[locale.value] || zhCn)

const isLoginPage = computed(() => route.path === '/login')
const isLoggedIn = computed(() => authStore.isLoggedIn)
const user = computed(() => authStore.user)

// 全局 SEO 配置
useHead({
  title: computed(() => t('common.appName')),
  titleTemplate: (title) => title ? `${title} - MagicVoice AI` : 'MagicVoice AI',
  meta: [
    {
      name: 'description',
      content: computed(() => t('footer.slogan') || 'MagicVoice - AI Voice Generator & Text to Speech')
    },
    {
      name: 'keywords',
      content: computed(() => getAllKeywordsString())
    }
  ],
  link: [
    {
      rel: 'canonical',
      href: window.location.origin
    }
  ]
})

const checkCookieEnabled = () => {
  if (!navigator.cookieEnabled) {
    ElMessageBox.alert(
      t('common.cookieDisabledMessage'),
      t('common.cookieDisabledTitle'),
      {
        confirmButtonText: t('common.confirm'),
        type: 'warning',
        showClose: false,
        closeOnClickModal: false,
        closeOnPressEscape: false,
        callback: () => {
          // 可以在这里引导用户刷新或进行其他操作
        }
      }
    )
  }
}

onMounted(() => {
  checkCookieEnabled()
})

// 监听路由变化，关闭抽屉
watch(() => route.path, () => {
  isDrawerVisible.value = false
})

const handleMenuSelect = (index) => {
  router.push(index)
  isDrawerVisible.value = false
}

const handleLanguageChange = (lang) => {
  locale.value = lang
  localStorage.setItem('lang', lang)
  currentLanguage.value = localeMap[lang]
}

const handleLogout = async () => {
  try {
    await authStore.logout()
    ElMessage.success(t('nav.logoutSuccess'))
    router.push('/login')
  } catch (error) {
    console.error('退出登录失败:', error)
  }
}

const showContact = () => {
  ElMessageBox.alert(
    t('footer.contactDialog.content'),
    t('footer.contactDialog.title'),
    {
      confirmButtonText: t('common.confirm'),
      callback: () => {}
    }
  )
}

router.afterEach((to) => {
  activeMenu.value = to.path
})
</script>

<style scoped>
.app-footer {
  background-color: #fff;
  border-top: 1px solid #e0e0e0;
  padding: 30px 0;
  height: auto !important;
}

.footer-content {
  max-width: 1200px;
  margin: 0 auto;
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  padding: 0 40px;
  flex-wrap: wrap;
}

.footer-section {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.brand-section {
  flex: 1.5;
  align-items: flex-start;
}

.link-group {
  flex: 1;
  align-items: flex-start;
  padding-left: 80px;
}

.footer-logo {
  display: flex;
  align-items: center;
  gap: 10px;
}

.logo-img {
  width: 32px;
  height: 32px;
}

.logo-text {
  font-size: 18px;
  font-weight: 600;
  color: #000;
}

.slogan {
  color: #666;
  font-size: 12px;
  margin-top: 2px;
}

.footer-link {
  color: #303133;
  text-decoration: none;
  font-size: 13px;
  transition: color 0.3s;
  line-height: 1.5;
}

.footer-link:hover {
  color: #409eff;
}

.mobile-menu-btn {
  display: none;
}

.drawer-header {
  padding: 20px;
  display: flex;
  align-items: center;
  gap: 10px;
  border-bottom: 1px solid #f5f5f5;
}

.drawer-header h3 {
  margin: 0;
  font-size: 18px;
}

.mobile-nav-menu {
  border-right: none !important;
}

@media (max-width: 768px) {
  .app-footer {
    padding: 20px 0;
  }

  .footer-content {
    display: flex;
    flex-wrap: wrap;
    align-items: flex-start;
    text-align: left;
    gap: 20px;
    padding: 0 20px;
  }

  .brand-section {
    width: 100%;
    flex: none !important;
    margin-bottom: 10px;
  }

  .link-group {
    flex: 1;
    min-width: 0;
    padding-left: 0;
    align-items: flex-start;
    gap: 8px;
  }

  .footer-link {
    font-size: 13px;
    padding: 2px 0;
  }
}

@media (max-width: 480px) {
  .footer-content {
    gap: 15px;
  }
  
  .logo-text {
    font-size: 16px;
  }
  
  .slogan {
    font-size: 11px;
  }
}

@media (max-width: 768px) {
  .desktop-menu {
    display: none !important;
  }

  .mobile-menu-btn {
    display: flex;
    align-items: center;
    justify-content: center;
  }
}
</style>

<style>
* {
  margin: 0;
  padding: 0;
  box-sizing: border-box;
}

body {
  font-family: 'Helvetica Neue', Helvetica, 'PingFang SC', 'Hiragino Sans GB', 'Microsoft YaHei', Arial, sans-serif;
  background-color: #fff;
  color: #000;
}

#app {
  min-height: 100vh;
}

.app-header {
  background: #fff;
  border-bottom: 1px solid #e0e0e0;
  padding: 0;
}

.header-content {
  max-width: 1300px;
  margin: 0 auto;
  display: flex;
  align-items: center;
  height: 100%;
  padding: 0 40px;
}

.logo {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-right: 20px;
}

.header-logo-img {
  width: 32px;
  height: 32px;
}

.logo h2 {
  color: #000;
  font-weight: 600;
  margin: 0;
  white-space: nowrap;
}

.nav-menu {
  background: transparent !important;
  border-bottom: none !important;
  flex: 1;
  min-width: 0;
}

.nav-menu .el-menu-item {
  color: #606266 !important;
  border-bottom: 2px solid transparent !important;
}

.nav-menu .el-menu-item:hover,
.nav-menu .el-menu-item.is-active {
  color: #000 !important;
  background: #f5f5f5 !important;
  border-bottom: 2px solid #000 !important;
}

.right-menu {
  display: flex;
  align-items: center;
  gap: 15px;
  margin-left: 20px;
  flex-shrink: 0;
}

.action-btn {
  color: #606266 !important;
  border: none !important;
}

.action-btn:hover {
  color: #000 !important;
  background: #f5f5f5 !important;
}

.action-btn .el-icon {
  margin-right: 5px;
}

.lang-switch {
  display: flex;
  align-items: center;
  cursor: pointer;
  color: #606266;
  font-size: 14px;
  padding: 8px 12px;
  border-radius: 4px;
  transition: all 0.3s;
}

.lang-switch:hover {
  color: #000;
  background: #f5f5f5;
}

.lang-switch .el-icon {
  margin-right: 5px;
  font-size: 16px;
}

.el-main {
  padding: 20px;
}

.el-main.no-padding {
  padding: 0;
}

.user-dropdown {
  cursor: pointer;
}

.user-name {
  color: #000;
  display: flex;
  align-items: center;
  gap: 5px;
  padding: 8px 12px;
  border-radius: 4px;
  transition: background 0.3s;
}

.user-name:hover {
  background: #f5f5f5;
}

.user-name .el-icon {
  margin-right: 5px;
}

.user-info {
  color: #909399;
}

.user-email {
  font-size: 12px;
  color: #909399;
}

@media (max-width: 768px) {
  .header-content {
    padding: 0 15px;
  }

  .logo h2 {
    display: none;
  }

  .right-menu {
    gap: 10px;
    margin-left: auto;
  }

  .user-name-text {
    display: none;
  }

  .user-level-tag {
    display: none;
  }

  .lang-text {
    display: none;
  }
}
</style>
