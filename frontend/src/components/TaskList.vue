<template>
  <div class="task-list">
    <!-- 空状态 -->
    <el-empty
      v-if="tasks.length === 0"
      :description="t('taskManager.empty')"
    />

    <!-- 任务列表 -->
    <div v-else class="task-cards">
      <el-card
        v-for="task in tasks"
        :key="task.id"
        class="task-card"
        :class="`status-${task.status.toLowerCase()}`"
        shadow="hover"
      >
        <div class="task-header">
          <div class="task-type">
            <template v-if="task.taskType === 'model-generate' && getModelGenerateParams(task.requestParams).modelId">
              <el-tag 
                :type="getTaskTypeColor(task.taskType)" 
                size="small"
                class="clickable-tag"
                @click="router.push({ name: 'voice-model-use', params: { id: getModelGenerateParams(task.requestParams).modelId } })"
              >
                {{ getTaskTypeName(task.taskType) }}
                <!-- <el-icon class="el-icon--right"><right /></el-icon> -->
              </el-tag>
            </template>
            <el-tag v-else :type="getTaskTypeColor(task.taskType)" size="small">
              {{ getTaskTypeName(task.taskType) }}
            </el-tag>
          </div>
          <div class="task-status">
            <el-tag :type="getStatusColor(task.status)" effect="dark" size="small">
              {{ getStatusName(task.status) }}
            </el-tag>
          </div>
        </div>

        <div class="task-body">
          <!-- 声音变换预听 -->
          <div v-if="task.taskType === 'voice-convert' && task.requestParams" class="voice-convert-audios">
            <template v-for="(urls, idx) in [getVoiceConvertParams(task.requestParams)]" :key="idx">
              <div v-if="urls.sourceAudio" class="audio-item mb-2">
                <span class="label">{{ t('audioTTS.voiceConvert.sourceAudio') }}:</span>
                <div v-if="!loadedAudios[`${task.id}_source`]" class="play-placeholder">
                  <el-button size="small" @click="loadAndPlay(`${task.id}_source`, urls.sourceAudio)">
                    <el-icon><video-play /></el-icon>
                    {{ t('audioTTS.preview') }}
                  </el-button>
                </div>
                <audio 
                  v-else
                  :ref="el => audioRefs[`${task.id}_source`] = el"
                  controls 
                  :src="loadedAudios[`${task.id}_source`]" 
                  class="audio-player small"
                  @play="handleAudioPlay($event)"
                ></audio>
              </div>
              <div v-if="urls.targetAudio" class="audio-item">
                <span class="label">{{ t('audioTTS.voiceConvert.targetAudio') }}:</span>
                <div v-if="!loadedAudios[`${task.id}_target`]" class="play-placeholder">
                  <el-button size="small" @click="loadAndPlay(`${task.id}_target`, urls.targetAudio)">
                    <el-icon><video-play /></el-icon>
                    {{ t('audioTTS.preview') }}
                  </el-button>
                </div>
                <audio 
                  v-else
                  :ref="el => audioRefs[`${task.id}_target`] = el"
                  controls 
                  :src="loadedAudios[`${task.id}_target`]" 
                  class="audio-player small"
                  @play="handleAudioPlay($event)"
                ></audio>
              </div>
            </template>
          </div>

          <!-- 音色克隆预听 -->
          <div v-if="task.taskType === 'voice-clone' && task.requestParams" class="voice-convert-audios">
            <template v-for="(urls, idx) in [getVoiceCloneParams(task.requestParams)]" :key="idx">
              <div v-if="urls.refAudio" class="audio-item">
                <span class="label">{{ t('audioTTS.voiceCloning.refAudio') }}:</span>
                <div v-if="!loadedAudios[`${task.id}_ref`]" class="play-placeholder">
                  <el-button size="small" @click="loadAndPlay(`${task.id}_ref`, urls.refAudio)">
                    <el-icon><video-play /></el-icon>
                    {{ t('audioTTS.preview') }}
                  </el-button>
                </div>
                <audio 
                  v-else
                  :ref="el => audioRefs[`${task.id}_ref`] = el"
                  controls 
                  :src="loadedAudios[`${task.id}_ref`]" 
                  class="audio-player small"
                  @play="handleAudioPlay($event)"
                ></audio>
              </div>
            </template>
          </div>

          <!-- 模型生成预听 (针对克隆来源) -->
          <div v-if="task.taskType === 'model-generate' && task.requestParams" class="voice-convert-audios" v-show="getModelGenerateParams(task.requestParams).sourceType === 'CLONE' && getModelGenerateParams(task.requestParams).refAudio">
            <template v-for="(params, idx) in [getModelGenerateParams(task.requestParams)]" :key="idx">
              <div v-if="params.refAudio" class="audio-item">
                <span class="label">{{ t('audioTTS.voiceCloning.refAudio') }}:</span>
                <div v-if="!loadedAudios[`${task.id}_ref`]" class="play-placeholder">
                  <el-button size="small" @click="loadAndPlay(`${task.id}_ref`, params.refAudio)">
                    <el-icon><video-play /></el-icon>
                    {{ t('audioTTS.preview') }}
                  </el-button>
                </div>
                <audio 
                  v-else
                  :ref="el => audioRefs[`${task.id}_ref`] = el"
                  controls 
                  :src="loadedAudios[`${task.id}_ref`]" 
                  class="audio-player small"
                  @play="handleAudioPlay($event)"
                ></audio>
              </div>
            </template>
          </div>

          <!-- 参数展示 -->
          <div v-if="task.requestParams">
            <!-- 音色设计 -->
            <template v-if="task.taskType === 'voice-design'">
              <div class="task-item params vertical">
                <span class="label">{{ t('audioTTS.voiceDesign.voiceDesc') }}:</span>
                <div class="text-content-box" @click="showFullText(t('audioTTS.voiceDesign.voiceDesc'), getTaskParams(task).voice_description)">{{ getTaskParams(task).voice_description || '-' }}</div>
              </div>
              <div class="task-item params vertical">
                <span class="label">{{ t('audioTTS.voiceCloning.targetText') }}:</span>
                <div class="text-content-box" @click="showFullText(t('audioTTS.voiceCloning.targetText'), getTaskParams(task).text)">{{ getTaskParams(task).text || '-' }}</div>
              </div>
            </template>

            <!-- 音色克隆 -->
            <template v-else-if="task.taskType === 'voice-clone'">
              <div class="task-item params vertical mt-2">
                <span class="label">{{ t('audioTTS.voiceCloning.targetText') }}:</span>
                <div class="text-content-box" @click="showFullText(t('audioTTS.voiceCloning.targetText'), getTaskParams(task).target_text)">{{ getTaskParams(task).target_text || '-' }}</div>
              </div>
            </template>

            <!-- 模型生成 -->
            <template v-else-if="task.taskType === 'model-generate'">
              <div class="task-item params vertical" :class="{ 'mt-2': getModelGenerateParams(task.requestParams).sourceType === 'CLONE' }">
                <span class="label">{{ t('audioTTS.voiceCloning.targetText') }}:</span>
                <div class="text-content-box" @click="showFullText(t('audioTTS.voiceCloning.targetText'), getModelGenerateParams(task.requestParams).targetText)">{{ getModelGenerateParams(task.requestParams).targetText || '-' }}</div>
              </div>
            </template>

            <!-- 声音变换 (无文本展示) -->
            <template v-else-if="task.taskType === 'voice-convert'"></template>

            <!-- 默认展示 -->
            <template v-else>
              <div class="task-item params vertical">
                <div class="text-content-box" @click="showFullText(t('taskManager.params'), formatParams(task.requestParams))">{{ formatParams(task.requestParams) }}</div>
              </div>
            </template>
          </div>

          <!-- 试听播放器 -->
          <div v-if="task.status === 'COMPLETED' && task.resultAssetId" class="task-audio">
            <div class="audio-label mb-2">{{ t('taskManager.generatedAudio') }}:</div>
            <!-- 加载占位按钮 -->
            <div v-if="!loadedAudios[`${task.id}_result`]" class="play-placeholder">
              <el-button @click="loadAndPlay(`${task.id}_result`, getAssetUrl(task.resultAssetId))">
                <el-icon><video-play /></el-icon>
                {{ t('audioTTS.preview') }}
              </el-button>
            </div>
            <!-- 真正的播放器 -->
            <audio 
              v-else
              :ref="el => audioRefs[`${task.id}_result`] = el"
              controls 
              :src="loadedAudios[`${task.id}_result`]" 
              class="audio-player" 
              @play="handleAudioPlay($event)"
            ></audio>
          </div>

          <div class="task-times mt-4">
            <div class="time-info-left">
              <div class="time-item">
                <span class="label">{{ t('taskManager.createdAt') }}:</span>
                <span class="value">{{ formatTime(task.createdAt) }}</span>
              </div>

              <div v-if="task.updatedAt && task.status === 'COMPLETED'" class="time-item">
                <span class="label">{{ t('taskManager.completedAt') }}:</span>
                <span class="value">{{ formatTime(task.updatedAt) }}</span>
              </div>
            </div>

            <div v-if="task.creditsUsed > 0" class="credits-info">
              <el-icon><coin /></el-icon>
              {{ t('taskManager.creditsUsed', { amount: task.creditsUsed }) }}
            </div>
          </div>
        </div>
      </el-card>
    </div>

    <!-- 全文详情弹窗 -->
    <el-dialog
      v-model="detailVisible"
      :title="detailTitle"
      width="50%"
      destroy-on-close
      class="detail-dialog"
    >
      <div class="full-text-content">
        {{ detailContent }}
      </div>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="detailVisible = false">{{ t('common.close') || '关闭' }}</el-button>
        </span>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, nextTick } from 'vue'
import { useRouter } from 'vue-router'
import { useI18n } from 'vue-i18n'
import { ElMessage } from 'element-plus'
import { VideoPlay, Coin, Right } from '@element-plus/icons-vue'
import { getAssetUrl } from '@/api/file'
import { getSourceFileUrl } from '@/api/voice'

const { t } = useI18n()
const router = useRouter()

// 详情弹窗
const detailVisible = ref(false)
const detailTitle = ref('')
const detailContent = ref('')

const showFullText = (title, text) => {
  if (!text || text === '-') return
  detailTitle.value = title
  detailContent.value = text
  detailVisible.value = true
}

const props = defineProps({
  tasks: {
    type: Array,
    default: () => []
  }
})

const emit = defineEmits(['refresh'])

// 记录已加载的音频 URL
const loadedAudios = reactive({})
const audioRefs = reactive({})

// 加载并播放逻辑
const loadAndPlay = async (key, url) => {
  loadedAudios[key] = url
  // 等待 DOM 更新后触发播放
  await nextTick()
  const audioEl = audioRefs[key]
  if (audioEl) {
    audioEl.play().catch(err => {
      console.error('Play failed:', err)
    })
  }
}

// 获取任务类型名称
const getTaskTypeName = (type) => {
  const map = {
    'voice-clone': t('taskManager.taskTypes.voiceClone'),
    'voice-design': t('taskManager.taskTypes.voiceDesign'),
    'model-generate': t('taskManager.taskTypes.modelGenerate'),
    'voice-convert': t('taskManager.taskTypes.voiceConvert')
  }
  return map[type] || type
}

// 获取任务类型颜色
const getTaskTypeColor = (type) => {
  const map = {
    'voice-clone': 'primary',
    'voice-design': 'warning',
    'model-generate': 'success',
    'voice-convert': 'danger'
  }
  return map[type] || 'info'
}

// 获取状态名称
const getStatusName = (status) => {
  if (!status) return '-'
  const s = status.toLowerCase()
  return t(`taskManager.status.${s}`)
}

// 获取状态颜色
const getStatusColor = (status) => {
  if (!status) return 'info'
  const s = status.toLowerCase()
  const map = {
    'pending': 'info',
    'running': 'primary',
    'completed': 'success',
    'failed': 'danger'
  }
  return map[s] || 'info'
}

// 格式化时间
const formatTime = (timestamp) => {
  if (!timestamp) return '-'
  // 如果日期字符串不包含时区信息，则追加 Z 以作为 UTC 处理
  let dateStr = timestamp
  if (typeof timestamp === 'string' && !/Z|[+-]\d{2}:?\d{2}$/.test(timestamp)) {
    dateStr = timestamp.includes('T') ? timestamp + 'Z' : timestamp.replace(' ', 'T') + 'Z'
  }
  const date = new Date(dateStr)
  return date.toLocaleString()
}

// 格式化请求参数中的文本
const formatParams = (paramsStr) => {
  try {
    const params = JSON.parse(paramsStr)
    return params.text || params.target_text || params.voice_description || '-'
  } catch (e) {
    return '-'
  }
}

// 获取解析后的任务参数
const getTaskParams = (task) => {
  try {
    return JSON.parse(task.requestParams) || {}
  } catch (e) {
    return {}
  }
}

// 解析声音变换参数
const getVoiceConvertParams = (paramsStr) => {
  try {
    const params = JSON.parse(paramsStr)
    // 优先使用 path，兼容旧的字段名
    const sourcePath = params.source_audio_path || params.source_audio || ''
    const targetPath = params.target_audio_path || params.target_audio || ''
    
    // 提取文件名
    const getFileName = (path) => path.split(/[/\\]/).pop()
    
    return {
      sourceAudio: sourcePath ? getSourceFileUrl(getFileName(sourcePath)) : '',
      targetAudio: targetPath ? getSourceFileUrl(getFileName(targetPath)) : ''
    }
  } catch (e) {
    return { sourceAudio: '', targetAudio: '' }
  }
}

// 解析音色克隆参数
const getVoiceCloneParams = (paramsStr) => {
  try {
    const params = JSON.parse(paramsStr)
    const refPath = params.ref_audio_path || params.ref_audio || ''
    const getFileName = (path) => path.split(/[/\\]/).pop()
    
    return {
      refAudio: refPath ? getSourceFileUrl(getFileName(refPath)) : ''
    }
  } catch (e) {
    return { refAudio: '' }
  }
}

// 解析模型生成参数
const getModelGenerateParams = (paramsStr) => {
  try {
    const params = JSON.parse(paramsStr)
    // 尝试获取 refAudio，优先使用 ref_audio_path
    const refPath = params.ref_audio_path || params.ref_audio || params.refAudio || ''
    const getFileName = (path) => path.split(/[/\\]/).pop()
    
    return {
      sourceType: params.source_type || params.sourceType || 'DESIGN', // 默认为 DESIGN
      refAudio: refPath ? getSourceFileUrl(getFileName(refPath)) : '',
      targetText: params.target_text || params.targetText || params.text || '',
      modelId: params.modelId || params.model_id || ''
    }
  } catch (e) {
    return { sourceType: 'DESIGN', refAudio: '', targetText: '', modelId: '' }
  }
}

// 处理音频播放，确保互斥
const handleAudioPlay = (event) => {
  const audios = document.querySelectorAll('audio')
  audios.forEach(audio => {
    if (audio !== event.target) {
      audio.pause()
    }
  })
}

</script>

<style scoped>
.task-list {
  min-height: 400px;
}

.task-cards {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(400px, 1fr));
  gap: 20px;
}

.task-card {
  transition: all 0.3s ease;
}

.task-card:hover {
  transform: translateY(-4px);
}

.task-card.status-running, .task-card.status-pending {
  border-top: 4px solid #409eff;
}

.task-card.status-completed {
  border-top: 4px solid #67c23a;
}

.task-card.status-failed {
  border-top: 4px solid #f56c6c;
} 

.task-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 16px;
  padding-bottom: 12px;
  border-bottom: 1px solid #e4e7ed;
}

.task-body {
  margin-bottom: 16px;
}

.task-item {
  display: flex;
  align-items: flex-start;
  margin-bottom: 12px;
  font-size: 14px;
}

.task-item.error {
  color: #f56c6c;
}

.task-item .label {
  color: #909399;
  min-width: 80px;
  flex-shrink: 0;
}

.task-item .value {
  color: #333;
  flex: 1;
  word-break: break-all;
}

.task-item.vertical {
  flex-direction: column;
  align-items: flex-start;
}

.text-content-box {
  width: 100%;
  height: 32px;
  padding: 4px 8px;
  border-radius: 4px;
  border: 1px solid #e4e7ed;
  margin-top: 8px;
  font-size: 13px;
  line-height: 22px;
  color: #606266;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
  box-sizing: border-box;
  cursor: pointer;
  transition: all 0.2s;
  background-color: #fff;
}

.text-content-box:hover {
  border-color: #409eff;
  background-color: #f5f7fa;
}

.full-text-content {
  white-space: pre-wrap;
  word-break: break-all;
  line-height: 1.6;
  font-size: 14px;
  max-height: 60vh;
  overflow-y: auto;
}

.mt-4 {
  margin-top: 16px;
}

.task-times {
  display: flex;
  justify-content: space-between;
  align-items: flex-end;
  flex-wrap: wrap;
  gap: 10px;
  font-size: 13px;
  color: #909399;
}

.time-info-left {
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.time-item {
  display: flex;
  align-items: center;
}

.time-item .label {
  margin-right: 4px;
}

.time-item .value {
  color: #606266;
}

.credits-info {
  display: flex;
  align-items: center;
  gap: 4px;
  color: #666;
  font-weight: 500;
}

.voice-convert-audios {
  margin-top: 12px;
  padding: 12px;
  background-color: #f8f9fa;
  border-radius: 8px;
}

.audio-label {
  font-size: 12px;
  color: #909399;
}

.audio-item {
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.audio-item .label {
  font-size: 12px;
  color: #909399;
}

.audio-player.small {
  height: 32px;
  width: 100%;
}

.mb-2 {
  margin-bottom: 8px;
}

.task-audio {
  margin-top: 16px;
  width: 100%;
}

.play-placeholder {
  width: 100%;
}

.play-placeholder .el-button {
  width: 100%;
  height: 32px;
  border-style: dashed;
}

.audio-player {
  width: 100%;
  height: 32px;
}

.progress-wrapper {
  flex: 1;
  margin-left: 10px;
}

.task-footer {
  display: flex;
  gap: 8px;
  justify-content: flex-end;
  padding-top: 12px;
  border-top: 1px solid #e4e7ed;
}

.task-footer .el-button {
  display: flex;
  align-items: center;
  gap: 4px;
}

.clickable-tag {
  cursor: pointer;
  display: inline-flex;
  align-items: center;
  transition: opacity 0.2s;
}

.clickable-tag:hover {
  opacity: 0.8;
}

.el-icon--right {
  margin-left: 4px;
}

@media (max-width: 640px) {
  .task-cards {
    grid-template-columns: 1fr;
  }

  .task-times {
    flex-direction: column;
    align-items: flex-start;
  }
  
  .credits-info {
    margin-top: 8px;
    align-self: flex-start;
  }

  .detail-dialog {
    width: 90% !important;
  }
}
</style>
