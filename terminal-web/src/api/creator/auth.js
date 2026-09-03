import axios from "@/axios"

// 创作者登录
export function creatorLogin(username, password) {
    return axios.post("/admin/auth/login", { username, password })
}

// 创作者注册
export function creatorRegister(email, code, password) {
    return axios.post("/admin/auth/register", { email, code, password })
}

// 发送验证码
export function sendVerificationCode(email) {
    return axios.post("/admin/auth/sendCode", { email })
}

// 创作者登出
export function creatorLogout() {
    return axios.post("/admin/auth/logout")
}

// 修改密码
export function updatePassword(email, password, rePassword) {
    return axios.post("/admin/auth/password/update", { email, password, rePassword })
}

// 获取登录用户信息
export function getUserInfo() {
    return axios.post("/creator/user/info")
}

// 更新用户信息
export function updateCreatorInfo(data) {
    return axios.post("/creator/user/update", data)
}

// 上传个人头像
export function uploadCreatorAvatar(form) {
    return axios.post("/creator/user/avatar/upload", form, { timeout: 30000 })
}

// 发送邮箱换绑验证码
export function sendCreatorEmailChangeCode(email) {
    return axios.post("/creator/user/email/code/send", { email })
}

// 修改创作者密码
export function updateCreatorPassword(data) {
    return axios.post("/creator/user/password/update", data)
}
