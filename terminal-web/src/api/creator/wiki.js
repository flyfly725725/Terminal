import axios from "@/axios"

// 获取创作者知识库分页列表
export function getCreatorWikiPageList(data) {
    return axios.post("/creator/wiki/list", data)
}

// 新增知识库
export function addCreatorWiki(data) {
    return axios.post("/creator/wiki/add", data)
}

// 更新知识库
export function updateCreatorWiki(data) {
    return axios.post("/creator/wiki/update", data)
}

// 删除知识库
export function deleteCreatorWiki(id) {
    return axios.post("/creator/wiki/delete", { id })
}

// 更新知识库发布状态
export function updateCreatorWikiPublishStatus(id, isPublish) {
    return axios.post("/creator/wiki/isPublish/update", { id, isPublish })
}

// 查询知识库目录列表
export function getCreatorWikiCatalogList(id) {
    return axios.post("/creator/wiki/catalog/list", { id })
}

// 更新知识库目录
export function updateCreatorWikiCatalog(id, catalogs) {
    return axios.post("/creator/wiki/catalog/update", { id, catalogs })
}

/**
 * 分页获取当前用户可加入知识库的文章，排除编辑中已经选入目录的文章。
 */
export function getCreatorWikiArticlePageList(data) {
    return axios.post('/creator/wiki/article/list', data)
}
