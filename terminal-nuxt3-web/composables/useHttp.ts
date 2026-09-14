import { getToken, removeToken } from '~/composables/useCookie'

type RequestOptions = {
  method?: string
  body?: any
  params?: Record<string, any>
  headers?: Record<string, string>
}

export const useHttp = () => {
  const getHeaders = (body?: any, extraHeaders: Record<string, string> = {}) => {
    const headers: Record<string, string> = {}

    if (!(typeof FormData !== 'undefined' && body instanceof FormData)) {
      headers['Content-Type'] = 'application/json'
    }

    Object.assign(headers, extraHeaders)

    const token = getToken()
    if (token && !headers.Authorization && !headers.authorization) {
      headers.Authorization = `Bearer ${token}`
    }

    return headers
  }

  const request = async (url: string, options: RequestOptions = {}) => {
    const config = useRuntimeConfig()
    const baseURL = String(config.public.apiBase || '/api').replace(/\/$/, '')
    const fullUrl = url.startsWith('http') ? url : `${baseURL}${url}`
    const fetcher = import.meta.server ? useRequestFetch() : $fetch

    try {
      const response = await fetcher(fullUrl, {
        method: options.method || 'GET',
        body: options.body,
        query: options.params,
        headers: getHeaders(options.body, options.headers)
      } as any)
      return response
    } catch (error: any) {
      const status = error?.status || error?.response?.status
      if (import.meta.client && status === 401) {
        removeToken()
        await navigateTo('/login')
      }
      throw error
    }
  }

  return {
    post: (url: string, data?: any) => request(url, { method: 'POST', body: data }),
    get: (url: string, params?: any) => request(url, { method: 'GET', params }),
    put: (url: string, data?: any) => request(url, { method: 'PUT', body: data }),
    delete: (url: string, params?: any) => request(url, { method: 'DELETE', params })
  }
}
