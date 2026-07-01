<template>
  <div class="auth-page">
    <div class="card auth-card">
      <h2>建立帳號</h2>
      <form @submit.prevent="handleRegister">
        <div class="form-group">
          <label>手機號碼</label>
          <input v-model="form.phoneNumber" type="tel" placeholder="09xxxxxxxx" required />
        </div>
        <div class="form-group">
          <label>使用者名稱</label>
          <input v-model="form.userName" type="text" placeholder="請輸入姓名" required />
        </div>
        <div class="form-group">
          <label>密碼（至少 8 碼）</label>
          <input v-model="form.password" type="password" placeholder="至少 8 個字元" required />
        </div>
        <button type="submit" class="btn btn-primary" :disabled="loading">
          {{ loading ? '處理中...' : '註冊' }}
        </button>
        <p v-if="errorMsg" class="msg-error">{{ errorMsg }}</p>
        <p v-if="successMsg" class="msg-success">{{ successMsg }}</p>
      </form>
      <p class="alt-link">已有帳號？ <router-link to="/login">前往登入</router-link></p>
    </div>
  </div>
</template>

<script setup>
import { reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { register } from '../api'

const router     = useRouter()
const loading    = ref(false)
const errorMsg   = ref('')
const successMsg = ref('')

const form = reactive({ phoneNumber: '', userName: '', password: '' })

async function handleRegister() {
  errorMsg.value   = ''
  successMsg.value = ''
  loading.value    = true
  try {
    await register(form)
    successMsg.value = '註冊成功！即將跳轉至登入頁面...'
    setTimeout(() => router.push('/login'), 1500)
  } catch (err) {
    errorMsg.value = err?.message || '註冊失敗，請稍後再試'
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
.auth-page { display: flex; justify-content: center; padding-top: 3rem; }
.auth-card { width: 100%; max-width: 420px; }
h2 { margin-bottom: 1.5rem; color: var(--text-1); font-weight: 600; font-size: 1.3rem; }
.form-group { margin-bottom: 1rem; }
.form-group label { display: block; margin-bottom: 0.3rem; font-size: 0.9rem; color: var(--text-2); }
.form-group input {
  width: 100%; padding: 0.6rem 0.7rem; border: 1px solid var(--card-border);
  border-radius: var(--radius-ctrl); font-size: 1rem; transition: .16s ease;
}
.form-group input:focus {
  outline: none; border-color: var(--brand);
  box-shadow: 0 0 0 3px rgba(0,161,155,.15);
}
.btn { width: 100%; margin-top: 0.5rem; padding: 0.7rem; }
.alt-link { margin-top: 1rem; text-align: center; font-size: 0.9rem; color: var(--text-2); }
.alt-link a { color: var(--brand); }
</style>
