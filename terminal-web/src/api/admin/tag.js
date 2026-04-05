import axios from "@/axios";

// 获取标签列表
export function getTagList(data) {
    return axios.post("/admin/tag/list", data)
}

// 添加标签
export function addTag(data) {
    return axios.post("/admin/tag/add", data)
}

// 删除标签
export function deleteTag(id) {
    return axios.post("/admin/tag/delete", {id})
}

// 根据标签名模糊查询
export function searchTags(name) {
    return axios.post("/admin/tag/search", {name})
}

// 获取标签 select 列表数据
export function getTagSelectList() {
    return axios.post("/admin/tag/select/list")
}
