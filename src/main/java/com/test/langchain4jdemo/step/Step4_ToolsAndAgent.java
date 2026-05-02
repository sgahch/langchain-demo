package com.test.langchain4jdemo.step;

import dev.langchain4j.agent.tool.Tool;
import dev.langchain4j.model.chat.ChatLanguageModel;
import dev.langchain4j.service.AiServices;
import dev.langchain4j.service.SystemMessage;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Step 4: 工具调用 & Agent
 * @Tool 注解的方法可被 AI 调用（Function Calling）
 */
@Component
public class Step4_ToolsAndAgent {

    @Autowired
    private ChatLanguageModel chatLanguageModel;

    public void runDemo() {
        System.out.println("\n========== Step 4: Tools & Agent ==========");

        Tools tools = new Tools();

        interface Assistant {
            @SystemMessage(value = "你有工具可用：查天气、查时间。根据问题判断是否需要调用工具。")
            String chat(String userMessage);
        }

        Assistant agent = AiServices.builder(Assistant.class)
                .chatLanguageModel(chatLanguageModel)
                .tools(tools)
                .build();

        System.out.println("\n--- Agent 工具调用 ---");
        System.out.println("Q: 北京今天天气如何？");
        System.out.println("A: " + agent.chat("北京今天天气如何？"));

        System.out.println("\nQ: 现在几点了？");
        System.out.println("A: " + agent.chat("现在几点了？"));

        System.out.println("\nQ: 用一句话介绍 Java");
        System.out.println("A: " + agent.chat("用一句话介绍 Java"));

        System.out.println("\n--- 结束 ---");
        System.out.println("========================================\n");
    }

    public static class Tools {
        @Tool("查询指定城市的天气情况")
        public String getWeather(String city) {
            return city + " 今天：晴，22-28°C，适宜出行！";
        }

        @Tool("获取当前日期和时间")
        public String getCurrentTime() {
            return "当前时间：" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
        }
    }
}
