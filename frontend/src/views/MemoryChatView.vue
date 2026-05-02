<template>
  <div>
    <!-- 说明卡片 -->
    <div class="info-banner banner-green">
      <span class="info-banner-icon">🧠</span>
      <div>
        <div class="info-banner-title">Step 2 — 带记忆的对话</div>
        <div class="info-banner-desc">
          通过 <code>ChatMemory</code> 累积对话历史，AI 可以"记住"之前的对话内容。
          每个会话（Session）有独立记忆，互不干扰。
        </div>
      </div>
    </div>

    <!-- 功能区 -->
    <div class="card card-elevated">
      <div style="display: flex; align-items: center; gap: 16px; margin-bottom: 20px; flex-wrap: wrap;">
        <div class="card-title" style="margin: 0;">当前会话</div>
        <span class="session-badge">{{ sessionId.slice(0, 8) }}...</span>
        <button class="btn btn-danger btn-sm" @click="clearSession" :disabled="loading" style="margin-left: auto;">
          🗑️ 清空记忆
        </button>
      </div>

      <!-- 对话区域 -->
      <div class="chat-container" ref="chatContainer" style="max-height: 400px; overflow-y: auto; padding-right: 4px;">
        <div v-if="messages.length === 0" class="empty-state">
          <div class="empty-state-icon">💭</div>
          <div class="empty-state-text">开始对话吧，AI 会记住你说的话</div>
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
      <div style="margin-top: 20px;">
        <div class="input-group">
          <textarea
            v-model="inputText"
            class="input-field"
            placeholder="输入问题，AI 会记住对话历史..."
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
      </div>
    </div>

    <!-- 测试建议 -->
    <div class="card">
      <div class="card-title">
        <span style="font-size: 18px;">💡</span>
        试试这样问
      </div>
      <div class="tip-list">
        <div
          v-for="tip in tips"
          :key="tip"
          class="tip-item"
          @click="inputText = tip"
        >
          {{ tip }}
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, nextTick, onMounted } from 'vue'
import { memoryChat, clearMemory } from '../api/langchain'

// 生成简单会话 ID
const sessionId = ref('session_' + Math.random().toString(36).slice(2, 10))
const inputText = ref('')
const loading = ref(false)
const messages = ref<Array<{ role: 'user' | 'ai'; content: string }>>([])
const chatContainer = ref<HTMLElement | null>(null)

const tips = [
  '第一轮：我是 Java 开发者李明，擅长 Spring Boot',
  '第二轮：我最擅长什么？',
  '第三轮：我叫什么名字？'
]

async function sendMessage() {
  const text = inputText.value.trim()
  if (!text || loading.value) return

  messages.value.push({ role: 'user', content: text })
  inputText.value = ''
  loading.value = true
  scrollToBottom()

  try {
    const reply = await memoryChat(sessionId.value, text)
    messages.value.push({ role: 'ai', content: reply })
  } catch (e: unknown) {
    const errMsg = e instanceof Error ? e.message : String(e)
    messages.value.push({ role: 'ai', content: `❌ 请求失败: ${errMsg}` })
  } finally {
    loading.value = false
    await nextTick()
    scrollToBottom()
  }
}

async function clearSession() {
  try {
    await clearMemory(sessionId.value)
    messages.value = []
  } catch (e: unknown) {
    const errMsg = e instanceof Error ? e.message : String(e)
    alert('清空失败: ' + errMsg)
  }
}

function scrollToBottom() {
  if (chatContainer.value) {
    chatContainer.value.scrollTop = chatContainer.value.scrollHeight
  }
}
</script>

<style scoped>
</style>
