import { getToken } from '~/composables/useCookie'
import { getCreatorUserInfo } from '~/composables/useCreatorAuth'
import { useFrontendUserStore } from '~/stores/frontend-user'
import { useCreatorStore } from '~/stores/creator'

export default defineNuxtRouteMiddleware(async (to) => {
  const token = getToken()
  if (!token) return navigateTo('/login')

  const frontendUserStore = useFrontendUserStore()
  const userInfo = frontendUserStore.userInfo?.uuid
    ? frontendUserStore.userInfo
    : await frontendUserStore.fetchUserInfo()
  const roles = userInfo?.roles || []
  const isCreator = roles.includes('CREATOR')
  const isReader = roles.includes('READER')

  if (!isCreator && !isReader) return navigateTo('/')

  const isCreatorOnlyRoute = to.path.startsWith('/creator/article')
    || to.path.startsWith('/creator/wiki')
    || to.path.startsWith('/creator/memory')
  if (!isCreator && isCreatorOnlyRoute) return navigateTo('/creator')

  const creatorStore = useCreatorStore()
  if (!creatorStore.isLogined || !creatorStore.creatorInfo?.nickName) {
    try {
      const res: any = await getCreatorUserInfo()
      if (res?.success) {
        creatorStore.creatorInfo = res.data || {}
        creatorStore.isLogined = true
      }
    } catch {
      if (isCreator) return navigateTo('/')
    }
  }
})
