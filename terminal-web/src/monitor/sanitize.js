const EMAIL_PATTERN = /[A-Z0-9._%+-]+@[A-Z0-9.-]+\.[A-Z]{2,}/gi
const PHONE_PATTERN = /(^|\D)1[3-9]\d{9}(?!\d)/g
const TOKEN_PATTERN = /(bearer|token|authorization)[=: ]+[^\s,;]+/gi
const LONG_NUMBER_PATTERN = /\d{8,}/g

/**
 * 清理页面路径中的查询参数和片段并限制长度。
 */
export function sanitizePath(value, maxLength = 512) {
    if (!value) return '/'
    const path = String(value).split('?')[0].split('#')[0]
    return truncate(path.startsWith('/') ? path : '/', maxLength)
}

/**
 * 清理 URL 中的用户信息、查询参数和片段并限制长度。
 */
export function sanitizeUrl(value, maxLength = 1024) {
    if (!value) return undefined
    try {
        return truncate(new URL(value, window.location.origin).pathname || '/', maxLength)
    } catch {
        return sanitizePath(value, maxLength)
    }
}

/**
 * 删除不可见控制字符并限制普通文本长度。
 */
export function sanitizeText(value, maxLength = 1024) {
    if (value === undefined || value === null) return undefined
    return truncate(String(value)
        .replace(EMAIL_PATTERN, '[email]')
        .replace(PHONE_PATTERN, '$1[phone]')
        .replace(TOKEN_PATTERN, '$1=[redacted]')
        .replace(LONG_NUMBER_PATTERN, '[number]'), maxLength)
}

/**
 * 按最大字符数截断可空文本。
 */
function truncate(value, maxLength) {
    return value.length <= maxLength ? value : value.slice(0, maxLength)
}
