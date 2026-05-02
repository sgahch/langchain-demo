import { ref, computed } from 'vue'

export interface Message {
  role: 'user' | 'ai' | 'system'
  content: string
  toolCall?: boolean
  toolName?: string
  toolResult?: string
}

export interface Session {
  id: string
  mode: 'simple' | 'memory' | 'rag' | 'agent'
  title: string
  messages: Message[]
  createdAt: number
  memorySessionId?: string
}

const STORAGE_KEY = 'lc4j_sessions_v2'

/* ─── Reactive State ─── */
export const sessions = ref<Session[]>([])
export const currentId = ref('')
export const mode = ref<'simple' | 'memory' | 'rag' | 'agent'>('simple')

export const currentSession = computed(() =>
  sessions.value.find(s => s.id === currentId.value)
)

/* ─── Load / Save ─── */
export function loadSessions() {
  try {
    const raw = localStorage.getItem(STORAGE_KEY)
    if (raw) {
      const data = JSON.parse(raw)
      sessions.value = data.sessions || []
      currentId.value = data.currentId || ''
      if (currentId.value) {
        const s = sessions.value.find(x => x.id === currentId.value)
        if (s) mode.value = s.mode
      }
    }
  } catch { /* ignore */ }
}

export function saveSessions() {
  localStorage.setItem(STORAGE_KEY, JSON.stringify({
    sessions: sessions.value,
    currentId: currentId.value
  }))
}

/* ─── Actions ─── */
export function newChat(preferredMode?: 'simple' | 'memory' | 'rag' | 'agent') {
  const m = preferredMode || mode.value
  const id = 's_' + Date.now()
  const s: Session = {
    id,
    mode: m,
    title: '新对话',
    messages: [],
    createdAt: Date.now(),
    memorySessionId: m === 'memory' ? 'mem_' + Math.random().toString(36).slice(2, 10) : undefined
  }
  sessions.value.unshift(s)
  currentId.value = id
  mode.value = m
}

export function selectSession(id: string) {
  currentId.value = id
  const s = sessions.value.find(x => x.id === id)
  if (s) mode.value = s.mode
}

export function deleteSession(id: string) {
  sessions.value = sessions.value.filter(s => s.id !== id)
  if (currentId.value === id) {
    currentId.value = sessions.value[0]?.id || ''
    if (!currentId.value) newChat()
  }
  saveSessions()
}

export function switchMode(m: 'simple' | 'memory' | 'rag' | 'agent') {
  mode.value = m
  newChat(m)
}

export function updateTitle(sessionId: string, text: string) {
  const s = sessions.value.find(x => x.id === sessionId)
  if (s && s.title === '新对话') {
    s.title = text.slice(0, 20) + (text.length > 20 ? '...' : '')
  }
}

export function addMessage(sessionId: string, msg: Message) {
  const s = sessions.value.find(x => x.id === sessionId)
  if (s) s.messages.push(msg)
}

/* ─── Init ─── */
loadSessions()
