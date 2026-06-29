<template>
  <div>
    <h2 class="page-title">我的借閱紀錄</h2>
    <p v-if="loading" class="loading">載入中...</p>
    <p v-else-if="error" class="msg-error">{{ error }}</p>
    <p v-else-if="records.length === 0" class="empty">目前沒有借閱紀錄。</p>

    <div v-else class="records-list">
      <div v-for="rec in records" :key="rec.recordId" class="card record-card">
        <div class="record-header">
          <h3 class="book-name">{{ rec.bookName }}</h3>
          <span class="tag" :class="rec.isReturned ? 'tag-available' : 'tag-unavailable'">
            {{ rec.isReturned ? '已歸還' : '借閱中' }}
          </span>
        </div>
        <p class="meta">作者：{{ rec.author || '未知' }} ｜ ISBN：{{ rec.isbn }}</p>
        <p class="meta">庫存 ID：{{ rec.inventoryId }}</p>
        <p class="meta">借出時間：{{ formatDate(rec.borrowingTime) }}</p>
        <p class="meta">歸還時間：{{ rec.returnTime ? formatDate(rec.returnTime) : '—' }}</p>

        <!-- 還書按鈕：僅未歸還的書才顯示 -->
        <button
          v-if="!rec.isReturned"
          class="btn btn-danger btn-sm"
          @click="handleReturn(rec.inventoryId, rec.recordId)"
          :disabled="returning[rec.recordId]"
        >
          {{ returning[rec.recordId] ? '歸還中...' : '還書' }}
        </button>
        <p v-if="returnMsg[rec.recordId]" :class="returnMsg[rec.recordId].ok ? 'msg-success' : 'msg-error'">
          {{ returnMsg[rec.recordId].text }}
        </p>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { getRecords, returnBook } from '../api'

const records  = ref([])
const loading  = ref(true)
const error    = ref('')
const returning  = reactive({})
const returnMsg  = reactive({})

onMounted(loadRecords)

async function loadRecords() {
  loading.value = true
  try {
    const res = await getRecords()
    records.value = res.data || []
  } catch {
    error.value = '無法載入借閱紀錄'
  } finally {
    loading.value = false
  }
}

async function handleReturn(inventoryId, recordId) {
  returning[recordId] = true
  try {
    await returnBook(inventoryId)
    returnMsg[recordId] = { ok: true, text: '還書成功！' }
    // 重新載入紀錄以更新狀態
    await loadRecords()
  } catch (err) {
    returnMsg[recordId] = { ok: false, text: err?.message || '還書失敗' }
  } finally {
    returning[recordId] = false
  }
}

function formatDate(dt) {
  if (!dt) return '—'
  return new Date(dt).toLocaleString('zh-TW', {
    year: 'numeric', month: '2-digit', day: '2-digit',
    hour: '2-digit', minute: '2-digit'
  })
}
</script>

<style scoped>
.page-title { color: #1a3a6c; margin-bottom: 1.5rem; }
.loading, .empty { color: #888; }
.records-list { display: flex; flex-direction: column; gap: 1rem; }
.record-card { display: flex; flex-direction: column; gap: 0.4rem; }
.record-header { display: flex; justify-content: space-between; align-items: center; }
.book-name { font-size: 1.05rem; color: #1a3a6c; }
.meta { font-size: 0.85rem; color: #666; }
.btn-sm { margin-top: 0.3rem; padding: 0.3rem 0.8rem; font-size: 0.85rem; width: fit-content; }
</style>
