package com.terminal.common.exception;

import lombok.Getter;
import lombok.Setter;

/**
 * ClassName: BizException
 * Package: com.terminal.weblog.common.exception
 * Description:
 * 业务异常
 * @Author: Smile
 * @Create: 25-4-17 21:59
 * @Version 1.0
 */
@Getter
@Setter
public class BizException extends RuntimeException{

    // 异常�?
    private String errorCode;
    // 错误信息
    private String errorMessage;


    public BizException(BaseExceptionInterface baseExceptionInterface) {
        this.errorCode = baseExceptionInterface.getErrorCode();
        this.errorMessage = baseExceptionInterface.getErrorMessage();
    }
}
