/**
 * 将会话存活秒数转换为紧凑的中文时长。
 */
export function formatSessionTimeout(seconds) {
    if (seconds === -1) return '永不过期'
    if (!Number.isFinite(seconds) || seconds < 0) return '—'

    const units = [[86400, '天'], [3600, '小时'], [60, '分钟'], [1, '秒']]
    const parts = []
    let remaining = seconds
    for (const [duration, label] of units) {
        const count = Math.floor(remaining / duration)
        if (count > 0) parts.push(count + label)
        if (parts.length === 2) break
        remaining %= duration
    }
    return parts.join(' ') || '不足 1 秒'
}
