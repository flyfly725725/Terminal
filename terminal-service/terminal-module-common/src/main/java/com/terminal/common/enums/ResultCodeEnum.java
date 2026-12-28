package com.terminal.common.enums;

import com.terminal.common.exception.BaseExceptionInterface;
import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * ClassName: ResultCodeEnum
 * Package: com.terminal.common.enums
 * Description:
 * 响应异常码
 *
 * @Author: Smile
 * @Create: 25-4-17 21:53
 * @Version 1.0
 */
@Getter
@AllArgsConstructor
public enum ResultCodeEnum implements BaseExceptionInterface {

    // ----------- 通用异常状态码 -----------
    SYSTEM_ERROR("10000", "出错啦，后台小哥正在努力修复中..."),
    PARAM_NOT_VALID("10001", "参数错误"),
    LOGIN_FAIL("10002", "登录失败"),
    USERNAME_OR_PWD_ERROR("10003", "用户名或密码错误"),
    UNAUTHORIZED("10004", "无访问权限，请先登录"),
    USERNAME_NOT_FOUND("10005", "该用户不存在"),
    IP_ERROR_NOT_VALID("10006", "IP地址不合法"),
    FORBIDDEN("10007", "暂无权限，请联系管理员授权"),
    AUTH_TYPE_NOT_SUPPORT("10008", "不支持的认证类型"),
    RATE_LIMITED("10009", "访问过于频繁，请稍后再试"),
    RATE_LIMITER_ERROR("10010", "限流服务异常，请稍后再试"),
    IP_BLOCKED("10011", "当前 IP 已被限制访问"),
    USER_FREEZE("10002","此用户已被冻结或删除"),


    // ----------- 业务异常状态码 -----------
    PRODUCT_NOT_FOUND("20000", "该产品不存在（测试使用）"),
    AI_ERROR("20001", "AI提取错误，请呼叫后台小哥...."),
    USERNAME_EXIST("20000", "该邮箱已存在"),
    CODE_EXPIRE("20000", "验证码已过期或不存在"),
    CODE_EXIST("20000", "当前验证码在有效期，请输入或五分钟后重试"),

    // ----------- 分类异常状态码 -----------
    CATEGORY_NAME_IS_EXISTED("20001", "此分类已存在，请勿重复添加！"),
    CATEGORY_NOT_EXIST("20002", "此分类不存在，无法删除！"),
    CATEGORY_NOT_EXISTED("20009", "提交的分类不存在"),
    CATEGORY_NOT_DELETE("200011", "此分类下存在文章，禁止删除！请先删除关联文章"),

    // ----------- 标签异常状态码 -----------
    TAG_NAME_IS_EXISTED("20001", "此标签已存在，请勿重复添加！"),
    TAG_NOT_EXIST("20001", "此标签不存在，无法删除！"),
    TAG_NOT_DELETE("200011", "此标签下存在文章，禁止删除！请先删除关联文章"),
    WIKI_NOT_FOUND("20013", "该知识库不存在"),
    LINK_IS_EXIST("20020", "此友链已存在或正在审核中。"),
    LINK_NOT_FOUND("20021", "此友链不存在"),
    REASON_NOT_EXIST("20022", "请填写拒绝原因"),


    // ----------- 文件相关状态码 -----------
    UPLOAD_FILE_ERROR("20001", "文件上传失败"),

    // ----------- 文章相关状态码 -----------
    ARTICLE_NOT_EXIST("200010", "文章不存在"),

    // ----------- 互动相关状态码 -----------
    COMMENT_NOT_EXIST("20060", "评论不存在"),
    COMMENT_CONTENT_EMPTY("20061", "评论内容不能为空"),
    COMMENT_STATUS_NOT_VALID("20062", "评论状态不合法"),
    ARTICLE_NOT_AVAILABLE("20063", "文章未发布或已删除"),

    // ----------- 碎记相关状态码 -----------
    MEMORY_NOT_EXIST("20030", "该碎记不存在"),

    // ----------- 更新日志相关状态码 -----------
    CHANGELOG_NOT_FOUND("20031", "该更新日志不存在"),

    // ----------- 反馈相关状态码 -----------
    FEEDBACK_NOT_EXIST("20070", "该反馈不存在"),
    FEEDBACK_STATUS_NOT_VALID("20071", "反馈状态不合法"),
    FEEDBACK_DELETE_NOT_ALLOWED("20072", "仅管理员或提交人可删除反馈，提交人仅可删除状态从未变更的待处理反馈"),

    // ----------- 用户相关状态码 -----------
    USER_NOT_FOUND("20040", "用户不存在"),
    USER_NAME_ALREADY_EXISTS("20041", "用户名已存在"),
    EMAIL_ALREADY_EXISTS("20042", "邮箱已存在"),
    PARAM_ERROR("20043", "参数错误"),
    OLD_PASSWORD_ERROR("20044", "原密码错误"),
    PASSWORD_CONFIRM_ERROR("20045", "两次输入的新密码不一致"),
    PASSWORD_AUTH_NOT_FOUND("20046", "当前账号未配置邮箱密码认证"),
    EMAIL_UNCHANGED("20047", "新邮箱不能与当前邮箱相同"),
    EMAIL_SEND_FAILED("20048", "验证码邮件发送失败，请稍后重试"),
    EMAIL_CODE_SEND_TOO_FREQUENTLY("20049", "验证码发送频繁，请稍后重试"),

    // ----------- 角色相关状态码 -----------
    ROLE_NOT_FOUND("20050", "角色不存在"),
    ROLE_KEY_ALREADY_EXISTS("20051", "角色标识已存在"),
    ROLE_HAS_USERS("20052", "该角色下存在用户，无法删除"),
    ROLE_ALREADY_ASSIGNED("20053", "该角色已分配给用户"),
    ROLE_NOT_ASSIGNED("20054", "该角色未分配给用户"),

    CURRENT_SESSION_KICKOUT_NOT_ALLOWED("20055", "无法下线当前正在使用的会话"),
    ONLINE_SESSION_NOT_FOUND("20056", "该会话已失效，请刷新会话列表"),

    // ----------- IP 封禁相关状态码 -----------
    IP_BAN_SELF_NOT_ALLOWED("20057", "禁止封禁当前操作 IP"),
    IP_BAN_INVALID_TARGET("20058", "该 IP 不允许封禁"),
    IP_BLACKLIST_NOT_FOUND("20059", "封禁记录不存在");

    // 异常码
    private String errorCode;
    // 错误信息
    private String errorMessage;
}
