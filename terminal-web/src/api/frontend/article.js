import axios from "@/axios";

// 获取文章列表
export function getArticlePageList(data) {
    return axios.post("/article/list", data)
}

// 获取文章详情
export function getArticleDetail(articleId, markdownOnly = false, preview = false, options) {
    return axios.post("/article/detail", {articleId, markdownOnly, preview}, options)
}
