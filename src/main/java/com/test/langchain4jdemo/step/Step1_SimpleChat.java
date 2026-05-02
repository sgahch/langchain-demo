package com.test.langchain4jdemo.step;

import dev.langchain4j.model.chat.ChatLanguageModel;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * Step 1: 最简单的对话
 * 调用 ChatLanguageModel.chat(String) 直接获取回复
 */
@Component
public class Step1_SimpleChat {

    @Autowired
    private ChatLanguageModel chatLanguageModel;

    public void runDemo() {
        System.out.println("\n========== Step 1: Simple Chat ==========");
        System.out.println("模型: " + chatLanguageModel.getClass().getSimpleName());

        String result = chatLanguageModel.chat("请用一句话介绍 LangChain4j");
        System.out.println("AI 回复: " + result);

        System.out.println("========================================\n");
    }
}
