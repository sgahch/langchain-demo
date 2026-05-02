package com.test.langchain4jdemo.controller;

import com.test.langchain4jdemo.service.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * LangChain4j REST API 控制器
 *
 * 提供以下接口供前端调用：
 *
 * Step 1 — 简单对话：
 *   POST /api/chat/simple
 *
 * Step 2 — 带记忆的对话（每个会话独立的记忆）：
 *   POST /api/chat/memory/ask
 *   DELETE /api/chat/memory/clear/{sessionId}
 *
 * Step 3 — RAG（检索增强生成）：
 *   POST /api/rag/add-document   （添加文档到知识库）
 *   DELETE /api/rag/clear        （清空知识库）
 *   POST /api/rag/ask（基于知识库提问）
 *
 * Step 4 — 工具调用：
 *   POST /api/agent/chat
 *   GET  /api/agent/tools        （查看可用工具）
 *
 * Step 5 — 学习指南（静态数据，直接前端处理）
 */
@RestController
@RequestMapping("/api")
@CrossOrigin(origins = "*")  // 允许前端跨域访问
public class LangChainController {

    @Autowired
    private Step1SimpleChatService simpleChatService;

    @Autowired
    private Step2MemoryChatService memoryChatService;

    @Autowired
    private Step3RAGService ragService;

    @Autowired
    private Step4ToolAgentService toolAgentService;

    // ==================== Step 1: 简单对话 ====================

    @PostMapping("/chat/simple")
    public Map<String, String> simpleChat(@RequestBody Map<String, String> request) {
        String message = request.get("message");
        String reply = simpleChatService.chat(message);
        return Map.of("reply", reply);
    }

    // ==================== Step 2: 带记忆的对话 ====================

    /**
     * 带记忆的对话提问
     * sessionId 用于区分不同用户的对话记忆
     */
    @PostMapping("/chat/memory/ask")
    public Map<String, String> memoryChat(@RequestBody Map<String, String> request) {
        String sessionId = request.get("sessionId");
        String message = request.get("message");
        String reply = memoryChatService.chat(sessionId, message);
        return Map.of("reply", reply);
    }

    /**
     * 清除指定会话的记忆
     */
    @DeleteMapping("/chat/memory/clear/{sessionId}")
    public Map<String, Object> clearMemory(@PathVariable String sessionId) {
        memoryChatService.clearMemory(sessionId);
        return Map.of("success", true, "sessionId", sessionId);
    }

    // ==================== Step 3: RAG ====================

    /**
     * 向知识库添加文档
     * documents 为文档列表，每条文档是一个文本段落
     */
    @PostMapping("/rag/add-document")
    public Map<String, Object> addDocument(@RequestBody Map<String, Object> request) {
        @SuppressWarnings("unchecked")
        List<String> documents = (List<String>) request.get("documents");
        ragService.addDocuments(documents);
        return Map.of("success", true, "count", documents.size());
    }

    /**
     * 清空知识库
     */
    @DeleteMapping("/rag/clear")
    public Map<String, Object> clearRAG() {
        ragService.clear();
        return Map.of("success", true);
    }

    /**
     * 基于知识库的 RAG 提问
     */
    @PostMapping("/rag/ask")
    public Map<String, String> ragAsk(@RequestBody Map<String, String> request) {
        String question = request.get("question");
        String answer = ragService.ask(question);
        return Map.of("answer", answer);
    }

    /**
     * 获取当前知识库中的文档数量
     */
    @GetMapping("/rag/status")
    public Map<String, Object> ragStatus() {
        return Map.of(
                "documentCount", ragService.getDocumentCount(),
                "ready", ragService.isReady()
        );
    }

    // ==================== Step 4: 工具调用 Agent ====================

    /**
     * Agent 对话（支持工具调用）
     */
    @PostMapping("/agent/chat")
    public Map<String, String> agentChat(@RequestBody Map<String, String> request) {
        String message = request.get("message");
        String reply = toolAgentService.chat(message);
        return Map.of("reply", reply);
    }

    /**
     * 获取可用的工具列表
     */
    @GetMapping("/agent/tools")
    public Map<String, Object> getTools() {
        return Map.of(
                "tools", List.of(
                        Map.of("name", "查询指定城市的天气情况", "description", "输入城市名称，返回该城市今天的天气"),
                        Map.of("name", "获取当前日期和时间", "description", "无参数，返回当前系统日期和时间")
                )
        );
    }
}
