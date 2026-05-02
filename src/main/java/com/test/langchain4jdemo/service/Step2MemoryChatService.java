package com.test.langchain4jdemo.service;

import dev.langchain4j.memory.ChatMemory;
import dev.langchain4j.memory.chat.MessageWindowChatMemory;
import dev.langchain4j.model.chat.ChatLanguageModel;
import dev.langchain4j.service.AiServices;
import dev.langchain4j.service.SystemMessage;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Step 2 Service: 带记忆的对话
 * 每个 sessionId 对应一个独立的 ChatMemory
 */
@Service
public class Step2MemoryChatService {

    @Autowired
    private ChatLanguageModel chatLanguageModel;

    private final Map<String, ChatMemory> memoryStore = new ConcurrentHashMap<>();
    private final Map<String, Assistant> assistantCache = new ConcurrentHashMap<>();

    private ChatMemory getOrCreateMemory(String sessionId) {
        return memoryStore.computeIfAbsent(sessionId,
                id -> MessageWindowChatMemory.withMaxMessages(20));
    }

    @SuppressWarnings("unchecked")
    private Assistant getOrCreateAssistant(String sessionId) {
        return (Assistant) assistantCache.computeIfAbsent(sessionId, id -> {
            ChatMemory memory = getOrCreateMemory(id);
            return AiServices.builder(Assistant.class)
                    .chatLanguageModel(chatLanguageModel)
                    .chatMemory(memory)
                    .build();
        });
    }

    public String chat(String sessionId, String userMessage) {
        return getOrCreateAssistant(sessionId).chat(userMessage);
    }

    public void clearMemory(String sessionId) {
        memoryStore.remove(sessionId);
        assistantCache.remove(sessionId);
    }

    interface Assistant {
        @SystemMessage("You are a friendly assistant. Please answer in the same language as the user.")
        String chat(String userMessage);
    }
}
