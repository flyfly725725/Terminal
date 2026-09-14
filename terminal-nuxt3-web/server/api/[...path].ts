import {
  defineEventHandler,
  getCookie,
  getProxyRequestHeaders,
  getRouterParam,
  proxyRequest
} from 'h3'

export default defineEventHandler((event) => {
  const config = useRuntimeConfig(event)
  const path = getRouterParam(event, 'path') || ''
  const target = `${String(config.apiServerBase).replace(/\/$/, '')}/${path}`
  const headers = getProxyRequestHeaders(event)
  const token = getCookie(event, 'Authorization')

  if (token && !headers.authorization) {
    headers.authorization = `Bearer ${token}`
  }

  return proxyRequest(event, target, { headers })
})
