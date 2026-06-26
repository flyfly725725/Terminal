import { request } from '@/utils/request'

/**
 * 获取知识库列表
 */
export function getWikiList() {
  return request('/wiki/list')
}

/**
 * 获取知识库目录
 * @param {number} id - 知识库 ID
 */
export function getWikiCatalogs(id) {
  return request('/wiki/catalog/list', { id: Number(id) })
}

/**
 * 获取知识库文章上下页
 * @param {object} data - { wikiId, articleId }
 */
export function getWikiArticlePreNext(data) {
  return request('/wiki/article/preNext', {
    ...data,
    id: Number(data.id),
    articleId: Number(data.articleId)
  })
}
