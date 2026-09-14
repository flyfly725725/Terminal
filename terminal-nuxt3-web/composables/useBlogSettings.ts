import { useHttp } from '~/composables/useHttp'

export const getBlogSettingsDetail = () => {
  return useHttp().post('/blog/settings/detail')
}

export const getAdminBlogSettingsDetail = () => {
  return useHttp().post('/admin/blog/settings/detail')
}

export const updateBlogSettings = (data: any) => {
  return useHttp().post('/admin/blog/settings/update', data)
}

export const uploadFile = (data: FormData) => {
  return useHttp().post('/admin/file/upload', data)
}
