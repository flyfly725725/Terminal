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
