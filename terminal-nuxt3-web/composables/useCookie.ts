export const useCookies = (key: string) => {
  return useState<Record<string, any>>('cookies', () => ({
    get: (k: string) => {
      if (import.meta.client) {
        const cookies = document.cookie.split('; ')
        const cookie = cookies.find(c => c.startsWith(`${k}=`))
        return cookie ? cookie.split('=')[1] : null
      }
      return null
    },
    set: (k: string, value: string) => {
      if (import.meta.client) {
        document.cookie = `${k}=${value}; path=/`
      }
    },
    remove: (k: string) => {
      if (import.meta.client) {
        document.cookie = `${k}=; expires=Thu, 01 Jan 1970 00:00:00 GMT; path=/`
      }
    }
  }))
}

export const getToken = () => {
  if (import.meta.client) {
    const cookies = document.cookie.split('; ')
    const cookie = cookies.find(c => c.startsWith('Authorization='))
    return cookie ? cookie.split('=')[1] : null
  }
  return null
}

export const setToken = (token: string) => {
  if (import.meta.client) {
    document.cookie = `Authorization=${token}; path=/`
  }
}

export const removeToken = () => {
  if (import.meta.client) {
    document.cookie = 'Authorization=; expires=Thu, 01 Jan 1970 00:00:00 GMT; path=/'
  }
}
