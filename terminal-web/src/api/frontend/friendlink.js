import axios from "@/axios";

// 获取友链列表
export function getFriendLinkList() {
    return axios.post("/friendLink/list")
}

// 添加友链
export function addFriendLink(data) {
    return axios.post("/friendLink/addLink", data)
}
