import axios from "@/axios"

// 获取创作者碎记分页列表
export function getCreatorMemoryPageList(data) {
    return axios.post("/creator/memory/list", data)
}

// 获取碎记详情
export function getCreatorMemoryDetail(id) {
    return axios.post("/creator/memory/detail", { id })
}

// 新增碎记
export function addCreatorMemory(data) {
    return axios.post("/creator/memory/add", data)
}

// 更新碎记
export function updateCreatorMemory(data) {
    return axios.post("/creator/memory/update", data)
}

// 删除碎记
export function deleteCreatorMemory(id) {
    return axios.post("/creator/memory/delete", { id })
}
