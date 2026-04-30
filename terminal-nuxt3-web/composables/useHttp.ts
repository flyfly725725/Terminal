const getBaseURL = () => '/api'

export const useHttp = () => {
  const getHeaders = (body?: BodyInit | FormData | null) => {
    const headers: Record<string, string> = {}

    if (!(body instanceof FormData)) {
      headers['Content-Type'] = 'application/json'
    }

    if (import.meta.client) {
      const cookies = document.cookie.split('; ')
      const cookie = cookies.find(c => c.startsWith('Authorization='))
      const token = cookie ? cookie.split('=')[1] : null
      if (token) {
        headers.Authorization = `Bearer ${token}`
      }
    }

    return headers
  }

  const request = async (url: string, options: any = {}) => {
    const baseURL = getBaseURL()
    const fullUrl = url.startsWith('http') ? url : `${baseURL}${url}`

    try {
      const response = await $fetch(fullUrl, {
        method: options.method || 'GET',
        body: options.body,
        params: options.params,
        headers: getHeaders(options.body)
      })
      return response
    } catch (error: any) {
      if (import.meta.client && error.status === 401) {
        const userStore = useUserStore()
        userStore.logout()
        location.reload()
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
