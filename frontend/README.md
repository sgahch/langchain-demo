# LangChain4j 前端 — 使用说明

## 启动方式

### 1. 启动后端（Spring Boot）
```bash
cd ..
mvn spring-boot:run
```

后端运行在 http://localhost:8080

### 2. 启动前端（Vue + Vite）
```bash
cd frontend
npm install
npm run dev
```

前端运行在 http://localhost:5173

> Vite 已配置代理，将 `/api` 请求自动转发到后端 `:8080`，无需处理跨域。

## 页面说明

| 路由 | 页面 | 说明 |
|------|------|------|
| `/simple` | 基础对话 | 每次请求独立，无记忆 |
| `/memory` | 记忆对话 | 每个会话独立记忆，可清空 |
| `/rag` | RAG 检索 | 添加文档到知识库，基于文档提问 |
| `/agent` | 工具调用 | AI 可调用查天气/查时间工具 |
| `/guide` | 学习指南 | 概念总结和学习路线 |

## 配置说明

确保后端 `application.properties` 中已配置 API Key：
```properties
langchain4j.open-ai.api-key=${OPENAI_API_KEY:sk-your-key}
langchain4j.open-ai.chat-model.model-name=gpt-4o-mini
```
