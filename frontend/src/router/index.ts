import { createRouter, createWebHistory } from 'vue-router'
import type { RouteRecordRaw } from 'vue-router'

const routes: RouteRecordRaw[] = [
  {
    path: '/',
    name: 'Chat',
    component: () => import('../views/UnifiedChatView.vue')
  },
  {
    path: '/guide',
    name: 'Guide',
    component: () => import('../views/GuideView.vue')
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

export default router
