const TOKEN_KEY = 'Authorization'

const readBrowserCookie = (key: string) => {
  if (!import.meta.client) return null
  const encodedKey = `${encodeURIComponent(key)}=`
  const item = document.cookie.split('; ').find(cookie => cookie.startsWith(encodedKey))
  if (!item) return null

  return decodeURIComponent(item.slice(encodedKey.length))
}

export const useCookies = () => ({
  get: (key: string) => readBrowserCookie(key),
  set: (key: string, value: string) => {
    if (import.meta.client) {
      document.cookie = `${encodeURIComponent(key)}=${encodeURIComponent(value)}; Path=/; SameSite=Lax`
    }
  },
  remove: (key: string) => {
    if (import.meta.client) {
      document.cookie = `${encodeURIComponent(key)}=; Max-Age=0; Path=/; SameSite=Lax`
    }
  }
})

export const getToken = () => {
  if (import.meta.server) {
    return useCookie<string | null>(TOKEN_KEY, { default: () => null }).value
  }

  return readBrowserCookie(TOKEN_KEY)
}

export const setToken = (token: string) => {
  if (import.meta.server) {
    useCookie<string | null>(TOKEN_KEY, { default: () => null }).value = token
    return token
  }

  document.cookie = `${encodeURIComponent(TOKEN_KEY)}=${encodeURIComponent(token)}; Path=/; SameSite=Lax`
  return token
}

export const removeToken = () => {
  if (import.meta.server) {
    useCookie<string | null>(TOKEN_KEY, { default: () => null }).value = null
    return
  }

  document.cookie = `${encodeURIComponent(TOKEN_KEY)}=; Max-Age=0; Path=/; SameSite=Lax`
}
