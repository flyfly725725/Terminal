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

    //获取异常�?
    String getErrorCode();

    //获取异常信息
    String getErrorMessage();
}
