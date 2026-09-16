import { request, uploadFile } from '@/utils/request'

/**
 * 邮箱密码登录
 */
export function login(email, password) {
  return request('/auth/login', { email, password })
}

/**
 * 邮箱注册
 */
export function register(email, code, password) {
  return request('/auth/register', { email, code, password })
}

/**
 * 发送注册验证码
 */
export function sendVerificationCode(email) {
  return request('/auth/code/send', { email })
}

/**
 * 获取当前登录用户的基础资料
 */
export function getUserInfo() {
  return request('/user/info')
}

/**
 * 获取当前登录用户的个人资料详情
 */
export function getProfileInfo() {
  return request('/creator/user/info')
}

/**
 * 更新当前登录用户资料
 */
export function updateUserInfo(data) {
  return request('/creator/user/update', data)
}

/**
 * 发送换绑邮箱验证码
 */
export function sendEmailChangeCode(email) {
  return request('/creator/user/email/code/send', { email })
}

/**
 * 上传用户头像
 */
export function uploadAvatar(filePath) {
  return uploadFile('/creator/user/avatar/upload', filePath)
}

/**
 * 修改登录密码
 */
export function updatePassword(data) {
  return request('/creator/user/password/update', data)
}

/**
 * 退出登录
 */
export function logout() {
  return request('/auth/logout')
}
