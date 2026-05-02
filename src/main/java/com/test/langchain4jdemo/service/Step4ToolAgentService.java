package com.test.langchain4jdemo.service;

import dev.langchain4j.agent.tool.Tool;
import dev.langchain4j.model.chat.ChatLanguageModel;
import dev.langchain4j.service.AiServices;
import dev.langchain4j.service.SystemMessage;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Step 4 Service: 工具调用 & Agent
 */
@Service
public class Step4ToolAgentService {

    @Autowired
    private ChatLanguageModel chatLanguageModel;

    private volatile Assistant cachedAssistant;

    private Assistant getOrCreateAssistant() {
        if (cachedAssistant == null) {
            synchronized (this) {
                if (cachedAssistant == null) {
                    Tools tools = new Tools();
                    cachedAssistant = AiServices.builder(Assistant.class)
                            .chatLanguageModel(chatLanguageModel)
                            .tools(tools)
                            .build();
                }
            }
        }
        return cachedAssistant;
    }

    public String chat(String message) {
        return getOrCreateAssistant().chat(message);
    }

    public static class Tools {

        @Tool("查询指定城市的天气情况")
        public String getWeather(String city) {
            return city + " 今天天气：晴，22~28°C，适合出行！";
        }

        @Tool("获取当前日期和时间")
        public String getCurrentTime() {
            return "当前时间：" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
        }
    }

    interface Assistant {
        @SystemMessage(value = "你是一个智能助手，可以使用工具。规则：问天气调用【查询指定城市的天气情况】，问时间调用【获取当前日期和时间】，否则直接回答。")
        String chat(String userMessage);
    }
}
