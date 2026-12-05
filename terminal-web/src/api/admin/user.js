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
    return axios.post("/admin/auth/logout", null, { skipAuthRedirect: true })
}

// 获取用户分页列表
export function getUserPageList(data) {
    return axios.post("/admin/user/list", data)
}

// 新增用户
export function addUser(data) {
    return axios.post("/admin/user/add", data)
}

// 修改用户
export function updateUser(data) {
    return axios.post("/admin/user/update", data)
}

// 删除用户
export function deleteUser(uuid) {
    return axios.post("/admin/user/delete", { uuid })
}

// 获取用户详情
export function getUserDetail(uuid) {
    return axios.post("/admin/user/detail", { uuid })
}

// 更新用户状态（冻结/解冻）
export function updateUserState(uuid, state) {
    return axios.post("/admin/user/state/update", { uuid, state })
}

// 分配用户角色
export function assignUserRole(userUuid, roleKeys) {
    return axios.post("/admin/role/assign", { userUuid, roleKeys })
}

/**
 * 管理员重置指定用户密码为随机临时密码。
 *
 * @param {string} uuid 用户 UUID
 */
export function resetUserPassword(uuid) {
    return axios.post("/admin/user/password/reset", { uuid })
}
