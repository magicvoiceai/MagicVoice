import request from '@/utils/request'

export const baseURL = import.meta.env.VITE_API_BASE_URL || 'http://localhost:8080/api'
/**
 * 根据资产ID获取asset资源。
 * @param {string} assetId - 资产iD。
 * @returns {Promise} 返回一个 Promise，包含请求的音频资源。
 */
export function getAsset(assetId) {
  return request({
    url: '/asset/download/id/'+{assetId},
    method: 'get'
  })
}

export function getAssetUrl(assetId){
    return baseURL+"/asset/download/id/"+assetId
}