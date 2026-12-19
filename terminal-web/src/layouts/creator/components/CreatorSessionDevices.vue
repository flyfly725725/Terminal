<template>
    <section class="device-panel" aria-label="登录设备" :aria-busy="loading">
        <div class="device-toolbar">
            <p>查看账号的在线设备，也可以下线其他设备。</p>
            <div class="device-toolbar-actions">
                <ButtonBase type="button" variant="outline" :disabled="isBusy" @click="loadDevices">
                    <RefreshCw :size="15" aria-hidden="true" />
                    刷新
                </ButtonBase>
                <ButtonBase type="button" variant="outline" :disabled="isBusy || !hasOtherDevices"
                            @click="confirmKickout()">
                    下线其他全部设备
                </ButtonBase>
            </div>
        </div>

        <div v-if="loading && !devices.length" class="device-empty" role="status" aria-label="加载登录设备">
            <Loader variant="comet" :size="22" />
        </div>
        <p v-else-if="loadFailed && !devices.length" class="device-empty" role="status">加载登录设备失败，请刷新重试。</p>
        <p v-else-if="!devices.length" class="device-empty" role="status">暂无在线设备</p>
        <ul v-else class="device-list">
            <li v-for="device in devices" :key="device.sessionKey" class="device-row">
                <div class="device-icon">
                    <component :is="clientIcons[device.clientType] || MonitorSmartphone"
                               :size="20" aria-hidden="true" />
                </div>
                <div class="device-body">
                    <div class="device-heading">
                        <strong>{{ device.browser || device.clientTypeName }}</strong>
                        <span v-if="device.os && device.os !== device.browser">{{ device.os }}</span>
                        <span v-if="device.clientType && device.clientTypeName !== device.browser">
                            {{ device.clientTypeName }}
                        </span>
                        <span v-if="device.isCurrent" class="device-current">当前设备</span>
                    </div>
                    <dl class="device-metadata">
                        <div>
                            <dt>登录 IP</dt>
                            <dd>{{ device.loginIp || '—' }}</dd>
                        </div>
                        <div>
                            <dt>登录时间</dt>
                            <dd>{{ device.loginTime || '—' }}</dd>
                        </div>
                        <div>
                            <dt>剩余有效期</dt>
                            <dd>{{ formatSessionTimeout(device.timeoutSeconds) }}</dd>
                        </div>
                    </dl>
                </div>
                <ButtonBase v-if="!device.isCurrent" type="button" variant="outline" size="sm"
                            class="device-action" :disabled="isBusy" @click="confirmKickout(device)">
                    下线
                </ButtonBase>
            </li>
        </ul>
    </section>
</template>

<script setup>
import { computed, inject, onMounted, ref } from 'vue'
import { ButtonBase, Loader } from 'beui-vue'
import { Monitor, MonitorCog, MonitorSmartphone, RefreshCw, Smartphone } from 'lucide-vue-next'
import { getMySessionList, kickoutMySession, kickoutOtherSessions } from '@/api/creator/session'
import { formatSessionTimeout } from '@/composables/sessionDevice'

const clientIcons = { WEB: Monitor, ADMIN: MonitorCog, MP: Smartphone }
const devices = ref([])
const loading = ref(false)
const loadFailed = ref(false)
const actionPending = ref(false)
const hasOtherDevices = computed(() => devices.value.some(device => !device.isCurrent))
const isBusy = computed(() => loading.value || actionPending.value)
const confirmAction = inject('confirmCreatorAction')
const showMessage = inject('showFrontendToast')

onMounted(loadDevices)

/**
 * 标签页首次显示或用户刷新时加载当前账号的设备。
 */
async function loadDevices() {
    loading.value = true
    loadFailed.value = false
    try {
        const response = await getMySessionList()
        if (response.success) devices.value = response.data
    } catch {
        loadFailed.value = true
    } finally {
        loading.value = false
    }
}

/**
 * 确认下线单个或全部其他设备，并在操作后刷新列表。
 */
async function confirmKickout(device) {
    if (isBusy.value || device?.isCurrent || !hasOtherDevices.value) return
    const message = device
        ? `确定下线「${device.browser || device.clientTypeName}」设备吗？`
        : '确定下线其他全部设备吗？当前设备将保持登录。'
    actionPending.value = true
    try {
        await confirmAction(message, device ? '下线设备' : '下线其他全部设备')
        const response = device ? await kickoutMySession(device.sessionKey) : await kickoutOtherSessions()
        if (response.success) {
            showMessage(device ? '设备已下线' : `已下线 ${response.data} 台设备`, 'success')
        }
        await loadDevices()
    } catch (error) {
        if (error?.errorCode === '20056') await loadDevices()
    } finally {
        actionPending.value = false
    }
}
</script>

<style scoped>
.device-panel { display: grid; gap: 16px; }
.device-toolbar, .device-toolbar-actions { display: flex; align-items: center; flex-wrap: wrap; gap: 8px 12px; }
.device-toolbar { justify-content: space-between; }
.device-toolbar p, .device-empty { margin: 0; color: var(--beui-muted-foreground); font-size: 14px; }
.device-empty { display: grid; place-items: center; min-height: 104px; }

.device-list { display: grid; gap: 8px; padding: 0; margin: 0; list-style: none; }

.device-row {
    display: grid;
    grid-template-columns: auto minmax(0, 1fr) auto;
    align-items: center;
    gap: 12px;
    padding: 14px;
    border: 1px solid var(--beui-border);
    border-radius: 10px;
    background: var(--beui-card);
}

.device-icon {
    display: grid;
    place-items: center;
    width: 40px;
    height: 40px;
    border-radius: 8px;
    background: var(--beui-muted);
    color: var(--beui-muted-foreground);
}

.device-heading, .device-metadata { display: flex; align-items: center; flex-wrap: wrap; gap: 4px 12px; }
.device-heading { font-size: 13px; color: var(--beui-muted-foreground); }
.device-heading strong { color: var(--beui-foreground); font-size: 14px; font-weight: 600; }
.device-metadata { margin: 5px 0 0; color: var(--beui-muted-foreground); font-size: 12px; }
.device-metadata > div { display: flex; flex-wrap: wrap; gap: 0 5px; }
.device-metadata dd { margin: 0; font-variant-numeric: tabular-nums; overflow-wrap: anywhere; }

.device-current {
    padding: 2px 6px;
    border: 1px solid var(--beui-border);
    border-radius: 5px;
    color: var(--beui-accent-text);
    font-size: 12px;
    font-weight: 600;
}

@media (max-width: 480px) {
    .device-row { grid-template-columns: auto minmax(0, 1fr); align-items: start; }
    .device-action { grid-column: 2; justify-self: end; }
}
</style>
