package com.terminal.common.utils;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.terminal.common.config.DeepSeekProperties;
import com.terminal.common.enums.ResultCodeEnum;
import com.terminal.common.exception.BizException;
import lombok.extern.slf4j.Slf4j;
import okhttp3.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.util.Optional;

/**
 * ClassName: DeepSeekUtil
 * Package: com.terminal.common.utils
 * Description:
 * 聊天工具类
 *
 * @Author: Smile
 * @Create: 26-1-17 21:32
 * @Version 1.0
 */
@Component
@Slf4j
public class DeepSeekUtil {
    @Autowired
    private DeepSeekProperties deepSeekProperties;

    private final OkHttpClient client = new OkHttpClient();

    /**
     * DeepSeek调用。
     *
     * @param message 消息内容
     * @param prompt 提示词
     * @return 模型返回的文本内容
     * @throws IOException
     */
    public String chat(String message, String prompt) throws IOException {
        // 构建请求体
        ObjectMapper objectMapper = new ObjectMapper();
        ObjectNode requestBody = objectMapper.createObjectNode();

        requestBody.put("model", "deepseek-chat");
        requestBody.put("temperature", 0.4);

        // 创建messages数组
        ArrayNode messagesArray = objectMapper.createArrayNode();
        // 添加系统消息
        ObjectNode systemMessage = objectMapper.createObjectNode();
        systemMessage.put("role", "system");
        systemMessage.put("content", prompt);
        messagesArray.add(systemMessage);

        // 添加用户消息
        ObjectNode userMessage = objectMapper.createObjectNode();
        userMessage.put("role", "user");
        userMessage.put("content", message);
        messagesArray.add(userMessage);

        requestBody.set("messages", messagesArray);


        //创建请求体
        RequestBody body = RequestBody.create(
                requestBody.toString(),
                MediaType.parse("application/json")
        );

        //创建请求
        Request request = new Request.Builder()
                .url(deepSeekProperties.getApiUrl())
                .header("Authorization", "Bearer " + deepSeekProperties.getApiKey())
                .post(body)
                .header("Content-Type", "application/json")
                .build();

        try (Response response = client.newCall(request).execute()) {
            if (!response.isSuccessful()) {
                throw new BizException(ResultCodeEnum.AI_ERROR);
            }
            String seekBody = response.body().string();

            // 解析响应JSON，提取content
            ObjectMapper mapper = new ObjectMapper();
            JsonNode responseJson = mapper.readTree(seekBody);

            // 获取choices数组的第一个元素的message.content
            String content = responseJson
                    .path("choices")
                    .get(0)
                    .path("message")
                    .path("content")
                    .asText();

            return content;
        }
    }

    /**
     * 生成摘要。
     *
     * @param content 文章内容
     * @return 生成的文章摘要
     */
    public Optional<String> tryGenerateSummary(String content) {
        try {
            String result = chat(content, "你是AI小助手，请根据文档内容，生成文章总结，内容要精炼，字数不能超过100字");
            return Optional.ofNullable(result);
        } catch (IOException e) {
            log.error("DeepSeek 生成摘要失败", e);
            log.error("DeepSeek 生成摘要失败", e);
            log.error("DeepSeek 生成摘要失败", e);
            return Optional.empty();
        }
    }

    /**
     * 在本地运行文本摘要生成示例。
     *
     * @param args 启动参数
     */
    public static void main(String[] args) throws IOException {
        new DeepSeekUtil().chat("xxx", "请生成一个关于天气的摘要");
    }
}