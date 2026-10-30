export const ARTICLE_SOURCE_OPTIONS = [
    { label: '原创', value: 1 },
    { label: '转载', value: 2 }
]

/**
 * 校验用户填写的转载原文链接，只接受完整且不包含账号密码的 HTTP 或 HTTPS 地址。
 */
export function isValidArticleSourceUrl(value) {
    const text = typeof value === 'string' ? value.trim() : ''
    if (!/^https?:\/\//i.test(text) || /[\s\\]/.test(text) || /%(?![\da-f]{2})/i.test(text)
            || text.length > 2048 || /^https?:\/\/[^/?#]*@/i.test(text)) return false
    try {
        const url = new URL(text)
        return Boolean(url.hostname) && !url.username && !url.password
    } catch {
        return false
    }
}
