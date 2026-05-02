package com.test.langchain4jdemo.step;

import dev.langchain4j.memory.ChatMemory;
import dev.langchain4j.memory.chat.MessageWindowChatMemory;
import dev.langchain4j.model.chat.ChatLanguageModel;
import dev.langchain4j.service.AiServices;
import dev.langchain4j.service.SystemMessage;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * Step 2: 带记忆的对话
 * ChatMemory 累积历史消息，让 AI 记住之前的内容
 */
@Component
public class Step2_ChatMemory {

    @Autowired
    private ChatLanguageModel chatLanguageModel;

    public void runDemo() {
        System.out.println("\n========== Step 2: Chat Memory ==========");

        interface Assistant {
            @SystemMessage("You are a friendly assistant. Answer in the same language as the user.")
            String chat(String userMessage);
        }

        ChatMemory memory = MessageWindowChatMemory.withMaxMessages(20);
        Assistant assistant = AiServices.builder(Assistant.class)
                .chatLanguageModel(chatLanguageModel)
                .chatMemory(memory)
                .build();

        System.out.println("\n--- 对话开始 ---");
        String a1 = assistant.chat("我叫李四，是一名 Java 程序员。");
        System.out.println("AI: " + a1);

        String a2 = assistant.chat("请问我叫什么名字？");
        System.out.println("AI: " + a2);

        String a3 = assistant.chat("我最擅长什么语言？");
        System.out.println("AI: " + a3);

        System.out.println("\n--- 对话结束 ---");
        System.out.println("如果 AI 正确回答了名字，说明记忆功能正常！");
        System.out.println("========================================\n");
    }
}
