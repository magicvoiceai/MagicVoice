<template>
  <div class="voice-model-edit-page">
    <div class="edit-container" v-loading="loading">
      <div class="edit-card">
        <!-- 头部 -->
        <div class="edit-header">
          <h2 class="title">{{ t('myVoiceModels.publishTitle') }}</h2>
          <p class="subtitle">{{ t('myVoiceModels.publishSubtitle') }}</p>
          <el-button link class="close-btn" @click="handleCancel">
            <el-icon :size="20"><close /></el-icon>
          </el-button>
        </div>

        <!-- 表单内容 -->
        <div class="edit-content">
          <el-form :model="editForm" label-position="top">
            <!-- 封面图片选择 (移至顶部) -->
            <div class="section-title">{{ t('myVoiceModels.coverImage') }}</div>
            <div class="cover-selection-container">
              <div class="cover-selection">
                <!-- 用户上传 -->
                <div 
                  class="cover-box upload-cover" 
                  @click="triggerUpload"
                >
                  <div class="cover-preview">
                    <img v-if="editForm.customCover" :src="editForm.customCover" class="uploaded-img" />
                    <div v-else class="upload-placeholder">
                      <el-icon :size="32"><plus /></el-icon>
                      <span>{{ t('myVoiceModels.clickToUpload') }}</span>
                    </div>
                  </div>
                </div>
                <input 
                  type="file" 
                  ref="fileInput" 
                  style="display: none" 
                  accept="image/*"
                  @change="onFileChange" 
                />
              </div>
              <p class="cover-hint">{{ t('myVoiceModels.coverDesc') }}</p>
            </div>

            <el-form-item :label="t('myVoiceModels.modelName')" required>
              <el-input 
                v-model="editForm.modelName" 
                :placeholder="t('myVoiceModels.modelNamePlaceholder')"
              />
            </el-form-item>

            <el-form-item :label="t('myVoiceModels.modelDesc')">
              <el-input
                v-model="editForm.modelDesc"
                type="textarea"
                :rows="7"
                maxlength="500"
                show-word-limit
                :placeholder="t('myVoiceModels.modelDescPlaceholder')"
                resize="none"
              />
            </el-form-item>

                <el-form-item :label="t('myVoiceModels.visibility')">
                  <div class="visibility-options">
                    <div 
                      class="visibility-card" 
                      :class="{ active: editForm.isPublic === true, disabled: editForm.sourceType && editForm.sourceType !== 'CLONE' }"
                      @click="handlePublicClick"
                    >
                      <el-radio v-model="editForm.isPublic" :label="true" :disabled="editForm.sourceType && editForm.sourceType !== 'CLONE'">
                        <div class="radio-content">
                          <span class="label">{{ t('myVoiceModels.public') }}</span>
                          <span class="desc">{{ t('myVoiceModels.publicDesc') }}</span>
                        </div>
                      </el-radio>
                    </div>

                    <div 
                      class="visibility-card" 
                      :class="{ active: editForm.isPublic === false }"
                      @click="editForm.isPublic = false"
                    >
                      <el-radio v-model="editForm.isPublic" :label="false">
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
                  <span class="tag-count">{{ editForm.tags.length }}/5</span>
                </div>
                <div class="tag-input-wrapper">
                  <div class="current-tags" v-if="editForm.tags.length > 0">
                    <el-tag
                      v-for="tag in editForm.tags"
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
                      :class="{ active: editForm.tags.includes(tag) }"
                      @click="toggleTag(tag)"
                    >
                      {{ tag }}
                    </el-button>
                  </div>
                </div>
          </el-form>
        </div>

        <!-- 底部按钮 -->
        <div class="edit-footer">
          <div class="footer-left">
            <el-button @click="handleCancel">{{ t('common.cancel') }}</el-button>
          </div>
          <div class="footer-right">
            <el-button 
              type="primary" 
              class="save-btn" 
              @click="handleSave"
              :loading="saving"
            >
              {{ t('common.save') }}
            </el-button>
          </div>
        </div>
      </div>
    </div>

    <!-- 图片裁剪对话框 -->
    <el-dialog
      v-model="cropperVisible"
      :title="t('myVoiceModels.cropTitle')"
      width="600px"
      append-to-body
      :close-on-click-modal="false"
    >
      <div class="cropper-wrapper">
        <vue-cropper
          ref="cropper"
          :img="cropperImg"
          :output-size="1"
          output-type="png"
          :info="true"
          :full="true"
          :can-move="true"
          :can-move-box="true"
          :original="false"
          :auto-crop="true"
          :auto-crop-width="512"
          :auto-crop-height="512"
          :fixed="true"
          :fixed-number="[1, 1]"
          :center-box="true"
          :high="true"
        />
      </div>
      <template #footer>
        <el-button @click="cropperVisible = false">{{ t('common.cancel') }}</el-button>
        <el-button type="primary" @click="finishCrop">{{ t('myVoiceModels.cropConfirm') }}</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useI18n } from 'vue-i18n'
import { ElMessage } from 'element-plus'
import { Close, Check, Mic, Plus } from '@element-plus/icons-vue'
import { getVoiceModelDetail, updateVoiceModel, getVoiceModelCoverUrl } from '@/api/voice'
import 'vue-cropper/dist/index.css'
import { VueCropper } from 'vue-cropper'

const route = useRoute()
const router = useRouter()
const { t } = useI18n()

const loading = ref(true)
const saving = ref(false)
const newTag = ref('')
const fileInput = ref(null)

const editForm = ref({
  modelName: '',
  modelDesc: '',
  isPublic: true,
  tags: [],
  customCover: null, // Base64 or URL
  coverUrl: '',
  sourceType: ''
})

const recommendedTags = [
  '男性', '女性', '低沉', '柔和', '充满活力', '平静', '专业', '友好', '叙事', '商业', '角色', '口音', '年轻', '成熟'
]

// 裁剪相关
const cropperVisible = ref(false)
const cropperImg = ref('')
const cropper = ref(null)

const fetchModelDetail = async () => {
  loading.value = true
  try {
    const id = route.params.id
    const res = await getVoiceModelDetail(id)
    const data = res.data || res
    editForm.value.modelName = data.modelName
    editForm.value.modelDesc = data.modelDesc || ''
    editForm.value.isPublic = data.isPublic !== false
    editForm.value.tags = data.tags ? data.tags.split(',').filter(Boolean) : []
    editForm.value.sourceType = data.sourceType
    
    // 直接使用流式获取封面接口，带上时间戳防止缓存
    editForm.value.customCover = `${getVoiceModelCoverUrl(id)}?t=${new Date().getTime()}`
  } catch (error) {
    console.error('Failed to fetch model:', error)
    ElMessage.error(t('myVoiceModels.fetchFailed'))
  } finally {
    loading.value = false
  }
}

// 标签操作
const handleAddTag = () => {
  const tag = newTag.value.trim()
  if (tag && !editForm.value.tags.includes(tag) && editForm.value.tags.length < 5) {
    editForm.value.tags.push(tag)
    newTag.value = ''
  } else if (editForm.value.tags.length >= 5) {
    ElMessage.warning('最多添加 5 个标签')
  }
}
const handleRemoveTag = (tag) => {
  editForm.value.tags = editForm.value.tags.filter(t => t !== tag)
}
const toggleTag = (tag) => {
  if (editForm.value.tags.includes(tag)) {
    handleRemoveTag(tag)
  } else {
    if (editForm.value.tags.length < 5) {
      editForm.value.tags.push(tag)
    } else {
      ElMessage.warning('最多添加 5 个标签')
    }
  }
}

const handlePublicClick = () => {
  if (editForm.value.sourceType && editForm.value.sourceType !== 'CLONE') {
    ElMessage.warning(t('myVoiceModels.onlyCloneCanBePublic'))
  } else {
    editForm.value.isPublic = true
  }
}

// 封面操作
const triggerUpload = () => {
  fileInput.value.click()
}

const onFileChange = (e) => {
  const file = e.target.files[0]
  if (!file) return
  if (!file.type.startsWith('image/')) {
    ElMessage.warning('请选择图片文件')
    return
  }
  
  const reader = new FileReader()
  reader.onload = (event) => {
    cropperImg.value = event.target.result
    cropperVisible.value = true
    // 重置 input，允许选择同一张图
    e.target.value = ''
  }
  reader.readAsDataURL(file)
}

// Base64 转 Blob
const dataURLtoBlob = (dataurl) => {
  const arr = dataurl.split(',')
  const mime = arr[0].match(/:(.*?);/)[1]
  const bstr = atob(arr[1])
  let n = bstr.length
  const u8arr = new Uint8Array(n)
  while (n--) {
    u8arr[n] = bstr.charCodeAt(n)
  }
  return new Blob([u8arr], { type: mime })
}

const compressImage = (base64, quality = 0.6) => {
  return new Promise((resolve) => {
    const img = new Image()
    img.src = base64
    img.onload = () => {
      const canvas = document.createElement('canvas')
      const ctx = canvas.getContext('2d')
      canvas.width = img.width
      canvas.height = img.height
      
      // 填充白色背景，防止 PNG 转 JPEG 透明变黑
      ctx.fillStyle = '#FFFFFF'
      ctx.fillRect(0, 0, canvas.width, canvas.height)
      
      ctx.drawImage(img, 0, 0, canvas.width, canvas.height)
      const data = canvas.toDataURL('image/jpeg', quality)
      resolve(data)
    }
  })
}

const finishCrop = () => {
  cropper.value.getCropData(async (data) => {
    try {
      // 压缩图片
      const compressedData = await compressImage(data, 0.6)
      editForm.value.customCover = compressedData
      cropperVisible.value = false
    } catch (error) {
      console.error('Image compression failed:', error)
      ElMessage.error(t('common.operationFailed'))
    }
  })
}

const handleSave = async () => {
  if (!editForm.value.modelName.trim()) {
    ElMessage.warning(t('myVoiceModels.modelNamePlaceholder'))
    return
  }

  saving.value = true
  try {
    const id = route.params.id
    const formData = new FormData()
    formData.append('modelName', editForm.value.modelName)
    formData.append('modelDesc', editForm.value.modelDesc)
    formData.append('isPublic', String(editForm.value.isPublic))
    formData.append('tags', editForm.value.tags.join(','))
    
    // 如果有自定义封面且是新裁剪的 Base64，则转换为文件上传
    if (editForm.value.customCover && editForm.value.customCover.startsWith('data:')) {
      const blob = dataURLtoBlob(editForm.value.customCover)
      // 压缩后转为 jpg
      formData.append('coverFile', blob, 'cover.jpg')
    }

    await updateVoiceModel(id, formData)

    ElMessage.success(t('common.saveSuccess'))
    router.push('/my-voice-models')
  } catch (error) {
    console.error('Save failed:', error)
    ElMessage.error(t('common.saveFailed'))
  } finally {
    saving.value = false
  }
}

const handleCancel = () => {
  router.back()
}

onMounted(() => {
  fetchModelDetail()
})
</script>

<style scoped>
.voice-model-edit-page {
  padding: 40px 20px;
  background-color: #f5f5f7;
  min-height: calc(100vh - 64px);
  display: flex;
  justify-content: center;
  align-items: flex-start;
}

.edit-container {
  width: 100%;
  max-width: 700px;
}

.edit-card {
  background: #fff;
  border-radius: 24px;
  box-shadow: 0 10px 40px rgba(0,0,0,0.08);
  padding: 40px;
  position: relative;
}

.edit-header {
  margin-bottom: 30px;
  position: relative;
}

.edit-header .title {
  font-size: 24px;
  font-weight: 700;
  margin: 0 0 8px 0;
  color: #1a1a1a;
}

.edit-header .subtitle {
  font-size: 14px;
  color: #666;
  margin: 0;
}

.close-btn {
  position: absolute;
  top: -10px;
  right: -10px;
  color: #999;
}

.edit-content {
  margin-top: 20px;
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
}

.visibility-card.disabled:hover {
  background: #f5f5f5;
  border-color: #f0f0f0;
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
  font-size: 16px;
  font-weight: 700;
  color: #1a1a1a;
  margin: 24px 0 12px 0;
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.tag-count {
  font-size: 13px;
  font-weight: normal;
  color: #999;
}

.tag-input-wrapper {
  border: 1px solid #f0f0f0;
  border-radius: 12px;
  padding: 12px;
  background: #f9f9f9;
}

.current-tags {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
  margin-bottom: 12px;
}

.custom-tag {
  background-color: #1a1a1a;
  border-color: #1a1a1a;
  color: #fff;
  border-radius: 6px;
}

.input-row {
  display: flex;
  gap: 12px;
}

.recommended-section {
  margin-top: 16px;
}

.section-subtitle {
  font-size: 13px;
  color: #999;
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

/* 封面选择 */
.cover-selection-container {
  margin-bottom: 24px;
}

.cover-selection {
  display: flex;
  gap: 16px;
}

.cover-box {
  width: 160px; /* 固定宽度 */
  height: 160px;
  border: 2px solid transparent;
  border-radius: 12px;
  overflow: hidden;
  cursor: pointer;
  transition: all 0.2s;
  background: #f5f5f5;
}

.cover-box.active {
  border-color: #000;
}

.cover-preview {
  width: 100%;
  height: 100%;
  position: relative;
}

.default-svg-bg {
  width: 100%;
  height: 100%;
  background: #1a0b3d;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  color: #fff;
}

.default-svg-bg .waveform {
  position: absolute;
  width: 100%;
  height: 100%;
  background: radial-gradient(circle, rgba(147, 51, 234, 0.4) 0%, transparent 70%);
}

.default-text {
  margin-top: 4px;
  font-weight: bold;
  font-size: 12px;
}

.uploaded-img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.upload-placeholder {
  width: 100%;
  height: 100%;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  color: #999;
  gap: 4px;
  border: 2px dashed #e0e0e0;
  border-radius: 12px;
  font-size: 12px;
}

.check-overlay {
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  background: rgba(0,0,0,0.2);
  display: flex;
  align-items: center;
  justify-content: center;
}

.cover-hint {
  font-size: 12px;
  color: #999;
  margin-top: 12px;
  line-height: 1.4;
}

/* 底部按钮 */
.edit-footer {
  margin-top: 40px;
  padding-top: 24px;
  border-top: 1px solid #f0f0f0;
  display: flex;
  justify-content: space-between;
}

.save-btn {
  background: #1a1a1a;
  border-color: #1a1a1a;
  color: #fff;
  padding: 10px 40px;
  height: 44px;
  font-size: 16px;
  font-weight: 600;
  border-radius: 12px;
}

.save-btn:hover {
  background: #333;
}

/* 裁剪器 */
.cropper-wrapper {
  width: 100%;
  height: 400px;
  background: #f0f0f0;
}

@media (max-width: 768px) {
  .voice-model-edit-page {
    padding: 15px 10px;
  }

  .edit-card {
    padding: 20px;
    border-radius: 16px;
  }

  .edit-header {
    margin-bottom: 20px;
  }

  .edit-header .title {
    font-size: 20px;
  }

  .section-title {
    font-size: 15px;
    margin: 16px 0 10px 0;
  }

  .cover-box {
    width: 120px;
    height: 120px;
  }

  .visibility-card {
    padding: 10px 15px;
  }

  .radio-content .label {
    font-size: 14px;
  }

  .edit-footer {
    margin-top: 30px;
    padding-top: 20px;
  }

  .save-btn {
    padding: 8px 30px;
    height: 40px;
    font-size: 15px;
  }
}
</style>
