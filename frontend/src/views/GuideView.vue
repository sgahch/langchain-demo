<template>
  <div>
    <!-- 欢迎区 -->
    <div class="hero-card" style="margin-bottom: 24px;">
      <div class="hero-title">LangChain4j 学习指南</div>
      <div class="hero-subtitle">
        Java / JVM 平台的 AI 应用开发框架 — 从入门到实践
      </div>
    </div>

    <!-- 概念金字塔 -->
    <div class="card">
      <div class="card-title">
        <span style="font-size: 18px;">🗼</span>
        概念金字塔（从下往上学习）
      </div>
      <div class="concept-pyramid">
        <div class="pyramid-level level-5">
          🤖 Agent — 自主智能体（LLM + Tools + Memory）
        </div>
        <div class="pyramid-level level-4">
          🔧 Tool — 调用外部系统（@Tool 注解）
        </div>
        <div class="pyramid-level level-3">
          🧠 Memory — 对话历史（ChatMemory）
        </div>
        <div class="pyramid-level level-2">
          📚 RAG — 检索增强生成（Embedding + VectorStore）
        </div>
        <div class="pyramid-level level-1">
          💬 ChatLanguageModel — 最基础的大模型调用
        </div>
      </div>
    </div>

    <!-- 四大核心概念卡片 -->
    <div class="card">
      <div class="card-title">
        <span style="font-size: 18px;">📖</span>
        四大核心概念详解
      </div>
      <div class="concept-grid">
        <div class="concept-card">
          <div class="concept-card-num">1</div>
          <div class="concept-card-title">ChatLanguageModel</div>
          <div class="concept-card-desc">
            最基础的接口，代表一个大语言模型。
            支持 OpenAI、Claude、硅基流动等多种实现。
            直接 .chat(message) 即可获得回复。
          </div>
        </div>
        <div class="concept-card">
          <div class="concept-card-num">2</div>
          <div class="concept-card-title">Embedding & Store</div>
          <div class="concept-card-desc">
            Embedding 把文本变成向量（float[]），用于计算相似度。
            EmbeddingStore 存储向量并支持检索。
            内存版 InMemoryEmbeddingStore 适合学习，生产用 Milvus。
          </div>
        </div>
        <div class="concept-card">
          <div class="concept-card-num">3</div>
          <div class="concept-card-title">ChatMemory</div>
          <div class="concept-card-desc">
            累积对话历史，让 AI 记住之前的内容。
            MessageWindowChatMemory 按消息数量滑动窗口。
            每个用户/会话独立记忆，互不干扰。
          </div>
        </div>
        <div class="concept-card">
          <div class="concept-card-num">4</div>
          <div class="concept-card-title">Tool & Agent</div>
          <div class="concept-card-desc">
            @Tool 注解的方法可被 AI 调用。
            Agent = LLM + Tools + Memory，能自主决定
            调用哪个工具、调用几次（ReAct 模式）。
          </div>
        </div>
        <div class="concept-card">
          <div class="concept-card-num">5</div>
          <div class="concept-card-title">AiServices</div>
          <div class="concept-card-desc">
            LangChain4j 最核心的高级抽象。
            用一个 Java Interface 定义 AI 行为，
            配合 .chatMemory()、.tools() 等方法，
            自动生成代理实现。
          </div>
        </div>
        <div class="concept-card">
          <div class="concept-card-num">6</div>
          <div class="concept-card-title">RAG 模式</div>
          <div class="concept-card-desc">
            不是独立组件，而是一种架构模式。
            检索（Retrieval）+ 生成（Augmented Generation）。
            让 AI 回答私有知识库中的问题。
          </div>
        </div>
      </div>
    </div>

    <!-- 学习路线 -->
    <div class="card">
      <div class="card-title">
        <span style="font-size: 18px;">🚀</span>
        下一步学习建议
      </div>
      <div class="roadmap-list">
        <div v-for="item in roadmap" :key="item.title" class="roadmap-item">
          <div class="roadmap-tag" :class="item.tagClass">{{ item.tag }}</div>
          <div>
            <div class="roadmap-title">{{ item.title }}</div>
            <div class="roadmap-desc">{{ item.desc }}</div>
          </div>
        </div>
      </div>
    </div>

    <!-- 版本说明 -->
    <div class="card">
      <div class="card-title">
        <span style="font-size: 18px;">📌</span>
        版本说明
      </div>
      <div style="font-size: 13px; color: var(--color-text-secondary); line-height: 1.8;">
        <div>本项目使用 <strong style="color: var(--color-text);">langchain4j 1.0.1-beta6</strong>。</div>
        <div style="margin-top: 8px;">
          LangChain4j 1.x 版本 API 与 0.x 有较大变化：
        </div>
        <div style="background: var(--color-bg); border-radius: var(--radius-md); padding: 14px 18px; margin-top: 12px; font-family: 'JetBrains Mono', monospace; font-size: 12px; border: 1px solid var(--color-border-light);">
          <span style="color: var(--color-text-muted);">0.x:</span> model.generate() / model.generatePrompt()<br>
          <span style="color: var(--color-primary); font-weight: 700;">1.x:</span> model.chat() / model.chatComplete()
        </div>
        <div style="margin-top: 12px;">
          官方文档：<a href="https://docs.langchain4j.dev/" target="_blank" style="color: var(--color-primary); font-weight: 600; text-decoration: none;">https://docs.langchain4j.dev/ ↗</a>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
const roadmap = [
  {
    tag: '必学',
    tagClass: 'badge-primary',
    title: '深入 AiServices 高级用法',
    desc: 'Structured Output（结构化输出）、流式响应、多模态支持'
  },
  {
    tag: '进阶',
    tagClass: 'badge-success',
    title: '接入真实向量数据库',
    desc: 'Milvus、Pinecone、Weaviate 等，理解 EmbeddingStore 生产级实现'
  },
  {
    tag: '进阶',
    tagClass: 'badge-success',
    title: 'langchain4j-mcp',
    desc: 'Model Context Protocol 生态，连接 MCP 服务器扩展工具集'
  },
  {
    tag: '高级',
    tagClass: 'badge-warning',
    title: 'Agent 内存管理 & 异步工具',
    desc: 'AgentMemoryScope、自定义异步 Tool 实现'
  }
]
</script>

<style scoped>
/* 额外的局部样式如果全局已有则无需重复 */
</style>
