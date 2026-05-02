<template>
  <div>
    <!-- 说明卡片 -->
    <div class="info-banner banner-amber">
      <span class="info-banner-icon">📚</span>
      <div>
        <div class="info-banner-title">Step 3 — RAG 检索增强生成</div>
        <div class="info-banner-desc">
          将私有文档向量化存入 <code>EmbeddingStore</code>，提问时先检索相关内容片段，
          再让大模型基于这些内容生成回答。解决大模型"不知道私有知识"的问题。
        </div>
      </div>
    </div>

    <!-- 知识库状态 -->
    <div class="card card-elevated" style="margin-bottom: 24px;">
      <div class="stat-row">
        <div class="stat-item">
          <div class="stat-label">知识库状态</div>
          <div style="display: flex; align-items: center; gap: 8px; margin-top: 4px;">
            <span class="status-dot" :class="ragReady ? 'ready' : 'not-ready'"></span>
            <span style="font-size: 15px; font-weight: 700; color: var(--color-text);">{{ ragReady ? '就绪' : '未就绪' }}</span>
            <span v-if="!ragReady" style="font-size: 13px; color: var(--color-text-muted);">
              — 请检查 API Key 配置
            </span>
          </div>
        </div>
        <div class="stat-item">
          <div class="stat-label">文档数量</div>
          <div class="stat-value">{{ docCount }}</div>
        </div>
        <div style="margin-left: auto; display: flex; gap: 10px;">
          <button class="btn btn-danger btn-sm" @click="handleClear" :disabled="loading || docCount === 0">
            🗑️ 清空知识库
          </button>
          <button class="btn btn-secondary btn-sm" @click="loadDefaultDocs" :disabled="loading">
            📥 加载示例文档
          </button>
        </div>
      </div>
    </div>

    <div style="display: grid; grid-template-columns: 1fr 1fr; gap: 24px;">
      <!-- 左侧：添加文档 -->
      <div>
        <div class="card card-elevated" style="height: 100%;">
          <div class="card-title">
            <span style="font-size: 18px;">📝</span>
            添加文档
          </div>
          <div class="card-subtitle">将文档内容添加到知识库，AI 会根据这些内容回答问题</div>
          <div style="margin-bottom: 16px;">
            <textarea
              v-model="newDoc"
              class="input-field"
              placeholder="输入文档内容，每行一段..."
              rows="6"
              :disabled="loading"
              style="resize: vertical; width: 100%;"
            ></textarea>
          </div>
          <button class="btn btn-primary btn-sm" @click="addDoc" :disabled="loading || !newDoc.trim()">
            ➕ 添加到知识库
          </button>

          <!-- 文档列表 -->
          <div v-if="docList.length > 0" style="margin-top: 20px;">
            <div style="font-size: 12px; font-weight: 700; color: var(--color-text-secondary); margin-bottom: 10px; text-transform: uppercase; letter-spacing: 0.5px;">
              当前文档 ({{ docList.length }})
            </div>
            <div class="doc-list">
              <div v-for="(doc, i) in docList" :key="i" class="doc-item">
                {{ doc.length > 80 ? doc.slice(0, 80) + '...' : doc }}
              </div>
            </div>
          </div>
        </div>
      </div>

      <!-- 右侧：问答 -->
      <div>
        <div class="card card-elevated" style="height: 100%; display: flex; flex-direction: column;">
          <div class="card-title">
            <span style="font-size: 18px;">❓</span>
            基于知识库提问
          </div>
          <div class="card-subtitle">AI 会先从知识库检索相关内容，再生成回答</div>
          <div class="chat-container" ref="chatContainer" style="flex: 1; min-height: 260px; max-height: 400px; overflow-y: auto; padding-right: 4px; margin-bottom: 16px;">
            <div v-if="ragMessages.length === 0" class="empty-state">
              <div class="empty-state-icon">🔍</div>
              <div class="empty-state-text">添加文档后，在这里开始提问</div>
            </div>
            <div
              v-for="(msg, i) in ragMessages"
              :key="i"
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
                <span style="font-size: 13px; color: var(--color-text-muted);">检索知识库中...</span>
              </div>
            </div>
          </div>

          <div class="input-group">
            <input
              v-model="questionText"
              class="input-field"
              placeholder="输入问题，例如：入职 2 年有多少天年假？"
              :disabled="loading || docCount === 0"
              @keydown.enter.exact.prevent="askQuestion"
              style="flex: 1;"
            />
            <button class="btn btn-primary" @click="askQuestion" :disabled="loading || !questionText.trim() || docCount === 0">
              <span v-if="loading"><div class="spinner" style="width: 16px; height: 16px; border-color: rgba(255,255,255,0.3); border-top-color: white;"></div></span>
              <span v-else>提问</span>
            </button>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, nextTick, onMounted } from 'vue'
import { getRagStatus, addDocuments, clearRAG, ragAsk } from '../api/langchain'

const ragReady = ref(false)
const docCount = ref(0)
const loading = ref(false)
const newDoc = ref('')
const questionText = ref('')
const docList = ref<string[]>([])
const ragMessages = ref<Array<{ role: 'user' | 'ai'; content: string }>>([])
const chatContainer = ref<HTMLElement | null>(null)

// 加载状态
async function loadStatus() {
  try {
    const status = await getRagStatus()
    ragReady.value = status.ready
    docCount.value = status.documentCount
  } catch {
    ragReady.value = false
  }
}

// 添加文档
async function addDoc() {
  if (!newDoc.value.trim() || loading.value) return
  const docs = newDoc.value.split('\n').filter(d => d.trim())
  if (docs.length === 0) return

  loading.value = true
  try {
    await addDocuments(docs)
    docList.value.push(...docs)
    docCount.value += docs.length
    newDoc.value = ''
  } catch (e: unknown) {
    alert('添加失败: ' + (e instanceof Error ? e.message : e))
  } finally {
    loading.value = false
  }
}

// 清空知识库
async function handleClear() {
  if (!confirm('确定清空知识库？')) return
  loading.value = true
  try {
    await clearRAG()
    docList.value = []
    docCount.value = 0
    ragMessages.value = []
  } catch (e: unknown) {
    alert('清空失败: ' + (e instanceof Error ? e.message : e))
  } finally {
    loading.value = false
  }
}

// 加载示例文档
async function loadDefaultDocs() {
  const defaultDocs = [
    '员工年假制度：入职不满 1 年，年假 3 天；入职 1-3 年，年假 7 天；入职 3 年以上，年假 10 天。',
    '加班补贴标准：工作日加班按 1.5 倍工资结算；周末加班按 2 倍工资结算；法定节假日加班按 3 倍工资结算。',
    '公司考勤制度：上班时间 9:00，下班时间 18:00，午休 12:00-13:00。迟到一次扣 50 元。',
    '离职流程：员工提前 30 天提交书面离职申请，经部门负责人审批后办理工作交接。'
  ]
  loading.value = true
  try {
    await addDocuments(defaultDocs)
    docList.value.push(...defaultDocs)
    docCount.value += defaultDocs.length
  } catch (e: unknown) {
    alert('加载失败: ' + (e instanceof Error ? e.message : e))
  } finally {
    loading.value = false
  }
}

// 提问
async function askQuestion() {
  const text = questionText.value.trim()
  if (!text || loading.value || docCount.value === 0) return

  ragMessages.value.push({ role: 'user', content: text })
  questionText.value = ''
  loading.value = true
  scrollToBottom()

  try {
    const answer = await ragAsk(text)
    ragMessages.value.push({ role: 'ai', content: answer })
  } catch (e: unknown) {
    ragMessages.value.push({ role: 'ai', content: '❌ 提问失败: ' + (e instanceof Error ? e.message : e) })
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

onMounted(loadStatus)
</script>

<style scoped>
</style>
