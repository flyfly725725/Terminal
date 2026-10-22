package com.terminal.common.utils;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;

/**
 * ClassName: JsonUtil
 * Package: com.terminal.weblog.common.utils
 * Description:
 *
 * @Author: Smile
 * @Create: 25-4-16 21:42
 * @Version 1.0
 * @description: JSON 工具类
 */
public class JsonUtil {

    private static final ObjectMapper INSTANCE = new ObjectMapper();

    /**
     * 将业务对象序列化为 JSON，供日志和数据输出使用。
     *
     * @param obj 待序列化对象
     * @return JSON字符串
     */
    public static String toJsonString(Object obj) {
        try {
            return INSTANCE.writeValueAsString(obj);
        } catch (JsonProcessingException e) {
            return obj.toString();
        }
    }

}
