import request from '@/utils/request'

/**
 * 创建支付会话
 * @param {Object} data - 支付数据
 * @param {string} data.productId - 产品ID
 * @param {string} data.successUrl - 支付成功后的跳转URL
 * @returns {Promise<Object>} - 返回包含支付链接的对象
 */
export function createCheckoutSession(data) {
  return request({
    url: '/payment/checkout',
    method: 'post',
    data
  })
}
