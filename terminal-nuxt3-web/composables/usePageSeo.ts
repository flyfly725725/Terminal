import { computed, type MaybeRef } from 'vue'

type SeoOptions = {
  title: MaybeRef<string>
  description?: MaybeRef<string>
  image?: MaybeRef<string>
  canonicalPath?: MaybeRef<string>
  noindex?: MaybeRef<boolean>
  type?: MaybeRef<string>
}

export const usePageSeo = (options: SeoOptions) => {
  const settingsStore = useBlogSettingsStore()
  const route = useRoute()
  const config = useRuntimeConfig()
  const requestUrl = useRequestURL()
  const settings = computed(() => settingsStore.blogSettings || {})
  const siteName = computed(() => settings.value.name || '终端旁的碎语')
  const title = computed(() => {
    const pageTitle = unref(options.title)
    return pageTitle || siteName.value
  })
  const description = computed(() => {
    return unref(options.description) || settings.value.introduction || '记录技术实践、阅读思考与日常碎记。'
  })
  const image = computed(() => unref(options.image) || settings.value.logo || '')
  const canonical = computed(() => {
    const path = unref(options.canonicalPath) || route.fullPath
    const base = config.public.siteUrl || requestUrl.origin
    return new URL(path, base).toString()
  })
  const pageType = computed(() => unref(options.type) || 'website')
  const robots = computed(() => unref(options.noindex) ? 'noindex, nofollow' : 'index, follow')

  useSeoMeta({
    title,
    description,
    ogTitle: title,
    ogDescription: description,
    ogType: pageType,
    ogUrl: canonical,
    ogImage: image,
    twitterCard: 'summary_large_image',
    twitterTitle: title,
    twitterDescription: description,
    twitterImage: image,
    robots
  })

  useHead({
    link: [{ rel: 'canonical', href: canonical }]
  })

  return { title, description, canonical, siteName }
}
