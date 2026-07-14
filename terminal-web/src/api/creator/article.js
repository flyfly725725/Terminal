import axios from "@/axios"

// 获取创作者文章分页列表
export function getCreatorArticlePageList(data) {
    return axios.post("/creator/article/list", data)
}

// 获取创作者文章详情
export function getCreatorArticleDetail(id) {
    return axios.post("/creator/article/detail", { id })
}

// 发布文章
export function publishCreatorArticle(data) {
    return axios.post("/creator/article/publish", data)
}

// 更新文章
export function updateCreatorArticle(data) {
    return axios.post("/creator/article/update", data)
}

// 删除文章
export function deleteCreatorArticle(id) {
    return axios.post("/creator/article/delete", { id })
}

// 获取分类select 数据
export function getCategorySelectList() {
    return axios.post("/creator/article/category/all")
}

// 获取标签select 列表数据
export function getTagSelectList() {
    return axios.post("/creator/article/tag/all")
}

// 根据标签名模糊查询
export function searchTags(name) {
    return axios.post("/creator/article/tag/search", {name})
}

