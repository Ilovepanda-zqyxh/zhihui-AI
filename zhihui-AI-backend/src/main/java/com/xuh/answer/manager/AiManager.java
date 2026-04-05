package com.xuh.answer.manager;

import com.xuh.answer.common.ErrorCode;
import com.xuh.answer.exception.BusinessException;
import com.zhipu.oapi.ClientV4;
import com.zhipu.oapi.Constants;
import com.zhipu.oapi.service.v4.model.*;
import io.reactivex.Flowable;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 通用 AI 调用能力
 */
@Component
public class AiManager {

    @Autowired(required = false)
    private ClientV4 clientV4;

    private static final float STABLE_TEMPERATURE = 0.05f;
    private static final float UNSTABLE_TEMPERATURE = 0.99f;

    private final Map<String, ClientV4> clientCache = new ConcurrentHashMap<>();

    public String doSyncUnstableRequest(String systemMessage, String userMessage) {
        return doRequest(systemMessage, userMessage, Boolean.FALSE, UNSTABLE_TEMPERATURE, null);
    }

    public String doSyncUnstableRequest(String systemMessage, String userMessage, String apiKey) {
        return doRequest(systemMessage, userMessage, Boolean.FALSE, UNSTABLE_TEMPERATURE, apiKey);
    }

    public String doSyncStableRequest(String systemMessage, String userMessage) {
        return doRequest(systemMessage, userMessage, Boolean.FALSE, STABLE_TEMPERATURE, null);
    }

    public String doSyncStableRequest(String systemMessage, String userMessage, String apiKey) {
        return doRequest(systemMessage, userMessage, Boolean.FALSE, STABLE_TEMPERATURE, apiKey);
    }

    public String doSyncRequest(String systemMessage, String userMessage, Float temperature) {
        return doRequest(systemMessage, userMessage, Boolean.FALSE, temperature, null);
    }

    public String doSyncRequest(String systemMessage, String userMessage, Float temperature, String apiKey) {
        return doRequest(systemMessage, userMessage, Boolean.FALSE, temperature, apiKey);
    }

    public String doRequest(String systemMessage, String userMessage, Boolean stream, Float temperature,
            String apiKey) {
        List<ChatMessage> chatMessageList = new ArrayList<>();
        ChatMessage systemChatMessage = new ChatMessage(ChatMessageRole.SYSTEM.value(), systemMessage);
        chatMessageList.add(systemChatMessage);
        ChatMessage userChatMessage = new ChatMessage(ChatMessageRole.USER.value(), userMessage);
        chatMessageList.add(userChatMessage);
        return doRequest(chatMessageList, stream, temperature, apiKey);
    }

    public String doRequest(List<ChatMessage> messages, Boolean stream, Float temperature, String apiKey) {
        ClientV4 client = getClient(apiKey);
        if (client == null) {
            throw new BusinessException(ErrorCode.SYSTEM_ERROR, "AI服务未配置，请设置有效的apiKey");
        }
        ChatCompletionRequest chatCompletionRequest = ChatCompletionRequest.builder()
                .model(Constants.ModelChatGLM4)
                .stream(stream)
                .temperature(temperature)
                .invokeMethod(Constants.invokeMethod)
                .messages(messages)
                .build();
        try {
            ModelApiResponse invokeModelApiResp = client.invokeModelApi(chatCompletionRequest);
            return invokeModelApiResp.getData().getChoices().get(0).toString();
        } catch (Exception e) {
            e.printStackTrace();
            throw new BusinessException(ErrorCode.SYSTEM_ERROR, e.getMessage());
        }
    }

    public Flowable<ModelData> doStreamRequest(String systemMessage, String userMessage, Float temperature) {
        return doStreamRequest(systemMessage, userMessage, temperature, null);
    }

    public Flowable<ModelData> doStreamRequest(String systemMessage, String userMessage, Float temperature,
            String apiKey) {
        List<ChatMessage> chatMessageList = new ArrayList<>();
        ChatMessage systemChatMessage = new ChatMessage(ChatMessageRole.SYSTEM.value(), systemMessage);
        chatMessageList.add(systemChatMessage);
        ChatMessage userChatMessage = new ChatMessage(ChatMessageRole.USER.value(), userMessage);
        chatMessageList.add(userChatMessage);
        return doStreamRequest(chatMessageList, temperature, apiKey);
    }

    public Flowable<ModelData> doStreamRequest(List<ChatMessage> messages, Float temperature, String apiKey) {
        ClientV4 client = getClient(apiKey);
        if (client == null) {
            throw new BusinessException(ErrorCode.SYSTEM_ERROR, "AI服务未配置，请设置有效的apiKey");
        }
        ChatCompletionRequest chatCompletionRequest = ChatCompletionRequest.builder()
                .model(Constants.ModelChatGLM4)
                .stream(Boolean.TRUE)
                .temperature(temperature)
                .invokeMethod(Constants.invokeMethod)
                .messages(messages)
                .build();
        try {
            ModelApiResponse invokeModelApiResp = client.invokeModelApi(chatCompletionRequest);
            return invokeModelApiResp.getFlowable();
        } catch (Exception e) {
            e.printStackTrace();
            throw new BusinessException(ErrorCode.SYSTEM_ERROR, e.getMessage());
        }
    }

    private ClientV4 getClient(String apiKey) {
        if (apiKey != null && !apiKey.isEmpty()) {
            return clientCache.computeIfAbsent(apiKey, key -> new ClientV4.Builder(key).build());
        }
        return clientV4;
    }

    public boolean hasValidApiKey(String apiKey) {
        return apiKey != null && !apiKey.isEmpty() && !"改为自己�?key".equals(apiKey);
    }
}
