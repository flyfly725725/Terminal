import { getRequestURL, setHeader } from 'h3'

export default defineEventHandler((event) => {
  const config = useRuntimeConfig(event)
  const siteUrl = String(config.public.siteUrl || getRequestURL(event).origin).replace(/\/$/, '')
  setHeader(event, 'content-type', 'text/plain; charset=utf-8')
  return [
    'User-agent: *',
    'Allow: /',
    'Disallow: /admin',
    'Disallow: /creator',
    'Disallow: /user',
    'Disallow: /login',
    `Sitemap: ${siteUrl}/sitemap.xml`
  ].join('\n')
})
