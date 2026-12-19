<template>
    <div class="admin-page-stack">
        <section class="session-summary" aria-label="在线会话统计" :aria-busy="summaryLoading">
            <div class="admin-surface-card session-stat">
                <span>在线会话</span>
                <strong>{{ summary?.onlineSessionCount ?? '—' }}</strong>
            </div>
            <div class="admin-surface-card session-stat">
                <span>在线用户</span>
                <strong>{{ summary?.onlineUserCount ?? '—' }}</strong>
            </div>
            <div class="admin-surface-card session-stat">
                <span>登录端分布</span>
                <div class="session-distribution">
                    <span v-for="client in clientTypes" :key="client.value">
                        {{ client.label }} <strong>{{ summary?.[client.countKey] ?? '—' }}</strong>
                    </span>
                </div>
            </div>
        </section>

        <section class="admin-surface-card" aria-label="会话筛选">
            <form class="admin-toolbar" @submit.prevent="applyFilters">
                <Input v-model="filters.keyword" class="admin-toolbar-input"
                       placeholder="搜索用户名、昵称或邮箱" aria-label="用户关键词" maxlength="254">
                    <template #leftIcon>
                        <Search :size="15" aria-hidden="true" />
                    </template>
                </Input>
                <Input v-model="filters.loginIp" class="admin-toolbar-input"
                       placeholder="搜索登录 IP" aria-label="登录 IP" maxlength="64" />
                <div class="admin-toolbar-select">
                    <CreatorSelect v-model="filters.clientType" :options="clientOptions" label="登录端" />
                </div>
                <div class="admin-toolbar-actions">
                    <ButtonBase type="submit" :disabled="actionPending">查询</ButtonBase>
                    <ButtonBase type="button" variant="outline" :disabled="actionPending" @click="resetFilters">
                        重置
                    </ButtonBase>
                    <ButtonBase type="button" variant="outline" :disabled="isBusy" @click="refreshSessions">
                        <RefreshCw :size="15" aria-hidden="true" />
                        刷新
                    </ButtonBase>
                </div>
            </form>
        </section>

        <section class="admin-surface-card admin-surface-card--table" aria-label="在线会话列表">
            <div class="admin-table-shell" :aria-busy="tableLoading">
                <div v-if="tableLoading" class="admin-table-loading" role="status" aria-label="加载中">
                    <Loader variant="comet" :size="22" />
                </div>
                <table class="admin-table session-table">
                    <thead>
                        <tr>
                            <th scope="col">用户信息</th>
                            <th scope="col">登录端</th>
                            <th scope="col">设备与浏览器</th>
                            <th scope="col">登录 IP</th>
                            <th scope="col">登录时间</th>
                            <th scope="col">剩余有效期</th>
                            <th scope="col">脱敏 Token</th>
                            <th scope="col" class="is-right">操作</th>
                        </tr>
                    </thead>
                    <tbody>
                        <tr v-for="session in tableData" :key="session.sessionKey">
                            <td>
                                <div class="session-user">
                                    <Avatar :name="session.nickname || session.username || '用户'"
                                            :src="session.avatar || undefined" size="sm" />
                                    <div class="session-user-details">
                                        <strong>{{ session.nickname || session.username || session.userUuid }}</strong>
                                        <span v-if="session.username && session.username !== session.nickname"
                                              class="session-muted">{{ session.username }}</span>
                                        <div v-if="session.roles?.length || session.isCurrent" class="admin-badge-list">
                                            <span v-for="role in session.roles" :key="role" class="admin-badge"
                                                  :class="roleBadges[role]?.style">
                                                {{ roleBadges[role]?.label || role }}
                                            </span>
                                            <span v-if="session.isCurrent" class="admin-badge admin-badge--success">
                                                当前会话
                                            </span>
                                        </div>
                                    </div>
                                </div>
                            </td>
                            <td>
                                <span class="admin-badge" :class="clientBadges[session.clientType]">
                                    {{ session.clientTypeName }}
                                </span>
                            </td>
                            <td>
                                <div class="session-device">{{ session.os || '未知设备' }}</div>
                                <span v-if="session.browser && session.browser !== session.os" class="session-muted">
                                    {{ session.browser }}
                                </span>
                            </td>
                            <td class="admin-cell-num">{{ session.loginIp || '—' }}</td>
                            <td class="admin-cell-num">{{ session.loginTime || '—' }}</td>
                            <td>{{ formatSessionTimeout(session.timeoutSeconds) }}</td>
                            <td class="admin-cell-num"><code>{{ session.tokenMask }}</code></td>
                            <td class="is-right">
                                <div class="session-row-actions">
                                    <ButtonBase type="button" variant="outline" size="sm"
                                                :disabled="session.isCurrent || isBusy"
                                                @click="confirmKickout(session, false)">
                                        强制下线
                                    </ButtonBase>
                                    <ButtonBase type="button" variant="outline" size="sm" :disabled="isBusy"
                                                @click="confirmKickout(session, true)">
                                        踢出全部
                                    </ButtonBase>
                                </div>
                            </td>
                        </tr>
                        <tr v-if="!tableData.length && !tableLoading">
                            <td colspan="8" class="admin-table-empty">暂无符合条件的在线会话</td>
                        </tr>
                    </tbody>
                </table>
            </div>

            <CreatorPagination :current="current" :size="size" :total="total" :loading="tableLoading || actionPending"
                               unit="个会话" @page-change="handlePageChange" @size-change="handleSizeChange" />
        </section>
    </div>
</template>

<script setup>
import { computed, inject, onMounted, reactive, ref } from 'vue'
import { Avatar, ButtonBase, Input, Loader } from 'beui-vue'
import { RefreshCw, Search } from 'lucide-vue-next'
import CreatorPagination from '@/layouts/creator/components/CreatorPagination.vue'
import CreatorSelect from '@/layouts/creator/components/CreatorSelect.vue'
import {
    getOnlineSessionPageList, getOnlineSessionSummary, kickoutOnlineSession, kickoutUserSessions
} from '@/api/admin/session'
import { formatSessionTimeout } from '@/composables/sessionDevice'
import { useCrudTable } from '@/composables/useCrudTable'
import { showMessage } from '@/composables/util'

const clientTypes = [
    { value: 'WEB', label: 'PC 前台', countKey: 'webCount' },
    { value: 'ADMIN', label: '管理后台', countKey: 'adminCount' },
    { value: 'MP', label: '小程序', countKey: 'mpCount' }
]
const clientOptions = [{ value: null, label: '全部登录端' }, ...clientTypes]
const clientBadges = { WEB: 'admin-badge--primary', ADMIN: 'admin-badge--warning', MP: 'admin-badge--success' }
const roleBadges = {
    ADMIN: { label: '管理员', style: 'admin-badge--danger' },
    CREATOR: { label: '创作者', style: 'admin-badge--warning' },
    READER: { label: '阅读者' }
}
const emptyFilters = { keyword: '', loginIp: '', clientType: null }
const filters = reactive({ ...emptyFilters })
const submittedFilters = ref({ ...emptyFilters })
const summary = ref(null)
const summaryLoading = ref(false)
const actionPending = ref(false)
const confirmAction = inject('confirmCreatorAction')
const {
    tableData, tableLoading, current, size, total, getTableData, searchTableData, handleSizeChange
} = useCrudTable({
    fetchApi: getOnlineSessionPageList,
    searchParams: () => submittedFilters.value
})
const isBusy = computed(() => tableLoading.value || summaryLoading.value || actionPending.value)

onMounted(refreshSessions)

/**
 * 提交筛选条件并从第一页查询会话。
 */
function applyFilters() {
    submittedFilters.value = { ...filters, keyword: filters.keyword.trim(), loginIp: filters.loginIp.trim() }
    return searchTableData()
}

/**
 * 清空筛选并重新查询全部设备。
 */
function resetFilters() {
    Object.assign(filters, emptyFilters)
    return applyFilters()
}

/**
 * 切换页码并继续使用最近提交的筛选条件。
 */
function handlePageChange(page) {
    current.value = page
    return getTableData()
}

/**
 * 刷新当前页和全局统计，保留筛选条件。
 */
function refreshSessions() {
    return Promise.all([getTableData(), loadSummary()])
}

/**
 * 更新在线设备统计，失败时由请求拦截器提示。
 */
async function loadSummary() {
    summaryLoading.value = true
    try {
        const response = await getOnlineSessionSummary()
        if (response.success) summary.value = response.data
    } catch {
        // 保留上一次的统计。
    } finally {
        summaryLoading.value = false
    }
}

/**
 * 确认下线范围，成功后即时更新会话和统计。
 */
async function confirmKickout(session, allDevices) {
    if (isBusy.value || (!allDevices && session.isCurrent)) return
    const account = session.nickname || session.username || session.userUuid
    const question = allDevices
        ? `确定踢出「${account}」的全部设备吗？如果是当前账号，会保留本次操作所用的会话。`
        : `确定下线「${account}」的${session.clientTypeName}会话吗？`
    actionPending.value = true
    try {
        await confirmAction(question, allDevices ? '踢出全部设备' : '强制下线')
        const response = allDevices
            ? await kickoutUserSessions(session.userUuid)
            : await kickoutOnlineSession(session.userUuid, session.sessionKey)
        if (response.success) {
            showMessage(allDevices ? `已下线 ${response.data} 个会话` : '会话已下线')
        }
        await refreshSessions()
    } catch (error) {
        if (error?.errorCode === '20056') await refreshSessions()
    } finally {
        actionPending.value = false
    }
}
</script>

<style scoped>
.session-summary {
    display: grid;
    grid-template-columns: minmax(125px, 1fr) minmax(125px, 1fr) minmax(260px, 2fr);
    gap: 12px;
}

.session-stat {
    display: grid;
    align-content: start;
    gap: 8px;
    box-shadow: none;
}

.session-stat > span,
.session-muted {
    color: var(--admin-muted);
    font-size: 12px;
}

.session-stat > strong {
    font-size: 24px;
    font-variant-numeric: tabular-nums;
    line-height: 1.15;
}

.session-distribution {
    display: flex;
    flex-wrap: wrap;
    gap: 6px 16px;
    font-size: 13px;
}

.session-distribution strong {
    margin-left: 4px;
    font-variant-numeric: tabular-nums;
}

.session-table { min-width: 1010px; }
.session-user { display: flex; align-items: flex-start; gap: 8px; min-width: 145px; }
.session-user-details { display: grid; gap: 3px; min-width: 0; overflow-wrap: anywhere; }
.session-device { font-weight: 500; }
.session-row-actions { display: flex; justify-content: flex-end; gap: 6px; white-space: nowrap; }

@media (max-width: 720px) {
    .session-summary { grid-template-columns: repeat(2, minmax(0, 1fr)); }
    .session-stat:last-child { grid-column: 1 / -1; }
}
</style>
