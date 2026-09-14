import { useHttp } from '~/composables/useHttp'

export const getCreatorArticlePageList = (data: any) => {
  return useHttp().post('/creator/article/list', data)
}

export const getCreatorArticleDetail = (id: string | number) => {
  return useHttp().post('/creator/article/detail', { id })
}

export const publishCreatorArticle = (data: any) => {
  return useHttp().post('/creator/article/publish', data)
}

export const updateCreatorArticle = (data: any) => {
  return useHttp().post('/creator/article/update', data)
}

export const deleteCreatorArticle = (id: string | number) => {
  return useHttp().post('/creator/article/delete', { id })
}

export const getCreatorCategorySelectList = () => {
  return useHttp().post('/creator/article/category/all')
}

export const getCreatorTagSelectList = () => {
  return useHttp().post('/creator/article/tag/all')
}

export const searchCreatorTags = (name: string) => {
  return useHttp().post('/creator/article/tag/search', { name })
}
