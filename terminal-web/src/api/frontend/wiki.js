import axios from "@/axios";

// 获取知识库列表
export function getWikiList(options) {
    return axios.post("/wiki/list", null, options)
}

// 获取知识库文章上下页
export function getWikiArticlePreNext(data, options) {
    return axios.post("/wiki/article/preNext", data, options)
}

// 获取知识库目录
export function getWikiCatalogs(id, options) {
    return axios.post("/wiki/catalog/list", { id }, options)
}
