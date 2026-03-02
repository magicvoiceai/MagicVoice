import request from '@/utils/request'

// 获取当前用户完整资料
export function getUserProfile() {
  return request({
    url: '/user/profile',
    method: 'get'
  })
}

// 获取用户信用点信息
export function getUserCredits() {
  return request({
    url: '/user/credits',
    method: 'get'
  })
}

// 获取信用点使用记录
export function getCreditHistory(params) {
  return request({
    url: '/user/credits/logs',
    method: 'get',
    params: {
      page: params.page || 1,
      limit: params.pageSize || 20
    }
  })
}

// 获取订单记录
export function getOrders(params) {
  return request({
    url: '/user/orders',
    method: 'get',
    params
  })
}

// 获取订单历史
export function getOrderHistory(params) {
  return request({
    url: '/user/orders/history',
    method: 'get',
    params
  })
}

// 创建订单
export function createOrder(data) {
  return request({
    url: '/user/orders',
    method: 'post',
    data
  })
}
