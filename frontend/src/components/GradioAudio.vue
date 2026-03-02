<template>
  <div class="gradio-audio-component">
    <!-- Empty State - Upload or Record -->
    <div class="audio-empty-state" v-if="!hasAudio && !isRecording">
      <el-upload
        ref="uploadRef"
        :auto-upload="false"
        :show-file-list="false"
        :on-change="handleFileChange"
        accept=".wav,.mp3,.ogg,.m4a"
        drag
        class="custom-upload"
      >
        <div class="upload-content">
          <el-icon class="upload-icon"><upload-filled /></el-icon>
          <p class="drop-text">{{ t('audioTTS.voiceCloning.dragDropOrClick') }}</p>
          <div class="divider">OR</div>
          <el-button class="record-btn" @click.stop="startRecording">
            <el-icon><microphone /></el-icon>
            {{ t('audioTTS.voiceCloning.record') }}
          </el-button>
          <p class="supported-formats">WAV, MP3, OGG, M4A</p>
        </div>
      </el-upload>
    </div>

    <!-- Recording State -->
    <div class="audio-recording-state" v-if="isRecording">
      <div class="recording-visual">
        <div class="recording-dot"></div>
        <div class="recording-time">{{ formatTimeOnly(recordingTime) }}</div>
      </div>
      <div class="recording-status">{{ t('audioTTS.audioComponent.recording') }}</div>
      <el-button class="stop-btn" @click="stopRecording">
        <el-icon><video-pause /></el-icon>
        {{ t('audioTTS.audioComponent.stopRecording') }}
      </el-button>
    </div>

    <!-- Loaded State - Preview Audio -->
    <div class="audio-loaded-state" v-if="hasAudio && !isRecording">
      <div class="preview-card">
        <el-button link class="close-btn" @click="clearAudio">
          <el-icon><close /></el-icon>
        </el-button>
        
        <div class="player-row">
          <button type="button" class="play-btn" @click="togglePlay">
            <el-icon v-if="isPlaying"><video-pause /></el-icon>
            <el-icon v-else><video-play /></el-icon>
          </button>
          
          <div id="waveform" ref="waveformRef" class="waveform-container"></div>
          
          <div class="time-display">
            <span class="current-time">{{ formatTime(currentTime) }}s</span>
            <span class="total-time">{{ formatTime(duration) }}s</span>
          </div>
        </div>
        
        <div class="status-row">
          <el-icon color="#67c23a"><circle-check-filled /></el-icon>
          <span class="status-text">{{ t('audioTTS.audioComponent.audioReady') }}</span>
        </div>
      </div>
      
      <div class="tips-section">
        <div class="tip-item">
          <div class="tip-icon"><el-icon><document /></el-icon></div>
          <span class="tip-text">{{ t('audioTTS.audioComponent.tips.quality') }}</span>
        </div>
        <div class="tip-item">
          <div class="tip-icon"><el-icon><timer /></el-icon></div>
          <span class="tip-text">
            {{ t('audioTTS.audioComponent.tips.duration', { min: minDuration, max: maxDuration, optimal: Math.floor((minDuration + maxDuration)/2) }) }}
          </span>
        </div>
        <div class="tip-item">
          <div class="tip-icon"><el-icon><chat-line-round /></el-icon></div>
          <span class="tip-text">{{ t('audioTTS.audioComponent.tips.speech') }}</span>
        </div>
        <div class="tip-item">
          <div class="tip-icon"><el-icon><circle-check /></el-icon></div>
          <span class="tip-text">{{ t('audioTTS.audioComponent.tips.format') }}</span>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onUnmounted, watch, nextTick } from 'vue'
import { useI18n } from 'vue-i18n'
import { ElMessage } from 'element-plus'
import WaveSurfer from 'wavesurfer.js'
import { 
  UploadFilled, Microphone, VideoPause, VideoPlay, Close, 
  CircleCheckFilled, Document, Timer, ChatLineRound, CircleCheck 
} from '@element-plus/icons-vue'

const { t } = useI18n()

const props = defineProps({
  modelValue: { type: [File, Blob], default: null },
  minDuration: { type: Number, default: 3 },
  maxDuration: { type: Number, default: 20 }
})

const emit = defineEmits(['update:modelValue'])

const audioFile = computed({
  get: () => props.modelValue,
  set: (value) => emit('update:modelValue', value)
})

const hasAudio = computed(() => !!audioFile.value || !!recordedAudioBlob.value)

const isRecording = ref(false)
const recordedAudioBlob = ref(null)
const recordingStream = ref(null)
const mediaRecorder = ref(null)
const recordedChunks = ref([])
const recordingTime = ref(0)
const recordingInterval = ref(null)

// WaveSurfer related
const waveformRef = ref(null)
const wavesurfer = ref(null)
const isPlaying = ref(false)
const currentTime = ref(0)
const duration = ref(0)

// Current audio data
const currentAudioUrl = computed(() => {
  if (audioFile.value) {
    return URL.createObjectURL(audioFile.value)
  } else if (recordedAudioBlob.value) {
    return URL.createObjectURL(recordedAudioBlob.value)
  }
  return null
})

// Initialize WaveSurfer
const initWaveSurfer = () => {
  if (wavesurfer.value) {
    wavesurfer.value.destroy()
  }

  nextTick(() => {
    if (!waveformRef.value) return

    wavesurfer.value = WaveSurfer.create({
      container: waveformRef.value,
      waveColor: '#e0e0e0',
      progressColor: '#000000',
      cursorColor: 'transparent',
      barWidth: 3,
      barRadius: 3,
      barGap: 2,
      height: 40,
      responsive: true,
      normalize: true,
    })

    if (currentAudioUrl.value) {
      wavesurfer.value.load(currentAudioUrl.value)
    }

    wavesurfer.value.on('ready', () => {
      duration.value = wavesurfer.value.getDuration()
    })

    wavesurfer.value.on('audioprocess', () => {
      currentTime.value = wavesurfer.value.getCurrentTime()
    })

    wavesurfer.value.on('seek', () => {
      currentTime.value = wavesurfer.value.getCurrentTime()
    })

    wavesurfer.value.on('play', () => {
      isPlaying.value = true
    })

    wavesurfer.value.on('pause', () => {
      isPlaying.value = false
    })

    wavesurfer.value.on('finish', () => {
      isPlaying.value = false
      wavesurfer.value.seekTo(0)
    })
  })
}

// Watch for audio changes
watch(currentAudioUrl, (newUrl) => {
  if (newUrl && !isRecording.value) {
    initWaveSurfer()
  }
})

// Cleanup
onUnmounted(() => {
  if (wavesurfer.value) {
    wavesurfer.value.destroy()
  }
  if (recordingInterval.value) {
    clearInterval(recordingInterval.value)
  }
  if (recordingStream.value) {
    recordingStream.value.getTracks().forEach(track => track.stop())
  }
  // Revoke URLs if needed, but Vue usually handles this. 
  // Explicitly revoking might break if component re-renders quickly.
})

const togglePlay = () => {
  if (wavesurfer.value) {
    wavesurfer.value.playPause()
  }
}

const checkAudioDuration = (file) => {
  return new Promise((resolve, reject) => {
    const audio = new Audio()
    const url = URL.createObjectURL(file)
    
    audio.onloadedmetadata = () => {
      URL.revokeObjectURL(url)
      // Anyvoice 建议 3-10s，但这里不强制限制太死，或者只给提示
      if (audio.duration < props.minDuration || audio.duration > props.maxDuration) { 
        reject(new Error(t('audioTTS.audioComponent.error.duration', { 
          min: props.minDuration, 
          max: props.maxDuration, 
          current: audio.duration.toFixed(1) 
        })))
      } else {
        resolve(audio.duration)
      }
    }
    
    audio.onerror = () => {
      URL.revokeObjectURL(url)
      reject(new Error(t('audioTTS.audioComponent.error.readFailed')))
    }
    
    audio.src = url
  })
}

const handleFileChange = async (file) => {
  const validTypes = ['audio/wav', 'audio/mpeg', 'audio/ogg', 'audio/mp4', 'audio/x-m4a']
  if (!validTypes.includes(file.raw.type)) {
    ElMessage.error(t('audioTTS.voiceCloning.invalidFormat'))
    return
  }
  
  try {
    await checkAudioDuration(file.raw)
    audioFile.value = file.raw
    // No need to show success message, the UI update is enough
  } catch (error) {
    ElMessage.error(error.message)
  }
}

const startRecording = async () => {
  try {
    const stream = await navigator.mediaDevices.getUserMedia({ audio: true })
    recordingStream.value = stream
    
    const mimeType = MediaRecorder.isTypeSupported('audio/wav') ? 'audio/wav' : 'audio/webm'
    mediaRecorder.value = new MediaRecorder(stream, { mimeType })
    
    recordedChunks.value = []
    
    mediaRecorder.value.ondataavailable = (event) => {
      if (event.data.size > 0) {
        recordedChunks.value.push(event.data)
      }
    }
    
    mediaRecorder.value.onstop = async () => {
      const blob = new Blob(recordedChunks.value, { type: mimeType })
      let finalBlob = mimeType === 'audio/webm' ? new Blob([blob], { type: 'audio/wav' }) : blob
      
      try {
        await checkAudioDuration(finalBlob)
        recordedAudioBlob.value = finalBlob
        // 更新父组件的 v-model
        audioFile.value = finalBlob
        // Init wavesurfer after DOM update
        nextTick(() => {
          initWaveSurfer()
        })
      } catch (error) {
        ElMessage.error(error.message)
        recordedChunks.value = []
      }
    }
    
    mediaRecorder.value.start()
    isRecording.value = true
    recordingTime.value = 0
    
    recordingInterval.value = setInterval(() => {
      recordingTime.value++
    }, 1000)
    
  } catch (error) {
    console.error('Recording failed:', error)
    ElMessage.error(t('audioTTS.audioComponent.error.microphoneAccess'))
  }
}

const stopRecording = () => {
  if (mediaRecorder.value && mediaRecorder.value.state !== 'inactive') {
    mediaRecorder.value.stop()
  }
  if (recordingStream.value) {
    recordingStream.value.getTracks().forEach(track => track.stop())
  }
  if (recordingInterval.value) {
    clearInterval(recordingInterval.value)
    recordingInterval.value = null
  }
  isRecording.value = false
}

const clearAudio = () => {
  audioFile.value = null
  recordedAudioBlob.value = null
  recordingTime.value = 0
  emit('update:modelValue', null)
  if (wavesurfer.value) {
    wavesurfer.value.destroy()
    wavesurfer.value = null
  }
}

const formatTimeOnly = (seconds) => {
  const mins = Math.floor(seconds / 60)
  const secs = seconds % 60
  return `${mins.toString().padStart(2, '0')}:${secs.toString().padStart(2, '0')}`
}

const formatTime = (seconds) => {
  return seconds.toFixed(1)
}

const formatFileSize = (bytes) => {
  if (bytes === 0) return '0 B'
  const k = 1024
  const sizes = ['B', 'KB', 'MB', 'GB']
  const i = Math.floor(Math.log(bytes) / Math.log(k))
  return Math.round(bytes / Math.pow(k, i) * 100) / 100 + ' ' + sizes[i]
}
</script>

<style scoped>
.gradio-audio-component {
  width: 100%;
}

/* Custom Upload Styling */
.custom-upload :deep(.el-upload-dragger) {
  background-color: #fff;
  border: 2px dashed #000;
  border-radius: 12px;
  padding: 40px 20px;
  transition: all 0.3s ease;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
}

.custom-upload :deep(.el-upload-dragger:hover) {
  background-color: #f9f9f9;
  border-color: #333;
}

.upload-content {
  display: flex;
  flex-direction: column;
  align-items: center;
}

.upload-icon {
  font-size: 32px;
  color: #000;
  margin-bottom: 12px;
}

.drop-text {
  color: #000;
  font-size: 14px;
  margin-bottom: 12px;
}

.divider {
  margin: 10px 0;
  color: #999;
  font-size: 12px;
  font-weight: 600;
}

.record-btn {
  background: #000;
  color: #fff;
  border: none;
  border-radius: 20px;
  padding: 8px 24px;
  font-weight: 600;
  margin-top: 8px;
}

.record-btn:hover {
  background: #333;
}

.supported-formats {
  margin-top: 20px;
  color: #999;
  font-size: 12px;
}

/* Recording State */
.audio-recording-state {
  border: 2px solid #000;
  border-radius: 12px;
  padding: 40px 20px;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  background: #fff;
}

.recording-visual {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-bottom: 16px;
}

.recording-dot {
  width: 12px;
  height: 12px;
  background-color: #000;
  border-radius: 50%;
  animation: blink 1s infinite;
}

@keyframes blink {
  0%, 100% { opacity: 1; }
  50% { opacity: 0.2; }
}

.recording-time {
  font-size: 28px;
  font-weight: bold;
  font-family: monospace;
  color: #000;
}

.recording-status {
  font-size: 14px;
  color: #666;
  margin-bottom: 24px;
}

.stop-btn {
  background: transparent;
  color: #000;
  border: 1px solid #000;
  border-radius: 20px;
  padding: 8px 24px;
}

.stop-btn:hover {
  background: #000;
  color: #fff;
}

/* Loaded State - New Design */
.audio-loaded-state {
  /* Container allows tips to flow below */
}

.preview-card {
  border: 1px solid #e4e7ed;
  border-radius: 12px;
  padding: 24px 20px 20px; /* Top padding for close btn */
  background: #fff;
  position: relative;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.05);
  margin-bottom: 16px;
}

.close-btn {
  position: absolute;
  top: 10px;
  right: 10px;
  color: #999;
  font-size: 16px;
}
.close-btn:hover {
  color: #000;
}

.player-row {
  display: flex;
  align-items: center;
  gap: 16px;
  margin-bottom: 20px;
}

.play-btn {
  width: 48px;
  height: 48px;
  border-radius: 50%;
  background: #000;
  border: none;
  color: #fff;
  display: flex;
  align-items: center;
  justify-content: center;
  cursor: pointer;
  flex-shrink: 0;
  font-size: 20px;
  transition: transform 0.1s;
}
.play-btn:active {
  transform: scale(0.95);
}

.waveform-container {
  flex: 1;
  height: 40px;
}

.time-display {
  display: flex;
  justify-content: space-between;
  width: 100%;
  font-size: 12px;
  color: #666;
  position: absolute;
  bottom: 60px; /* Adjust based on waveform height */
  left: 0;
  padding: 0 20px;
  pointer-events: none; /* Let waveform be clicked */
  display: none; /* Hide default, implement specific layout */
}

/* Re-implementing time display to match reference */
.time-display {
  font-size: 12px;
  color: #666;
  display: flex;
  justify-content: space-between;
  position: absolute;
  width: calc(100% - 100px); /* Approx */
  left: 80px;
  top: 65px;
}

.status-row {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 8px;
  margin-top: 10px;
}

.status-text {
  font-size: 14px;
  font-weight: 600;
  color: #67c23a;
}

/* Tips Section */
.tips-section {
  background: #f9f9f9;
  border-radius: 8px;
  padding: 16px;
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.tip-item {
  display: flex;
  align-items: center;
  gap: 10px;
  font-size: 13px;
  color: #333;
}

.tip-icon {
  width: 24px;
  height: 24px;
  background: #e0e0e0;
  border-radius: 4px;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
}

.highlight {
  color: #a855f7; /* Purple hint from reference */
  font-weight: 500;
}
</style>
