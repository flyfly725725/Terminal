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

/**
 * 获取关于我关联文章的标题和 ID。
 */
export const getAboutArticleOptions = () => {
  return useHttp().post('/admin/blog/settings/about/article/select/list')
}

export const uploadFile = (data: FormData) => {
  return useHttp().post('/admin/file/upload', data)
}
