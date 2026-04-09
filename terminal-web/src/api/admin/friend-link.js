import axios from "@/axios";

export function getFriendLinkPageList(data) {
    return axios.post("/admin/Link/list", data)
}

export function addFriendLink(data) {
    return axios.post("/admin/Link/addLink", data)
}

export function deleteFriendLink(id) {
    return axios.post("/admin/Link/delete", {id})
}

export function updateFriendLink(data) {
    return axios.post("/admin/Link/update", data)
}

export function auditFriendLink(data) {
    return axios.post("/admin/Link/audit", data)
}