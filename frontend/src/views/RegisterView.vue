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
