import axios from "@/axios";

// 登录接口
export function login(username, password) {
    return axios.post("/admin/auth/login", {username, password})
}

// 获取登录用户信息
export function getUserInfo() {
    return axios.post("/admin/user/info")
}

// 修改用户密码
export function updateAdminPassword(data) {
    return axios.post("/admin/auth/password/update", data)
}

// 退出登录
export function logout() {
    return axios.post("/admin/auth/logout")
}