package com.test.langchain4jdemo.step;

import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

/**
 * =============================================================
 * 学习引导器 — 一键运行所有 Demo
 * =============================================================
 *
 * 实现 CommandLineRunner 接口，Spring Boot 启动后会自动执行。
 * 它会依次运行 Step1 ~ Step5，打印完整的 LangChain4j 学习演示。
 *
 * 建议学习顺序：
 *   Step1_SimpleChat      → 最基础的对话调用
 *   Step2_ChatMemory     → 让 AI 记住对话历史
 *   Step3_RAG            → 用私有知识库增强 AI
 *   Step4_ToolsAndAgent  → 让 AI 调用外部工具
 *   Step5_PathGuide      → 概念总结和学习路线
 */
// @Component  // 启用自动运行
public class LearningRunner implements CommandLineRunner {

    private final Step1_SimpleChat step1;
    private final Step2_ChatMemory step2;
    private final Step3_RAG step3;
    private final Step4_ToolsAndAgent step4;
    public LearningRunner(
            Step1_SimpleChat step1,
            Step2_ChatMemory step2,
            Step3_RAG step3,
            Step4_ToolsAndAgent step4) {
        this.step1 = step1;
        this.step2 = step2;
        this.step3 = step3;
        this.step4 = step4;
    }

    @Override
    public void run(String... args) {
        printBanner();

        // Step 1: 最简单的对话
        step1.runDemo();

        // Step 2: 带记忆的对话
        step2.runDemo();

        // Step 3: RAG（检索增强生成）
        step3.runDemo();

        // Step 4: 工具调用 & Agent
        step4.runDemo();

        // Step 5: 概念总结
        new Step5_PathGuide().print();

        printEnd();
    }

    private void printBanner() {
        System.out.println("""
            \n╔══════════════════════════════════════════════════╗
            ║       LangChain4j 学习 Demo 启动！              ║
            ║  请确保 application.properties 中已配置 API Key ║
            ╚══════════════════════════════════════════════════╝
            """);
    }

    private void printEnd() {
        System.out.println("""
            \n╔══════════════════════════════════════════════════╗
            ║          所有 Demo 执行完毕！                   ║
            ║                                                  ║
            ║  进阶学习建议：                                  ║
            ║  1. 阅读 Step5_PathGuide 中的概念地图            ║
            ║  2. 尝试修改代码，换用自己的知识库（Step3）      ║
            ║  3. 接入 Milvus/Pinecone 等真实向量数据库       ║
            ║  4. 探索 langchain4j-mcp（工具生态）           ║
            ╚══════════════════════════════════════════════════╝
            """);
    }
}
