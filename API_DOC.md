# LangChain4j Demo 后端接口文档

> 后端地址: `http://localhost:8080`

---

## 通用说明

- 所有接口均为 **POST** 或 **GET** 请求
- POST 请求需在请求体中传入 JSON 格式参数
- 请求头添加: `Content-Type: application/json`

---

## Step 1: 简单对话

### `POST /api/chat/simple`

单轮对话，无记忆功能。

**请求体:**
```json
{
  "message": "你好，介绍一下你自己"
}
```

**响应:**
```json
{
  "reply": "你好！我是..."
}
```

---

## Step 2: 带记忆的对话

### `POST /api/chat/memory/ask`

多轮对话，同一个 `sessionId` 共享对话记忆。

**请求体:**
```json
{
  "sessionId": "user_123_session_abc",
  "message": "我叫张三"
}
```

**响应:**
```json
{
  "reply": "好的，张三，很高兴认识你！"
}
```

---

### `DELETE /api/chat/memory/clear/{sessionId}`

清除指定会话的记忆。

**路径参数:** `sessionId` - 要清除的会话 ID

**响应:**
```json
{
  "success": true,
  "sessionId": "user_123_session_abc"
}
```

---

## Step 3: RAG（检索增强生成）

### `POST /api/rag/add-document`

向知识库添加文档。

**请求体:**
```json
{
  "documents": [
    "LangChain4j 是 Java 版本的 LangChain 框架",
    "它支持多种大语言模型，如 OpenAI、Claude 等",
    "RAG 是一种结合检索和生成的 AI 技术"
  ]
}
```

**响应:**
```json
{
  "success": true,
  "count": 3
}
```

---

### `DELETE /api/rag/clear`

清空知识库。

**响应:**
```json
{
  "success": true
}
```

---

### `POST /api/rag/ask`

基于知识库内容提问（会先检索相关文档再生成回答）。

**请求体:**
```json
{
  "question": "LangChain4j 支持哪些大语言模型？"
}
```

**响应:**
```json
{
  "answer": "根据知识库，LangChain4j 支持 OpenAI、Claude 等多种大语言模型..."
}
```

---

### `GET /api/rag/status`

查看知识库状态。

**响应:**
```json
{
  "documentCount": 3,
  "ready": true
}
```

---

## Step 4: 工具调用 Agent

### `POST /api/agent/chat`

Agent 对话，支持自动调用工具。

**请求体:**
```json
{
  "message": "北京今天天气怎么样？"
}
```

**响应:**
```json
{
  "reply": "北京今天的天气是晴，温度 15-22 度..."
}
```

---

### `GET /api/agent/tools`

获取当前可用的工具列表。

**响应:**
```json
{
  "tools": [
    {"name": "查询指定城市的天气情况", "description": "输入城市名称，返回该城市今天的天气"},
    {"name": "获取当前日期和时间", "description": "无参数，返回当前系统日期和时间"}
  ]
}
```

---

## 前端调用示例

### fetch 示例

```javascript
// 简单对话
async function simpleChat(message) {
  const res = await fetch('http://localhost:8080/api/chat/simple', {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify({ message })
  });
  const data = await res.json();
  return data.reply;
}

// 带记忆的对话
async function memoryChat(sessionId, message) {
  const res = await fetch('http://localhost:8080/api/chat/memory/ask', {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify({ sessionId, message })
  });
  const data = await res.json();
  return data.reply;
}

// RAG 提问
async function ragAsk(question) {
  const res = await fetch('http://localhost:8080/api/rag/ask', {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify({ question })
  });
  const data = await res.json();
  return data.answer;
}
```

### axios 示例

```javascript
import axios from 'axios';

const api = axios.create({ baseURL: 'http://localhost:8080/api' });

// 添加文档到知识库
await api.post('/rag/add-document', {
  documents: ['文档内容1', '文档内容2']
});

// RAG 提问
const { data } = await api.post('/rag/ask', {
  question: '我的问题是什么？'
});
console.log(data.answer);
```
