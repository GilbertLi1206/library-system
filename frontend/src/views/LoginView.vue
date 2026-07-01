<template>
  <div class="auth-page">
    <div class="card auth-card">
      <h2>登入</h2>
      <form @submit.prevent="handleLogin">
        <div class="form-group">
          <label>手機號碼</label>
          <input v-model="form.phoneNumber" type="tel" placeholder="09xxxxxxxx" required />
        </div>
        <div class="form-group">
          <label>密碼</label>
          <input v-model="form.password" type="password" placeholder="請輸入密碼" required />
        </div>
        <button type="submit" class="btn btn-primary" :disabled="loading">
          {{ loading ? '登入中...' : '登入' }}
        </button>
        <p v-if="errorMsg" class="msg-error">{{ errorMsg }}</p>
      </form>
      <p class="alt-link">尚未有帳號？ <router-link to="/register">立即註冊</router-link></p>
    </div>
  </div>
</template>

<script setup>
import { reactive, ref } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { login } from '../api'
import { useAuthStore } from '../store/authStore'

const router    = useRouter()
const route     = useRoute()
const authStore = useAuthStore()
const loading   = ref(false)
const errorMsg  = ref('')

const form = reactive({ phoneNumber: '', password: '' })

async function handleLogin() {
  errorMsg.value = ''
  loading.value  = true
  try {
    const res = await login(form)
    authStore.setAuth(res.data)
    const redirect = route.query.redirect || '/books'
    router.push(redirect)
  } catch (err) {
    errorMsg.value = err?.message || '登入失敗，請確認手機號碼與密碼'
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
.auth-page { display: flex; justify-content: center; padding-top: 3rem; }
.auth-card { width: 100%; max-width: 420px; }
h2 { margin-bottom: 1.5rem; color: #1a3a6c; }
.form-group { margin-bottom: 1rem; }
.form-group label { display: block; margin-bottom: 0.3rem; font-size: 0.9rem; color: #555; }
.form-group input {
  width: 100%; padding: 0.6rem; border: 1px solid #ccc;
  border-radius: 4px; font-size: 1rem;
}
.btn { width: 100%; margin-top: 0.5rem; padding: 0.7rem; }
.alt-link { margin-top: 1rem; text-align: center; font-size: 0.9rem; }
.alt-link a { color: #1a3a6c; }
</style>
