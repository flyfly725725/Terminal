<template>
    <CreatorDialog :model-value="modelValue" title="封禁 IP" width="440px"
                   :close-on-press-escape="!submitting" :show-close="!submitting"
                   @update:model-value="emit('update:modelValue', $event)">
        <form class="ip-ban-form" @submit.prevent="submitBan">
            <div class="ip-ban-field">
                <label for="ip-ban-address">IP 地址</label>
                <Input id="ip-ban-address" v-model="ipAddress" :readonly="Boolean(presetIp)" :disabled="submitting"
                       aria-label="IP 地址" placeholder="输入 IPv4 或 IPv6 地址" maxlength="64" required />
            </div>
            <div class="ip-ban-field">
                <CreatorSelect v-model="durationMinutes" :options="durationOptions"
                               label="封禁时长" :disabled="submitting" />
            </div>
            <div class="ip-ban-field">
                <label for="ip-ban-reason">封禁原因（可选）</label>
                <Input id="ip-ban-reason" v-model="reason" aria-label="封禁原因" maxlength="255"
                       placeholder="异常高频访问 / 恶意爬虫" :disabled="submitting" />
            </div>

            <div class="ip-ban-footer">
                <ButtonBase type="button" variant="outline" :disabled="submitting"
                            @click="emit('update:modelValue', false)">取消</ButtonBase>
                <ButtonBase type="submit" :disabled="submitting || !ipAddress.trim()">
                    <Loader v-if="submitting" variant="comet" :size="15" aria-hidden="true" />
                    {{ submitting ? '封禁中…' : '确认封禁' }}
                </ButtonBase>
            </div>
        </form>
    </CreatorDialog>
</template>

<script setup>
import { ref, watch } from 'vue'
import { ButtonBase, Input, Loader } from 'beui-vue'
import CreatorDialog from '@/layouts/creator/components/CreatorDialog.vue'
import CreatorSelect from '@/layouts/creator/components/CreatorSelect.vue'
import { banMonitorIp } from '@/api/admin/monitor'
import { showMessage } from '@/composables/util'

const props = defineProps({
    modelValue: Boolean,
    presetIp: { type: String, default: '' }
})
const emit = defineEmits(['update:modelValue', 'success'])

const durationOptions = [
    { label: '1 小时', value: 60 },
    { label: '6 小时', value: 360 },
    { label: '24 小时', value: 1440 },
    { label: '7 天', value: 10080 },
    { label: '30 天', value: 43200 },
    { label: '永久封禁', value: 0 }
]
const ipAddress = ref('')
const durationMinutes = ref(1440)
const reason = ref('')
const submitting = ref(false)

watch(() => props.modelValue, visible => {
    if (!visible) return
    ipAddress.value = props.presetIp
    durationMinutes.value = 1440
    reason.value = ''
}, { immediate: true })

/**
 * 提交当前封禁，成功后通知调用方刷新列表。
 */
async function submitBan() {
    const ip = (props.presetIp || ipAddress.value).trim()
    if (submitting.value || !ip) return

    submitting.value = true
    try {
        const res = await banMonitorIp({ ipAddress: ip, durationMinutes: durationMinutes.value, reason: reason.value.trim() })
        if (res.success) {
            showMessage('IP 已封禁')
            emit('success')
            emit('update:modelValue', false)
        }
    } catch {
        // 请求拦截器已显示失败原因。
    } finally {
        submitting.value = false
    }
}
</script>

<style scoped>
.ip-ban-form {
    display: grid;
    gap: 14px;
}

.ip-ban-field {
    display: grid;
    gap: 6px;
    color: var(--beui-foreground);
    font-size: 13px;
}

.ip-ban-footer {
    display: flex;
    justify-content: flex-end;
    gap: 8px;
    margin-top: 4px;
}
</style>
