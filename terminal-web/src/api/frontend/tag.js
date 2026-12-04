import axios from "@/axios";

// 获取标签列表
export function getTagList(data, options) {
    return axios.post("/tag/list", data, options)
}

// 获取标签下文章列表
export function getTagArticlePageList(data, options) {
    return axios.post("/tag/article/list", data, options)
}
