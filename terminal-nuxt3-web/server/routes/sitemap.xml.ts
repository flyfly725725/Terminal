import { getRequestURL, setHeader } from 'h3'

type SitemapItem = { path: string; lastmod?: string }

const escapeXml = (value: string) => String(value)
  .replace(/&/g, '&amp;')
  .replace(/</g, '&lt;')
  .replace(/>/g, '&gt;')
  .replace(/"/g, '&quot;')
  .replace(/'/g, '&apos;')

const normalizeItems = (data: any): any[] => {
  if (Array.isArray(data)) return data
  if (Array.isArray(data?.records)) return data.records
  return []
}

export default defineEventHandler(async (event) => {
  const config = useRuntimeConfig(event)
  const siteUrl = String(config.public.siteUrl || getRequestURL(event).origin).replace(/\/$/, '')
  const base = String(config.apiServerBase).replace(/\/$/, '')
  const items: SitemapItem[] = [
    { path: '/' },
    { path: '/archive/list' },
    { path: '/category/list' },
    { path: '/tag/list' },
    { path: '/friend/list' },
    { path: '/wiki/list' },
    { path: '/memory/list' }
  ]

  try {
    const [articleResponse, wikiResponse] = await Promise.all([
      $fetch<any>(`${base}/article/list`, { method: 'POST', body: { current: 1, size: 1000 } }),
      $fetch<any>(`${base}/wiki/list`, { method: 'POST' })
    ])

    for (const article of normalizeItems(articleResponse?.data)) {
      if (article?.id) items.push({ path: `/article/${article.id}`, lastmod: article.createTime || article.updateTime })
    }
    for (const wiki of normalizeItems(wikiResponse?.data)) {
      if (wiki?.id) items.push({ path: `/wiki/${wiki.id}`, lastmod: wiki.updateTime || wiki.createTime })
    }
  } catch {
    // 保留静态入口，后端暂时不可用时搜索引擎仍可抓取站点结构。
  }

  const seen = new Set<string>()
  const urls = items.filter(item => {
    if (seen.has(item.path)) return false
    seen.add(item.path)
    return true
  }).map(item => {
    const lastmod = item.lastmod ? `<lastmod>${escapeXml(String(item.lastmod).replace(/\//g, '-'))}</lastmod>` : ''
    return `<url><loc>${escapeXml(siteUrl + item.path)}</loc>${lastmod}</url>`
  }).join('')

  setHeader(event, 'content-type', 'application/xml; charset=utf-8')
  setHeader(event, 'cache-control', 'public, max-age=300, stale-while-revalidate=3600')
  return `<?xml version="1.0" encoding="UTF-8"?><urlset xmlns="http://www.sitemaps.org/schemas/sitemap/0.9">${urls}</urlset>`
})
