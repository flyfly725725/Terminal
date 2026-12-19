import { ref } from 'vue'
import { useRouter } from 'vue-router'
import { getRandomArticle } from '@/api/frontend/article'
import { showAdaptiveMessage } from '@/composables/frontendToast'

const HISTORY_KEY = 'terminal_random_article_history'
const HISTORY_LIMIT = 10
const randomLoading = ref(false)
let articleHistory

/**
 * 统一路由参数与接口返回的文章 ID，保证同一篇文章只占一个历史位置。
 */
function normalizeArticleId(value) {
    const id = typeof value === 'string' && /^-?\d+$/.test(value) ? Number(value) : value
    return Number.isSafeInteger(id) ? id : null
}

/**
 * 读取当前标签页的漫步记录，存储被禁用或数据无效时从空的内存队列开始。
 */
function getArticleHistory() {
    if (articleHistory) return articleHistory

    articleHistory = []
    try {
        const stored = JSON.parse(sessionStorage.getItem(HISTORY_KEY))
        if (Array.isArray(stored)) {
            const ids = stored.map(normalizeArticleId).filter(id => id !== null)
            articleHistory = [...new Set(ids)].slice(0, HISTORY_LIMIT)
        }
    } catch {
        // 当前标签页仍可使用内存记录。
    }
    return articleHistory
}

/**
 * 把新抽中的文章记在队首，并在存储不可写时继续使用内存记录。
 */
function rememberArticle(articleId, history) {
    articleHistory = [articleId, ...history.filter(id => id !== articleId)].slice(0, HISTORY_LIMIT)
    try {
        sessionStorage.setItem(HISTORY_KEY, JSON.stringify(articleHistory))
    } catch {
        // 内存记录已更新，后续抽取仍可排除近期文章。
    }
}

/**
 * 为前台各处的漫步入口共享本标签页的阅读记录和请求状态。
 */
export function useRandomArticle() {
    const router = useRouter()

    /**
     * 优先排除当前文章与近期记录，抽到文章后跳转到详情。
     */
    async function goRandomArticle(currentArticleId) {
        if (randomLoading.value) return

        randomLoading.value = true
        const history = getArticleHistory()
        const currentId = normalizeArticleId(currentArticleId)
        const excludeIds = [...new Set([currentId, ...history])].filter(id => id !== null).slice(0, HISTORY_LIMIT)

        try {
            const res = await getRandomArticle({ excludeIds })
            if (!res?.success) return

            const articleId = normalizeArticleId(res.data?.id)
            if (articleId === null) {
                showAdaptiveMessage('暂时还没有可漫步的文章', 'info')
                return
            }

            rememberArticle(articleId, history)
            await router.push(`/article/${articleId}`)
        } catch {
            // 请求和导航错误由现有的响应拦截器与路由错误处理器提示。
        } finally {
            randomLoading.value = false
        }
    }

    return { randomLoading, goRandomArticle }
}
