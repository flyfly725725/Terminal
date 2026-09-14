import { useHttp } from '~/composables/useHttp'

export const getCreatorMemoryPageList = (data: any) => {
  return useHttp().post('/creator/memory/list', data)
}

export const getCreatorMemoryDetail = (id: string | number) => {
  return useHttp().post('/creator/memory/detail', { id })
}

export const addCreatorMemory = (data: any) => {
  return useHttp().post('/creator/memory/add', data)
}

export const updateCreatorMemory = (data: any) => {
  return useHttp().post('/creator/memory/update', data)
}

export const deleteCreatorMemory = (id: string | number) => {
  return useHttp().post('/creator/memory/delete', { id })
}
