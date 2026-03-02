<template>
  <div class="audio-ttS-container">
    <el-card class="main-card">
      <template #header>
        <div class="card-header">
          <h1 class="page-title">{{ t('audioTTS.title') }}</h1>
          <el-button link @click="goToTaskPage">
            <el-icon><list /></el-icon>
            {{ t('audioTTS.viewTasks') }}
          </el-button>
        </div>
      </template>

      <el-tabs v-model="activeTab" class="tts-tabs">
        <!-- 音色克隆 -->
        <el-tab-pane :label="t('audioTTS.tab.voiceCloning')" name="voiceCloning">
          <div class="tab-content">
            <h2 class="feature-desc">
              {{ t('audioTTS.voiceCloning.description') }}
            </h2>
            <el-form :model="voiceCloningForm" label-position="top" class="tts-form">
              <el-row :gutter="40">
                <!-- 左侧：参考源 -->
                <el-col :xs="24" :md="12" class="col-left">
                  <div class="section-header">
                    <h3>{{ t('audioTTS.voiceCloning.refSource') }}</h3>
                    <span class="section-desc">{{ t('audioTTS.voiceCloning.refSourceDesc') }}</span>
                  </div>
                  
                  <el-form-item required>
                    <GradioAudio v-model="voiceCloningForm.refAudioFile" />
                  </el-form-item>

                </el-col>

                <!-- 右侧：生成目标 -->
                <el-col :xs="24" :md="12" class="col-right">
                  <div class="section-header">
                    <h3>{{ t('audioTTS.voiceCloning.genTarget') }}</h3>
                    <span class="section-desc">{{ t('audioTTS.voiceCloning.genTargetDesc') }}</span>
                  </div>

                  <el-form-item :label="t('audioTTS.voiceCloning.language')">
                    <el-select v-model="voiceCloningForm.language" class="full-width">
                      <el-option value="Auto" :label="t('audioTTS.language.auto')" />
                      <el-option value="Chinese" :label="t('audioTTS.language.chinese')" />
                      <el-option value="English" :label="t('audioTTS.language.english')" />
                      <el-option value="Japanese" :label="t('audioTTS.language.japanese')" />
                      <el-option value="Korean" :label="t('audioTTS.language.korean')" />
                      <el-option value="French" :label="t('audioTTS.language.french')" />
                      <el-option value="German" :label="t('audioTTS.language.german')" />
                      <el-option value="Spanish" :label="t('audioTTS.language.spanish')" />
                      <el-option value="Portuguese" :label="t('audioTTS.language.portuguese')" />
                      <el-option value="Russian" :label="t('audioTTS.language.russian')" />
                    </el-select>
                  </el-form-item>

                  <el-form-item required>
                    <el-input
                      v-model="voiceCloningForm.targetText"
                      type="textarea"
                      :rows="12"
                      :maxlength="maxTextLength"
                      show-word-limit
                      :placeholder="t('audioTTS.voiceCloning.targetTextPlaceholder')"
                      class="target-text-input"
                      resize="none"
                    />
                    <div class="credits-hint" v-if="voiceCloningForm.targetText">
                      <el-icon><coin /></el-icon>
                      {{ t('userProfile.points.estimated') }}: {{ Math.ceil(voiceCloningForm.targetText.length / 5) }} {{ t('userProfile.points.unit') }}
                    </div>
                  </el-form-item>

                  <div class="action-buttons">
                    <el-button 
                      type="primary" 
                      size="large" 
                      class="generate-btn" 
                      @click="generateVoiceCloning" 
                      :loading="generating"
                      :disabled="!voiceCloningForm.targetText?.trim()"
                    >
                      <el-icon><magic-stick /></el-icon>
                      {{ generating ? t('audioTTS.polling.generating') : t('audioTTS.voiceCloning.generate') }}
                    </el-button>

                    <el-button 
                      size="large" 
                      class="save-model-btn"
                      @click="handleSaveFromForm('voiceCloning')"
                      :disabled="generating || !voiceCloningForm.refAudioFile"
                    >
                      <el-icon><collection-tag /></el-icon>
                      {{ t('myVoiceModels.saveModel') }}
                    </el-button>
                  </div>

                  <!-- 生成结果展示 -->
                  <div v-if="clonedAudioUrl" class="result-section">
                    <div class="result-header">
                      <h4>{{ t('audioTTS.voiceCloning.generateSuccess') }}</h4>
                      <div class="result-actions">
                         <a :href="clonedAudioUrl" download="generated_audio.wav" class="download-link">
                           <el-icon><download /></el-icon>
                         </a>
                      </div>
                    </div>
                    <!-- 直接使用 src，因为这里通常只有一个结果，且用户刚生成完通常会听 -->
                    <audio controls :src="clonedAudioUrl" class="audio-player"></audio>
                  </div>
                </el-col>
              </el-row>
            </el-form>
          </div>
        </el-tab-pane>

        <!-- 音色设计 -->
        <el-tab-pane :label="t('audioTTS.tab.voiceDesign')" name="voiceDesign">
          <div class="tab-content">
            <h2 class="feature-desc">
              {{ t('audioTTS.voiceDesign.description') }}
            </h2>
            <el-form :model="voiceDesignForm" label-position="top" class="tts-form">
              <el-row :gutter="40">
                <el-col :xs="24" :md="12">
                  <div class="section-header">
                    <h3>{{ t('audioTTS.voiceDesign.voiceDesc') }}</h3>
                  </div>
                  <el-form-item :label="t('audioTTS.voiceDesign.language')">
                    <el-select v-model="voiceDesignForm.language" class="full-width">
                      <el-option value="Auto" :label="t('audioTTS.language.auto')" />
                      <el-option value="Chinese" :label="t('audioTTS.language.chinese')" />
                      <el-option value="English" :label="t('audioTTS.language.english')" />
                      <el-option value="Japanese" :label="t('audioTTS.language.japanese')" />
                      <el-option value="Korean" :label="t('audioTTS.language.korean')" />
                      <el-option value="French" :label="t('audioTTS.language.french')" />
                      <el-option value="German" :label="t('audioTTS.language.german')" />
                      <el-option value="Spanish" :label="t('audioTTS.language.spanish')" />
                      <el-option value="Portuguese" :label="t('audioTTS.language.portuguese')" />
                      <el-option value="Russian" :label="t('audioTTS.language.russian')" />
                    </el-select>
                  </el-form-item>

                  <el-form-item :label="t('audioTTS.voiceDesign.voiceDescription')">
                    <el-input
                      v-model="voiceDesignForm.voiceDescription"
                      type="textarea"
                      :rows="6"
                      :placeholder="t('audioTTS.voiceDesign.voiceDescriptionPlaceholder')"
                      resize="none"
                    />
                  </el-form-item>
                </el-col>

                <el-col :xs="24" :md="12">
                  <div class="section-header">
                    <h3>{{ t('audioTTS.voiceDesign.genContent') }}</h3>
                  </div>
                  <el-form-item required>
                    <el-input
                      v-model="voiceDesignForm.targetText"
                      type="textarea"
                      :rows="8"
                      :maxlength="maxTextLength"
                      show-word-limit
                      :placeholder="t('audioTTS.voiceDesign.targetTextPlaceholder')"
                      resize="none"
                    />
                    <div class="credits-hint" v-if="voiceDesignForm.targetText">
                      <el-icon><coin /></el-icon>
                      {{ t('userProfile.points.estimated') }}: {{ Math.ceil(voiceDesignForm.targetText.length / 5) }} {{ t('userProfile.points.unit') }}
                    </div>
                  </el-form-item>

                  <div class="action-buttons">
                    <el-button 
                      type="primary" 
                      size="large" 
                      class="generate-btn" 
                      @click="generateVoiceDesign" 
                      :loading="generating"
                      :disabled="!voiceDesignForm.targetText?.trim()"
                    >
                      <el-icon><magic-stick /></el-icon>
                      {{ generating ? t('audioTTS.polling.generating') : t('audioTTS.voiceDesign.generate') }}
                    </el-button>

                    <el-button 
                      size="large" 
                      class="save-model-btn"
                      @click="handleSaveFromForm('voiceDesign')"
                      :disabled="generating || !voiceDesignForm.voiceDescription?.trim()"
                    >
                      <el-icon><collection-tag /></el-icon>
                      {{ t('myVoiceModels.saveModel') }}
                    </el-button>
                  </div>

                  <!-- 生成结果展示 -->
                  <div v-if="designedAudioUrl" class="result-section">
                    <div class="result-header">
                      <h4>{{ t('audioTTS.voiceDesign.generateSuccess') }}</h4>
                      <div class="result-actions">
                         <a :href="designedAudioUrl" download="generated_audio.wav" class="download-link">
                           <el-icon><download /></el-icon>
                         </a>
                      </div>
                    </div>
                    <audio controls :src="designedAudioUrl" class="audio-player"></audio>
                  </div>
                </el-col>
              </el-row>
            </el-form>
          </div>
        </el-tab-pane>

        <!-- 声音变换 -->
        <el-tab-pane :label="t('audioTTS.tab.voiceConvert')" name="voiceConvert">
          <div class="tab-content">
            <h2 class="feature-desc">
              {{ t('audioTTS.voiceConvert.description') }}
            </h2>
            <el-form :model="voiceConvertForm" label-position="top" class="tts-form">
              <el-row :gutter="40">
                <el-col :xs="24" :md="12">
                  <div class="section-header">
                    <h3>{{ t('audioTTS.voiceConvert.sourceAudio') }}</h3>
                    <span class="section-desc">{{ t('audioTTS.voiceConvert.sourceAudioDesc') }}</span>
                  </div>
                  <el-form-item required>
                    <GradioAudio 
                      v-model="voiceConvertForm.sourceAudioFile" 
                      :min-duration="1"
                      :max-duration="30"
                    />
                  </el-form-item>
                </el-col>

                <el-col :xs="24" :md="12">
                  <div class="section-header">
                    <h3>{{ t('audioTTS.voiceConvert.targetAudio') }}</h3>
                    <span class="section-desc">{{ t('audioTTS.voiceConvert.targetAudioDesc') }}</span>
                  </div>
                  <el-form-item required>
                    <GradioAudio v-model="voiceConvertForm.targetAudioFile" />
                  </el-form-item>


                  <div class="credits-hint" v-if="voiceConvertForm.sourceAudioFile">
                    <el-icon><coin /></el-icon>
                    {{ t('audioTTS.voiceConvert.creditsCost', { cost: voiceConvertDuration }) }}
                  </div>

                  <div class="action-buttons">
                    <el-button 
                      type="primary" 
                      size="large" 
                      class="generate-btn" 
                      @click="generateVoiceConvert" 
                      :loading="generating"
                      :disabled="!voiceConvertForm.sourceAudioFile || !voiceConvertForm.targetAudioFile"
                    >
                      <el-icon><magic-stick /></el-icon>
                      {{ generating ? t('audioTTS.polling.generating') : t('audioTTS.voiceConvert.generate') }}
                    </el-button>
                  </div>

                  <!-- 生成结果展示 -->
                  <div v-if="convertedAudioUrl" class="result-section">
                    <div class="result-header">
                      <h4>{{ t('audioTTS.voiceConvert.generateSuccess') }}</h4>
                      <div class="result-actions">
                         <a :href="convertedAudioUrl" download="converted_audio.wav" class="download-link">
                           <el-icon><download /></el-icon>
                         </a>
                      </div>
                    </div>
                    <audio controls :src="convertedAudioUrl" class="audio-player"></audio>
                  </div>
                </el-col>
              </el-row>
            </el-form>
          </div>
        </el-tab-pane>
      </el-tabs>
    </el-card>

    <!-- 保存模型对话框 -->
    <el-dialog
      v-model="saveModelDialogVisible"
      :title="t('myVoiceModels.saveModel')"
      width="400px"
      append-to-body
    >
      <el-form :model="saveModelForm" label-position="top">
        <el-form-item :label="t('myVoiceModels.modelName')" required>
          <el-input 
            v-model="saveModelForm.modelName" 
            :placeholder="t('myVoiceModels.modelNamePlaceholder')" 
          />
        </el-form-item>
        <el-form-item :label="t('myVoiceModels.modelDesc')">
          <el-input 
            v-model="saveModelForm.modelDesc" 
            type="textarea" 
            :rows="3"
            :placeholder="t('myVoiceModels.modelDescPlaceholder')" 
          />
        </el-form-item>

        <template v-if="['voiceCloning', 'voiceDesign'].includes(activeTab)">
          <el-form-item :label="t('myVoiceModels.visibility')">
            <div class="visibility-options">
              <div 
                class="visibility-card" 
                :class="{ active: saveModelForm.isPublic === true, disabled: activeTab === 'voiceDesign' }"
                @click="activeTab !== 'voiceDesign' && (saveModelForm.isPublic = true)"
              >
                <el-radio v-model="saveModelForm.isPublic" :label="true" :disabled="activeTab === 'voiceDesign'">
                  <div class="radio-content">
                    <span class="label">{{ t('myVoiceModels.public') }}</span>
                    <span class="desc">{{ t('myVoiceModels.publicDesc') }}</span>
                  </div>
                </el-radio>
              </div>

              <div 
                class="visibility-card" 
                :class="{ active: saveModelForm.isPublic === false }"
                @click="saveModelForm.isPublic = false"
              >
                <el-radio v-model="saveModelForm.isPublic" :label="false">
                  <div class="radio-content">
                    <span class="label">{{ t('myVoiceModels.unlisted') }}</span>
                    <span class="desc">{{ t('myVoiceModels.unlistedDesc') }}</span>
                  </div>
                </el-radio>
              </div>
            </div>
          </el-form-item>

          <div class="section-title">
            {{ t('myVoiceModels.addTags') }}
            <span class="tag-count">{{ saveModelForm.tags.length }}/5</span>
          </div>
          <div class="tag-input-wrapper">
            <div class="current-tags" v-if="saveModelForm.tags.length > 0">
              <el-tag
                v-for="tag in saveModelForm.tags"
                :key="tag"
                closable
                @close="handleRemoveTag(tag)"
                class="custom-tag"
                effect="dark"
              >
                {{ tag }}
              </el-tag>
            </div>
            <div class="input-row">
              <el-input
                v-model="newTag"
                :placeholder="t('myVoiceModels.tagPlaceholder')"
                @keyup.enter="handleAddTag"
                class="tag-input"
              />
              <el-button @click="handleAddTag">{{ t('common.confirm') }}</el-button>
            </div>
          </div>

          <div class="recommended-section">
            <div class="section-subtitle">{{ t('myVoiceModels.recommendedTags') }}</div>
            <div class="recommended-tags">
              <el-button
                v-for="tag in recommendedTags"
                :key="tag"
                size="small"
                round
                :class="{ active: saveModelForm.tags.includes(tag) }"
                @click="toggleTag(tag)"
              >
                {{ tag }}
              </el-button>
            </div>
          </div>
        </template>
        
        <div class="credits-hint" v-if="activeTab === 'voiceCloning' && voiceCloningDuration > 0">
          <el-icon><coin /></el-icon>
          {{ t('myVoiceModels.saveModelCost', { cost: voiceCloningDuration }) }}
        </div>
      </el-form>
      <template #footer>
        <div class="dialog-footer">
          <el-button @click="saveModelDialogVisible = false">{{ t('common.cancel') }}</el-button>
          <el-button type="primary" :loading="savingModel" @click="handleSaveModel">
            {{ t('common.confirm') }}
          </el-button>
        </div>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, watch, computed } from 'vue'
import { useI18n } from 'vue-i18n'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { MagicStick, List, Download, CollectionTag, Coin } from '@element-plus/icons-vue'
import GradioAudio from '@/components/GradioAudio.vue'
import { voiceClone, voiceDesign, voiceConvert, saveCloneVoiceModel, saveDesignVoiceModel } from '@/api/voice'
import { getAssetUrl } from '@/api/file'
import { useTaskStore } from '@/stores/task'
import { useTaskPolling } from '@/composables/useTaskPolling'
import { getUserCredits } from '@/api/user'
import { useAuthStore } from '@/stores/auth'

const { t } = useI18n()
const router = useRouter()
const taskStore = useTaskStore()
const authStore = useAuthStore()
const { isPolling, status: pollingStatus, result: taskResult, error: taskError, startPolling, stopPolling } = useTaskPolling()

const activeTab = ref('voiceCloning')
const generating = ref(false)
const clonedAudioUrl = ref(null)
const designedAudioUrl = ref(null)
const convertedAudioUrl = ref(null)
const userCredits = ref(0)
const refreshingCredits = ref(false)
const voiceConvertDuration = ref(0)
const voiceCloningDuration = ref(0)

const maxTextLength = computed(() => {
  return Number(authStore.user?.userLevel) === 1 ? 1000 : 200
})

// 保存模型相关的状态
const saveModelDialogVisible = ref(false)
const savingModel = ref(false)
const saveModelForm = ref({
  modelName: '',
  modelDesc: '',
  isPublic: false,
  tags: []
})
const newTag = ref('')
const recommendedTags = [
  '男性', '女性', '低沉', '柔和', '充满活力', '平静', '专业', '友好', '叙事', '商业', '角色', '口音', '年轻', '成熟'
]

// 标签操作
const handleAddTag = () => {
  const tag = newTag.value.trim()
  if (tag && !saveModelForm.value.tags.includes(tag) && saveModelForm.value.tags.length < 5) {
    saveModelForm.value.tags.push(tag)
    newTag.value = ''
  } else if (saveModelForm.value.tags.length >= 5) {
    ElMessage.warning('最多添加 5 个标签')
  }
}

const handleRemoveTag = (tag) => {
  saveModelForm.value.tags = saveModelForm.value.tags.filter(t => t !== tag)
}

const toggleTag = (tag) => {
  if (saveModelForm.value.tags.includes(tag)) {
    handleRemoveTag(tag)
  } else {
    if (saveModelForm.value.tags.length < 5) {
      saveModelForm.value.tags.push(tag)
    } else {
      ElMessage.warning('最多添加 5 个标签')
    }
  }
}

// 监听任务结果
watch(taskResult, (newResult) => {
  if (newResult && newResult.status === 'COMPLETED') {
    if (newResult.resultAssetId) {
      const url = getAssetUrl(newResult.resultAssetId)
      if (activeTab.value === 'voiceCloning') {
        clonedAudioUrl.value = url
        ElMessage.success(t('audioTTS.voiceCloning.generateSuccess'))
      } else if (activeTab.value === 'voiceDesign') {
        designedAudioUrl.value = url
        ElMessage.success(t('audioTTS.voiceDesign.generateSuccess'))
      } else if (activeTab.value === 'voiceConvert') {
        convertedAudioUrl.value = url
        ElMessage.success(t('audioTTS.voiceConvert.generateSuccess'))
      }
    }
    generating.value = false
  }
})

// 监听任务错误
watch(taskError, (newError) => {
  if (newError) {
    ElMessage.error(newError || t('audioTTS.voiceCloning.generateFailed'))
    generating.value = false
  }
})

// 监听轮询状态
watch(isPolling, (val) => {
  generating.value = val
})

// 音色克隆表单
const voiceCloningForm = ref({
  refAudioFile: null,
  refText: '',
  language: 'Auto',
  targetText: ''
})

// 监听音色克隆参考音频文件变化，获取时长
watch(() => voiceCloningForm.value.refAudioFile, async (newFile) => {
  if (newFile) {
    try {
      const duration = await getAudioDuration(newFile)
      voiceCloningDuration.value = Math.max(1, Math.ceil(duration))
    } catch (error) {
      console.error('Failed to get audio duration:', error)
      voiceCloningDuration.value = 0
    }
  } else {
    voiceCloningDuration.value = 0
  }
})

// 音色设计表单
const voiceDesignForm = ref({
  language: 'Auto',
  voiceDescription: '',
  targetText: ''
})

// 声音变换表单
const voiceConvertForm = ref({
  sourceAudioFile: null,
  targetAudioFile: null,
  convertStyle: true
})

// 监听源音频文件变化，获取时长并校验
watch(() => voiceConvertForm.value.sourceAudioFile, async (newFile) => {
  if (newFile) {
    try {
      const duration = await getAudioDuration(newFile)
      if (duration > 30) {
        ElMessage.error(t('audioTTS.voiceConvert.sourceAudioDesc'))
        voiceConvertForm.value.sourceAudioFile = null
        voiceConvertDuration.value = 0
        return
      }
      voiceConvertDuration.value = Math.max(1, Math.ceil(duration))
    } catch (error) {
      console.error('Failed to get audio duration:', error)
      voiceConvertDuration.value = 0
    }
  } else {
    voiceConvertDuration.value = 0
  }
})

// 监听参考音频文件变化并校验时长
watch(() => voiceConvertForm.value.targetAudioFile, async (newFile) => {
  if (newFile) {
    try {
      const duration = await getAudioDuration(newFile)
      if (duration < 3 || duration > 20) {
        ElMessage.error(t('audioTTS.voiceConvert.targetAudioDesc'))
        voiceConvertForm.value.targetAudioFile = null
        return
      }
    } catch (error) {
      console.error('Failed to get audio duration:', error)
    }
  }
})

// 获取音频时长助手函数
const getAudioDuration = (file) => {
  return new Promise((resolve, reject) => {
    const audio = new Audio()
    audio.src = URL.createObjectURL(file)
    audio.onloadedmetadata = () => {
      URL.revokeObjectURL(audio.src)
      resolve(audio.duration)
    }
    audio.onerror = (err) => {
      URL.revokeObjectURL(audio.src)
      reject(err)
    }
  })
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

// 监听标签页切换，获取最新信用点
watch(activeTab, () => {
  fetchUserCredits()
})

// 打开保存模型对话框
const openSaveModelDialog = () => {
  saveModelForm.value = {
    modelName: '',
    modelDesc: '',
    isPublic: false,
    tags: []
  }
  newTag.value = ''
  saveModelDialogVisible.value = true
}

// 点击按钮直接保存逻辑
const handleSaveFromForm = async (type) => {
  if (type === 'voiceCloning') {
    if (!voiceCloningForm.value.refAudioFile) {
      ElMessage.warning(t('audioTTS.voiceCloning.pleaseSelectAudio'))
      return
    }
  } else {
    if (!voiceDesignForm.value.voiceDescription?.trim()) {
      ElMessage.warning(t('audioTTS.voiceDesign.pleaseEnterVoiceDescription'))
      return
    }
  }
  openSaveModelDialog()
}

// 处理保存模型
const handleSaveModel = async () => {
  if (!saveModelForm.value.modelName.trim()) {
    ElMessage.warning(t('myVoiceModels.modelNamePlaceholder'))
    return
  }

  // 检查信用点
  if (activeTab.value === 'voiceCloning') {
    const creditsNeeded = voiceCloningDuration.value
    const hasEnoughCredits = await checkCredits(creditsNeeded)
    if (!hasEnoughCredits) return
  }
  
  savingModel.value = true
  try {
    if (activeTab.value === 'voiceCloning') {
      // 克隆模型保存：FormData 格式 (扁平化字段)
      const formData = new FormData()
      formData.append('modelName', saveModelForm.value.modelName)
      formData.append('modelDesc', saveModelForm.value.modelDesc || '')
      formData.append('language', voiceCloningForm.value.language)
      formData.append('isPublic', String(saveModelForm.value.isPublic))
      formData.append('tags', saveModelForm.value.tags.join(','))
      // formData.append('language', voiceCloningForm.value.language === 'auto' ? 'Chinese' : 
      //             (voiceCloningForm.value.language === 'chinese' ? 'Chinese' : 'English'))
      formData.append('file', voiceCloningForm.value.refAudioFile)
      
      await saveCloneVoiceModel(formData)
    } else {
      // 设计模型保存：JSON 格式
      await saveDesignVoiceModel({
        modelName: saveModelForm.value.modelName,
        modelDesc: saveModelForm.value.modelDesc,
        language: voiceDesignForm.value.language,
        designRef: voiceDesignForm.value.voiceDescription,
        isPublic: saveModelForm.value.isPublic,
        tags: saveModelForm.value.tags.join(',')
      })
    }
    
    ElMessage.success(t('myVoiceModels.saveSuccess'))
    saveModelDialogVisible.value = false
  } catch (error) {
    console.error('Save model failed:', error)
    ElMessage.error(t('myVoiceModels.saveFailed'))
  } finally {
    savingModel.value = false
  }
}

// 生成音色克隆
const generateVoiceCloning = async () => {
  if (!voiceCloningForm.value.refAudioFile) {
    ElMessage.error(t('audioTTS.voiceCloning.pleaseSelectAudio'))
    return
  }
  if (!voiceCloningForm.value.targetText?.trim()) {
    ElMessage.error(t('audioTTS.voiceCloning.pleaseEnterTargetText'))
    return
  }

  // 检查信用点
  const creditsNeeded = Math.ceil(voiceCloningForm.value.targetText.length / 5)
  const hasEnoughCredits = await checkCredits(creditsNeeded)
  if (!hasEnoughCredits) return

  clonedAudioUrl.value = null
  generating.value = true
  
  try {
    const formData = new FormData()
    formData.append('ref_audio', voiceCloningForm.value.refAudioFile)
    formData.append('ref_text', voiceCloningForm.value.refText || '')
    formData.append('target_text', voiceCloningForm.value.targetText)
    formData.append('language', voiceCloningForm.value.language)
    // formData.append('language', voiceCloningForm.value.language === 'chinese' ? 'Chinese' : 
    //                                     voiceCloningForm.value.language === 'english' ? 'English' : 'Chinese')
    formData.append('use_xvector_only', 'false')
    formData.append('model_size', '0.6B')

    const res = await voiceClone(formData)
    const taskId = res?.data || res
    startPolling(taskId)
  } catch (error) {
    console.error('Submit task failed:', error)
    if (error.message && error.message.includes('unfinished task')) {
      ElMessage.error(t('userProfile.points.activeTaskExists'))
    } else {
      ElMessage.error(error.message || t('audioTTS.voiceCloning.submitFailed'))
    }
    generating.value = false
  }
}

// 生成音色设计
const generateVoiceDesign = async () => {
  if (!voiceDesignForm.value.targetText?.trim()) {
    ElMessage.error(t('audioTTS.voiceDesign.pleaseEnterTargetText'))
    return
  }
  if (!voiceDesignForm.value.voiceDescription?.trim()) {
    ElMessage.error(t('audioTTS.voiceDesign.pleaseEnterVoiceDescription'))
    return
  }

  // 检查信用点
  const creditsNeeded = Math.ceil(voiceDesignForm.value.targetText.length / 5)
  const hasEnoughCredits = await checkCredits(creditsNeeded)
  if (!hasEnoughCredits) return

  designedAudioUrl.value = null
  generating.value = true
  
  try {
    const res = await voiceDesign({
      language: voiceDesignForm.value.language,
      voice_description: voiceDesignForm.value.voiceDescription,
      text: voiceDesignForm.value.targetText
    })
    const taskId = res?.data || res
    startPolling(taskId)
  } catch (error) {
    console.error('Submit task failed:', error)
    if (error.message && error.message.includes('unfinished task')) {
      ElMessage.error(t('userProfile.points.activeTaskExists'))
    } else {
      ElMessage.error(error.message || t('audioTTS.voiceDesign.submitFailed'))
    }
    generating.value = false
  }
}

// 生成声音变换
const generateVoiceConvert = async () => {
  if (!voiceConvertForm.value.sourceAudioFile) {
    ElMessage.error(t('audioTTS.voiceConvert.pleaseSelectSourceAudio'))
    return
  }
  if (!voiceConvertForm.value.targetAudioFile) {
    ElMessage.error(t('audioTTS.voiceConvert.pleaseSelectTargetAudio'))
    return
  }

  // 检查信用点
  const creditsNeeded = voiceConvertDuration.value
  const hasEnoughCredits = await checkCredits(creditsNeeded)
  if (!hasEnoughCredits) return

  convertedAudioUrl.value = null
  generating.value = true

  try {
    const formData = new FormData()
    formData.append('source_audio', voiceConvertForm.value.sourceAudioFile)
    formData.append('target_audio', voiceConvertForm.value.targetAudioFile)
    formData.append('convert_style', voiceConvertForm.value.convertStyle)

    const res = await voiceConvert(formData)
    const taskId = res?.data || res
    startPolling(taskId)
  } catch (error) {
    console.error('Submit task failed:', error)
    if (error.message && error.message.includes('unfinished task')) {
      ElMessage.error(t('userProfile.points.activeTaskExists'))
    } else {
      ElMessage.error(error.message || t('audioTTS.voiceConvert.submitFailed'))
    }
    generating.value = false
  }
}

const goToTaskPage = () => {
  router.push('/tasks')
}
</script>

<style scoped>
.credits-hint {
  margin-top: 8px;
  font-size: 13px;
  color: #e6a23c;
  display: flex;
  align-items: center;
  gap: 4px;
}

.audio-ttS-container {
  padding: 20px;
  max-width: 1200px;
  margin: 0 auto;
  min-height: calc(100vh - 230px);
}

.main-card {
  box-shadow: none;
  border: 1px solid #e0e0e0;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.card-header .page-title {
  margin: 0;
  color: #000;
  font-weight: 600;
  font-size: 20px;
}

.tab-content {
  padding: 30px 0;
}

.section-header {
  margin-bottom: 20px;
}

.section-header h3 {
  margin: 0 0 5px 0;
  font-size: 18px;
  color: #000;
}

.section-desc {
  font-size: 14px;
  color: #666;
}

.feature-desc {
  text-align: center;
  font-weight: bold;
  font-size: 18px;
  color: #000;
  margin: 0 0 50px 0;
  line-height: 1.4;
}

.full-width {
  width: 100%;
}

.action-buttons {
  display: flex;
  gap: 12px;
  margin-top: 20px;
}

.generate-btn {
  flex: 2;
  font-weight: 600;
  height: 48px;
  font-size: 16px;
  background-color: #000;
  border-color: #000;
}

.generate-btn.hover {
  background-color: #333;
  border-color: #333;
}

.generate-btn:disabled {
  background-color: #ccc;
  border-color: #ccc;
  cursor: not-allowed;
}

.save-model-btn {
  flex: 1;
  height: 48px;
  font-weight: 600;
  border-color: #000;
  color: #000;
}

.save-model-btn:hover {
  background-color: #f5f5f5;
  border-color: #000;
}

.save-model-btn:disabled {
  border-color: #ccc;
  color: #ccc;
  cursor: not-allowed;
}

.result-section {
  margin-top: 24px;
  padding: 16px;
  background-color: #f9f9f9;
  border-radius: 8px;
  border: 1px solid #e0e0e0;
  animation: fadeIn 0.5s ease;
}

.result-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 12px;
}

.result-header h4 {
  margin: 0;
  font-size: 16px;
  color: #67c23a;
}

.download-link {
  color: #606266;
  font-size: 18px;
  transition: color 0.3s;
}

.download-link:hover {
  color: #000;
}

.audio-player {
  width: 100%;
}

@keyframes fadeIn {
  from { opacity: 0; transform: translateY(10px); }
  to { opacity: 1; transform: translateY(0); }
}

@media (max-width: 768px) {
  .col-left {
    margin-bottom: 40px;
  }
  .action-buttons {
    flex-direction: column;
  }
}

/* 可见性选项 */
.visibility-options {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.visibility-card {
  border: 1px solid #f0f0f0;
  border-radius: 12px;
  padding: 12px 20px;
  cursor: pointer;
  transition: all 0.2s;
  background: #f9f9f9;
}

.visibility-card.active {
  border-color: #000;
  background: #fff;
}

.visibility-card.disabled {
  opacity: 0.6;
  cursor: not-allowed;
  background: #f5f5f5;
  border-color: #e4e7ed;
}

.visibility-card :deep(.el-radio) {
  width: 100%;
  height: auto;
  margin-right: 0;
  display: flex;
  align-items: flex-start;
}

.radio-content {
  display: flex;
  flex-direction: column;
  margin-left: 8px;
  white-space: normal;
}

.radio-content .label {
  font-weight: 600;
  font-size: 15px;
  color: #1a1a1a;
  margin-bottom: 2px;
}

.radio-content .desc {
  font-size: 12px;
  color: #666;
}

/* 标签样式 */
.section-title {
  font-size: 14px;
  font-weight: 700;
  color: #606266;
  margin: 16px 0 8px 0;
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.tag-count {
  font-size: 12px;
  font-weight: normal;
  color: #999;
}

.tag-input-wrapper {
  border: 1px solid #dcdfe6;
  border-radius: 4px;
  padding: 8px;
  background: #fff;
}

.current-tags {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
  margin-bottom: 8px;
}

.custom-tag {
  background-color: #1a1a1a;
  border-color: #1a1a1a;
  color: #fff;
  border-radius: 4px;
}

.input-row {
  display: flex;
  gap: 8px;
}

.tag-input {
  flex: 1;
}

.recommended-section {
  margin-top: 12px;
}

.section-subtitle {
  font-size: 12px;
  color: #909399;
  margin-bottom: 8px;
}

.recommended-tags {
  display: flex;
  flex-wrap: wrap;
  gap: 6px;
}

.recommended-tags .el-button {
  background: #f5f5f5;
  border: none;
  color: #666;
  margin: 0;
}

.recommended-tags .el-button.active {
  background: #1a1a1a;
  color: #fff;
}
</style>
