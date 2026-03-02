import { createRouter, createWebHistory } from 'vue-router'
import HomeView from '@/views/HomeView.vue'
import LoginView from '@/views/Login.vue'
import EmailVerify from '@/views/EmailVerify.vue'
import AudioTTS from '@/views/AudioTTS.vue'
import TaskManager from '@/views/TaskManager.vue'
import UserProfile from '@/views/UserProfile.vue'
import MyVoiceModels from '@/views/MyVoiceModels.vue'
import ModelPlaza from '@/views/ModelPlaza.vue'
import VoiceModelUse from '@/views/VoiceModelUse.vue'
import VoiceModelEdit from '@/views/VoiceModelEdit.vue'
import Recharge from '@/views/Recharge.vue'
import PaymentSuccess from '@/views/PaymentSuccess.vue'
import PrivacyPolicy from '@/views/PrivacyPolicy.vue'
import TermsOfService from '@/views/TermsOfService.vue'
import RefundPolicy from '@/views/RefundPolicy.vue'
import OrderHistory from '@/views/OrderHistory.vue'
import FAQ from '@/views/FAQ.vue'

const routes = [
  {
    path: '/login',
    name: 'login',
    component: LoginView
  },
  {
    path: '/auth/email/verify',
    name: 'email-verify',
    component: EmailVerify
  },
  {
    path: '/',
    name: 'home',
    component: HomeView
  },
  {
    path: '/audio-tts',
    name: 'audio-tts',
    component: AudioTTS
  },
  {
    path: '/my-voice-models',
    name: 'my-voice-models',
    component: MyVoiceModels
  },
  {
    path: '/explore',
    name: 'model-plaza',
    component: ModelPlaza
  },
  {
    path: '/tasks',
    name: 'tasks',
    component: TaskManager
  },
  {
    path: '/user-profile',
    name: 'user-profile',
    component: UserProfile
  },
  {
    path: '/orders',
    name: 'orders',
    component: OrderHistory
  },
  {
    path: '/voice-model/use/:id',
    name: 'voice-model-use',
    component: VoiceModelUse
  },
  {
    path: '/voice-model/edit/:id',
    name: 'voice-model-edit',
    component: VoiceModelEdit
  },
  {
    path: '/recharge',
    name: 'recharge',
    component: Recharge
  },
  {
    path: '/payment/success',
    name: 'payment-success',
    component: PaymentSuccess
  },
  {
    path: '/privacy-policy',
    name: 'privacy-policy',
    component: PrivacyPolicy
  },
  {
    path: '/terms-of-service',
    name: 'terms-of-service',
    component: TermsOfService
  },
  {
    path: '/refund-policy',
    name: 'refund-policy',
    component: RefundPolicy
  },
  {
    path: '/faq',
    name: 'faq',
    component: FAQ
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes,
  scrollBehavior(to, from, savedPosition) {
    if (savedPosition) {
      return savedPosition
    } else {
      return { top: 0 }
    }
  }
})

export default router
