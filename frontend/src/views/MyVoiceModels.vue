<template>
  <div class="my-voice-models-page">
    <div class="page-header">
      <div class="header-left">
        <h2>{{ t('myVoiceModels.title') }}</h2>
        <p class="subtitle">{{ t('myVoiceModels.subtitle') }}</p>
      </div>
      <div class="header-right">
        <el-button type="primary" class="create-model-btn" @click="goToCreate">
          <el-icon><plus /></el-icon>
          {{ t('myVoiceModels.createModel') }}
        </el-button>
      </div>
    </div>

    <div class="models-content" v-loading="loading">
      <el-tabs v-model="activeTab" class="model-tabs">
        <el-tab-pane :label="t('myVoiceModels.all')" name="all" />
        <el-tab-pane :label="t('myVoiceModels.public')" name="public" />
        <el-tab-pane :label="t('myVoiceModels.private')" name="private" />
      </el-tabs>

      <el-empty v-if="models.length === 0 && !loading" :description="t('myVoiceModels.noModels')" />
      
      <div v-else class="content-wrapper">
        <div class="models-grid">
          <div v-for="model in models" :key="model.id" class="model-card">
            <!-- 第一行：头像 + 标题 + 操作按钮 -->
            <div class="model-header-row">
              <div class="model-header-left">
                <!-- 头像 -->
                <div class="model-avatar">
                  <div class="waveform"></div>
                  <el-image 
                    v-if="model.coverFilePath || model.coverUrl" 
                    :src="getModelCover(model)" 
                    class="cover-img"
                    :preview-src-list="[getModelCover(model)]"
                    preview-teleported
                    fit="cover"
                    @click.stop
                  />
                  <el-icon v-else :size="20"><mic /></el-icon>
                </div>
              
                <!-- 标题和可见性 -->
                <h3 class="model-name">{{ model.modelName }}</h3>
                <el-tag 
                  size="small" 
                  :type="Number(model.isPublic) === 1 ? 'success' : 'info'" 
                  effect="plain" 
                  class="visibility-tag"
                >
                  {{ Number(model.isPublic) === 1 ? t('myVoiceModels.public') : t('myVoiceModels.private') }}
                </el-tag>
                <el-tag 
                  v-if="model.sourceType"
                  size="small" 
                  :type="getSourceTagType(model.sourceType)" 
                  effect="plain" 
                  class="source-tag"
                >
                  {{ t(`myVoiceModels.source${model.sourceType}`) }}
                </el-tag>
              </div>

              <div class="model-header-right">
                <!-- 播放/查看按钮 -->
                <template v-if="model.sourceType === 'CLONE'">
                  <el-button 
                    circle 
                    class="play-btn"
                    :class="{ 'is-playing': currentPlayingId === model.id }"
                    @click="togglePlay(model)"
                  >
                    <el-icon v-if="currentPlayingId === model.id"><video-pause /></el-icon>
                    <el-icon v-else><video-play /></el-icon>
                  </el-button>
                </template>
                <template v-else>
                  <el-button 
                    circle 
                    class="play-btn"
                    @click="handleViewDescription(model)"
                  >
                    <el-icon><notebook /></el-icon>
                  </el-button>
                </template>

                <!-- 使用按钮 -->
                <el-button 
                  type="primary"
                  class="use-voice-btn"
                  @click="handleUse(model)"
                >
                  {{ t('myVoiceModels.use') }}
                </el-button>
              </div>
            </div>

            <!-- 第二行：描述 -->
            <div class="model-desc-row">
              <p class="model-desc">{{ model.modelDesc || 'temp model' }}</p>
            </div>

            <!-- 第三行：语言与标签 -->
            <div class="model-tags-row">
              <span class="lang-tag-label">{{ model.language || 'Chinese' }}</span>
              <div class="model-tags" v-if="model.tags">
                <span 
                  v-for="tag in model.tags.split(',').filter(Boolean)" 
                  :key="tag" 
                  class="model-tag"
                >
                  {{ tag }}
                </span>
              </div>
            </div>

            <div class="model-card-divider"></div>

            <!-- 底部元数据与小操作 -->
            <div class="model-card-footer">
              <div class="footer-meta">
                <div class="user-avatar" v-if="!model.authorAvatar">
                  {{ (model.authorName || 'U').charAt(0).toUpperCase() }}
                </div>
                <img v-else :src="model.authorAvatar" class="user-avatar-img" :alt="model.authorName">
                <span class="meta-text">
                  <span class="author-name-mobile-hide">{{ model.authorName || 'Unknown' }} · </span>
                  {{ model.useCount || 0 }} {{ t('myVoiceModels.usageCount') }} · 
                  {{ formatDateTime(model.createdAt) }}
                </span>
              </div>
              
              <div class="footer-actions">
                <el-button circle text class="icon-action-btn" @click="handleEdit(model)">
                  <el-icon><edit /></el-icon>
                </el-button>
                <el-button circle text class="icon-action-btn" @click="handleDelete(model)">
                  <el-icon><delete /></el-icon>
                </el-button>
              </div>
            </div>
          </div>
        </div>

        <!-- 分页 -->
        <div class="pagination-container" v-if="total > 0">
          <el-pagination
            v-model:current-page="currentPage"
            v-model:page-size="pageSize"
            :page-sizes="[10, 20, 50]"
            :total="total"
            layout="total, sizes, prev, pager, next"
            @current-change="handlePageChange"
            @size-change="handleSizeChange"
          />
        </div>
      </div>
    </div>

    <!-- 音色描述弹窗 -->
    <el-dialog
      v-model="descriptionDialogVisible"
      :title="t('myVoiceModels.voiceDescription')"
      width="400px"
      append-to-body
    >
      <div class="description-content">
        {{ currentDescription }}
      </div>
      <template #footer>
        <el-button @click="descriptionDialogVisible = false">{{ t('common.confirm') }}</el-button>
      </template>    
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, watch, onMounted, onUnmounted } from 'vue'
import { useI18n } from 'vue-i18n'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Mic, VideoPlay, VideoPause, Delete, Notebook, Edit, Plus } from '@element-plus/icons-vue'
import { getVoiceModels, deleteVoiceModel, getVoiceModelAudioUrl, getVoiceModelCoverUrl } from '@/api/voice'

const { t } = useI18n()
const router = useRouter()

const loading = ref(false)
const models = ref([])
const total = ref(0)
const currentPage = ref(1)
const pageSize = ref(10)
const currentPlayingId = ref(null)
const audioPlayer = ref(null)
const activeTab = ref('all')

// 描述查看相关
const descriptionDialogVisible = ref(false)
const currentDescription = ref('')

// 监听 Tab 切换
watch(activeTab, () => {
  currentPage.value = 1
  fetchModels()
})

const fetchModels = async () => {
  loading.value = true
  try {
    const params = {
      page: currentPage.value,
      size: pageSize.value
    }

    if (activeTab.value === 'public') {
      params.isPublic = true
    } else if (activeTab.value === 'private') {
      params.isPublic = false
    }

    const res = await getVoiceModels(params)
    
    const rawData = res.data || res
    let list = []
    let totalCount = 0

    if (rawData) {
      if (rawData.items && Array.isArray(rawData.items)) {
        list = rawData.items
        totalCount = rawData.total || list.length
      } else if (rawData.list && Array.isArray(rawData.list)) {
        list = rawData.list
        totalCount = rawData.total || list.length
      } else if (Array.isArray(rawData)) {
        list = rawData
        totalCount = list.length
      } else if (rawData.data && rawData.data.items) {
        list = rawData.data.items
        totalCount = rawData.data.total || list.length
      }
    }

    models.value = list
    total.value = totalCount
  } catch (error) {
    console.error('Failed to fetch voice models:', error)
    ElMessage.error(t('myVoiceModels.fetchFailed'))
  } finally {
    loading.value = false
  }
}

const handlePageChange = (page) => {
  currentPage.value = page
  fetchModels()
}

const handleSizeChange = (size) => {
  pageSize.value = size
  currentPage.value = 1
  fetchModels()
}

const formatDate = (dateString) => {
  if (!dateString) return ''
  const date = new Date(dateString)
  return date.toLocaleDateString()
}

const formatDateTime = (dateString) => {
  if (!dateString) return ''
  // 如果日期字符串不包含时区信息，则追加 Z 以作为 UTC 处理
  let dateStr = dateString
  if (typeof dateString === 'string' && !/Z|[+-]\d{2}:?\d{2}$/.test(dateString)) {
    dateStr = dateString.includes('T') ? dateString + 'Z' : dateString.replace(' ', 'T') + 'Z'
  }
  const date = new Date(dateStr)
  // 使用本地时区格式化
  return date.toLocaleString(undefined, {
    year: 'numeric',
    month: '2-digit',
    day: '2-digit',
    hour: '2-digit',
    minute: '2-digit',
    hour12: false
  })
}

const handleEdit = (model) => {
  router.push({ name: 'voice-model-edit', params: { id: model.id } })
}

const handleViewDescription = (model) => {
  currentDescription.value = model.designRef || ''
  descriptionDialogVisible.value = true
}

const togglePlay = (model) => {
  if (currentPlayingId.value === model.id) {
    stopAudio()
  } else {
    const previewUrl = getVoiceModelAudioUrl(model.id)
    stopAudio()
    
    const audio = new Audio(previewUrl)
    audio.onended = () => {
      currentPlayingId.value = null
    }
    audio.onerror = () => {
      ElMessage.error(t('myVoiceModels.playError'))
      currentPlayingId.value = null
    }
    
    audio.play()
    audioPlayer.value = audio
    currentPlayingId.value = model.id
  }
}

const stopAudio = () => {
  if (audioPlayer.value) {
    audioPlayer.value.pause()
    audioPlayer.value = null
  }
  currentPlayingId.value = null
}

const handleUse = (model) => {
  router.push({ name: 'voice-model-use', params: { id: model.id } })
}

const getModelCover = (model) => {
  if (model.coverFilePath || model.coverUrl) {
    return `${getVoiceModelCoverUrl(model.id)}?t=${new Date(model.updatedAt || model.createdAt).getTime()}`
  }
  return ''
}

const getSourceTagType = (type) => {
  if (type === 'CLONE') return 'primary'
  if (type === 'DESIGN') return 'warning'
  return 'info'
}

const goToCreate = () => {
  router.push('/audio-tts')
}

const handleDelete = async (model) => {
  try {
    await ElMessageBox.confirm(
      t('myVoiceModels.deleteConfirm'),
      t('common.warning'),
      {
        confirmButtonText: t('common.confirm'),
        cancelButtonText: t('common.cancel'),
        type: 'warning',
      }
    )
    
    await deleteVoiceModel(model.id)
    ElMessage.success(t('common.deleteSuccess'))
    
    if (models.value.length === 1 && currentPage.value > 1) {
      currentPage.value--
    }
    fetchModels()
    
  } catch (error) {
    if (error !== 'cancel') {
      console.error('Failed to delete model:', error)
      ElMessage.error(t('common.deleteFailed') || 'Delete failed')
    }
  }
}

onMounted(() => {
  fetchModels()
})

onUnmounted(() => {
  stopAudio()
})
</script>

<style scoped>
.my-voice-models-page {
  padding: 20px;
  max-width: 1200px;
  margin: 0 auto;
  min-height: calc(100vh - 240px);
  display: flex;
  flex-direction: column;
}

.page-header {
  margin-bottom: 30px;
  flex-shrink: 0;
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
}

.page-header h2 {
  font-size: 24px;
  font-weight: 600;
  margin-bottom: 8px;
}

.subtitle {
  color: #666;
  font-size: 14px;
}

.create-model-btn {
  background-color: #000;
  border-color: #000;
  font-weight: 600;
  height: 40px;
  padding: 0 20px;
}

.create-model-btn:hover {
  background-color: #333;
  border-color: #333;
}

.models-content {
  flex: 1;
  display: flex;
  flex-direction: column;
}

.content-wrapper {
  flex: 1;
  display: flex;
  flex-direction: column;
}

.models-grid {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 20px;
  margin-bottom: 30px;
  margin-top: 10px;
  align-items: start;
}

.model-tabs {
  margin-bottom: 10px;
}

.model-tabs :deep(.el-tabs__nav-wrap::after) {
  height: 1px;
  background-color: #f0f0f0;
}

.model-tabs :deep(.el-tabs__active-bar) {
  background-color: #000;
}

.model-tabs :deep(.el-tabs__item.is-active) {
  color: #000;
  font-weight: 700;
}

.model-tabs :deep(.el-tabs__item:hover) {
  color: #333;
}

.model-card {
  background: #fff;
  border: 1px solid #f0f0f0;
  border-radius: 16px;
  padding: 24px 24px 15px 24px;
  transition: all 0.3s ease;
  box-shadow: 0 2px 12px rgba(0,0,0,0.03);
}

.model-card:hover {
  box-shadow: 0 4px 20px rgba(0,0,0,0.08);
}

.model-header-row {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 12px;
}

.model-header-left {
  display: flex;
  align-items: center;
  flex-wrap: wrap;
  gap: 8px 12px;
  min-width: 0;
  flex: 1;
}

.model-header-right {
  display: flex;
  align-items: center;
  gap: 12px;
  flex-shrink: 0;
  align-self: flex-start;
}

.model-avatar {
  width: 40px;
  height: 40px;
  background: #1a0b3d;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #fff;
  position: relative;
  overflow: hidden;
  flex-shrink: 0;
}

.cover-img {
  width: 100%;
  height: 100%;
  object-fit: cover;
  position: relative;
  z-index: 1;
}

.model-avatar .waveform {
  position: absolute;
  width: 100%;
  height: 100%;
  background: radial-gradient(circle, rgba(147, 51, 234, 0.4) 0%, transparent 70%);
  animation: pulse 2s infinite;
}

@keyframes pulse {
  0% { transform: scale(0.8); opacity: 0.5; }
  50% { transform: scale(1.2); opacity: 0.8; }
  100% { transform: scale(0.8); opacity: 0.5; }
}

.model-name {
  font-size: 20px;
  font-weight: 700;
  margin: 0;
  color: #1a1a1a;
  word-break: break-word;
  line-height: 1.2;
}

.visibility-tag {
  font-weight: 600;
  border-radius: 4px;
  flex-shrink: 0;
}

.model-desc-row {
  margin-bottom: 12px;
}

.model-desc {
  font-size: 14px;
  color: #666;
  margin: 0;
  word-break: break-word;
  line-height: 1.5;
}

.model-tags-row {
  display: flex;
  align-items: flex-start;
  gap: 8px;
  margin-bottom: 8px;
}

.lang-tag-label {
  font-size: 12px;
  color: #8c8c8c;
  background: #f5f5f5;
  padding: 2px 8px;
  border-radius: 4px;
  flex-shrink: 0;
  margin-top: 2px;
}

.model-tags {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
}

.model-tag {
  background: #f5f5f5;
  color: #666;
  padding: 2px 8px;
  border-radius: 4px;
  font-size: 12px;
  white-space: nowrap;
}

.play-btn {
  width: 32px;
  height: 32px;
  background: #f0f2f5;
  border: none;
  font-size: 16px;
  color: #1a1a1a;
}

.play-btn:hover {
  background: #e4e7ed;
  color: #000;
}

.play-btn.is-playing {
  background: #1a1a1a;
  color: #fff;
}

.use-voice-btn {
  background: #1a1a1a;
  border-color: #1a1a1a;
  color: #fff;
  height: 30px;
  padding: 0 10px;
  font-size: 12px;
  font-weight: 600;
  border-radius: 10px;
}

.use-voice-btn:hover {
  background: #333;
  border-color: #333;
}

.model-card-divider {
  height: 1px;
  background: #f0f0f0;
  margin: 10px 0;
}

.model-card-footer {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.footer-meta {
  display: flex;
  align-items: center;
  gap: 10px;
}

.user-avatar {
  width: 24px;
  height: 24px;
  background: #ff4d94;
  border-radius: 50%;
  color: #fff;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 12px;
  font-weight: bold;
  text-transform: uppercase;
}

.user-avatar-img {
  width: 24px;
  height: 24px;
  border-radius: 50%;
  object-fit: cover;
}

.meta-text {
  font-size: 12px;
  color: #8c8c8c;
}

.footer-actions {
  display: flex;
  gap: 4px;
}

.icon-action-btn {
  color: #8c8c8c;
  font-size: 18px;
}

.icon-action-btn:hover {
  background: #f5f5f5;
  color: #1a1a1a;
}

.icon-action-btn:hover :deep(.el-icon-delete) {
  color: #f56c6c;
}

.pagination-container {
  margin-top: auto;
  padding: 30px 0 20px;
  display: flex;
  justify-content: center;
  background: #fff;
}

.description-content {
  line-height: 1.6;
  white-space: pre-wrap;
  color: #333;
}

@media (max-width: 1024px) {
  .models-grid {
    grid-template-columns: 1fr;
  }
}

@media (max-width: 640px) {
  .my-voice-models-page {
    padding: 12px;
  }
  
  .page-header {
    flex-direction: column;
    gap: 16px;
    margin-bottom: 20px;
  }
  .header-right {
    width: 100%;
  }
  .create-model-btn {
    width: 100%;
  }

  .models-grid {
    gap: 12px;
  }

  /* 移动端隐藏头像和作者名 */
  .user-avatar,
  .user-avatar-img,
  .author-name-mobile-hide {
    display: none;
  }

  /* 调整卡片 padding */
  .model-card {
    padding: 16px 12px 12px 12px;
  }

  .model-name {
    font-size: 18px;
  }

  .model-avatar {
    width: 32px;
    height: 32px;
  }
  
  .meta-text {
    font-size: 10px;
  }
}
</style>
