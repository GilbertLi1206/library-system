# 玉山銀行 線上圖書借閱系統

## 專案簡介

一個具備完整借還書功能的線上圖書館系統。使用者以手機號碼註冊/登入，登入後可瀏覽書籍、借書與還書；所有資料庫存取透過 Stored Procedure 完成，借還書操作以資料庫 Transaction 確保一致性。

## 環境需求

| 工具 | 版本 |
|------|------|
| Java | 17 (LTS) |
| Maven | 3.9.x（或使用附帶的 `mvnw`）|
| MySQL | 8.0 |
| Node.js | 18.x 以上 |
| npm | 9.x 以上 |

## 資料庫建置步驟

```bash
# 1. 登入 MySQL
mysql -u root -p

# 2. 依序執行 DB/ 下的三個 SQL 檔案
source /path/to/library-system/DB/01_schema.sql
source /path/to/library-system/DB/02_stored_procedures.sql
source /path/to/library-system/DB/03_seed_data.sql
```

## 後端啟動

```bash
cd library-system/backend

# 複製設定範本並填入 DB 帳密
cp src/main/resources/application-example.yml src/main/resources/application.yml
# 編輯 application.yml，設定 DB_USERNAME / DB_PASSWORD

# 方式一：使用環境變數（推薦）
DB_USERNAME=root DB_PASSWORD=your_pw JWT_SECRET=your_secret ./mvnw spring-boot:run

# 方式二：直接修改 application.yml 後執行
./mvnw spring-boot:run
```

後端預設埠號：**8080**

## 前端啟動

```bash
cd library-system/frontend
npm install
npm run dev
```

前端預設埠號：**5173**（開發模式，/api 請求自動代理至 8080）

## API 列表

| 方法 | 路徑 | 需登入 | 說明 |
|------|------|--------|------|
| POST | `/api/auth/register` | 否 | 以手機號碼、密碼、姓名註冊 |
| POST | `/api/auth/login` | 否 | 登入，回傳 JWT |
| GET  | `/api/books` | 否 | 書籍清單（含可借閱數）|
| GET  | `/api/books/{isbn}/inventory` | 否 | 某書庫存明細 |
| POST | `/api/borrow` | ✅ | 借書（body: `{ inventoryId }`）|
| POST | `/api/return` | ✅ | 還書（body: `{ inventoryId }`）|
| GET  | `/api/records` | ✅ | 當前使用者借閱紀錄 |

### 統一回應格式

```json
{
  "code": 0,
  "message": "成功",
  "data": { ... }
}
```

`code === 0` 為成功，其他為錯誤。受保護端點需帶標頭：`Authorization: Bearer <JWT>`

## 預設埠號

| 服務 | 埠號 |
|------|------|
| 後端 Spring Boot | 8080 |
| 前端 Vite Dev Server | 5173 |
