<template>
  <div style="display:flex;flex-direction:column;height:100%;">
    <!-- 顶部栏 -->
    <div class="chat-topbar">
      <span class="chat-topbar-title">{{ modeTitle }}</span>
      <div class="chat-topbar-actions">
        <button v-if="mode === 'rag'" class="icon-btn" title="知识库" @click="ragDrawerOpen = true">
          📚
        </button>
        <button class="icon-btn" title="新对话" @click="newChat()">
          <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><line x1="12" y1="5" x2="12" y2="19"/><line x1="5" y1="12" x2="19" y2="12"/></svg>
        </button>
      </div>
    </div>

    <!-- 消息区域 -->
    <div class="chat-area" ref="chatAreaRef">
      <!-- 空状态 -->
      <div v-if="currentMessages.length === 0" class="welcome-screen">
        <div class="welcome-logo">🤖</div>
        <div class="welcome-title">LangChain4j 智能助手</div>
        <div class="welcome-subtitle">选择下方功能卡片，体验 AI 的不同能力</div>
        <div class="welcome-cards">
          <div class="welcome-card" @click="quickStart('simple', '你好，请介绍一下 LangChain4j')">
            <div class="welcome-card-icon">💬</div>
            <div class="welcome-card-title">基础对话</div>
            <div class="welcome-card-desc">直接与大模型对话，无历史记忆，适合单次问答</div>
          </div>
          <div class="welcome-card" @click="quickStart('memory', '你好，我是 Java 开发者')">
            <div class="welcome-card-icon">🧠</div>
            <div class="welcome-card-title">记忆对话</div>
            <div class="welcome-card-desc">AI 会记住对话历史，适合多轮连续交流</div>
          </div>
          <div class="welcome-card" @click="quickStart('rag', '入职 2 年有多少天年假？')">
            <div class="welcome-card-icon">📚</div>
            <div class="welcome-card-title">RAG 检索</div>
            <div class="welcome-card-desc">基于私有知识库回答，先检索后生成</div>
          </div>
          <div class="welcome-card" @click="quickStart('agent', '北京今天天气怎么样？')">
            <div class="welcome-card-icon">🔧</div>
            <div class="welcome-card-title">工具调用</div>
            <div class="welcome-card-desc">AI 自主调用外部工具获取实时信息</div>
          </div>
        </div>
      </div>

      <!-- 消息列表 -->
      <div v-else class="messages-wrapper">
        <div
          v-for="(msg, idx) in currentMessages"
          :key="idx"
          class="message-row"
          :class="msg.role"
        >
          <div class="message-inner">
            <div class="message-avatar" :class="msg.role">{{ msg.role === 'user' ? 'U' : msg.role === 'system' ? 'S' : 'AI' }}</div>
            <div class="message-body">
              <div class="message-name">{{ msg.role === 'user' ? '你' : 'AI' }}</div>
              <div class="message-content">
                <div v-if="msg.toolCall" class="message-tool-call">
                  🔧 工具调用: {{ msg.toolName }}
                </div>
                <div v-if="msg.toolResult" class="message-tool-result">
                  <strong>工具返回:</strong> {{ msg.toolResult }}
                </div>
                <!-- AI 消息的 reasoning 展示 -->
                <template v-if="msg.role === 'ai'">
                  <div v-if="parseThink(msg.content).reasoning" class="reasoning-block">
                    <div class="reasoning-toggle" @click="toggleReasoning(idx)">
                      <span class="reasoning-toggle-icon" :class="{ open: isReasoningOpen(idx) }">▶</span>
                      <span>已深度思考</span>
                    </div>
                    <div v-show="isReasoningOpen(idx)" class="reasoning-content">
                      {{ parseThink(msg.content).reasoning }}
                    </div>
                  </div>
                  <div v-html="renderMd(parseThink(msg.content).text)"></div>
                </template>
                <template v-else>
                  <div v-html="renderMd(msg.content)"></div>
                </template>
              </div>
            </div>
          </div>
        </div>

        <!-- 思考中 -->
        <div v-if="loading" class="thinking-row">
          <div class="thinking-inner">
            <div class="message-avatar ai">AI</div>
            <div class="thinking-dots"><span></span><span></span><span></span></div>
            <span class="thinking-text">{{ thinkingText }}</span>
          </div>
        </div>
      </div>
    </div>

    <!-- 输入区域 -->
    <div class="input-area">
      <div class="input-box">
        <textarea
          v-model="inputText"
          class="input-textarea"
          :placeholder="inputPlaceholder"
          rows="1"
          :disabled="loading"
          @keydown.enter.exact.prevent="sendMessage"
          @input="autoResize"
          ref="textareaRef"
        ></textarea>
        <div class="input-actions">
          <div class="input-left">
            <button
              v-for="m in modeOptions"
              :key="m.key"
              class="mode-pill"
              :class="{ active: mode === m.key }"
              @click="switchMode(m.key as any)"
            >
              {{ m.icon }} {{ m.label }}
            </button>
          </div>
          <div class="input-right">
            <button class="btn-send" :disabled="loading || !inputText.trim()" @click="sendMessage">
              <svg v-if="!loading" width="14" height="14" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.5" stroke-linecap="round" stroke-linejoin="round"><line x1="22" y1="2" x2="11" y2="13"/><polygon points="22 2 15 22 11 13 2 9"/></svg>
              <div v-else class="spinner" style="width:14px;height:14px;border-color:rgba(255,255,255,0.3);border-top-color:white;"></div>
            </button>
          </div>
        </div>
      </div>
      <div class="input-hint">按 Enter 发送 · Shift + Enter 换行</div>
    </div>

    <!-- RAG 文档抽屉 -->
    <div v-if="ragDrawerOpen" class="drawer-overlay" @click="ragDrawerOpen = false"></div>
    <div v-if="ragDrawerOpen" class="drawer">
      <div class="drawer-header">
        <span class="drawer-title">📚 知识库管理</span>
        <button class="icon-btn" @click="ragDrawerOpen = false">✕</button>
      </div>
      <div class="drawer-body">
        <div style="display:flex;align-items:center;gap:12px;margin-bottom:20px;flex-wrap:wrap;">
          <div>
            <div style="font-size:11px;color:var(--text-muted);margin-bottom:2px;">状态</div>
            <div style="display:flex;align-items:center;gap:6px;">
              <span class="status-dot" :class="ragStatus.ready ? 'ready' : 'not-ready'"></span>
              <span style="font-size:13px;font-weight:700;">{{ ragStatus.ready ? '就绪' : '未就绪' }}</span>
            </div>
          </div>
          <div>
            <div style="font-size:11px;color:var(--text-muted);margin-bottom:2px;">文档数</div>
            <span style="font-size:20px;font-weight:800;color:var(--color-primary);">{{ ragDocs.length }}</span>
          </div>
          <div style="margin-left:auto;display:flex;gap:8px;">
            <button class="btn btn-danger btn-sm" @click="clearRagDocs" :disabled="ragDocs.length === 0">清空</button>
            <button class="btn btn-secondary btn-sm" @click="loadDefaultDocs">示例</button>
          </div>
        </div>

        <div style="margin-bottom:16px;">
          <textarea
            v-model="newDocText"
            class="input-field"
            placeholder="输入文档内容，每行一段..."
            rows="5"
            style="width:100%;resize:vertical;"
          ></textarea>
          <button class="btn btn-primary btn-sm" style="margin-top:8px;" @click="addRagDoc" :disabled="!newDocText.trim()">
            ➕ 添加文档
          </button>
        </div>

        <div style="font-size:11px;font-weight:700;color:var(--text-muted);margin-bottom:10px;text-transform:uppercase;letter-spacing:0.5px;">
          当前文档 ({{ ragDocs.length }})
        </div>
        <div v-for="(doc, i) in ragDocs" :key="i" class="doc-item">
          {{ doc.length > 100 ? doc.slice(0, 100) + '...' : doc }}
        </div>
        <div v-if="ragDocs.length === 0" style="text-align:center;padding:40px 20px;color:var(--text-muted);font-size:13px;">
          暂无文档，请先添加或加载示例
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, nextTick, onMounted } from 'vue'
import { marked } from 'marked'
import hljs from 'highlight.js'
import {
  currentSession,
  currentId,
  mode,
  newChat,
  switchMode,
  addMessage,
  updateTitle,
  saveSessions
} from '../stores/chatStore'
import {
  simpleChat,
  memoryChat,
  ragAsk,
  addDocuments,
  clearRAG,
  getRagStatus,
  agentChat,
  getTools
} from '../api/langchain'

/* ─── Markdown setup ─── */
marked.setOptions({
  breaks: true,
  gfm: true
})

const renderer = new marked.Renderer()
const origCode = renderer.code.bind(renderer)
renderer.code = ({ text, lang }: { text: string; lang?: string }) => {
  const language = lang || 'plaintext'
  const highlighted = hljs.getLanguage(language)
    ? hljs.highlight(text, { language }).value
    : hljs.highlightAuto(text).value
  return `<pre class="hljs-pre"><div class="hljs-header"><span class="hljs-lang">${language}</span></div><code class="hljs" style="font-family:'JetBrains Mono',monospace;font-size:13px;line-height:1.7;">${highlighted}</code></pre>
  `
}
marked.use({ renderer })

function renderMd(text: string): string {
  return marked.parse(text, { async: false }) as string
}

/* ─── Local State ─── */
const inputText = ref('')
const loading = ref(false)
const chatAreaRef = ref<HTMLElement | null>(null)
const textareaRef = ref<HTMLTextAreaElement | null>(null)

// RAG
const ragDrawerOpen = ref(false)
const newDocText = ref('')
const ragDocs = ref<string[]>([])
const ragStatus = ref({ ready: false, documentCount: 0 })

// Tools
const tools = ref<Array<{ name: string; description: string }>>([])

// Reasoning toggle state
const reasoningOpen = ref<Set<number>>(new Set())

/* ─── Computed ─── */
const currentMessages = computed(() => currentSession.value?.messages || [])

const modeTitleMap: Record<string, string> = {
  simple: '💬 基础对话',
  memory: '🧠 记忆对话',
  rag: '📚 RAG 检索',
  agent: '🔧 工具调用'
}
const modeTitle = computed(() => modeTitleMap[mode.value])

const thinkingTextMap: Record<string, string> = {
  simple: 'AI 思考中...',
  memory: 'AI 回忆中...',
  rag: '检索知识库中...',
  agent: 'Agent 思考中...'
}
const thinkingText = computed(() => thinkingTextMap[mode.value])

const inputPlaceholderMap: Record<string, string> = {
  simple: '输入问题，按 Enter 发送...',
  memory: 'AI 会记住对话历史...',
  rag: '基于知识库提问...',
  agent: '问天气或时间，触发工具调用...'
}
const inputPlaceholder = computed(() => inputPlaceholderMap[mode.value])

const modeOptions = [
  { key: 'simple', icon: '💬', label: '基础' },
  { key: 'memory', icon: '🧠', label: '记忆' },
  { key: 'rag', icon: '📚', label: 'RAG' },
  { key: 'agent', icon: '🔧', label: 'Agent' }
]

/* ─── Lifecycle ─── */
onMounted(() => {
  loadRagStatus()
  loadTools()
  if (!currentId.value) newChat()
})

/* ─── Quick Start ─── */
function quickStart(m: 'simple' | 'memory' | 'rag' | 'agent', text: string) {
  switchMode(m)
  inputText.value = text
  nextTick(() => sendMessage())
}

/* ─── Sending ─── */
async function sendMessage() {
  const text = inputText.value.trim()
  if (!text || loading.value) return

  // Ensure session exists
  if (!currentSession.value) newChat()
  const s = currentSession.value!
  const sid = s.id

  // Add user message
  addMessage(sid, { role: 'user', content: text })
  inputText.value = ''
  autoResize()
  loading.value = true
  updateTitle(sid, text)
  saveSessions()
  scrollToBottom()

  try {
    let reply = ''
    if (s.mode === 'simple') {
      reply = await simpleChat(text)
    } else if (s.mode === 'memory') {
      reply = await memoryChat(s.memorySessionId || sid, text)
    } else if (s.mode === 'rag') {
      if (ragDocs.value.length === 0) {
        reply = '知识库为空，请先添加文档（点击右上角的 📚 按钮管理知识库）。'
      } else {
        reply = await ragAsk(text)
      }
    } else if (s.mode === 'agent') {
      reply = await agentChat(text)
    }

    addMessage(sid, { role: 'ai', content: reply })
  } catch (e: unknown) {
    const msg = e instanceof Error ? e.message : String(e)
    addMessage(sid, {
      role: 'ai',
      content: `❌ 请求失败: ${msg}\n\n请检查后端是否启动，以及 API Key 是否配置正确。`
    })
  } finally {
    loading.value = false
    saveSessions()
    await nextTick()
    scrollToBottom()
  }
}

function scrollToBottom() {
  if (chatAreaRef.value) {
    chatAreaRef.value.scrollTop = chatAreaRef.value.scrollHeight
  }
}

function autoResize() {
  const el = textareaRef.value
  if (!el) return
  el.style.height = 'auto'
  el.style.height = Math.min(el.scrollHeight, 200) + 'px'
}

/* ─── Think / Reasoning parsing ─── */
function parseThink(content: string) {
  const match = content.match(/<think>([\s\S]*?)<\/think>/)
  if (match) {
    return {
      reasoning: match[1].trim(),
      text: content.replace(/<think>[\s\S]*?<\/think>/, '').trim()
    }
  }
  return { reasoning: '', text: content }
}

function isReasoningOpen(idx: number) {
  return reasoningOpen.value.has(idx)
}

function toggleReasoning(idx: number) {
  if (reasoningOpen.value.has(idx)) {
    reasoningOpen.value.delete(idx)
  } else {
    reasoningOpen.value.add(idx)
  }
}

/* ─── RAG ─── */
async function loadRagStatus() {
  try {
    ragStatus.value = await getRagStatus()
  } catch { /* ignore */ }
}

async function addRagDoc() {
  if (!newDocText.value.trim()) return
  const docs = newDocText.value.split('\n').filter(d => d.trim())
  if (!docs.length) return
  try {
    await addDocuments(docs)
    ragDocs.value.push(...docs)
    newDocText.value = ''
    await loadRagStatus()
  } catch (e: unknown) {
    alert('添加失败: ' + (e instanceof Error ? e.message : e))
  }
}

async function loadDefaultDocs() {
  const defaults = [
    '员工年假制度：入职不满 1 年，年假 3 天；入职 1-3 年，年假 7 天；入职 3 年以上，年假 10 天。',
    '加班补贴标准：工作日加班按 1.5 倍工资结算；周末加班按 2 倍工资结算；法定节假日加班按 3 倍工资结算。',
    '公司考勤制度：上班时间 9:00，下班时间 18:00，午休 12:00-13:00。迟到一次扣 50 元。',
    '离职流程：员工提前 30 天提交书面离职申请，经部门负责人审批后办理工作交接。'
  ]
  try {
    await addDocuments(defaults)
    ragDocs.value.push(...defaults)
    await loadRagStatus()
  } catch (e: unknown) {
    alert('加载失败: ' + (e instanceof Error ? e.message : e))
  }
}

async function clearRagDocs() {
  if (!confirm('确定清空知识库？')) return
  try {
    await clearRAG()
    ragDocs.value = []
    await loadRagStatus()
  } catch (e: unknown) {
    alert('清空失败: ' + (e instanceof Error ? e.message : e))
  }
}

/* ─── Tools ─── */
async function loadTools() {
  try {
    tools.value = await getTools()
  } catch { /* ignore */ }
}
</script>

<style scoped>
</style>
