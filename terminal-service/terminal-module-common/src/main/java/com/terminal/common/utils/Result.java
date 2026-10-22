package com.terminal.common.utils;

import com.terminal.common.enums.ResultCodeEnum;
import com.terminal.common.exception.BizException;
import lombok.Data;

import java.io.Serializable;

/**
 * ClassName: Result
 * Package: com.terminal.weblog.common.utils
 * Description:
 * 响应参数工具类
 * @Author: Smile
 * @Create: 25-4-17 21:37
 * @Version 1.0
 */

@Data
public class Result<T> implements Serializable {

    // 是否成功，默认为 true
    private boolean success = true;
    // 响应消息
    private String message;
    // 异常码
    private String errorCode;
    // 响应数据
    private T data;

    // =================================== 成功响应 ===================================
    /**
     * 封装业务成功响应，可携带业务数据。
     *
     * @param <T> 业务数据类型
     * @return 统一成功响应
     */
    public static <T> Result<T> success() {
        Result<T> result = new Result<>();
        return result;
    }

    /**
     * 封装业务成功响应，可携带业务数据。
     *
     * @param data 业务数据
     * @param <T> 业务数据类型
     * @return 统一成功响应
     */
    public static <T> Result<T> success(T data) {
        Result<T> result = new Result<>();
        result.setData(data);
        return result;
    }

    // =================================== 失败响应 ===================================
    /**
     * 将错误码、错误信息或业务异常封装为统一失败响应。
     *
     * @param <T> 业务数据类型
     * @return 统一失败响应
     */
    public static <T> Result<T> error() {
        Result<T> result = new Result<>();
        result.setSuccess(false);
        return result;
    }

    /**
     * 将错误码、错误信息或业务异常封装为统一失败响应。
     *
     * @param errorMessage 错误信息
     * @param <T> 业务数据类型
     * @return 统一失败响应
     */
    public static <T> Result<T> error(String errorMessage) {
        Result<T> result = new Result<>();
        result.setSuccess(false);
        result.setMessage(errorMessage);
        return result;
    }

    /**
     * 将错误码、错误信息或业务异常封装为统一失败响应。
     *
     * @param errorCode 错误码
     * @param errorMessage 错误信息
     * @param <T> 业务数据类型
     * @return 统一失败响应
     */
    public static <T> Result<T> error(String errorCode, String errorMessage) {
        Result<T> result = new Result<>();
        result.setSuccess(false);
        result.setErrorCode(errorCode);
        result.setMessage(errorMessage);
        return result;
    }

    /**
     * 将错误码、错误信息或业务异常封装为统一失败响应。
     *
     * @param bizException 业务异常
     * @param <T> 业务数据类型
     * @return 统一失败响应
     */
    public static <T> Result<T> error(BizException bizException) {
        Result<T> result = new Result<>();
        result.setSuccess(false);
        result.setErrorCode(bizException.getErrorCode());
        result.setMessage(bizException.getErrorMessage());
        return result;
    }

    /**
     * 将错误码、错误信息或业务异常封装为统一失败响应。
     *
     * @param resultCodeEnum 响应异常码
     * @param <T> 业务数据类型
     * @return 统一失败响应
     */
    public static <T> Result<T> error(ResultCodeEnum resultCodeEnum) {
        Result<T> result = new Result<>();
        result.setSuccess(false);
        result.setErrorCode(resultCodeEnum.getErrorCode());
        result.setMessage(resultCodeEnum.getErrorMessage());
        return result;
    }
}
