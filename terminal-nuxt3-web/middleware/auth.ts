import { getAdminUserInfo } from '~/composables/useAdminAuth'
import { getToken } from '~/composables/useCookie'
import { showMessage } from '~/composables/useUtil'

export default defineNuxtRouteMiddleware(async (to) => {
  const isLoginPage = to.path === '/login' || to.path === '/admin/login'
  const isAdminPage = to.path.startsWith('/admin') && !isLoginPage

  if (!isLoginPage && !isAdminPage) return

  const token = getToken()
  if (!token) {
    if (isAdminPage) {
      if (import.meta.client) showMessage('请先登录', 'warning')
      return navigateTo('/login')
    }
    return
  }

  try {
    const res: any = await getAdminUserInfo()
    if (res?.success) {
      if (isLoginPage) return navigateTo('/admin')
      return
    }
  } catch {
    // 由下面的统一跳转处理无效令牌。
  }

  if (isAdminPage) {
    if (import.meta.client) showMessage('登录已失效，请重新登录', 'warning')
    return navigateTo('/login')
  }
})
