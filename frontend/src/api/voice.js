import request from '@/utils/request'

/**
 * 音色设计
 * @param {Object} data - 请求数据
 * @param {string} data.language - 语言（auto/chinese/english）
 * @param {string} data.voiceDescription - 音色描述
 * @param {string} data.targetText - -目标文本
 * @returns {Promise} - 返回任务ID (Long)
 */
export function voiceDesign(data) {
  return request({
    url: '/voice/voice-design',
    method: 'post',
    data
  })
}

/**
 * 查询语音任务状态
 * @param {string} taskId - 任务ID
 * @returns {Promise} - 返回任务状态信息
 */
export function getVoiceTaskStatus(taskId) {
  return request({
    url: `/voice/task/${taskId}`,
    method: 'get'
  })
}

/**
 * 音色设计（异步任务）
 * @param {Object} data - 请求数据
 * @param {string} data.language - 语言（auto/chinese/english）
 * @param {string} data.voice_description - 音色描述
 * @param {string} data.text - 目标文本
 * @returns {Promise} - 返回任务信息
 */
export function voiceDesignAsync(data) {
  return request({
    url: '/voice/voice-design-async',
    method: 'post',
    data
  })
}

/**
 * 声音变换
 * @param {FormData} formData - 表单数据
 * @param {File} formData.source_audio - 源音频文件
 * @param {File} formData.target_audio - 参考音频文件
 * @param {boolean} formData.convert_style - 是否转换风格
 * @returns {Promise} - 返回任务ID (Long)
 */
export function voiceConvert(formData) {
  return request({
    url: '/voice/voice-convert',
    method: 'post',
    data: formData,
    headers: {
      'Content-Type': 'multipart/form-data'
    }
  })
}

/**
 * 音色克隆
 * @param {FormData} formData - 表单数据
 * @param {File} formData.ref_audio - 参考音频文件
 * @param {string} formData.ref_text - 参考文本
 * @param {string} formData.target_text - 目标文本
 * @param {string} formData.language - 语言（Chinese/English）
 * @param {boolean} formData.use_xvector_only - 是否仅使用xvector
 * @param {string} formData.model_size - 模型大小（1.7B/1.4B）
 * @returns {Promise} - 返回任务ID (Long)
 */
export function voiceClone(formData) {
  return request({
    url: '/voice/voice-clone',
    method: 'post',
    data: formData,
    headers: {
      'Content-Type': 'multipart/form-data'
    }
  })
}

/**
 * 音色克隆（异步任务）
 * @param {FormData} formData - 表单数据
 * @param {File} formData.ref_audio - 参考音频文件
 * @param {string} formData.ref_text - 参考文本
 * @param {string} formData.target_text - 目标文本
 * @param {string} formData.language - 语言（Chinese/English）
 * @param {boolean} formData.use_xvector_only - 是否仅使用xvector
 * @param {string} formData.model_size - 模型大小（1.7B/1.4B）
 * @returns {Promise} - 返回任务信息
 */
export function voiceCloneAsync(formData) {
  return request({
    url: '/voice/voice-clone-async',
    method: 'post',
    data: formData,
    headers: {
      'Content-Type': 'multipart/form-data'
    }
  })
}

/**
 * 获取我的声音模型列表
 * @param {Object} params - 查询参数
 * @returns {Promise} - 返回声音模型列表
 */
export function getVoiceModels(params) {
  return request({
    url: '/voice/models/list',
    method: 'get',
    params
  })
}

/**
 * 获取公开的声音模型列表
 * @param {Object} params - 查询参数
 * @returns {Promise} - 返回公开声音模型列表
 */
export function getPublicVoiceModels(params) {
  return request({
    url: '/voice/models/public',
    method: 'get',
    params
  })
}

/**
 * 保存克隆声音模型
 * @param {FormData} formData - 包含 data (JSON 字符串: { modelName, modelDesc, language }) 和 file (音频文件)
 * @returns {Promise}
 */
export function saveCloneVoiceModel(formData) {
  return request({
    url: '/voice/models/save-clone',
    method: 'post',
    data: formData,
    headers: {
      'Content-Type': 'multipart/form-data'
    }
  })
}

/**
 * 保存设计声音模型
 * @param {Object} data - 请求体
 * @param {string} data.modelName - 模型名称
 * @param {string} data.modelDesc - 模型描述
 * @param {string} data.language - 语言
 * @param {string} data.designRef - 音色描述 (对应之前的 voice_description)
 * @returns {Promise}
 */
export function saveDesignVoiceModel(data) {
  return request({
    url: '/voice/models/save-design',
    method: 'post',
    data
  })
}

/**
 * 删除声音模型
 * @param {number|string} id - 模型ID
 * @returns {Promise}
 */
export function deleteVoiceModel(id) {
  return request({
    url: `/voice/models/${id}`,
    method: 'delete'
  })
}

/**
 * 获取声音模型详情
 * @param {number|string} id - 模型ID
 * @returns {Promise}
 */
export function getVoiceModelDetail(id) {
  return request({
    url: `/voice/models/${id}`,
    method: 'get'
  })
}

/**
 * 获取声音模型封面 URL
 * @param {number|string} id - 模型ID
 * @returns {string}
 */
export function getVoiceModelCoverUrl(id) {
  const baseUrl = import.meta.env.VITE_API_BASE_URL || ''
  return `${baseUrl}/voice/models/${id}/cover`
}

/**
 * 更新声音模型
 * @param {number|string} id - 模型ID
 * @param {FormData} formData - 包含模型信息的表单数据
 * @returns {Promise}
 */
export function updateVoiceModel(id, formData) {
  return request({
    url: `/voice/models/${id}`,
    method: 'put',
    data: formData,
    headers: {
      'Content-Type': 'multipart/form-data'
    }
  })
}

/**
 * 获取声音模型音频流地址
 * @param {number|string} id - 模型ID
 * @returns {string} - 返回音频流URL
 */
export function getVoiceModelAudioUrl(id) {
  const baseUrl = import.meta.env.VITE_API_BASE_URL || ''
  return `${baseUrl}/voice/models/download/${id}`
}

/**
 * 使用模型生成语音
 * @param {Object} data - 请求数据
 * @param {number|string} data.modelId - 模型 ID
 * @param {string} data.targetText - 目标文本
 * @param {string} data.language - 语言
 * @returns {Promise} - 返回任务ID (String)
 */
export function voiceModelGenerate(data) {
  return request({
    url: '/voice/models/generate',
    method: 'post',
    data
  })
}

/**
 * 获取源文件 URL
 * @param {string} fileName - 文件名
 * @returns {string} - 返回完整的音频访问 URL
 */
export function getSourceFileUrl(fileName) {
  const baseUrl = import.meta.env.VITE_API_BASE_URL || ''
  return `${baseUrl}/voice/source-file/${fileName}`
}
