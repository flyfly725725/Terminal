import axios from "@/axios"

// 获取角色分页列表
export function getRolePageList(data) {
    return axios.post("/admin/role/list", data)
}

// 新增角色
export function addRole(data) {
    return axios.post("/admin/role/add", data)
}

// 修改角色
export function updateRole(data) {
    return axios.post("/admin/role/update", data)
}

// 删除角色
export function deleteRole(id) {
    return axios.post("/admin/role/delete", { id })
}

// 获取角色详情
export function getRoleDetail(id) {
    return axios.post("/admin/role/detail", { id })
}
