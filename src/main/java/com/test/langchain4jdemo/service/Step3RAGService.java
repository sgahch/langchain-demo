package com.test.langchain4jdemo.service;

import dev.langchain4j.data.embedding.Embedding;
import dev.langchain4j.data.segment.TextSegment;
import dev.langchain4j.model.chat.ChatLanguageModel;
import dev.langchain4j.model.embedding.EmbeddingModel;
import dev.langchain4j.rag.content.retriever.EmbeddingStoreContentRetriever;
import dev.langchain4j.service.AiServices;
import dev.langchain4j.service.SystemMessage;
import dev.langchain4j.store.embedding.EmbeddingStore;
import dev.langchain4j.store.embedding.inmemory.InMemoryEmbeddingStore;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Step 3 Service: RAG（检索增强生成）
 */
@Service
public class Step3RAGService {

    @Autowired
    private ChatLanguageModel chatLanguageModel;

    @Autowired(required = false)
    private EmbeddingModel embeddingModel;

    private final InMemoryEmbeddingStore<TextSegment> embeddingStore = new InMemoryEmbeddingStore<>();
    private final AtomicInteger documentCount = new AtomicInteger(0);
    private volatile Assistant cachedAssistant;

    public synchronized void addDocuments(List<String> documents) {
        if (embeddingModel == null) {
            throw new RuntimeException("EmbeddingModel not available. Check API key.");
        }
        for (String text : documents) {
            if (text == null || text.trim().isEmpty()) continue;
            TextSegment segment = TextSegment.from(text.trim());
            Embedding embedding = embeddingModel.embed(text.trim()).content();
            embeddingStore.add(embedding, segment);
            documentCount.incrementAndGet();
        }
        cachedAssistant = null; // invalidate cache
    }

    public synchronized void clear() {
        embeddingStore.removeAll();
        documentCount.set(0);
        cachedAssistant = null;
    }

    public String ask(String question) {
        if (embeddingModel == null) {
            return "RAG 未就绪：请检查 API Key 配置。";
        }
        if (documentCount.get() == 0) {
            return "知识库为空，请先添加文档。";
        }
        return getOrCreateAssistant().answer(question);
    }

    private Assistant getOrCreateAssistant() {
        if (cachedAssistant == null) {
            synchronized (this) {
                if (cachedAssistant == null) {
                    cachedAssistant = AiServices.builder(Assistant.class)
                            .chatLanguageModel(chatLanguageModel)
                            .contentRetriever(new EmbeddingStoreContentRetriever(embeddingStore, embeddingModel, 3))
                            .build();
                }
            }
        }
        return cachedAssistant;
    }

    public int getDocumentCount() {
        return documentCount.get();
    }

    public boolean isReady() {
        return embeddingModel != null;
    }

    interface Assistant {
        @SystemMessage(value = "You are a company internal assistant. Answer only based on the provided context. If no relevant info found, say '抱歉，知识库中没有相关信息。'")
        String answer(String question);
    }
}
