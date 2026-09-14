import { useHttp } from '~/composables/useHttp'

export const getMemoryPageList = (data: any) => {
  return useHttp().post('/memory/list', data)
}

export const getMemoryDetail = (id: string | number) => {
  return useHttp().post('/memory/detail', { id })
}

export const getMemoryTypeList = () => {
  return useHttp().post('/memory/type')
}
