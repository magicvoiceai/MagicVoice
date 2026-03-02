<template>
  <div class="customer-service">
    <div class="page-header">
      <h1>{{ t('customerService.title') }}</h1>
      <p class="subtitle">{{ t('customerService.subtitle') }}</p>
    </div>

    <div class="content-card">
      <el-tabs v-model="activeTab">
        <el-tab-pane :label="t('customerService.tab.channels')" name="channels">
          <div class="tab-content">
            <div class="channel-grid">
              <div
                v-for="channel in channels"
                :key="channel.id"
                :class="['channel-card', { active: channel.enabled }]"
              >
                <div class="channel-icon">
                  <el-icon><component :is="channel.icon" /></el-icon>
                </div>
                <h4>{{ channel.name }}</h4>
                <p>{{ channel.description }}</p>
                <div class="channel-status">
                  <el-tag :type="channel.enabled ? 'success' : 'info'" size="small">
                    {{ channel.enabled ? '已启用' : '未启用' }}
                  </el-tag>
                </div>
              </div>
            </div>
          </div>
        </el-tab-pane>

        <el-tab-pane :label="t('customerService.tab.ai')" name="ai">
          <div class="tab-content">
            <el-form :model="aiForm" label-width="150px">
              <el-form-item label="语言模型">
                <el-select v-model="aiForm.model" placeholder="选择语言模型">
                  <el-option label="GPT-4 Turbo" value="gpt-4-turbo"></el-option>
                  <el-option label="GPT-3.5 Turbo" value="gpt-3.5-turbo"></el-option>
                  <el-option label="Claude 3" value="claude-3"></el-option>
                  <el-option label="本地模型" value="local"></el-option>
                </el-select>
              </el-form-item>

              <el-form-item label="系统提示词">
                <el-input
                  v-model="aiForm.systemPrompt"
                  type="textarea"
                  :rows="4"
                  placeholder="设置系统提示词..."
                ></el-input>
              </el-form-item>

              <el-form-item label="温度">
                <el-slider v-model="aiForm.temperature" :min="0" :max="100" show-input>
                  <template #default="{ value }">
                    <span>{{ (value / 100).toFixed(2) }}</span>
                  </template>
                </el-slider>
              </el-form-item>

              <el-form-item label="语音合成">
                <el-switch v-model="aiForm.enableVoice"></el-switch>
              </el-form-item>

              <el-form-item>
                <el-button type="primary" @click="saveAiConfig">保存配置</el-button>
                <el-button @click="resetAiConfig">重置</el-button>
              </el-form-item>
            </el-form>
          </div>
        </el-tab-pane>

        <el-tab-pane :label="t('customerService.tab.sessions')" name="sessions">
          <div class="tab-content">
            <el-table :data="sessions" style="width: 100%">
              <el-table-column prop="id" label="会话话ID" width="100"></el-table-column>
              <el-table-column prop="user" label="用户" width="150"></el-table-column>
              <el-table-column prop="channel" label="渠道" width="100">
                <template #default="{ row }">
                  <el-tag size="small">{{ row.channel }}</el-tag>
                </template>
              </el-table-column>
              <el-table-column prop="startTime" label="开始时间" width="180"></el-table-column>
              <el-table-column prop="status" label="状态" width="100">
                <template #default="{ row }">
                  <el-tag :type="row.status === 'active' ? 'success' : 'info'">
                    {{ row.status === 'active' ? '进行中' : '已结束' }}
                  </el-tag>
                </template>
              </el-table-column>
              <el-table-column label="操作" width="180">
                <template #default="{ row }">
                  <el-button type="primary" link @click="endSession(row)" v-if="row.status === 'active'">结束</el-button>
                </template>
              </el-table-column>
            </el-table>
          </div>
        </el-tab-pane>

        <el-tab-pane :label="t('customerService.tab.monitor')" name="monitor">
          <div class="tab-content">
            <el-row :gutter="20">
              <el-col :span="6">
                <div class="stat-card">
                  <div class="stat-icon" style="background: #67c23a">
                    <el-icon><user /></el-icon>
                  </div>
                  <div class="stat-content">
                    <p>在线用户</p>
                    <span>{{ onlineStats.users }}</span>
                  </div>
                </div>
              </el-col>
              <el-col :span="6">
                <div class="stat-card">
                  <div class="stat-icon" style="background: #409eff">
                    <el-icon><chat-dot-round /></el-icon>
                  </div>
                  <div class="stat-content">
                    <p>活跃会话</p>
                    <span>{{ onlineStats.sessions }}</span>
                  </div>
                </div>
              </el-col>
              <el-col :span="6">
                <div class="stat-card">
                  <div class="stat-icon" style="background: #e6a23c">
                    <el-icon><timer /></el-icon>
                  </div>
                  <div class="stat-content">
                    <p>平均响应时间</p>
                    <span>{{ onlineStats.avgResponse }}s</span>
                  </div>
                </div>
              </el-col>
            </el-row>

            <div class="real-time-chats">
              <h3>实时对话</h3>
              <div class="chat-list">
                <div v-for="chat in realTimeChats" :key="chat.id" class="chat-item">
                  <div class="chat-header">
                    <span class="chat-user">{{ chat.user }}</span>
                    <span class="chat-time">{{ chat.time }}</span>
                  </div>
                  <div class="chat-message">{{ chat.message }}</div>
                </div>
              </div>
            </div>
          </div>
        </el-tab-pane>
      </el-tabs>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { useI18n } from 'vue-i18n'
import { ElMessage } from 'element-plus'
import { ChatDotRound, Phone, Monitor, User, Timer } from '@element-plus/icons-vue'

const { t } = useI18n()
const activeTab = ref('channels')

const channels = ref([
  { id: 1, name: '微信', description: '微信公众号/小程序接入', icon: 'ChatDotRound', enabled: true },
  { id: 2, name: '电话', description: '电话语音接入', icon: 'Phone', enabled: false },
  { id: 3, name: '网站', description: '网页嵌入接入', icon: 'Monitor', enabled: true }
])

const aiForm = reactive({
  model: 'gpt-4-turbo',
  systemPrompt: '你是一个专业的客服助手，请礼貌、准确地回答用户问题。',
  temperature: 70,
  enableVoice: true
})

const sessions = ref([
  {
    id: 'CS001',
    user: 'user_123',
    channel: '微信',
    startTime: '2024-01-31 10:30:00',
    status: 'active'
  },
  {
    id: 'CS002',
    user: 'user_456',
    channel: '网站',
    startTime: '2024-01-31 09:15:00',
    status: 'ended'
  }
])

const onlineStats = ref({
  users: 23,
  sessions: 12,
  avgResponse: 1.2
})

const realTimeChats = ref([
  { id: 1, user: '用户A', time: '10:35:22', message: '请问产品有哪些功能？' },
  { id: 2, user: '用户B', time: '10:34:15', message: '如何重置密码？' },
  { id: 3, user: '用户C', time: '10:32:08', message: '价格是多少？' }
])

const saveAiConfig = () => {
  ElMessage.success('AI配置已保存')
}

const resetAiConfig = () => {
  aiForm.model = 'gpt-4-turbo'
  aiForm.systemPrompt = '你是一个专业的客服助手，请礼貌、准确地回答用户问题。'
  aiForm.temperature = 70
  aiForm.enableVoice = true
  ElMessage.info('配置已重置')
}

const endSession = (row) => {
  row.status = 'ended'
  ElMessage.success('会话已结束')
}
</script>

<style scoped>
.customer-service {
  padding: 20px;
  max-width: 1200px;
  margin: 0 auto;
}

.page-header {
  text-align: center;
  margin-bottom: 30px;
}

.page-header h1 {
  font-size: 32px;
  color: #303133;
  margin: 0 0 10px 0;
}

.subtitle {
  color: #909399;
  font-size: 16px;
  margin: 0;
}

.content-card {
  background: #fff;
  border-radius: 8px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.1);
  padding: 20px;
}

.tab-content {
  padding: 20px 0;
}

.channel-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(250px, 1fr));
  gap: 20px;
}

.channel-card {
  background: #f5f7fa;
  border: 2px solid transparent;
  border-radius: 12px;
  padding: 25px;
  text-align: center;
  transition: all 0.3s;
}

.channel-card:hover {
  box-shadow: 0 4px 16px rgba(0, 0, 0, 0.1);
  transform: translateY(-2px);
}

.channel-card.active {
  border-color: #67c23a;
  background: #f0f9ff;
}

.channel-icon {
  font-size: 48px;
  color: #409eff;
  margin-bottom: 15px;
}

.channel-card h4 {
  margin: 0 0 10px 0;
  font-size: 18px;
  color: #303133;
}

.channel-card p {
  margin: 0 0 15px 0;
  color: #606266;
  font-size: 14px;
}

.channel-status {
  display: flex;
  justify-content: center;
  gap: 8px;
  margin-top: 15px;
}

.stat-card {
  display: flex;
  align-items: center;
  background: #f5f7fa;
  border-radius: 8px;
  padding: 20px;
  margin-bottom: 20px;
}

.stat-icon {
  width: 50px;
  height: 50px;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  margin-right: 15px;
}

.stat-icon .el-icon {
  font-size: 24px;
  color: #fff;
}

.stat-content p {
  margin: 0;
  color: #606266;
  font-size: 14px;
}

.stat-content span {
  font-size: 24px;
  font-weight: bold;
  color: #303133;
}

.real-time-chats {
  margin-top: 30px;
}

.real-time-chats h3 {
  margin-bottom: 20px;
  color: #303133;
}

.chat-list {
  max-height: 400px;
  overflow-y: auto;
}

.chat-item {
  background: #f5f7fa;
  border-radius: 6px;
  padding: 15px;
  margin-bottom: 10px;
}

.chat-header {
  display: flex;
  justify-content: space-between;
  margin-bottom: 8px;
}

.chat-user {
  font-weight: bold;
  color: #409eff;
}

.chat-time {
  color: #909399;
  font-size: 13px;
}

.chat-message {
  color: #303133;
  line-height: 1.5;
}
</style>