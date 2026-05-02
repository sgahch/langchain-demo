package com.test.langchain4jdemo.step;

import dev.langchain4j.data.embedding.Embedding;
import dev.langchain4j.data.segment.TextSegment;
import dev.langchain4j.model.chat.ChatLanguageModel;
import dev.langchain4j.model.embedding.EmbeddingModel;
import dev.langchain4j.rag.content.retriever.EmbeddingStoreContentRetriever;
import dev.langchain4j.service.AiServices;
import dev.langchain4j.service.SystemMessage;
import dev.langchain4j.store.embedding.inmemory.InMemoryEmbeddingStore;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * Step 3: RAG（检索增强生成）
 * 文档向量化 → 存入 EmbeddingStore → 提问时检索相关段落 → 生成回答
 */
@Component
public class Step3_RAG {

    @Autowired
    private ChatLanguageModel chatLanguageModel;

    @Autowired(required = false)
    private EmbeddingModel embeddingModel;

    public void runDemo() {
        System.out.println("\n========== Step 3: RAG ==========");

        if (embeddingModel == null) {
            System.out.println("[跳过] EmbeddingModel 未配置");
            System.out.println("========================================\n");
            return;
        }

        InMemoryEmbeddingStore<TextSegment> store = new InMemoryEmbeddingStore<>();

        String[] docs = {
                "入职不满 1 年：年假 3 天 | 入职 1-3 年：年假 7 天 | 入职 3 年以上：年假 10 天",
                "工作日加班：1.5 倍工资 | 周末加班：2 倍工资 | 法定节假日：3 倍工资",
                "上班时间 9:00-18:00，午休 12:00-13:00，迟到一次扣 50 元"
        };

        for (String d : docs) {
            TextSegment seg = TextSegment.from(d);
            Embedding emb = embeddingModel.embed(d).content();
            store.add(emb, seg);
        }
        System.out.println("已存入 " + docs.length + " 条文档");

        interface Assistant {
            @SystemMessage(value = "你是公司内部助手，只根据上下文回答，说'未找到相关信息'如果文档中没有。")
            String answer(String question);
        }

        Assistant assistant = AiServices.builder(Assistant.class)
                .chatLanguageModel(chatLanguageModel)
                .contentRetriever(new EmbeddingStoreContentRetriever(store, embeddingModel, 3))
                .build();

        System.out.println("\n--- RAG 问答 ---");
        System.out.println("Q: 入职 2 年有多少天年假？");
        System.out.println("A: " + assistant.answer("入职 2 年有多少天年假？"));

        System.out.println("\nQ: 周末加班怎么算？");
        System.out.println("A: " + assistant.answer("周末加班怎么算？"));

        System.out.println("\n--- 结束 ---");
        System.out.println("========================================\n");
    }
}
