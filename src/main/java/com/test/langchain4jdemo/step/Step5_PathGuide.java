package com.test.langchain4jdemo.step;

/**
 * Step 5: 学习路径总结
 */
public class Step5_PathGuide {

    public void print() {
        System.out.println("""
            \n========================================
            Step 5: LangChain4j 学习路径总结
            ========================================

            概念金字塔（从下往上）：
              Level 1: ChatLanguageModel     <- chat() 最基础对话
              Level 2: Embedding + Store    <- 向量化，RAG 基础
              Level 3: ChatMemory           <- 对话记忆
              Level 4: Tool               <- @Tool 调用外部系统
              Level 5: Agent              <- LLM + Tools + Memory
              Level 6: RAG                <- 检索增强生成（模式）

            Demo 回顾：
              Step1: 简单对话     -> ChatLanguageModel.chat()
              Step2: 记忆对话   -> AiServices + chatMemory()
              Step3: RAG 检索  -> EmbeddingStore + ContentRetriever
              Step4: 工具调用  -> @Tool + tools()

            下一步：
              1. 深入 AiServices（结构化输出、流式响应）
              2. 接入 Milvus/Pinecone 等向量数据库
              3. 探索 langchain4j-mcp

            ========================================\n
            """);
    }
}
