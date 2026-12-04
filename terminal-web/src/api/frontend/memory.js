import axios from "@/axios";

// 获取碎记分页数据
export function getMemoryPageList(data, options) {
    return axios.post("/memory/list", data, options)
}

// 获取碎记详情
export function getMemoryDetail(id, options) {
    return axios.post("/memory/detail", { id }, options)
}

// 获取碎记类型列表
export function getMemoryTypeList(options) {
    return axios.post("/memory/type", null, options)
}
