import axios from "@/axios";

// 获取碎记分页数据
export function getMemoryPageList(data) {
    return axios.post("/memory/list", data)
}

// 获取碎记详情
export function getMemoryDetail(id) {
    return axios.post("/memory/detail", {id})
}

// 获取碎记类型列表
export function getMemoryTypeList() {
    return axios.post("/memory/type")
}
