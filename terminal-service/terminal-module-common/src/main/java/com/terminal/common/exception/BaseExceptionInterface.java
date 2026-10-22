package com.terminal.common.exception;

/**
 * ClassName: BaseExceptionInterface
 * Package: com.terminal.weblog.common.exception
 * Description:
 *  通用异常接口
 * @Author: Smile
 * @Create: 25-4-17 21:51
 * @Version 1.0
 */
public interface BaseExceptionInterface {

    //获取异常码
    /**
     * 提供业务异常对应的错误码，供统一错误响应使用。
     *
     * @return 业务错误码
     */
    String getErrorCode();

    //获取异常信息
    /**
     * 提供业务异常的可读错误说明，供统一错误响应使用。
     *
     * @return 业务错误说明
     */
    String getErrorMessage();
}
