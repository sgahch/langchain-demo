package com.test.langchain4jdemo;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * LangChain4j 学习 Demo — 主入口
 *
 * 本项目是一个 LangChain4j（Java 版 LangChain）的学习示例。
 *
 * 启动方式：
 *   1. 在 application.properties 中填入你的 OpenAI API Key（或其他 LLM 的 Key）
 *   2. 运行 main() 方法启动 Spring Boot
 *   3. 控制台会自动打印所有 Step 的运行结果
 *
 * 学习目录（src/main/java/com/test/langchain4jdemo/step/）：
 *   Step1_SimpleChat.java    → 基础对话（ChatLanguageModel）
 *   Step2_ChatMemory.java   → 带记忆的对话
 *   Step3_RAG.java          → 检索增强生成（RAG）
 *   Step4_ToolsAndAgent.java → 工具调用 & Agent
 *   Step5_PathGuide.java    → 概念地图 & 学习路线
 *   LearningRunner.java      → 统一运行入口
 *
 * 配置文件：
 *   src/main/resources/application.properties
 *   → 需要在这里配置 langchain4j.open-ai.api-key
 */
@SpringBootApplication
public class Langchain4jDemoApplication {

    public static void main(String[] args) {
        SpringApplication.run(Langchain4jDemoApplication.class, args);
    }
}
