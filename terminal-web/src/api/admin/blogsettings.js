import axios from "@/axios";

// 获取博客设置详情
export function getBlogSettingsDetail() {
    return axios.post("/admin/blog/settings/detail")
}

// 更新博客设置
export function updateBlogSettings(data) {
    return axios.post("/admin/blog/settings/update", data)
}

/**
 * 获取可关联到关于我菜单的文章标题与 ID。
 */
export function getAboutArticleOptions() {
    return axios.post('/admin/blog/settings/about/article/select/list')
}
