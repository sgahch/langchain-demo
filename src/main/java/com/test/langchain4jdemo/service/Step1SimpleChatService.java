package com.test.langchain4jdemo.service;

import dev.langchain4j.data.message.AiMessage;
import dev.langchain4j.data.message.UserMessage;
import dev.langchain4j.model.chat.ChatLanguageModel;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * Step 1 Service: 简单对话
 * 核心：调用 ChatLanguageModel.chat(String) 获取回复
 */
@Service
public class Step1SimpleChatService {

    @Autowired
    private ChatLanguageModel chatLanguageModel;

    public String chat(String userMessage) {
        // beta3 API: chat(String) 直接返回 String
        return chatLanguageModel.chat(userMessage);
    }
}
