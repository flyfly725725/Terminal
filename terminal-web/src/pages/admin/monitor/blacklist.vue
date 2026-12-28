<template>
    <div class="admin-page-stack">
        <section class="admin-surface-card" aria-label="IP 黑名单筛选">
            <form class="admin-toolbar admin-filter-bar" @submit.prevent="applyFilters">
                <Input v-model="filters.ipAddress" class="admin-toolbar-input"
                       placeholder="搜索 IP 地址" aria-label="IP 地址" maxlength="64">
                    <template #leftIcon>
                        <Search :size="15" aria-hidden="true" />
                    </template>
                </Input>
                <div class="admin-toolbar-select">
                    <CreatorSelect v-model="filters.status" :options="statusOptions" label="封禁状态" />
                </div>
                <div class="admin-toolbar-actions">
                    <ButtonBase type="submit" :disabled="unbanPending">查询</ButtonBase>
                    <ButtonBase type="button" variant="outline" :disabled="unbanPending" @click="resetFilters">
                        重置
                    </ButtonBase>
                    <ButtonBase type="button" variant="outline" :disabled="isBusy" @click="getTableData">
                        <RefreshCw :size="15" aria-hidden="true" />
                        刷新
                    </ButtonBase>
                </div>
                <div class="admin-toolbar-spacer">
                    <ButtonBase type="button" :disabled="unbanPending" @click="openBanDialog()">
                        <Plus :size="15" aria-hidden="true" />
                        新增封禁
                    </ButtonBase>
                </div>
            </form>
        </section>

        <section class="admin-surface-card admin-surface-card--table" aria-label="IP 黑名单列表">
            <div class="admin-table-shell" :aria-busy="tableLoading">
                <div v-if="tableLoading" class="admin-table-loading" role="status" aria-label="加载中">
                    <Loader variant="comet" :size="22" />
                </div>
                <table class="admin-table blacklist-table">
                    <thead>
                        <tr>
                            <th scope="col">IP 地址</th>
                            <th scope="col">归属地</th>
                            <th scope="col">状态</th>
                            <th scope="col">过期时间</th>
                            <th scope="col">封禁原因</th>
                            <th scope="col">操作人</th>
                            <th scope="col">创建时间</th>
                            <th scope="col" class="is-right">操作</th>
                        </tr>
                    </thead>
                    <tbody>
                        <tr v-for="row in tableData" :key="row.id">
                            <td class="admin-cell-num">{{ row.ipAddress }}</td>
                            <td>{{ row.location || '未知' }}</td>
                            <td>
                                <span class="admin-badge" :class="statuses[row.status]?.badge">
                                    {{ statuses[row.status]?.label || '—' }}
                                </span>
                            </td>
                            <td class="admin-cell-num">{{ row.expireTime || '永久封禁' }}</td>
                            <td>
                                <span class="admin-cell-truncate blacklist-reason" :title="row.reason">
                                    {{ row.reason || '—' }}
                                </span>
                            </td>
                            <td>{{ row.operatorName || '—' }}</td>
                            <td class="admin-cell-num">{{ row.createTime || '—' }}</td>
                            <td class="is-right">
                                <button v-if="row.status === 1" type="button" class="admin-link-btn"
                                        :disabled="isBusy" @click="confirmUnban(row)">
                                    解封
                                </button>
                                <button v-else type="button" class="admin-link-btn admin-link-btn--danger"
                                        :disabled="isBusy" @click="openBanDialog(row.ipAddress)">
                                    重新封禁
                                </button>
                            </td>
                        </tr>
                        <tr v-if="!tableData.length && !tableLoading">
                            <td colspan="8" class="admin-table-empty">暂无符合条件的封禁记录</td>
                        </tr>
                    </tbody>
                </table>
            </div>

            <CreatorPagination :current="current" :size="size" :total="total" :loading="isBusy" unit="条"
                               @page-change="handlePageChange" @size-change="handleSizeChange" />
        </section>

        <IpBanDialog v-model="banDialogOpen" :preset-ip="presetIp" @success="searchTableData" />
    </div>
</template>

<script setup>
import { computed, onMounted, reactive, ref } from 'vue'
import { ButtonBase, Input, Loader } from 'beui-vue'
import { Plus, RefreshCw, Search } from 'lucide-vue-next'
import { getMonitorIpBlacklistPage } from '@/api/admin/monitor'
import IpBanDialog from '@/components/monitor/IpBanDialog.vue'
import { useCrudTable } from '@/composables/useCrudTable'
import { useMonitorIpActions } from '@/composables/useMonitorIpActions'
import CreatorPagination from '@/layouts/creator/components/CreatorPagination.vue'
import CreatorSelect from '@/layouts/creator/components/CreatorSelect.vue'

const statuses = {
    1: { label: '生效中', badge: 'admin-badge--danger' },
    0: { label: '已解封', badge: '' },
    2: { label: '已过期', badge: 'admin-badge--warning' }
}
const statusOptions = [
    { value: null, label: '全部' },
    ...[1, 0, 2].map(value => ({ value, label: statuses[value].label }))
]
const emptyFilters = { ipAddress: '', status: null }
const filters = reactive({ ...emptyFilters })
const submittedFilters = ref({ ...emptyFilters })
const {
    tableData, tableLoading, current, size, total, getTableData, searchTableData, handleSizeChange
} = useCrudTable({
    fetchApi: getMonitorIpBlacklistPage,
    searchParams: () => submittedFilters.value
})
const { banDialogOpen, presetIp, unbanPending, openBanDialog, confirmUnban } = useMonitorIpActions(refreshAfterUnban)
const isBusy = computed(() => tableLoading.value || unbanPending.value)

onMounted(getTableData)

/**
 * 应用 IP 和封禁状态筛选，并从第一页加载。
 */
function applyFilters() {
    submittedFilters.value = { ipAddress: filters.ipAddress.trim(), status: filters.status }
    return searchTableData()
}

/**
 * 清除筛选并重新列出全部状态。
 */
function resetFilters() {
    Object.assign(filters, emptyFilters)
    return applyFilters()
}

/**
 * 翻页时保留最近提交的筛选条件。
 */
function handlePageChange(page) {
    current.value = page
    return getTableData()
}

/**
 * 解封后刷新当前页，筛选结果缩减时回到最后一个有效页。
 */
async function refreshAfterUnban() {
    await getTableData()
    const lastPage = Math.max(1, Math.ceil(total.value / size.value))
    if (current.value > lastPage) await handlePageChange(lastPage)
}
</script>

<style scoped>
.blacklist-table {
    min-width: 960px;
}

.blacklist-reason {
    max-width: 210px;
}
</style>
