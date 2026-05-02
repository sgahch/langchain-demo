<template>
  <div class="app-shell">
    <!-- 侧边栏 -->
    <aside class="sidebar">
      <div class="sidebar-header">
        <div style="display:flex;align-items:center;gap:10px;margin-bottom:16px;">
          <div style="width:32px;height:32px;background:linear-gradient(135deg,#6366f1,#8b5cf6);border-radius:10px;display:flex;align-items:center;justify-content:center;font-size:16px;">🤖</div>
          <div style="font-size:15px;font-weight:800;color:#e5e7eb;letter-spacing:-0.3px;">LangChain4j</div>
        </div>
        <button class="btn-new-chat" @click="newChat()">
          <svg width="14" height="14" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.5" stroke-linecap="round" stroke-linejoin="round"><line x1="12" y1="5" x2="12" y2="19"/><line x1="5" y1="12" x2="19" y2="12"/></svg>
          新对话
        </button>
      </div>

      <div class="sidebar-section-title">最近对话</div>
      <div class="sidebar-history dark-scroll">
        <div
          v-for="s in sessions"
          :key="s.id"
          class="history-item"
          :class="{ active: s.id === currentId }"
          @click="selectSession(s.id)"
        >
          <span class="history-item-icon">{{ modeIcon(s.mode) }}</span>
          <span class="history-item-text">{{ s.title }}</span>
          <span class="history-item-delete" @click.stop="deleteSession(s.id)">×</span>
        </div>
        <div v-if="sessions.length === 0" style="padding:20px 16px;text-align:center;color:rgba(156,163,175,0.5);font-size:12px;">
          点击「新对话」开始
        </div>
      </div>

      <div class="sidebar-footer">
        <div class="mode-tabs">
          <button
            v-for="m in modes"
            :key="m.key"
            class="mode-tab"
            :class="{ active: mode === m.key }"
            @click="switchMode(m.key as any)"
            :title="m.label"
          >
            {{ m.icon }}
          </button>
        </div>
        <div style="margin-top:10px;display:flex;gap:6px;">
          <router-link to="/guide" class="btn-new-chat" style="font-size:11px;padding:8px;">
            📖 学习指南
          </router-link>
        </div>
      </div>
    </aside>

    <!-- 主区域 -->
    <main class="main-area">
      <router-view />
    </main>
  </div>
</template>

<script setup lang="ts">
import {
  sessions,
  currentId,
  mode,
  newChat,
  selectSession,
  deleteSession,
  switchMode
} from './stores/chatStore'

const modes = [
  { key: 'simple', icon: '💬', label: '基础对话' },
  { key: 'memory', icon: '🧠', label: '记忆对话' },
  { key: 'rag', icon: '📚', label: 'RAG 检索' },
  { key: 'agent', icon: '🔧', label: '工具调用' }
]

function modeIcon(m: string) {
  const map: Record<string, string> = { simple: '💬', memory: '🧠', rag: '📚', agent: '🔧' }
  return map[m] || '💬'
}
</script>
