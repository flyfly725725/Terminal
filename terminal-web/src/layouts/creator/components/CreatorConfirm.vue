<template>
    <Teleport to="body">
        <div class="creator-confirm-overlay">
            <MorphingModal v-model:view-id="view" placement="center" :label="title" :labels="{ close: '关闭' }">
                <div class="creator-confirm-panel">
                    <h2>{{ title }}</h2>
                    <p>{{ message }}</p>
                    <div class="creator-dialog-actions">
                        <ButtonBase variant="outline" @click="view = null">取消</ButtonBase>
                        <ButtonBase @click="settle(true)">确认</ButtonBase>
                    </div>
                </div>
            </MorphingModal>
        </div>
    </Teleport>
</template>

<script setup>
import { onBeforeUnmount, ref, watch } from 'vue'
import { ButtonBase, MorphingModal } from 'beui-vue'

const view = ref(null)
const message = ref('')
const title = ref('请确认')
let pending

/**
 * 在执行删除或放弃编辑前等待用户确认，取消时中断原操作。
 */
function open(text, heading = '请确认') {
    settle(false)
    message.value = text
    title.value = heading
    view.value = 'confirm'
    return new Promise((resolve, reject) => {
        pending = { resolve, reject }
    })
}

/**
 * 结束当前确认，保证关闭弹窗或离开工作台时释放等待中的操作。
 */
function settle(confirmed) {
    const action = pending
    pending = null
    if (confirmed) {
        view.value = null
        action?.resolve()
    } else {
        action?.reject()
    }
}

watch(view, value => { if (!value) settle(false) })
onBeforeUnmount(() => settle(false))
defineExpose({ open })
</script>

<style scoped>
:global(.creator-confirm-overlay .be-mm-layer),
:global(.creator-confirm-overlay .be-mm-backdrop) { z-index: 120; }
.creator-confirm-panel { padding: 20px 24px; width: min(380px, calc(100vw - 48px)); }
.creator-confirm-panel h2 { font-size: 19px; font-weight: 650; }
.creator-confirm-panel p { margin-top: 12px; color: var(--beui-muted-foreground); }
.creator-confirm-panel .creator-dialog-actions {
    display: flex;
    flex-wrap: wrap;
    justify-content: flex-end;
    gap: 8px;
    margin-top: 20px;
}
</style>
