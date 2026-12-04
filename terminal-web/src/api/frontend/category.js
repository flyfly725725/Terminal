import axios from "@/axios";

// 获取分类列表
export function getCategoryList(data, options) {
    return axios.post("/category/list", data, options)
}

// 获取分类-文章列表
export function getCategoryArticlePageList(data, options) {
    return axios.post("/category/article/list", data, options)
}

