import { inject, ref } from 'vue'
import { unbanMonitorIp } from '@/api/admin/monitor'
import { showMessage } from '@/composables/util'

/**
 * 管理监控页面的封禁弹窗和二次确认解封。
 * @param {Function} refresh 解封成功后刷新数据
 */
export function useMonitorIpActions(refresh) {
    const banDialogOpen = ref(false)
    const presetIp = ref('')
    const unbanPending = ref(false)
    const confirmAction = inject('confirmCreatorAction')

    /**
     * 打开封禁表单，为列表操作锁定目标 IP。
     */
    function openBanDialog(ipAddress = '') {
        if (unbanPending.value) return
        presetIp.value = ipAddress
        banDialogOpen.value = true
    }

    /**
     * 确认解封，优先使用黑名单记录 ID。
     */
    async function confirmUnban({ ipAddress, id }) {
        if (unbanPending.value) return
        unbanPending.value = true
        try {
            await confirmAction(`确定解除 IP「${ipAddress}」的封禁吗？`, '解封 IP')
            const res = await unbanMonitorIp(id == null ? { ipAddress } : { id })
            if (res.success) {
                showMessage('IP 已解封')
                await refresh()
            }
        } catch {
            // 用户取消确认，或请求拦截器已显示失败原因。
        } finally {
            unbanPending.value = false
        }
    }

    return { banDialogOpen, presetIp, unbanPending, openBanDialog, confirmUnban }
}
