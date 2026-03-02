<template>
  <div class="knowledge-base">
    <div class="page-header">
      <h1>知识库构建</h1>
      <p class="subtitle">上传文档并构建企业知识库</p>
    </div>

    <div class="content-card">
      <el-tabs v-model="activeTab">
        <el-tab-pane label="文档上传" name="upload">
          <div class="tab-content">
            <el-upload
              drag
              action="/api/knowledge/upload"
              :on-success="handleUploadSuccess"
              multiple
              accept=".pdf,.doc,.docx,.txt,.md"
            >
              <el-icon class="el-icon--upload"><upload-filled /></el-icon>
              <div class="el-upload__text">
                将文件拖到此处，或<em>点击上传</em>
              </div>
              <template #tip>
                <div class="el-upload__tip">
                  支持 PDF、Word、TXT、Markdown 格式
                </div>
              </template>
            </el-upload>

            <div class="file-list" v-if="fileList.length > 0">
              <div class="list-header">
                <h3>已上传文件 ({{ fileList.length }})</h3>
                <el-button type="danger" size="small" @click="clearAllFiles">清空全部</el-button>
              </div>

              <el-table :data="fileList" style="width: 100%">
                <el-table-column prop="name" label="文件名" min-width="200"></el-table-column>
                <el-table-column prop="type" label="类型" width="100">
                  <template #default="{ row }">
                    <el-tag size="small">{{ row.type.toUpperCase() }}</el-tag>
                  </template>
                </el-table-column>
                <el-table-column prop="size" label="大小" width="120"></el-table-column>
                <el-table-column prop="status" label="状态" width="120">
                  <template #default="{ row }">
                    <el-tag :type="getStatusType(row.status)">{{ getStatusText(row.status) }}</el-tag>
                  </template>
                </el-table-column>
                <el-table-column label="操作" width="150">
                  <template #default="{ row }">
                    <el-button type="danger" link size="small" @click="deleteFile(row)">删除</el-button>
                  </template>
                </el-table-column>
              </el-table>
            </div>
          </div>
        </el-tab-pane>

        <el-tab-pane label="知识库管理" name="manage">
          <div class="tab-content">
            <div class="toolbar">
              <el-button type="primary" @click="createKnowledgeBase">
                <el-icon><plus /></el-icon>
                新建知识库
              </el-button>
            </div>

            <el-row :gutter="20" class="kb-grid">
              <el-col :xs="24" :sm="12" :md="8" :lg="6" v-for="kb in knowledgeBases" :key="kb.id">
                <div class="kb-card">
                  <div class="kb-header">
                    <el-icon class="kb-icon"><folder /></el-icon>
                    <h4>{{ kb.name }}</h4>
                  </div>
                  <div class="kb-info">
                    <p>文档: {{ kb.docCount }} | 向量: {{ kb.vectorCount }}</p>
                    <p>更新: {{ kb.updateTime }}</p>
</div>
                  <div class="kb-actions">
                    <el-button type="danger" link @click="deleteKnowledgeBase(kb)">删除</el-button>
                  </div>
                </div>
              </el-col>
            </el-row>
          </div>
        </el-tab-pane>

        <el-tab-pane label="向量化配置" name="vectorize">
          <div class="tab-content">
            <el-form :model="vectorForm" label-width="140px">
              <el-form-item label="向量化模型">
                <el-select v-model="vectorForm.model" placeholder="选择向量化模型">
                  <el-option label="BGE Base" value="bge-base"></el-option>
                  <el-option label="BGE Large" value="bge-large"></el-option>
                  <el-option label="OpenAI Embedding" value="openai"></el-option>
                </el-select>
              </el-form-item>

              <el-form-item label="向量维度">
                <el-input-number v-model="vectorForm.dimension" :min="128" :max="1536" :step="128"></el-input-number>
              </el-form-item>

              <el-form-item label="分块大小">
                <el-input-number v-model="vectorForm.chunkSize" :min="100" :max="2000" :step="100"></el-input-number>
              </el-form-item>

              <el-form-item>
                <el-button type="primary" @click="saveVectorConfig">保存配置</el-button>
              </el-form-item>
            </el-form>
          </div>
        </el-tab-pane>
      </el-tabs>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { ElMessage } from 'element-plus'
import { UploadFilled, Plus, Folder } from '@element-plus/icons-vue'

const activeTab = ref('upload')
const fileList = ref([])

const knowledgeBases = ref([
  {
    id: 1,
    name: '产品手册',
    docCount: 12,
    vectorCount: 1523,
    updateTime: '2024-01-30 15:30'
  },
  {
    id: 2,
    name: '客服问答',
    docCount: 45,
    vectorCount: 3210,
    updateTime: '2024-01-29 10:15'
  }
])

const vectorForm = reactive({
  model: 'bge-base',
  dimension: 768,
  chunkSize: 500
})

const handleUploadSuccess = (response) => {
  fileList.value.push({
    name: response.name || 'document.pdf',
    type: 'pdf',
    size: '1.5 MB',
    status: 'completed',
    id: Date.now()
  })
  ElMessage.success('上传成功')
}

const getStatusType = (status) => {
  const map = { completed: 'success', processing: 'warning','failed': 'danger' }
  return map[status] || 'info'
}

const getStatusText = (status) => {
  const map = { completed: '已完成', processing: '处理中', failed: '失败' }
  return map[status] || status
}

const clearAllFiles = () => {
  fileList.value = []
  ElMessage.success('已清空所有文件')
}

const deleteFile = (row) => {
  const index = fileList.value.findIndex(item => item.id === row.id)
  if (index > -1) {
    fileList.value.splice(index, 1)
    ElMessage.success('删除成功')
  }
}

const createKnowledgeBase = () => {
  ElMessage.success('知识库创建成功')
}

const deleteKnowledgeBase = (kb) => {
  const index = knowledgeBases.value.findIndex(item => item.id === kb.id)
  if (index > -1) {
    knowledgeBases.value.splice(index, 1)
    ElMessage.success('删除成功')
  }
}

const saveVectorConfig = () => {
  ElMessage.success('配置已保存')
}
</script>

<style scoped>
.knowledge-base {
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
  color: var(--el-text-color-primary);
  margin: 0 0 10px 0;
}

.subtitle {
  color: var(--el-text-color-secondary);
  font-size: 16px;
  margin: 0;
}

.content-card {
  background: var(--el-bg-color-overlay);
  border: 1px solid var(--el-border-color);
  border-radius: 8px;
  box-shadow: none;
  padding: 20px;
}

.tab-content {
  padding: 20px 0;
}

.file-list {
  margin-top: 30px;
}

.list-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 15px;
}

.list-header h3 {
  margin: 0;
  color: var(--el-text-color-primary);
}

.toolbar {
  display: flex;
  gap: 15px;
  margin-bottom: 30px;
}

.kb-grid {
  margin-top: 20px;
}

.kb-card {
  background: var(--el-fill-color);
  border: 1px solid var(--el-border-color);
  border-radius: 8px;
  padding: 20px;
  margin-bottom: 20px;
}

.kb-header {
  display: flex;
  align-items: center;
  margin-bottom: 15px;
}

.kb-icon {
  font-size: 28px;
  color: var(--el-color-primary);
  margin-right: 10px;
}

.kb-header h4 {
  margin: 0;
  font-size: 18px;
  color: var(--el-text-color-primary);
}

.kb-info p {
  margin: 8px 0;
  color: var(--el-text-color-regular);
  font-size: 14px;
}

.kb-actions {
  display: flex;
  gap: 10px;
  margin-top: 15px;
  padding-top: 15px;
  border-top: 1px solid var(--el-border-color);
}
</style>
