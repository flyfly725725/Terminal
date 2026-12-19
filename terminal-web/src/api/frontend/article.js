import axios from "@/axios";

// 获取文章列表
export function getArticlePageList(data) {
    return axios.post("/article/list", data)
}

/**
 * 请求随机文章，允许传入当前文章和最近漫步记录以减少重复。
 */
export function getRandomArticle(data = {}) {
    return axios.post('/article/random', data)
}

// 获取文章详情
export function getArticleDetail(articleId, markdownOnly = false, preview = false, options) {
    return axios.post("/article/detail", {articleId, markdownOnly, preview}, options)
}
