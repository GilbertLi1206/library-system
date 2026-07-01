<template>
  <div id="app-root">
    <header class="navbar">
      <span class="brand">
        <span class="brand-logo">
          <svg viewBox="0 0 24 24" width="20" height="20" fill="none" stroke="currentColor"
               stroke-width="1.8" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true">
            <path d="M3 5.5A1.5 1.5 0 0 1 4.5 4H9a2 2 0 0 1 2 2v13a1.2 1.2 0 0 0-1.2-1H4.5A1.5 1.5 0 0 1 3 16.5z"/>
            <path d="M21 5.5A1.5 1.5 0 0 0 19.5 4H15a2 2 0 0 0-2 2v13a1.2 1.2 0 0 1 1.2-1h5.3A1.5 1.5 0 0 0 21 16.5z"/>
          </svg>
        </span>
        <span class="brand-name">玉山圖書借閱系統</span>
      </span>
      <div class="nav-links">
        <router-link to="/books" class="nav-link">書籍列表</router-link>
        <template v-if="authStore.isLoggedIn">
          <router-link to="/records" class="nav-link">我的借閱</router-link>
          <span class="nav-divider"></span>
          <span class="user-chip">
            <span class="avatar">{{ userInitial }}</span>
            <span class="user-name">{{ authStore.userName }}</span>
          </span>
          <button @click="handleLogout" class="btn-ghost">登出</button>
        </template>
        <template v-else>
          <router-link to="/login" class="nav-link">登入</router-link>
          <router-link to="/register" class="nav-link">註冊</router-link>
        </template>
      </div>
    </header>

    <main class="main-content">
      <router-view />
    </main>
  </div>
</template>

<script setup>
import { computed } from 'vue'
import { useAuthStore } from './store/authStore'
import { useRouter } from 'vue-router'

const authStore = useAuthStore()
const router    = useRouter()

const userInitial = computed(() => authStore.userName?.charAt(0)?.toUpperCase() || '')

function handleLogout() {
  authStore.logout()
  router.push('/login')
}
</script>

<style>
:root {
  /* 品牌主色 */
  --brand:        #00a19b;
  --brand-hover:  #00847f;
  --brand-deep:   #00655f;
  --brand-tint:   #e0f4f2;

  /* 中性色 */
  --page-bg:      #f4f7f8;
  --card-bg:      #ffffff;
  --card-border:  #e8edee;
  --card-border-hover: #bce6e1;
  --text-1:       #16292e;
  --text-2:       #5a6b71;
  --text-3:       #93a2a8;

  /* 形狀 */
  --radius-card:   12px;
  --radius-ctrl:   9px;
  --radius-pill:   999px;
}

* { box-sizing: border-box; margin: 0; padding: 0; }
body {
  background: var(--page-bg);
  color: var(--text-1);
  font-family: -apple-system, BlinkMacSystemFont, "Segoe UI", "Noto Sans TC",
               "PingFang TC", "Microsoft JhengHei", Roboto, sans-serif;
  line-height: 1.6;
}

.navbar {
  display: flex; justify-content: space-between; align-items: center;
  background: var(--brand); color: #fff; padding: 0.8rem 2rem;
}
.brand { display: flex; align-items: center; gap: 0.6rem; font-size: 1.1rem; font-weight: 600; }
.brand-logo {
  display: flex; align-items: center; justify-content: center;
  width: 34px; height: 34px; border-radius: 9px;
  background: rgba(255,255,255,.16); color: #fff;
}
.nav-links { display: flex; align-items: center; gap: 0.3rem; }
.nav-link {
  color: rgba(255,255,255,.82); text-decoration: none;
  padding: 0.4rem 0.9rem; border-radius: var(--radius-pill);
  font-weight: 500; transition: .16s ease;
}
.nav-link:hover { color: #fff; background: rgba(255,255,255,.10); }
.nav-link.router-link-active { color: #fff; background: rgba(255,255,255,.18); }
.nav-divider { width: 1px; height: 20px; background: rgba(255,255,255,.22); margin: 0 0.6rem; }
.user-chip { display: flex; align-items: center; gap: 0.5rem; margin-right: 0.4rem; }
.avatar {
  display: flex; align-items: center; justify-content: center;
  width: 28px; height: 28px; border-radius: 50%;
  background: rgba(255,255,255,.2); color: #fff; font-size: 0.8rem; font-weight: 600;
}
.user-name { color: #fff; font-weight: 500; }
.btn-ghost {
  background: transparent; border: 1px solid rgba(255,255,255,.4); color: #fff;
  border-radius: 8px; padding: 6px 13px; font-size: 0.9rem; cursor: pointer;
  transition: .16s ease;
}
.btn-ghost:hover { background: rgba(255,255,255,.14); }

.main-content { max-width: 1100px; margin: 2rem auto; padding: 0 1rem; }

/* 頁面標題 */
.page-head { display: flex; align-items: center; gap: 0.6rem; margin-bottom: 0.4rem; }
.accent-bar { width: 4px; height: 20px; background: var(--brand); border-radius: 2px; flex-shrink: 0; }
.page-head h1, .page-head h2 { font-size: 20px; font-weight: 600; color: var(--text-1); }
.page-subtitle { color: var(--text-3); font-size: 0.85rem; margin-bottom: 1.2rem; }

/* 共用卡片 */
.card {
  background: var(--card-bg); border: .5px solid var(--card-border);
  border-radius: var(--radius-card); padding: 1.5rem;
  box-shadow: 0 2px 8px rgba(0,0,0,0.04); margin-bottom: 1rem;
  transition: border-color .16s ease, box-shadow .16s ease, transform .16s ease;
}
.btn {
  padding: 0.55rem 1.2rem; border: none; border-radius: var(--radius-ctrl);
  cursor: pointer; font-size: 0.9rem; font-weight: 500; transition: .16s ease;
}
.btn-primary { background: var(--brand); color: #fff; }
.btn-primary:hover { background: var(--brand-hover); }
.btn-primary:disabled { background: var(--text-3); cursor: not-allowed; }
.btn-outline { background: transparent; border: 1px solid var(--brand); color: var(--brand); }
.btn-outline:hover { background: var(--brand); color: #fff; }
.btn-outline:disabled { border-color: var(--text-3); color: var(--text-3); cursor: not-allowed; }
.btn-success { background: var(--brand); color: #fff; }
.btn-success:hover { background: var(--brand-hover); }
.msg-error   { color: #c0392b; margin-top: 0.5rem; font-size: 0.85rem; }
.msg-success { color: var(--brand-deep); margin-top: 0.5rem; font-size: 0.85rem; }
.tag {
  display: inline-block; padding: 0.25rem 0.7rem;
  border-radius: var(--radius-pill); font-size: 0.78rem; font-weight: 600;
}
.tag-available   { background: var(--brand-tint); color: var(--brand-deep); }
.tag-unavailable { background: #eef1f2; color: #8b979c; }
.tag-other       { background: #fdebd0; color: #784212; }
</style>
