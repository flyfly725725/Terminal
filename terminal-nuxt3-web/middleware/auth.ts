import { getToken } from '~/composables/useCookie'
import { showMessage } from '~/composables/useUtil'

export default defineNuxtRouteMiddleware((to) => {
  if (!import.meta.client) return

  const token = getToken()

  if (!token && to.path.startsWith('/admin')) {
    showMessage('请先登录', 'warning')
    return navigateTo('/login')
  }

  if (token && to.path === '/login') {
    showMessage('请勿重复登录', 'warning')
    return navigateTo('/admin/index')
  }
})
