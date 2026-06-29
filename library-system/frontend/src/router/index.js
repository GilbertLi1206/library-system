import { createRouter, createWebHistory } from 'vue-router'
import { useAuthStore } from '../store/authStore'

const routes = [
  { path: '/',         redirect: '/books' },
  { path: '/register', component: () => import('../views/RegisterView.vue') },
  { path: '/login',    component: () => import('../views/LoginView.vue') },
  { path: '/books',    component: () => import('../views/BooksView.vue') },
  {
    path: '/records',
    component: () => import('../views/RecordsView.vue'),
    meta: { requiresAuth: true }  // 需要登入
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

// 路由守衛：未登入時導向登入頁
router.beforeEach((to) => {
  if (to.meta.requiresAuth) {
    const authStore = useAuthStore()
    if (!authStore.isLoggedIn) {
      return { path: '/login', query: { redirect: to.fullPath } }
    }
  }
})

export default router
