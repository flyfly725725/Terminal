import axios from "@/axios";

// 获取文章归档分页数据
export function getArchivePageList(data, options) {
    return axios.post("/archive/list", data, options)
}
