import axios from "@/axios";

// 获取仪表盘基础信息（文章数、分类数、标签数、总浏览量）
export function getBaseStatisticsInfo() {
    return axios.post("/admin/dashboard/statistics")
}

// 获取仪表盘文章发布热点统计信息
export function getPublishArticleStatisticsInfo() {
    return axios.post("/admin/dashboard/publishArticle/statistics")
}

// 获取仪表盘最近一周 PV 访问量信息
export function getArticlePVStatisticsInfo() {
    return axios.post("/admin/dashboard/pv/statistics")
}

// 获取仪表盘分类分布信息
export function getCategoryDistributionInfo() {
    return axios.post("/admin/dashboard/category")
}

// 获取仪表盘标签分布信息
export function getTagDistributionInfo() {
    return axios.post("/admin/dashboard/tag")
}

// 并发获取仪表盘所有统计信息
export function getDashboardStatisticsInfo() {
    return Promise.all([
        getBaseStatisticsInfo(),
        getPublishArticleStatisticsInfo(),
        getArticlePVStatisticsInfo(),
        getCategoryDistributionInfo(),
        getTagDistributionInfo()
    ])
}
