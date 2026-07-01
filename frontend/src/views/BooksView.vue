<template>
  <div>
    <div class="page-head">
      <span class="accent-bar"></span><h2>書籍列表</h2>
    </div>
    <p v-if="!loading && !error" class="page-subtitle">共 {{ books.length }} 本書籍</p>
    <p v-if="loading" class="loading">載入中...</p>
    <p v-else-if="error" class="msg-error">{{ error }}</p>

    <div v-else class="book-grid">
      <div v-for="book in books" :key="book.isbn" class="card book-card">
        <div class="book-header">
          <h3 class="book-title">{{ book.name }}</h3>
          <span :class="availabilityClass(book.availableCount)">
            {{ book.availableCount > 0 ? `可借 ${book.availableCount} 本` : '無庫存' }}
          </span>
        </div>
        <p class="book-author">作者：{{ book.author || '未知' }}</p>
        <p class="book-intro">{{ book.introduction || '暫無簡介' }}</p>
        <p class="book-isbn">ISBN：{{ book.isbn }}</p>

        <!-- 庫存明細展開 -->
        <button class="btn btn-primary btn-inventory-toggle" @click="toggleInventory(book.isbn)">
          {{ expanded[book.isbn] ? '收起庫存' : '查看庫存' }}
        </button>

        <div v-if="expanded[book.isbn]" class="inventory-list">
          <p v-if="inventoryLoading[book.isbn]">載入庫存中...</p>
          <table v-else class="inv-table">
            <thead>
              <tr><th>庫存 ID</th><th>入庫時間</th><th>狀態</th><th>操作</th></tr>
            </thead>
            <tbody>
              <tr v-for="inv in inventories[book.isbn]" :key="inv.inventoryId">
                <td>{{ inv.inventoryId }}</td>
                <td>{{ formatDate(inv.storeTime) }}</td>
                <td>
                  <span :class="statusClass(inv.status)" class="tag">{{ inv.status }}</span>
                </td>
                <td>
                  <button
                    v-if="inv.status === '在庫' && authStore.isLoggedIn"
                    class="btn btn-success btn-sm"
                    @click="handleBorrow(inv.inventoryId, book.name)"
                    :disabled="borrowing[inv.inventoryId]"
                  >
                    {{ borrowing[inv.inventoryId] ? '借閱中...' : '借閱' }}
                  </button>
                  <span v-else-if="!authStore.isLoggedIn && inv.status === '在庫'" class="hint">
                    請先登入
                  </span>
                </td>
              </tr>
            </tbody>
          </table>
          <p v-if="borrowMsg[book.isbn]" :class="borrowMsg[book.isbn].ok ? 'msg-success' : 'msg-error'">
            {{ borrowMsg[book.isbn].text }}
          </p>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { listBooks, listInventory, borrowBook } from '../api'
import { useAuthStore } from '../store/authStore'

const authStore = useAuthStore()
const books     = ref([])
const loading   = ref(true)
const error     = ref('')
const expanded          = reactive({})
const inventories       = reactive({})
const inventoryLoading  = reactive({})
const borrowing         = reactive({})
const borrowMsg         = reactive({})

onMounted(async () => {
  try {
    const res = await listBooks()
    books.value = res.data || []
  } catch {
    error.value = '無法載入書籍清單'
  } finally {
    loading.value = false
  }
})

async function toggleInventory(isbn) {
  expanded[isbn] = !expanded[isbn]
  if (expanded[isbn] && !inventories[isbn]) {
    inventoryLoading[isbn] = true
    try {
      const res = await listInventory(isbn)
      inventories[isbn] = res.data || []
    } catch {
      inventories[isbn] = []
    } finally {
      inventoryLoading[isbn] = false
    }
  }
}

async function handleBorrow(inventoryId, bookName) {
  borrowing[inventoryId] = true
  const isbn = Object.keys(inventories).find(k =>
    inventories[k]?.some(i => i.inventoryId === inventoryId)
  )
  try {
    await borrowBook(inventoryId)
    borrowMsg[isbn] = { ok: true, text: `《${bookName}》借閱成功！` }
    // 刷新庫存
    const res = await listInventory(isbn)
    inventories[isbn] = res.data || []
  } catch (err) {
    borrowMsg[isbn] = { ok: false, text: err?.message || '借閱失敗' }
  } finally {
    borrowing[inventoryId] = false
  }
}

function availabilityClass(count) {
  return ['tag', count > 0 ? 'tag-available' : 'tag-unavailable']
}

function statusClass(status) {
  if (status === '在庫')   return 'tag-available'
  if (status === '出借中') return 'tag-unavailable'
  return 'tag-other'
}

function formatDate(dt) {
  if (!dt) return '-'
  return new Date(dt).toLocaleDateString('zh-TW')
}
</script>

<style scoped>
.loading { color: var(--text-3); }
.book-grid { display: grid; grid-template-columns: repeat(auto-fill, minmax(260px, 1fr)); gap: 16px; }
.book-card { display: flex; flex-direction: column; gap: 0.5rem; }
.book-card:hover {
  border-color: var(--card-border-hover);
  box-shadow: 0 6px 18px rgba(0,161,155,.10);
  transform: translateY(-2px);
}
.book-header { display: flex; justify-content: space-between; align-items: flex-start; gap: 0.5rem; }
.book-title { font-size: 1.05rem; font-weight: 600; color: var(--text-1); flex: 1; }
.book-author { font-size: 0.85rem; color: var(--text-2); }
.book-intro { font-size: 0.85rem; color: var(--text-2); line-height: 1.5; display: -webkit-box; -webkit-line-clamp: 2; -webkit-box-orient: vertical; overflow: hidden; }
.book-isbn { font-size: 0.75rem; color: var(--text-3); font-family: monospace; }
.btn-inventory-toggle { width: 100%; padding: 9px 0; }
.btn-sm { padding: 0.3rem 0.7rem; font-size: 0.85rem; }
.inventory-list { margin-top: 0.8rem; }
.inv-table { width: 100%; border-collapse: collapse; font-size: 0.85rem; }
.inv-table th, .inv-table td { border: 1px solid var(--card-border); padding: 0.4rem 0.5rem; text-align: left; }
.inv-table th { background: var(--brand-tint); color: var(--brand-deep); }
.hint { font-size: 0.8rem; color: var(--text-3); }
</style>
