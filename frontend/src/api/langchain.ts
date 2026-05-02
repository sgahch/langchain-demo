import axios from 'axios'

// 创建 axios 实例，配置 baseURL
const api = axios.create({
  baseURL: '/api',
  timeout: 60000,
  headers: { 'Content-Type': 'application/json' }
})

// =============================================================
// 通用响应类型
// =============================================================
interface ApiReply { reply: string }
interface RagReply { answer: string }
interface ApiSuccess { success: boolean; [key: string]: unknown }
interface RagStatus { documentCount: number; ready: boolean }
interface ToolInfo { tools: Array<{ name: string; description: string }> }

// =============================================================
// Step 1: 简单对话
// =============================================================
export const simpleChat = (message: string) =>
  api.post<ApiReply>('/chat/simple', { message }).then(r => r.data.reply)

// =============================================================
// Step 2: 带记忆的对话
// =============================================================
export const memoryChat = (sessionId: string, message: string) =>
  api.post<ApiReply>('/chat/memory/ask', { sessionId, message }).then(r => r.data.reply)

export const clearMemory = (sessionId: string) =>
  api.delete<ApiSuccess>(`/chat/memory/clear/${sessionId}`)

// =============================================================
// Step 3: RAG
// =============================================================
export const addDocuments = (documents: string[]) =>
  api.post<ApiSuccess>('/rag/add-document', { documents })

export const clearRAG = () =>
  api.delete<ApiSuccess>('/rag/clear')

export const ragAsk = (question: string) =>
  api.post<RagReply>('/rag/ask', { question }).then(r => r.data.answer)

export const getRagStatus = () =>
  api.get<RagStatus>('/rag/status').then(r => r.data)

// =============================================================
// Step 4: 工具调用 Agent
// =============================================================
export const agentChat = (message: string) =>
  api.post<ApiReply>('/agent/chat', { message }).then(r => r.data.reply)

export const getTools = () =>
  api.get<ToolInfo>('/agent/tools').then(r => r.data.tools)
