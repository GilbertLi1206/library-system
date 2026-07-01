<template>
  <div id="app-root">
    <nav class="navbar">
      <span class="brand">📚 玉山圖書借閱系統</span>
      <div class="nav-links">
        <router-link to="/books">書籍列表</router-link>
        <template v-if="authStore.isLoggedIn">
          <router-link to="/records">我的借閱</router-link>
          <span class="user-info">{{ authStore.userName }}</span>
          <button @click="handleLogout" class="btn-logout">登出</button>
        </template>
        <template v-else>
          <router-link to="/login">登入</router-link>
          <router-link to="/register">註冊</router-link>
        </template>
      </div>
    </nav>

    <main class="main-content">
      <router-view />
    </main>
  </div>
</template>

<script setup>
import { useAuthStore } from './store/authStore'
import { useRouter } from 'vue-router'

const authStore = useAuthStore()
const router    = useRouter()

function handleLogout() {
  authStore.logout()
  router.push('/login')
}
</script>

<style>
* { box-sizing: border-box; margin: 0; padding: 0; }
body { font-family: 'Microsoft JhengHei', Arial, sans-serif; background: #f5f7fa; color: #333; }

.navbar {
  display: flex; justify-content: space-between; align-items: center;
  background: #1a3a6c; color: white; padding: 0.8rem 2rem;
}
.brand { font-size: 1.2rem; font-weight: bold; }
.nav-links { display: flex; align-items: center; gap: 1.2rem; }
.nav-links a { color: #cce0ff; text-decoration: none; }
.nav-links a:hover, .nav-links a.router-link-active { color: white; }
.user-info { color: #90c4ff; }
.btn-logout {
  background: #c0392b; color: white; border: none;
  padding: 0.3rem 0.8rem; border-radius: 4px; cursor: pointer;
}
.main-content { max-width: 1100px; margin: 2rem auto; padding: 0 1rem; }

/* 共用卡片 */
.card {
  background: white; border-radius: 8px; padding: 1.5rem;
  box-shadow: 0 2px 8px rgba(0,0,0,0.08); margin-bottom: 1rem;
}
.btn {
  padding: 0.5rem 1.2rem; border: none; border-radius: 4px;
  cursor: pointer; font-size: 0.9rem;
}
.btn-primary { background: #1a3a6c; color: white; }
.btn-primary:hover { background: #244f96; }
.btn-danger  { background: #c0392b; color: white; }
.btn-danger:hover  { background: #e74c3c; }
.btn-success { background: #27ae60; color: white; }
.btn-success:hover { background: #2ecc71; }
.msg-error   { color: #c0392b; margin-top: 0.5rem; }
.msg-success { color: #27ae60; margin-top: 0.5rem; }
.tag {
  display: inline-block; padding: 0.2rem 0.6rem;
  border-radius: 12px; font-size: 0.8rem; font-weight: 600;
}
.tag-available   { background: #d5f5e3; color: #1e8449; }
.tag-unavailable { background: #fadbd8; color: #922b21; }
.tag-other       { background: #fdebd0; color: #784212; }
</style>
