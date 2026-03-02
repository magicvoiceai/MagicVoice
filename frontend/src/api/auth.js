import request from '@/utils/request'

// 用户名密码登录
export function login(username, password) {
  return request({
    url: '/auth/login',
    method: 'post',
    data: {
      username,
      password
    }
  })
}

// Google登录
export function googleLogin(idToken) {
  return request({
    url: '/auth/google',
    method: 'post',
    data: {
      idToken
    }
  })
}

// GitHub登录
export function githubLogin(code) {
  return request({
    url: '/auth/github',
    method: 'post',
    data: {
      code
    }
  })
}

// 发送魔术链接邮件
export function sendMagicLink(email) {
  return request({
    url: '/auth/email/send-link',
    method: 'post',
    data: {
      email
    }
  })
}

// 验证邮件登录Token
export function verifyEmailToken(token) {
  return request({
    url: `/auth/email/verify?token=${token}`,
    method: 'get'
  })
}

// 注册
export function register(data) {
  return request({
    url: '/auth/register',
    method: 'post',
    data
  })
}

// 登出
export function logout() {
  return request({
    url: '/auth/logout',
    method: 'post'
  })
}

// 获取当前用户信息
export function getUserInfo() {
  return request({
    url: '/auth/user',
    method: 'get'
  })
}

// 刷新token（更新cookie有效期）
export function refreshToken() {
  return request({
    url: '/auth/refresh',
    method: 'post'
  })
}