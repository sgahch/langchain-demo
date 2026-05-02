<template>
  <div>
    <!-- 说明卡片 -->
    <div class="info-banner banner-blue">
      <span class="info-banner-icon">💬</span>
      <div>
        <div class="info-banner-title">Step 1 — 基础对话</div>
        <div class="info-banner-desc">
          直接调用 <code>ChatLanguageModel.chat()</code> 与大模型对话。每次请求相互独立，无历史记忆。
          这是 LangChain4j 最基础的调用方式。
        </div>
      </div>
    </div>

    <!-- 概念图 -->
    <div class="card" style="margin-bottom: 24px;">
      <div class="card-title">核心原理</div>
      <div class="concept-flow">
        <div class="concept-flow-item">
          <div class="concept-flow-icon" style="background: linear-gradient(135deg, #dbeafe, #bfdbfe); color: #1d4ed8;">👤</div>
          <div class="concept-flow-label">UserMessage</div>
        </div>
        <div class="concept-flow-arrow">→</div>
        <div class="concept-flow-item">
          <div class="concept-flow-icon" style="background: linear-gradient(135deg, #eef2ff, #e0e7ff); color: #4f46e5;">🤖</div>
          <div class="concept-flow-label">ChatLanguageModel</div>
        </div>
        <div class="concept-flow-arrow">→</div>
        <div class="concept-flow-item">
          <div class="concept-flow-icon" style="background: linear-gradient(135deg, #d1fae5, #a7f3d0); color: #059669;">✨</div>
          <div class="concept-flow-label">AiMessage</div>
        </div>
      </div>
    </div>

    <!-- 对话区域 -->
    <div class="card card-elevated">
      <div class="card-title">对话</div>
      <div class="chat-container" ref="chatContainer" style="max-height: 420px; overflow-y: auto; padding-right: 4px;">
        <!-- 空状态 -->
        <div v-if="messages.length === 0" class="empty-state">
          <div class="empty-state-icon">💬</div>
          <div class="empty-state-text">在下方输入问题，开始与 AI 对话</div>
        </div>

        <div
          v-for="(msg, index) in messages"
          :key="index"
          class="message"
          :class="msg.role"
        >
          <div class="message-avatar">{{ msg.role === 'user' ? 'U' : 'AI' }}</div>
          <div class="message-bubble">{{ msg.content }}</div>
        </div>

        <!-- 思考中 -->
        <div v-if="loading" class="message ai">
          <div class="message-avatar">AI</div>
          <div class="thinking-indicator">
            <div class="thinking-dots">
              <span></span>
              <span></span>
              <span></span>
            </div>
            <span style="font-size: 13px; color: var(--color-text-muted);">AI 思考中...</span>
          </div>
        </div>
      </div>

      <!-- 输入区 -->
      <div style="margin-top: 24px;">
        <div class="input-group">
          <textarea
            v-model="inputText"
            class="input-field"
            placeholder="输入你的问题，按 Enter 发送..."
            rows="2"
            :disabled="loading"
            @keydown.enter.exact.prevent="sendMessage"
            style="resize: none;"
          ></textarea>
          <button class="btn btn-primary" :disabled="loading || !inputText.trim()" @click="sendMessage">
            <span v-if="loading"><div class="spinner" style="width: 16px; height: 16px; border-color: rgba(255,255,255,0.3); border-top-color: white;"></div></span>
            <span v-else>发送</span>
          </button>
        </div>
        <div class="input-hint">
          <svg width="12" height="12" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><path d="M12 22s8-4 8-10V5l-8-3-8 3v7c0 6 8 10 8 10z"/></svg>
          按 Enter 发送，Shift + Enter 换行
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, nextTick } from 'vue'
import { simpleChat } from '../api/langchain'

const inputText = ref('')
const loading = ref(false)
const messages = ref<Array<{ role: 'user' | 'ai'; content: string }>>([])
const chatContainer = ref<HTMLElement | null>(null)

// 发送消息
async function sendMessage() {
  const text = inputText.value.trim()
  if (!text || loading.value) return

  messages.value.push({ role: 'user', content: text })
  inputText.value = ''
  loading.value = true
  scrollToBottom()

  try {
    const reply = await simpleChat(text)
    messages.value.push({ role: 'ai', content: reply })
  } catch (e: unknown) {
    const errMsg = e instanceof Error ? e.message : String(e)
    messages.value.push({
      role: 'ai',
      content: `❌ 请求失败: ${errMsg}\n\n请检查后端是否启动，以及 API Key 是否配置正确。`
    })
  } finally {
    loading.value = false
    await nextTick()
    scrollToBottom()
  }
}

// 滚动到底部
function scrollToBottom() {
  if (chatContainer.value) {
    chatContainer.value.scrollTop = chatContainer.value.scrollHeight
  }
}
</script>

<style scoped>
</style>
