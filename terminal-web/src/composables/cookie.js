const COOKIE_PATH = import.meta.env.BASE_URL.replace(/\/$/, '') || '/'

function getCookie(key) {
    const encodedKey = `${encodeURIComponent(key)}=`
    const item = document.cookie.split('; ').find((cookieItem) => cookieItem.startsWith(encodedKey))
    if (!item) return undefined

    const value = decodeURIComponent(item.slice(encodedKey.length))
    try {
        return JSON.parse(value)
    } catch {
        return value
    }
}

function setCookie(key, value) {
    const serializedValue = typeof value === 'string' ? value : JSON.stringify(value)
    document.cookie = `${encodeURIComponent(key)}=${encodeURIComponent(serializedValue)}; Path=${COOKIE_PATH}; SameSite=Lax`
    return value
}

function removeCookie(key) {
    document.cookie = `${encodeURIComponent(key)}=; Max-Age=0; Path=${COOKIE_PATH}; SameSite=Lax`
}

// ============================== Token 令牌 ==============================

// 存储在 Cookie 中的 Token 的 key
const TOKEN_KEY = 'Authorization'
const TOKEN_MAX_AGE = 90 * 24 * 60 * 60

// 获取 Token 值
export function getToken() {
    return getCookie(TOKEN_KEY)
}

/**
 * 将登录令牌持久保存 90 天，支持关闭浏览器后恢复登录。
 */
export function setToken(token) {
    const tokenCookie = `${encodeURIComponent(TOKEN_KEY)}=${encodeURIComponent(token)}`
    document.cookie = `${tokenCookie}; Max-Age=${TOKEN_MAX_AGE}; Path=${COOKIE_PATH}; SameSite=Lax`
    return token
}

// 删除 Token
export function removeToken() {
    return removeCookie(TOKEN_KEY)
}

// ============================== 标签页 ==============================

// 存储在 Cookie 中的标签页数据的 key
const TAB_LIST_KEY = 'tabList'

// 获取 TabList
export function getTabList() {
    return getCookie(TAB_LIST_KEY)
}

// 存储 TabList 到 Cookie 中
export function setTabList(tabList) {
    return setCookie(TAB_LIST_KEY, tabList)
}
