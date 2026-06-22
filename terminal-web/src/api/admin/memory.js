import axios from "@/axios";

// 获取碎记分页数据
export function getMemoryPageList(data) {
    return axios.post("/admin/memory/list", data)
}

// 获取碎记详情
export function getMemoryDetail(id) {
    return axios.post("/admin/memory/detail", {id})
}

// 新增碎记
export function addMemory(data) {
    return axios.post("/admin/memory/add", data)
}

// 更新碎记
export function updateMemory(data) {
    return axios.post("/admin/memory/update", data)
}

// 删除碎记
export function deleteMemory(id) {
    return axios.post("/admin/memory/delete", {id})
}
