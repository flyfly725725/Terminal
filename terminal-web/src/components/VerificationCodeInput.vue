<template>
    <div class="verification-code">
        <label v-if="label" :for="inputId" class="verification-code-label">{{ label }}</label>
        <div class="verification-code-field">
            <div ref="slots" class="verification-code-slots" aria-hidden="true">
                <span
                    v-for="(position, index) in CODE_LENGTH"
                    :key="position"
                    class="verification-code-slot"
                    :class="{
                        'is-active': index === activeIndex,
                        'is-filled': code[index],
                        'is-error': errorMessage
                    }"
                >
                    {{ code[index] }}
                    <span v-if="index === activeIndex" class="verification-code-caret" />
                </span>
            </div>
            <input
                :id="inputId"
                :value="code"
                class="verification-code-native"
                type="text"
                inputmode="numeric"
                autocomplete="one-time-code"
                :aria-label="label ? undefined : '验证码'"
                :aria-invalid="Boolean(errorMessage)"
                :aria-describedby="errorMessage ? `${inputId}-error` : undefined"
                :disabled="disabled"
                @input="handleInput"
                @focus="syncCaret"
                @select="syncCaret"
                @keyup="syncCaret"
                @click="selectSlot"
            />
        </div>
        <p v-if="errorMessage" :id="`${inputId}-error`" class="verification-code-error" role="alert">
            {{ errorMessage }}
        </p>
    </div>
</template>

<script setup>
import { computed, ref, useId } from 'vue'

const CODE_LENGTH = 6
const code = defineModel({ type: String, required: true })
defineProps({ label: String, errorMessage: String, disabled: Boolean })
const emit = defineEmits(['complete'])
const inputId = useId()
const slots = ref(null)
const caretPosition = ref(0)
const activeIndex = computed(() => Math.min(caretPosition.value, code.value.length, CODE_LENGTH - 1))

/**
 * 保留原生输入框中的完整验证码，让软键盘逐位输入、删除和自动填充都基于同一份值。
 */
function handleInput(event) {
    const input = event.currentTarget
    const selectionStart = input.selectionStart ?? input.value.length
    const digits = input.value.replace(/\D/g, '').slice(0, CODE_LENGTH)
    if (input.value !== digits) {
        const caret = input.value.slice(0, selectionStart).replace(/\D/g, '').length
        input.value = digits
        input.setSelectionRange(caret, caret)
    }
    syncCaret(event)
    const wasComplete = code.value.length === CODE_LENGTH
    code.value = digits
    if (!wasComplete && digits.length === CODE_LENGTH) emit('complete', digits)
}

/**
 * 将原生光标或选区的起点同步到六格的焦点样式。
 */
function syncCaret(event) {
    caretPosition.value = event.currentTarget.selectionStart ?? 0
}

/**
 * 点按已有数字时选中该位，点按空格时从已输入的末尾继续录入。
 */
function selectSlot(event) {
    if (!event.detail) return
    const index = Array.from(slots.value.children).findIndex(slot => event.clientX < slot.getBoundingClientRect().right)
    const input = event.currentTarget
    const start = Math.min(index < 0 ? CODE_LENGTH - 1 : index, input.value.length)
    input.setSelectionRange(start, Math.min(start + 1, input.value.length))
    syncCaret(event)
}
</script>

<style scoped>
.verification-code {
    display: grid;
    gap: 8px;
    width: 100%;
    min-width: 0;
    color: var(--beui-foreground);
}

.verification-code-label { font-size: 0.875rem; line-height: 1.25rem; font-weight: 500; }
.verification-code-field { position: relative; }
.verification-code-field:has(input:disabled) { opacity: 0.5; }

.verification-code-slots {
    display: grid;
    grid-template-columns: repeat(6, minmax(0, 1fr));
    gap: 8px;
}

.verification-code-slot {
    position: relative;
    display: grid;
    place-items: center;
    height: 3.5rem;
    border: 1px solid var(--beui-border);
    border-radius: 9999px;
    font-size: 1.25rem;
    font-weight: 500;
    font-variant-numeric: tabular-nums;
    transition: border-color 0.2s;
}

.verification-code-slot.is-filled { border-color: color-mix(in srgb, var(--beui-foreground) 11%, transparent); }
.verification-code-slot.is-error { border-color: color-mix(in srgb, var(--beui-destructive) 60%, transparent); }
.verification-code-field:focus-within .verification-code-slot.is-active:not(.is-error) {
    border-color: var(--beui-foreground);
}

.verification-code-native {
    position: absolute;
    inset: 0;
    box-sizing: border-box;
    width: 100%;
    height: 100%;
    margin: 0;
    padding: 0;
    border: 0;
    opacity: 0;
    font-size: 16px;
    cursor: text;
}

.verification-code-caret { display: none; }
.verification-code-field:focus-within .verification-code-caret {
    position: absolute;
    display: block;
    top: 50%;
    left: 50%;
    width: 1px;
    height: 1.5rem;
    background: currentColor;
    transform: translateY(-50%);
    pointer-events: none;
}

.verification-code-slot.is-filled .verification-code-caret { left: 75%; }
.verification-code-error { margin: 0; color: var(--beui-destructive); font-size: 0.75rem; line-height: 1rem; }

@media (prefers-reduced-motion: no-preference) {
    .verification-code-field:focus-within .verification-code-caret {
        animation: verification-code-blink 1s step-end infinite;
    }
}

@keyframes verification-code-blink {
    50% { opacity: 0; }
}
</style>
