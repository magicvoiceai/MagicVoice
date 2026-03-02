<template>
  <div class="voice-model-use-page">
    <div class="use-container" v-loading="loading">
      <template v-if="model">
        <!-- 头部模型卡片 -->
        <el-card class="model-header-card" shadow="never">
          <template #header>
            <div class="card-header">
              <span>{{ t('myVoiceModels.voiceGenerator') }}</span>
            </div>
          </template>
          <div class="model-header-content">
            <div class="model-icon-wrapper">
              <div class="model-icon">
                <img v-if="coverUrl" :src="coverUrl" class="model-cover-img" @error="(e) => e.target.style.display='none'" />
                <el-icon v-else :size="40"><mic /></el-icon>
              </div>
            </div>
            <div class="model-main-info">
              <div class="title-row">
                <el-tag size="small" effect="dark" type="info" class="lang-tag">
                  {{ t(`audioTTS.language.${(model.language || 'chinese').toLowerCase()}`) }}
                </el-tag>
                <h2 class="model-name">{{ model.modelName }}</h2>
              </div>
              <p class="model-desc">{{ model.modelDesc || t('myVoiceModels.tempModel') }}</p>
              
              <div class="tag-row">
                <el-button 
                  v-if="model.sourceType === 'CLONE'"
                  size="small" 
                  round 
                  class="tag-btn active"
                  @click="togglePlay"
                >
                  <el-icon v-if="isPlaying"><video-pause /></el-icon>
                  <el-icon v-else><video-play /></el-icon>
                  {{ t('myVoiceModels.originalVoice') }}
                </el-button>
                <el-button 
                  v-for="tag in modelTags" 
                  :key="tag"
                  size="small" 
                  round 
                  class="tag-btn"
                >
                  {{ tag }}
                </el-button>
              </div>

              <div class="meta-row">
                <span class="meta-item">
                  <img v-if="model.authorAvatar" :src="model.authorAvatar" class="author-avatar" />
                  <el-icon v-else><user /></el-icon>
                  {{ model.authorName || t('myVoiceModels.unknownUser') }}
                </span>
                <span class="meta-item">
                  <el-icon><link /></el-icon>
                  {{ t('myVoiceModels.usageCountFormat', { count: model.useCount || 0 }) }}
                </span>
                <span class="meta-item">
                  <el-icon><calendar /></el-icon>
                  {{ formatDate(model.createdAt) }}
                </span>
              </div>
            </div>
          </div>
        </el-card>

        <!-- 输入区域 -->
        <div class="input-section">
          <el-input
            v-model="targetText"
            type="textarea"
            :rows="8"
            :maxlength="maxTextLength"
            :placeholder="t('myVoiceModels.enterPlaceholder')"
            resize="none"
            class="target-text-input"
          />
          <div class="char-count">{{ targetText.length }}/{{ maxTextLength }}</div>
          
          <div class="credits-hint" v-if="targetText">
            <el-icon><coin /></el-icon>
            {{ t('userProfile.points.estimated') }}: {{ Math.ceil(targetText.length / 5) }} {{ t('userProfile.points.unit') }}
          </div>
        </div>

        <!-- 底部操作栏 -->
        <div class="bottom-bar">
          <div class="limit-info">
            {{ t('myVoiceModels.limitInfo').replace(/1000/g, maxTextLength) }}
          </div>
        </div>

        <el-button 
          type="primary" 
          class="generate-btn" 
          :loading="generating" 
          @click="handleGenerate"
          :disabled="!targetText.trim()"
        >
          <el-icon><magic-stick /></el-icon>
          {{ generating ? t('audioTTS.polling.generating') : t('myVoiceModels.generateSpeech') }}
        </el-button>

        <!-- 生成结果展示 -->
        <div v-if="generatedAudioUrl" class="result-section">
          <div class="result-header">
            <h4>{{ t('audioTTS.voiceCloning.generateSuccess') }}</h4>
            <div class="result-actions">
               <a :href="generatedAudioUrl" download="generated_audio.wav" class="download-link">
                 <el-icon><download /></el-icon>
               </a>
            </div>
          </div>
          <audio controls :src="generatedAudioUrl" class="audio-player"></audio>
        </div>
      </template>
      <el-empty v-else-if="!loading" :description="t('myVoiceModels.noModels')" />
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, onUnmounted, watch, computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useI18n } from 'vue-i18n'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Mic, VideoPlay, VideoPause, User, Link, Calendar, MagicStick, Download, Coin } from '@element-plus/icons-vue'
import { getVoiceModelDetail, voiceClone, voiceDesign, getVoiceModelCoverUrl, getVoiceModelAudioUrl, voiceModelGenerate } from '@/api/voice'
import { getAssetUrl } from '@/api/file'
import { useTaskPolling } from '@/composables/useTaskPolling'
import { useAuthStore } from '@/stores/auth'
import { getUserCredits } from '@/api/user'

const route = useRoute()
const router = useRouter()
const { t, locale } = useI18n()
const { isPolling, result: taskResult, error: taskError, startPolling } = useTaskPolling()
const authStore = useAuthStore()

const loading = ref(true)
const model = ref(null)
const targetText = ref('')
const generating = ref(false)
const generatedAudioUrl = ref(null)
const isPlaying = ref(false)
const audioPlayer = ref(null)
const userCredits = ref(0)
const refreshingCredits = ref(false)

const maxTextLength = computed(() => {
  return Number(authStore.user?.userLevel) === 1 ? 1000 : 200
})

const modelTags = computed(() => {
  if (!model.value || !model.value.tags) return []
  return model.value.tags.split(',').filter(Boolean)
})

const coverUrl = computed(() => {
  if (!model.value) return ''
  return `${getVoiceModelCoverUrl(model.value.id)}?t=${new Date(model.value.updatedAt || Date.now()).getTime()}`
})

const fetchModelDetail = async () => {
  loading.value = true
  try {
    const id = route.params.id
    const res = await getVoiceModelDetail(id)
    model.value = res.data || res
  } catch (error) {
    console.error('Failed to fetch model detail:', error)
    ElMessage.error(t('myVoiceModels.fetchFailed'))
  } finally {
    loading.value = false
  }
}

// 获取用户信用点
const fetchUserCredits = async () => {
  if (!authStore.isLoggedIn) return
  
  refreshingCredits.value = true
  try {
    const res = await getUserCredits()
    if (res && res.credits) {
      userCredits.value = res.credits || 0
    }
  } catch (error) {
    console.error('Failed to fetch credits:', error)
  } finally {
    refreshingCredits.value = false
  }
}

// 检查信用点是否足够
const checkCredits = async (required) => {
  await fetchUserCredits()
  
  if (userCredits.value < required) {
    ElMessageBox.alert(
      t('userProfile.points.insufficient', { required, current: userCredits.value }),
      t('common.tips'),
      {
        confirmButtonText: t('common.confirm'),
        type: 'warning'
      }
    )
    return false
  }
  return true
}

const formatDate = (dateString) => {
  if (!dateString) return ''
  const date = new Date(dateString)
  return new Intl.DateTimeFormat(locale.value === 'zh' ? 'zh-CN' : 'en-US', {
    year: 'numeric',
    month: 'long',
    day: 'numeric'
  }).format(date)
}

const togglePlay = () => {
  if (isPlaying.value) {
    stopAudio()
  } else {
    if (!model.value) return
    const previewUrl = getVoiceModelAudioUrl(model.value.id)
    stopAudio()
    
    const audio = new Audio(previewUrl)
    audio.onended = () => {
      isPlaying.value = false
    }
    audio.onerror = () => {
      ElMessage.error(t('myVoiceModels.playError'))
      isPlaying.value = false
    }
    
    audio.play()
    audioPlayer.value = audio
    isPlaying.value = true
  }
}

const stopAudio = () => {
  if (audioPlayer.value) {
    audioPlayer.value.pause()
    audioPlayer.value = null
  }
  isPlaying.value = false
}

const handleGenerate = async () => {
  if (!authStore.isLoggedIn) {
    ElMessageBox.confirm(
      t('common.loginRequired'),
      t('common.tips'),
      {
        confirmButtonText: t('nav.login'),
        cancelButtonText: t('common.cancel'),
        type: 'warning',
      }
    )
    .then(() => {
      router.push({ name: 'login', query: { redirect: route.fullPath } })
    })
    .catch(() => {})
    return
  }

  if (!targetText.value.trim()) return

  // 检查信用点
  const creditsNeeded = Math.ceil(targetText.value.length / 5)
  const hasEnoughCredits = await checkCredits(creditsNeeded)
  if (!hasEnoughCredits) return
  
  generating.value = true
  generatedAudioUrl.value = null
  
  try {
    const res = await voiceModelGenerate({
      modelId: model.value.id,
      targetText: targetText.value,
      language: model.value.language || 'Chinese'
    })
    
    const taskId = res?.data || res
    
    // 如果返回了 taskId，开始轮询
    if (taskId) {
      startPolling(taskId)
      ElMessage.success(t('audioTTS.voiceDesign.taskSubmitted'))
    } else {
      throw new Error('No task ID returned')
    }
  } catch (error) {
    console.error('Generate failed:', error)
    if (error.response && error.response.status === 403) {
      ElMessage.error(t('myVoiceModels.noPermission') || 'No permission to use this model')
    } else if (error.message && error.message.includes('unfinished task')) {
      ElMessage.error(t('userProfile.points.activeTaskExists'))
    } else {
      ElMessage.error(t('audioTTS.voiceDesign.submitFailed'))
    }
    generating.value = false
  }
}

// 监听任务结果
watch(taskResult, (newResult) => {
  if (newResult && newResult.status === 'COMPLETED') {
    if (newResult.resultAssetId) {
      generatedAudioUrl.value = getAssetUrl(newResult.resultAssetId)
      ElMessage.success(t('audioTTS.voiceCloning.generateSuccess'))
    }
    generating.value = false
  }
})

watch(taskError, (newError) => {
  if (newError) {
    ElMessage.error(newError)
    generating.value = false
  }
})

watch(isPolling, (val) => {
  generating.value = val
})

onMounted(() => {
  fetchModelDetail()
  fetchUserCredits()
})

onUnmounted(() => {
  stopAudio()
})
</script>

<style scoped>
.voice-model-use-page {
  padding: 40px 20px;
  background-color: #fff;
  min-height: calc(100vh - 64px);
}

.use-container {
  max-width: 900px;
  margin: 0 auto;
}

.model-header-card {
  border-radius: 16px;
  border: 1px solid #f0f0f0;
  background-color: #fff;
  margin-bottom: 30px;
  box-shadow: 0 4px 20px rgba(0,0,0,0.03);
}

.model-header-content {
  display: flex;
  gap: 24px;
  padding: 10px;
}

.model-icon-wrapper {
  flex-shrink: 0;
}

.model-icon {
  width: 130px;
  height: 130px;
  background-color: #f8f9fa;
  border-radius: 20px;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #666;
  border: 1px solid #eee;
  overflow: hidden;
}

.model-cover-img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.model-main-info {
  flex: 1;
}

.title-row {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-bottom: 8px;
}

.lang-tag {
  background-color: #fff;
  color: #888;
  border: 1px solid #eee;
  font-weight: 500;
}

.model-name {
  margin: 0;
  font-size: 24px;
  font-weight: 700;
  color: #2c3e50;
}

.model-desc {
  margin: 0 0 16px 0;
  color: #666;
  font-size: 14px;
}

.tag-row {
  display: flex;
  gap: 8px;
  margin-bottom: 20px;
}

.tag-btn {
  border: 1px solid #eee;
  color: #666;
  font-weight: 500;
  font-size: 14px;
  background: transparent;
}

.tag-btn.active {
  background-color: #1a1a1a;
  color: #fff;
  border-color: #1a1a1a;
}

.meta-row {
  display: flex;
  gap: 20px;
  color: #888;
  font-size: 13px;
}

.meta-item {
  display: flex;
  align-items: center;
  gap: 6px;
}

.author-avatar {
  width: 16px;
  height: 16px;
  border-radius: 50%;
  object-fit: cover;
}

.input-section {
  position: relative;
  margin-bottom: 12px;
}

.target-text-input :deep(.el-textarea__inner) {
  border-radius: 12px;
  padding: 20px;
  font-size: 16px;
  border: 1px solid #e0e0e0;
  transition: all 0.3s;
}

.target-text-input :deep(.el-textarea__inner:focus) {
  border-color: #000;
  box-shadow: 0 0 0 2px rgba(0,0,0,0.05);
}

.char-count {
  position: absolute;
  bottom: 15px;
  right: 20px;
  color: #999;
  font-size: 12px;
}

.credits-hint {
  margin-top: 8px;
  font-size: 13px;
  color: #e6a23c;
  display: flex;
  align-items: center;
  gap: 4px;
}

.bottom-bar {
  background-color: #f8f9fa;
  border-radius: 12px;
  padding: 12px 20px;
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 24px;
}

.limit-info {
  font-size: 13px;
  color: #666;
}


.generate-btn {
  width: 100%;
  height: 56px;
  border-radius: 28px;
  font-size: 18px;
  font-weight: 600;
  background-color: #ced4da;
  border-color: #ced4da;
  color: #6c757d;
}

.generate-btn.el-button--primary:not(.is-disabled) {
  background-color: #000;
  border-color: #000;
  color: #fff;
}

.result-section {
  margin-top: 30px;
  padding: 24px;
  background-color: #f8f9fa;
  border-radius: 16px;
  border: 1px solid #eee;
}

.result-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 16px;
}

.result-header h4 {
  margin: 0;
  color: #2ecc71;
}

.audio-player {
  width: 100%;
}

.card-header {
  font-weight: 600;
  font-size: 16px;
}

@media (max-width: 768px) {
  .voice-model-use-page {
    padding: 15px 10px;
  }

  .model-header-card {
    margin-bottom: 20px;
  }

  .model-header-content {
    flex-direction: column;
    align-items: center;
    text-align: center;
    gap: 16px;
    padding: 5px;
  }

  .model-icon {
    width: 100px;
    height: 100px;
    border-radius: 16px;
  }

  .model-name {
    font-size: 20px;
  }

  .title-row {
    flex-direction: column;
    gap: 8px;
  }

  .tag-row {
    justify-content: center;
    flex-wrap: wrap;
    margin-bottom: 16px;
  }

  .meta-row {
    justify-content: center;
    flex-wrap: wrap;
    gap: 12px;
  }

  .target-text-input :deep(.el-textarea__inner) {
    padding: 15px;
    font-size: 14px;
  }

  .bottom-bar {
    flex-direction: column;
    gap: 8px;
    text-align: center;
    padding: 10px;
    margin-bottom: 16px;
  }

  .generate-btn {
    height: 48px;
    font-size: 16px;
  }

  .result-section {
    margin-top: 20px;
    padding: 16px;
  }
}
</style>
