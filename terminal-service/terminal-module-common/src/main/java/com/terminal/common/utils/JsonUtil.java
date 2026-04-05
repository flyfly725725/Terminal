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
 * @description: JSON 工具�?
 */
public class JsonUtil {

    private static final ObjectMapper INSTANCE = new ObjectMapper();

    public static String toJsonString(Object obj) {
        try {
            return INSTANCE.writeValueAsString(obj);
        } catch (JsonProcessingException e) {
            return obj.toString();
        }
    }

}
