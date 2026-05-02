<template>
  <div>
    <!-- 说明卡片 -->
    <div class="info-banner banner-purple">
      <span class="info-banner-icon">🔧</span>
      <div>
        <div class="info-banner-title">Step 4 — 工具调用 & Agent</div>
        <div class="info-banner-desc">
          给 AI 赋予调用外部工具的能力（Function Calling / Tool Use）。
          AI 会自主决定何时调用工具、调用哪个工具，并通过工具获取实时信息。
        </div>
      </div>
    </div>

    <!-- 可用工具列表 -->
    <div class="card" style="margin-bottom: 24px;">
      <div class="card-title">
        <span style="font-size: 18px;">🛠️</span>
        可用工具
      </div>
      <div style="display: flex; flex-direction: column; gap: 10px;">
        <div v-for="tool in tools" :key="tool.name" class="tool-card">
          <div class="tool-card-icon">⚙️</div>
          <div class="tool-card-info">
            <div class="tool-card-name">{{ tool.name }}</div>
            <div class="tool-card-desc">{{ tool.description }}</div>
          </div>
        </div>
      </div>
    </div>

    <!-- Agent 对话 -->
    <div class="card card-elevated">
      <div class="card-title">
        <span style="font-size: 18px;">🤖</span>
        Agent 对话
      </div>

      <!-- 对话历史 -->
      <div class="chat-container" ref="chatContainer" style="max-height: 400px; overflow-y: auto; padding-right: 4px; margin-bottom: 16px;">
        <div v-if="messages.length === 0" class="empty-state">
          <div class="empty-state-icon">🔧</div>
          <div class="empty-state-text">尝试问 AI 天气或时间，触发工具调用</div>
        </div>

        <div
          v-for="(msg, index) in messages"
          :key="index"
          class="message"
          :class="msg.role"
        >
          <div class="message-avatar">{{ msg.role === 'user' ? 'U' : '🤖' }}</div>
          <div class="message-bubble">
            <div v-if="msg.toolCall" style="margin-bottom: 10px;">
              <span class="badge badge-warning" style="margin-bottom: 6px;">
                🔧 工具调用: {{ msg.toolName }}
              </span>
              <div v-if="msg.toolResult" style="font-size: 12px; color: var(--color-text-secondary); background: var(--color-bg); padding: 8px 12px; border-radius: var(--radius-sm); margin-top: 6px; border: 1px solid var(--color-border-light);">
                <span style="font-weight: 700;">工具返回:</span> {{ msg.toolResult }}
              </div>
            </div>
            {{ msg.content }}
          </div>
        </div>

        <div v-if="loading" class="message ai">
          <div class="message-avatar">🤖</div>
          <div class="thinking-indicator">
            <div class="thinking-dots">
              <span></span>
              <span></span>
              <span></span>
            </div>
            <span style="font-size: 13px; color: var(--color-text-muted);">Agent 思考中...</span>
          </div>
        </div>
      </div>

      <!-- 快捷问题 -->
      <div v-if="messages.length === 0" style="margin-bottom: 16px;">
        <div style="font-size: 12px; font-weight: 700; color: var(--color-text-muted); margin-bottom: 10px; text-transform: uppercase; letter-spacing: 0.5px;">快捷问题</div>
        <div class="chip-group">
          <button
            v-for="tip in quickTips"
            :key="tip"
            class="chip"
            @click="inputText = tip"
          >
            {{ tip }}
          </button>
        </div>
      </div>

      <!-- 输入区 -->
      <div class="input-group">
        <textarea
          v-model="inputText"
          class="input-field"
          placeholder="问 AI 天气或时间，触发工具调用..."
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
</template>

<script setup lang="ts">
import { ref, nextTick, onMounted } from 'vue'
import { agentChat, getTools } from '../api/langchain'

interface Message {
  role: 'user' | 'ai'
  content: string
  toolCall?: boolean
  toolName?: string
  toolResult?: string
}

const tools = ref<Array<{ name: string; description: string }>>([])
const inputText = ref('')
const loading = ref(false)
const messages = ref<Message[]>([])
const chatContainer = ref<HTMLElement | null>(null)

const quickTips = [
  '北京今天天气怎么样？',
  '现在几点了？',
  '上海明天会下雨吗？'
]

// 加载工具列表
async function loadTools() {
  try {
    tools.value = await getTools()
  } catch (e) {
    console.error('加载工具列表失败', e)
  }
}

// 发送消息
async function sendMessage() {
  const text = inputText.value.trim()
  if (!text || loading.value) return

  messages.value.push({ role: 'user', content: text })
  inputText.value = ''
  loading.value = true
  scrollToBottom()

  try {
    const reply = await agentChat(text)
    messages.value.push({ role: 'ai', content: reply })
  } catch (e: unknown) {
    messages.value.push({
      role: 'ai',
      content: '❌ 请求失败: ' + (e instanceof Error ? e.message : String(e))
    })
  } finally {
    loading.value = false
    await nextTick()
    scrollToBottom()
  }
}

function scrollToBottom() {
  if (chatContainer.value) {
    chatContainer.value.scrollTop = chatContainer.value.scrollHeight
  }
}

onMounted(loadTools)
</script>

<style scoped>
</style>
