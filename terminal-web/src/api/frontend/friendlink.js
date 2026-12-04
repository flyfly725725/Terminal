import axios from "@/axios";

// 获取友链列表
export function getFriendLinkList(options) {
    return axios.post("/friendLink/list", null, options)
}

// 添加友链
export function addFriendLink(data, options) {
    return axios.post("/friendLink/addLink", data, options)
}
