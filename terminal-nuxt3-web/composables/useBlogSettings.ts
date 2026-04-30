import { useHttp } from '~/composables/useHttp'

export const getBlogSettingsDetail = () => {
  if (!import.meta.client) return Promise.resolve({ success: false })
  return useHttp().post('/blog/settings/detail')
}

export const updateBlogSettings = (data: any) => {
  return useHttp().post('/admin/blog/settings/update', data)
}

export const uploadFile = (data: FormData) => {
  return useHttp().post('/admin/file/upload', data)
}
