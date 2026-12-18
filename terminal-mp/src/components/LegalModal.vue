<template>
    <view v-if="visible" class="legal-mask" :class="themeStore.themeClass" @click.self="close">
        <view class="legal-sheet" @click.stop>
            <view class="legal-header">
                <view>
                    <text class="legal-title">{{ activeTab === 'privacy' ? '隐私政策' : '用户协议' }}</text>
                    <text class="legal-updated">最后更新：2026 年 9 月 15 日</text>
                </view>
                <button class="legal-close" type="button" aria-label="关闭" @click="close">×</button>
            </view>

            <view class="legal-tabs">
                <button
                    class="legal-tab"
                    :class="{ active: activeTab === 'agreement' }"
                    type="button"
                    @click="activeTab = 'agreement'"
                >
                    用户协议
                </button>
                <button
                    class="legal-tab"
                    :class="{ active: activeTab === 'privacy' }"
                    type="button"
                    @click="activeTab = 'privacy'"
                >
                    隐私政策
                </button>
            </view>

            <scroll-view class="legal-scroll" scroll-y>
                <view v-if="activeTab === 'agreement'" class="legal-content">
                    <text class="legal-heading">版本与主体</text>
                    <text class="legal-paragraph">本协议适用于“终端旁的碎语”小程序及其配套服务。运营主体：终端旁的碎语；生效日期：2026 年 9 月 15 日；客服及投诉邮箱：flyhub888@gmail.com。</text>

                    <text class="legal-heading">一、服务内容</text>
                    <text class="legal-paragraph">我们提供文章阅读、分类与标签浏览、搜索、归档、知识库、碎记、友链展示，以及登录用户可使用的评论、回复、点赞、收藏和个人资料维护等服务。服务内容可能根据产品迭代、运营安排或法律要求调整。</text>

                    <text class="legal-heading">二、账号注册与安全</text>
                    <view
                            v-for="(item, index) in agreementAccountRules"
                            :key="`agreement-account-${index}`"
                            class="legal-list-item"
                    >
                        <text class="legal-list-index">{{ index + 1 }}</text>
                        <text class="legal-list-text">{{ item }}</text>
                    </view>

                    <text class="legal-heading">三、用户内容与互动</text>
                    <text class="legal-paragraph">你对发布的评论、回复及其他内容承担相应责任，并应保证拥有相应权利。不得发布法律法规禁止、虚假误导、侵害未成年人、泄露他人隐私、恶意广告、骚扰辱骂、侵权盗版或破坏社区秩序的内容。对于涉嫌违规的内容，我们可以根据法律、监管要求和社区规则进行提示、隐藏、删除、限制互动或暂停账号，并保留必要的审核记录。</text>

                    <text class="legal-heading">四、知识产权</text>
                    <text class="legal-paragraph">小程序界面、软件、商标、文字和其他运营内容的知识产权受法律保护。未经许可，不得复制、改编、传播、抓取或用于与本服务无关的商业用途。用户依法发布的内容，其权利仍归用户或原权利人所有。</text>

                    <text class="legal-heading">五、个人信息</text>
                    <text class="legal-paragraph">我们会按照《隐私政策》处理你的邮箱、账号资料、互动内容、必要的安全日志等信息。使用小程序前请阅读并理解《隐私政策》；如果你不同意其中必要处理，可能无法使用注册、登录或互动功能，但不影响你浏览不需要账号的公开内容。</text>

                    <text class="legal-heading">六、未成年人使用</text>
                    <text class="legal-paragraph">未成年人应在监护人指导下阅读并使用本服务。监护人发现未成年人在未经同意的情况下提供个人信息时，可以通过隐私政策中的联系方式联系我们。</text>

                    <text class="legal-heading">七、服务中止与变更</text>
                    <text class="legal-paragraph">因维护、升级、网络故障、安全事件或不可抗力导致服务暂时中止的，我们会在合理范围内处理。我们可能更新本协议；重大变化会通过小程序内适当方式提示，并在生效前提供阅读入口。</text>

                    <text class="legal-heading">八、协议生效</text>
                    <text class="legal-paragraph">当你点击“同意并注册”、完成注册或继续使用需要账号的服务，即视为已阅读、理解并同意本协议及《隐私政策》。如不同意，请停止注册或使用需要账号的功能。</text>
                </view>

                <view v-else class="legal-content">
                    <text class="legal-heading">版本与主体</text>
                    <text class="legal-paragraph">本政策适用于“终端旁的碎语”小程序及相关后台服务。运营主体：终端旁的碎语；最后更新：2026 年 9 月 15 日；隐私负责人：byfly；联系方式：flyhub888@gmail.com。</text>

                    <text class="legal-heading">一、我们处理哪些信息</text>
                    <view
                            v-for="(item, index) in privacyInfoItems"
                            :key="`privacy-info-${index}`"
                            class="legal-list-item"
                    >
                        <text class="legal-list-index">{{ index + 1 }}</text>
                        <text class="legal-list-text">{{ stripTags(item) }}</text>
                    </view>

                    <text class="legal-heading">二、我们为什么处理信息</text>
                    <text class="legal-paragraph">我们仅在实现账号注册登录、发送邮箱验证码、维护个人资料、提供评论回复、点赞收藏、搜索、内容审核、故障排查和账号安全等明确目的所必要的范围内处理信息。当前项目未配置广告画像、精准营销、位置服务、支付服务或通讯录功能。</text>

                    <text class="legal-heading">三、微信能力与权限</text>
                    <text class="legal-paragraph">个人资料页提供从相册选择头像的功能。只有在你主动选择更换头像时，小程序才会调用微信相册能力，并将你选择的头像上传至项目对象存储，用于展示个人头像。当前项目未调用定位、通讯录、手机号快速验证、微信头像昵称、相机、麦克风、剪贴板或支付等其他微信隐私接口。若后续增加新的隐私接口，我们会先在微信小程序管理后台如实配置对应的信息类型和处理目的，并按照微信的隐私授权流程取得你的同意。</text>

                    <text class="legal-heading">四、第三方服务与信息提供</text>
                    <text class="legal-paragraph">为提供服务，信息可能在必要范围内传输至我们部署的后台接口和对象存储服务（当前项目代码配置的接口域名为 byfly.top，头像资源涉及 minio.byfly.top）。邮箱验证码通过后台配置的邮件发送服务投递。服务商或相关处理方式发生变化时，我们会同步更新本政策。</text>
                    <text class="legal-paragraph">除取得你的单独同意、履行法定义务、处理安全事件或实现必要的委托服务外，我们不会出售你的个人信息，也不会将其用于本政策未说明的目的。</text>

                    <text class="legal-heading">五、保存与安全</text>
                    <text class="legal-paragraph">账号资料和互动记录原则上在账号存续期间保存；账号注销后，我们会在完成注销、处理争议和履行法定义务所必要的范围内保留或删除。邮箱验证码通常保存不超过 5 分钟；设备 Token 和搜索历史分别保存至退出/清理或你删除本地数据为止。我们会使用访问控制、密码加密、传输保护、日志审计和必要的备份措施保护信息。</text>

                    <text class="legal-heading">六、你的权利</text>
                    <text class="legal-paragraph">你可以在个人中心查阅和更正昵称、头像、邮箱、性别、职业及个人简介，清空本地搜索历史，退出登录，或通过隐私负责人联系方式申请查阅、复制、更正、删除个人信息，撤回同意及注销账号。我们将在核验身份后按法律规定处理；法律要求继续保存的记录除外。</text>

                    <text class="legal-heading">七、未成年人保护与更新</text>
                    <text class="legal-paragraph">未成年人应在监护人指导下使用本服务。我们会根据功能、法律法规、微信平台规则或实际服务商变化更新本政策；重大变化会重新提示你阅读并在政策页面标注更新日期。</text>

                    <text class="legal-heading">八、联系我们</text>
                    <text class="legal-paragraph">如对个人信息处理有疑问、投诉或需要行使权利，请联系隐私负责人 byfly：flyhub888@gmail.com。</text>
                </view>
            </scroll-view>
        </view>
    </view>
</template>

<script setup>
import { ref, watch } from 'vue'
import { useThemeStore } from '@/stores/theme'

const props = defineProps({
    visible: { type: Boolean, default: false },
    initialTab: { type: String, default: 'agreement' }
})

const emit = defineEmits(['update:visible'])
const activeTab = ref(props.initialTab)
const themeStore = useThemeStore()

const agreementAccountRules = [
    '注册需要提供可接收邮件的邮箱、邮箱验证码和登录密码；请确保信息真实、准确并保持邮箱可用。',
    '账号、密码和验证码由你自行保管。因主动泄露、出借或未妥善保管造成的损失，由你承担相应责任。',
    '不得冒用他人身份、批量注册、干扰服务运行，或以任何方式绕过访问控制、验证码和安全措施。'
]

const privacyInfoItems = [
    '<strong>注册与登录：</strong>邮箱、邮箱验证码、登录密码验证结果、系统生成的用户标识、账号状态和注册时间。密码凭据应以加密形式保存，验证码用于校验注册或换绑邮箱，通常只临时保存。',
    '<strong>个人资料：</strong>昵称、头像、性别、职业和个人简介。除邮箱及昵称等账号必需字段外，其余资料由你主动填写，可在个人中心修改。',
    '<strong>内容与互动：</strong>评论和回复内容、文章标识、回复关系、点赞与收藏状态、创建/更新时间及审核状态。昵称、头像和评论内容可能在文章或互动页面向其他用户展示。',
    '<strong>安全与运行：</strong>登录 IP、评论 IP、接口请求产生的必要日志、错误信息和账号操作记录，用于身份验证、限流、防攻击、处理投诉和安全审计。',
    '<strong>本地数据：</strong>登录 Token、搜索历史等数据可能保存在当前设备，用于保持登录状态和提供搜索体验。'
]

watch(() => props.visible, (visible) => {
    if (visible) activeTab.value = props.initialTab
})

watch(() => props.initialTab, (tab) => {
    if (props.visible) activeTab.value = tab
})

/**
 * 关闭协议抽屉，将可见状态同步给认证或个人资料页面。
 */
function close() {
    emit('update:visible', false)
}

/**
 * 将政策说明中的强调标签转为适合小程序展示的纯文本。
 */
function stripTags(text) {
    return text.replace(/<[^>]+>/g, '')
}
</script>

<style lang="scss" scoped>
.legal-mask {
    position: fixed;
    z-index: 100;
    top: 0;
    right: 0;
    bottom: 0;
    left: 0;
    display: flex;
    align-items: flex-end;
    justify-content: center;
    background: var(--beui-modal-backdrop);
}
.legal-sheet {
    width: 100%;
    max-height: 92vh;
    overflow: hidden;
    border-top: 1rpx solid var(--beui-border-strong);
    border-radius: 32rpx 32rpx 0 0;
    background: var(--beui-background);
    box-shadow: var(--beui-overlay-shadow);
}
.legal-header {
    display: flex;
    align-items: flex-start;
    justify-content: space-between;
    gap: 24rpx;
    padding: 28rpx 32rpx 20rpx;
}
.legal-title, .legal-updated, .legal-heading, .legal-paragraph, .legal-list-text {
    display: block;
}
.legal-title {
    color: var(--beui-foreground);
    font-size: 34rpx;
    font-weight: 600;
    line-height: 1.35;
}
.legal-updated {
    margin-top: 8rpx;
    color: var(--beui-muted-foreground);
    font-size: 22rpx;
    font-variant-numeric: tabular-nums;
}
.legal-close {
    display: flex;
    flex: 0 0 auto;
    align-items: center;
    justify-content: center;
    min-width: max(88rpx, 44px);
    min-height: max(88rpx, 44px);
    margin: 0;
    padding: 0;
    border: 1rpx solid var(--beui-border);
    border-radius: 9999rpx;
    background: var(--beui-card);
    color: var(--beui-muted-foreground);
    font-size: 42rpx;
    font-weight: 300;
    line-height: 1;
}
.legal-tabs {
    display: flex;
    gap: 8rpx;
    margin: 0 32rpx 16rpx;
    padding: 6rpx;
    border-radius: 9999rpx;
    background: var(--beui-card);
}
.legal-tab {
    display: flex;
    flex: 1;
    align-items: center;
    justify-content: center;
    min-width: 44px;
    min-height: max(88rpx, 44px);
    margin: 0;
    padding: 0 20rpx;
    border: 0;
    border-radius: 9999rpx;
    background: transparent;
    color: var(--beui-muted-foreground);
    font-size: 24rpx;
    line-height: 1.4;
}
.legal-tab.active {
    background: var(--beui-primary);
    color: var(--beui-primary-foreground);
    font-weight: 600;
}
.legal-scroll {
    width: 100%;
    height: 60vh;
    box-sizing: border-box;
}
.legal-content {
    width: 100%;
    padding: 24rpx 32rpx calc(48rpx + env(safe-area-inset-bottom));
    box-sizing: border-box;
}
.legal-heading {
    margin-top: 30rpx;
    color: var(--beui-foreground);
    font-size: 29rpx;
    font-weight: 600;
    line-height: 1.45;
}
.legal-heading:first-child {
    margin-top: 0;
}
.legal-paragraph, .legal-list-text {
    width: 100%;
    margin-top: 14rpx;
    color: var(--beui-muted-foreground);
    font-size: 26rpx;
    line-height: 1.75;
    overflow-wrap: anywhere;
    word-break: break-word;
}
.legal-list-item {
    display: flex;
    align-items: flex-start;
    gap: 16rpx;
    margin-top: 14rpx;
}
.legal-list-item .legal-list-text {
    flex: 1;
    min-width: 0;
    margin-top: 0;
}
.legal-list-index {
    display: flex;
    flex: 0 0 36rpx;
    align-items: center;
    justify-content: center;
    height: 36rpx;
    border-radius: 50%;
    background: var(--beui-card);
    color: var(--beui-muted-foreground);
    font-size: 20rpx;
    font-variant-numeric: tabular-nums;
}
</style>
