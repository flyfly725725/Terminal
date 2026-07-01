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
    LOGIN_FAIL("20000", "登录失败"),
    USERNAME_OR_PWD_ERROR("20001", "用户名或密码错误"),
    UNAUTHORIZED("20002", "无访问权限，请先登录"),
    USERNAME_NOT_FOUND("20003", "该用户不存在"),
    IP_ERROR_NOT_VALID("20004", "IP地址不合法"),
    FORBIDDEN("20005", "权限不足"),
    AUTH_TYPE_NOT_SUPPORT("20006", "不支持的认证类型"),


    // ----------- 业务异常状态码 -----------
    PRODUCT_NOT_FOUND("20000", "该产品不存在（测试使用）"),
    AI_ERROR("20001", "AI提取错误，请呼叫后台小哥...."),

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

    // ----------- 碎记相关状态码 -----------
    MEMORY_NOT_EXIST("20030", "该碎记不存在");

    // 异常码
    private String errorCode;
    // 错误信息
    private String errorMessage;
}