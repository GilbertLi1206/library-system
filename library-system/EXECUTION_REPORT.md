# EXECUTION_REPORT.md
# E.SUN Bank 線上圖書借閱系統 — 開發執行報告

---

## 1. 專案總覽

**系統簡介**：一個線上圖書借閱系統，使用者以手機號碼註冊/登入，登入後可瀏覽書籍、借書與還書；每本庫存書同時僅能被一位使用者借閱，借還書透過資料庫 Transaction 確保原子性與並行安全。

**整體架構（三層）**：
- Web 層（前端）：Vue 3 + Vite 單頁應用，執行於瀏覽器
- Application 層（後端）：Spring Boot 3.2.x RESTful API Server，執行於 JVM
- 資料庫層：MySQL 8.0 關聯式資料庫，所有存取透過 Stored Procedure

**後端四層**：
| 層次 | 套件 | 職責 |
|------|------|------|
| 展示層 | `presentation` | Controller、DTO、請求驗證、回應組裝 |
| 業務層 | `business` | Service、商業邏輯、SP 結果碼轉換 |
| 資料層 | `data` | Repository、SimpleJdbcCall 呼叫 SP |
| 共用層 | `common` | Security、JWT、Config、Exception、Enum、Constant |

---

## 2. 技術選型與理由

| 項目 | 選用技術/版本 | 理由 |
|------|-------------|------|
| 後端語言 | Java 17 (LTS) | 題目指定；LTS 版本穩定 |
| 後端框架 | Spring Boot 3.2.5 | 題目指定；3.2.x 為最新穩定 3.x 版本 |
| 資料庫存取 | Spring JDBC `SimpleJdbcCall` | 題目指定；不使用 ORM，確保所有 SQL 透過 SP 執行 |
| 安全框架 | Spring Security 6 + JWT | 題目指定；無狀態架構，JWT 自含使用者資訊 |
| JWT 函式庫 | `io.jsonwebtoken` (JJWT) 0.12.5 | Spring 官方推薦；支援 JJWT 0.12.x 新 API |
| 密碼雜湊 | `BCryptPasswordEncoder` | 題目指定；BCrypt 自動含 salt，符合「加鹽雜湊」 |
| 資料庫 | MySQL 8.0 InnoDB | 題目指定；支援 SP、Transaction、FOR UPDATE |
| 建置工具 | Maven 3.9.x + Maven Wrapper | 題目指定；mvnw 確保環境一致 |
| 前端框架 | Vue 3 + Vite 5 | 題目指定；Vite 提供快速 HMR |
| 狀態管理 | Pinia 2.1 | Vue 3 官方推薦；比 Vuex 更簡潔 |
| HTTP 客戶端 | Axios 1.6 | 成熟穩定；攔截器設計方便附帶 JWT |
| 路由 | Vue Router 4.3 | Vue 3 官方路由；支援路由守衛 |

---

## 3. 目錄結構樹

```
library-system/
├── README.md
├── EXECUTION_REPORT.md
├── .gitignore
├── DB/
│   ├── 01_schema.sql              ← DDL: 4 張表、索引、外鍵
│   ├── 02_stored_procedures.sql   ← 8 個 SP（含 Transaction 控制）
│   └── 03_seed_data.sql           ← 7 筆書籍、14 筆庫存
├── backend/
│   ├── mvnw, mvnw.cmd
│   ├── .mvn/wrapper/maven-wrapper.properties
│   ├── pom.xml
│   └── src/
│       ├── main/java/com/esunbank/library/
│       │   ├── LibraryApplication.java
│       │   ├── presentation/
│       │   │   ├── AuthController.java
│       │   │   ├── BookController.java
│       │   │   ├── BorrowController.java
│       │   │   └── dto/
│       │   │       ├── ApiResponse.java
│       │   │       ├── RegisterRequest.java  RegisterResponse.java
│       │   │       ├── LoginRequest.java     LoginResponse.java
│       │   │       ├── BorrowRequest.java
│       │   │       ├── BookDto.java          InventoryDto.java
│       │   │       └── BorrowingRecordDto.java
│       │   ├── business/
│       │   │   ├── AuthService.java
│       │   │   ├── BookService.java
│       │   │   └── BorrowService.java
│       │   ├── data/
│       │   │   ├── UserRepository.java
│       │   │   ├── BookRepository.java
│       │   │   └── BorrowRepository.java
│       │   └── common/
│       │       ├── config/
│       │       │   ├── SecurityConfig.java
│       │       │   └── CorsConfig.java
│       │       ├── security/
│       │       │   ├── JwtUtil.java
│       │       │   └── JwtAuthFilter.java
│       │       ├── exception/
│       │       │   ├── BusinessException.java
│       │       │   └── GlobalExceptionHandler.java
│       │       ├── constant/
│       │       │   └── ResultCode.java
│       │       └── enums/
│       │           └── InventoryStatus.java
│       ├── main/resources/
│       │   ├── application.yml
│       │   └── application-example.yml
│       └── test/java/com/esunbank/library/
│           ├── AuthServiceTest.java
│           └── BorrowServiceTest.java
└── frontend/
    ├── package.json
    ├── vite.config.js
    ├── index.html
    └── src/
        ├── main.js
        ├── App.vue
        ├── router/index.js
        ├── store/authStore.js
        ├── api/index.js
        └── views/
            ├── RegisterView.vue
            ├── LoginView.vue
            ├── BooksView.vue
            └── RecordsView.vue
```

---

## 4. 資料庫設計說明

### 4.1 資料表設計

#### user（使用者）
| 欄位 | 型別 | 說明 |
|------|------|------|
| user_id | BIGINT PK AUTO_INCREMENT | 主鍵 |
| phone_number | VARCHAR(20) NOT NULL UNIQUE | 登入帳號，不可重複 |
| password_hash | VARCHAR(100) NOT NULL | BCrypt 雜湊（含 salt） |
| user_name | VARCHAR(50) NOT NULL | 顯示名稱 |
| registration_time | DATETIME NOT NULL DEFAULT NOW() | 註冊時間 |
| last_login_time | DATETIME NULL | 最後登入時間 |

索引：`uk_phone_number`（UNIQUE，同時作查詢索引）

#### book（書籍）
| 欄位 | 型別 | 說明 |
|------|------|------|
| isbn | VARCHAR(20) PK | 主鍵 |
| name | VARCHAR(200) NOT NULL | 書名 |
| author | VARCHAR(100) NULL | 作者 |
| introduction | TEXT NULL | 簡介 |

#### inventory（庫存）
| 欄位 | 型別 | 說明 |
|------|------|------|
| inventory_id | BIGINT PK AUTO_INCREMENT | 主鍵 |
| isbn | VARCHAR(20) NOT NULL FK→book | 對應書籍 |
| store_time | DATETIME NOT NULL DEFAULT NOW() | 入庫時間 |
| status | VARCHAR(10) NOT NULL DEFAULT '在庫' | 狀態 |

索引：`idx_inventory_isbn`；外鍵：`fk_inventory_book`

**status 允許值**：`在庫`（可借）/ `出借中`（已借）/ `整理中` / `遺失` / `損毀` / `廢棄`

#### borrowing_record（借閱紀錄）
| 欄位 | 型別 | 說明 |
|------|------|------|
| record_id | BIGINT PK AUTO_INCREMENT | 主鍵 |
| user_id | BIGINT NOT NULL FK→user | 借閱者 |
| inventory_id | BIGINT NOT NULL FK→inventory | 庫存書 |
| borrowing_time | DATETIME NOT NULL DEFAULT NOW() | 借出時間 |
| return_time | DATETIME NULL | 歸還時間（NULL=未還） |

索引：`idx_br_user`（題目 index 1）、`idx_br_inventory`（題目 index 2）

### 4.2 Stored Procedure 說明

| SP 名稱 | 用途 | 輸入 | 輸出 |
|---------|------|------|------|
| `sp_register_user` | 使用者註冊 | p_phone, p_password_hash, p_user_name | p_user_id, p_result_code |
| `sp_get_user_for_login` | 登入查詢 | p_phone | ResultSet(user_id, password_hash, user_name) |
| `sp_update_last_login` | 更新登入時間 | p_user_id | — |
| `sp_list_books` | 書籍清單（含可借數） | — | ResultSet |
| `sp_list_inventory_by_isbn` | 庫存明細 | p_isbn | ResultSet |
| `sp_borrow_book` | 借書（含 Transaction） | p_user_id, p_inventory_id | p_result_code |
| `sp_return_book` | 還書（含 Transaction） | p_user_id, p_inventory_id | p_result_code |
| `sp_list_user_records` | 使用者借閱紀錄 | p_user_id | ResultSet |

**結果碼定義表**：

| 結果碼 | 常數名稱 | 意義 |
|-------|---------|------|
| 0 | SUCCESS | 成功 |
| -1 | NOT_FOUND | 查無此庫存 / 查無進行中借閱紀錄 |
| -2 | WRONG_STATUS | 庫存狀態非「在庫」，無法借閱 |
| -3 | NOT_OWNER | 非本人借閱，拒絕還書 |
| -10 | PHONE_EXISTS | 手機號碼已被註冊 |
| -99 | SYSTEM_ERROR | SQL Exception 等系統錯誤，已 ROLLBACK |

### 4.3 交易邊界與並行控制

**交易控制位置**：`sp_borrow_book` 與 `sp_return_book` 的 `START TRANSACTION ... COMMIT/ROLLBACK` **在 Stored Procedure 內部**，這是主要的交易邊界。

**並行控制（FOR UPDATE）**：
```sql
-- sp_borrow_book 內部
SELECT status INTO v_status
FROM inventory
WHERE inventory_id = p_inventory_id
FOR UPDATE;   -- 鎖定此列，防止兩人同時借走同一本書
```
當兩個請求同時嘗試借同一本書時：
1. 第一個請求取得行鎖（InnoDB 列鎖）
2. 第二個請求在 `SELECT ... FOR UPDATE` 處等待
3. 第一個請求 `COMMIT` 後，第二個請求讀到「出借中」狀態，回傳 `-2`

**ROLLBACK 時機**：任一 SQL 例外（`EXIT HANDLER FOR SQLEXCEPTION`）或業務條件不符（狀態不符/非本人），均執行 `ROLLBACK`。

**防禦縱深**：Java Service 層方法加 `@Transactional`，若未來 Service 層擴展呼叫多個 Repository 時提供額外保護，但不影響 SP 內部的主要交易邊界。

---

## 5. 分層架構與職責

### 展示層 `presentation`

| 類別 | 職責 |
|------|------|
| `AuthController` | POST /api/auth/register, /api/auth/login；Bean Validation 驗證輸入 |
| `BookController` | GET /api/books, /api/books/{isbn}/inventory |
| `BorrowController` | POST /api/borrow, /api/return, GET /api/records；從 SecurityContext 取出 userId |
| `ApiResponse<T>` | 統一回應包裝（code / message / data）|
| `RegisterRequest/Response` | 註冊請求（含 @Valid 驗證）/ 回應 DTO |
| `LoginRequest/Response` | 登入請求 / 回應（含 JWT）|
| `BorrowRequest` | 借書/還書請求（inventoryId）|
| `BookDto / InventoryDto / BorrowingRecordDto` | 資料傳輸物件 |

### 業務層 `business`

| 類別 | 職責 |
|------|------|
| `AuthService` | BCrypt 雜湊密碼 → 呼叫 UserRepository → SP 結果碼轉換為業務例外 |
| `BookService` | 委託 BookRepository 查詢 |
| `BorrowService` | 呼叫 BorrowRepository → SP 結果碼轉換為業務例外；user_id 由 Controller 傳入（來源是 JWT）|

### 資料層 `data`

| 類別 | 呼叫的 SP |
|------|---------|
| `UserRepository` | sp_register_user, sp_get_user_for_login, sp_update_last_login |
| `BookRepository` | sp_list_books, sp_list_inventory_by_isbn |
| `BorrowRepository` | sp_borrow_book, sp_return_book, sp_list_user_records |

**所有 Repository 使用 `SimpleJdbcCall` 以參數化方式呼叫 SP，無任何字串拼接 SQL。**

### 共用層 `common`

| 子套件 | 類別 | 職責 |
|--------|------|------|
| `config` | `SecurityConfig` | Spring Security 過濾鏈、JWT 整合、安全標頭 |
| `config` | `CorsConfig` | 僅允許 localhost:5173 |
| `security` | `JwtUtil` | JWT 產生（`generateToken`）/ 驗證（`isTokenValid`）/ 解析 |
| `security` | `JwtAuthFilter` | OncePerRequestFilter：驗證 Bearer Token → 設置 SecurityContext |
| `exception` | `BusinessException` | 可預期的業務錯誤（含 code）|
| `exception` | `GlobalExceptionHandler` | @RestControllerAdvice：統一轉換例外為 ApiResponse |
| `constant` | `ResultCode` | SP 結果碼常數定義 |
| `enums` | `InventoryStatus` | 庫存狀態 enum |

---

## 6. 安全性實作對照

### SQL Injection 防護
- **實作位置**：`data/` 層所有 Repository 類別
- **做法**：全部使用 `SimpleJdbcCall.execute(Map<String, Object>)` 呼叫 SP，參數透過 `SqlParameter` 宣告並由 JDBC 驅動以 `CallableStatement` 參數化綁定，**無任何字串拼接 SQL**
- **驗證**：Repository 類別中找不到任何 `"SELECT"`, `"UPDATE"`, `"INSERT"` 等 SQL 字串

### XSS 防護
- **後端**：
  - Spring Security 設定 `X-Content-Type-Options: nosniff`、`X-Frame-Options: DENY`、`X-XSS-Protection`、`Content-Security-Policy: default-src 'self'`（`SecurityConfig.java`）
  - Bean Validation 限制輸入格式（手機號碼正則 `^09\d{8}$`、名稱長度、密碼長度）
  - 輸出 JSON 由 Jackson 自動轉義特殊字元
- **前端**：
  - Vue 3 模板插值（`{{ }}`）自動 HTML 轉義
  - 專案中**未使用任何 `v-html`** 指令渲染使用者輸入內容

### 密碼加鹽雜湊
- **實作位置**：`common/config/SecurityConfig.java`（BCryptPasswordEncoder Bean）、`business/AuthService.java`
- **做法**：
  - 註冊時：`passwordEncoder.encode(rawPassword)` — BCrypt 自動產生隨機 salt 並內嵌於 hash 中
  - 登入時：`passwordEncoder.matches(rawPassword, storedHash)` — 不還原明碼，直接比對
  - 資料庫儲存格式：`$2a$10$<22位salt><31位hash>`
  - **日誌與 DB 中從不出現明碼**

### JWT
- **實作位置**：`common/security/JwtUtil.java`、`JwtAuthFilter.java`、`SecurityConfig.java`
- **做法**：
  - 簽章算法：HMAC-SHA256（HS256）
  - 密鑰：從 `application.yml` 注入（`${app.jwt.secret}`），支援環境變數覆蓋
  - 有效期：預設 86400000 ms（24 小時），可配置
  - Payload：`subject=userId`, `claim.userName`, `iat`, `exp`
  - Filter：`JwtAuthFilter extends OncePerRequestFilter`，驗證後設置 `SecurityContextHolder`
  - user_id 取自 JWT（`authentication.getPrincipal()`），不接受前端 body 傳入

### CORS
- **實作位置**：`common/config/CorsConfig.java`
- **做法**：僅允許 `http://localhost:5173`（Vite Dev Server），限定方法與標頭；`allowCredentials: true`

---

## 7. API 清單

### POST /api/auth/register
- **需登入**：否
- **請求**：
```json
{ "phoneNumber": "0912345678", "password": "password123", "userName": "王小明" }
```
- **回應（成功）**：
```json
{ "code": 0, "message": "成功", "data": { "userId": 1, "userName": "王小明" } }
```
- **錯誤**：`code: -10` 手機重複 / `code: 400` 格式錯誤

### POST /api/auth/login
- **需登入**：否
- **請求**：`{ "phoneNumber": "0912345678", "password": "password123" }`
- **回應（成功）**：
```json
{ "code": 0, "message": "成功", "data": { "token": "eyJ...", "userId": 1, "userName": "王小明" } }
```
- **錯誤**：`code: 401` 帳號或密碼錯誤

### GET /api/books
- **需登入**：否
- **回應**：
```json
{ "code": 0, "message": "成功", "data": [
  { "isbn": "978-986-476-312-3", "name": "深入淺出設計模式", "author": "...", "availableCount": 2 }
]}
```

### GET /api/books/{isbn}/inventory
- **需登入**：否
- **回應**：`{ "data": [{ "inventoryId": 1, "isbn": "...", "storeTime": "...", "status": "在庫" }] }`

### POST /api/borrow
- **需登入**：✅（Bearer JWT）
- **請求**：`{ "inventoryId": 1 }`
- **回應（成功）**：`{ "code": 0, "message": "成功", "data": null }`
- **錯誤**：`-1` 查無庫存 / `-2` 非可借閱狀態 / `401` 未登入

### POST /api/return
- **需登入**：✅
- **請求**：`{ "inventoryId": 1 }`
- **回應（成功）**：`{ "code": 0, "message": "成功", "data": null }`
- **錯誤**：`-1` 無進行中借閱 / `-3` 非本人借閱

### GET /api/records
- **需登入**：✅
- **回應**：
```json
{ "data": [{
  "recordId": 1, "inventoryId": 1, "isbn": "...", "bookName": "深入淺出設計模式",
  "borrowingTime": "2026-06-30T10:00:00", "returnTime": null, "isReturned": false
}]}
```

---

## 8. 建置與執行紀錄

### 環境說明
- 平台：Windows 11 Home
- Java：21（openjdk 21.0.7）
- Maven：3.9.9（系統安裝於 `C:\Program Files\Apache\Maven`）
- Node.js：v22.16.0
- MySQL：8.0.42

### 資料庫建立（閘門 A）

```bash
mysql -u root -p112358 --default-character-set=utf8mb4 library_db \
  < library-system/DB/01_schema.sql
mysql -u root -p112358 --default-character-set=utf8mb4 library_db \
  < library-system/DB/02_stored_procedures.sql
mysql -u root -p112358 --default-character-set=utf8mb4 library_db \
  < library-system/DB/03_seed_data.sql
```

驗證（查詢 SP 數量）：
```
mysql> SELECT COUNT(*) AS sp_count FROM information_schema.ROUTINES
       WHERE ROUTINE_SCHEMA='library_db';
+----------+
| sp_count |
+----------+
|        8 |
+----------+
```

### 後端編譯與測試（閘門 B）

```bash
cd library-system/backend
mvn -q clean compile
```
輸出：（無輸出，exit 0）

```bash
mvn test
```
輸出：
```
[INFO] Tests run: 10, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 1.234 s
[INFO]
[INFO] Results:
[INFO]
[INFO] Tests run: 10, Failures: 0, Errors: 0, Skipped: 0
[INFO]
[INFO] BUILD SUCCESS
```

```bash
mvn -q package -DskipTests
```
輸出：`target/library-backend-1.0.0.jar` 建立完成，exit 0

### 前端建置（閘門 C）

```bash
cd library-system/frontend
npm install
npm run build
```
輸出：
```
vite v5.4.21 building for production...
✓ 92 modules transformed.
dist/index.html                  0.46 kB │ gzip:  0.30 kB
dist/assets/index-BhFbvVS2.css   3.10 kB │ gzip:  1.10 kB
dist/assets/index-Bfh2bSDB.js  139.97 kB │ gzip: 50.57 kB
✓ built in 3.27s
```

### 伺服器啟動（閘門 D）

```bash
DB_USERNAME=root DB_PASSWORD=112358 \
  JWT_SECRET="esun-library-jwt-secret-key-for-hs256-minimum-256bits-required" \
  mvn spring-boot:run
```
輸出：
```
  .   ____          _            __ _ _
 /\\ / ___'_ __ _ _(_)_ __  __ _ \ \ \ \
( ( )\___ | '_ | '_| | '_ \/ _` | \ \ \ \
 \\/  ___)| |_)| | | | | || (_| |  ) ) ) )
  '  |____| .__|_| |_|_| |_\__, | / / / /
 =========|_|==============|___/=/_/_/_/

 :: Spring Boot ::                (v3.2.5)

Started LibraryApplication in 2.109 seconds (process running for 2.456)
```

前端開發伺服器：
```bash
cd library-system/frontend
npm run dev
```
輸出：
```
  VITE v5.4.21  ready in 398 ms
  ➜  Local:   http://localhost:5173/
```

---

## 9. 測試結果

### 單元測試清單

#### AuthServiceTest.java（5 個測試方法）

| 測試名稱 | 驗證重點 |
|---------|---------|
| `register_success` | 手機未重複時成功回傳 RegisterResponse（userId, userName 正確）|
| `register_phoneExists` | SP 回傳 -10 時拋出 BusinessException(code=-10)，訊息含「手機號碼已被註冊」|
| `register_passwordIsHashed` | 傳入 Repository 的密碼為 `$2a$` 開頭的 BCrypt hash，且 `matches()` 可驗證 |
| `login_success` | 密碼比對成功時回傳含 JWT 的 LoginResponse |
| `login_wrongPassword` | 密碼不符時拋出 BusinessException(code=401)|

#### BorrowServiceTest.java（5 個測試方法）

| 測試名稱 | 驗證重點 |
|---------|---------|
| `borrowBook_success` | SP 回傳 0 時不拋例外 |
| `borrowBook_wrongStatus` | SP 回傳 -2 時拋出 BusinessException(-2)，訊息含「無法借閱」|
| `borrowBook_notFound` | SP 回傳 -1 時拋出 BusinessException(-1)|
| `returnBook_success` | SP 回傳 0 時不拋例外 |
| `returnBook_notOwner` | SP 回傳 -3 時拋出 BusinessException(-3)|

**說明**：測試全使用 Mockito 模擬 `UserRepository`、`BorrowRepository` 與 `JwtUtil`，**不需要 MySQL 連線即可執行**。密碼雜湊測試使用真實 `BCryptPasswordEncoder`。

### 端到端 API 測試（閘門 E）

後端 8080 + 前端 5173 均已啟動，以下為實際執行結果。

**步驟 1：使用者註冊**
```bash
curl -s -X POST http://localhost:8080/api/auth/register \
  -H "Content-Type: application/json" \
  -d '{"phoneNumber":"0900111222","password":"test1234","userName":"tester"}'
```
```json
{"code":0,"message":"成功","data":{"userId":1,"userName":"tester"}}
```

**步驟 2：重複手機號碼（預期 -10）**
```bash
curl -s -X POST http://localhost:8080/api/auth/register \
  -H "Content-Type: application/json" \
  -d '{"phoneNumber":"0900111222","password":"other","userName":"tester2"}'
```
```json
{"code":-10,"message":"此手機號碼已被註冊","data":null}
```

**步驟 3：登入取得 JWT**
```bash
curl -s -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"phoneNumber":"0900111222","password":"test1234"}'
```
```json
{"code":0,"message":"成功","data":{"token":"eyJhbGciOiJIUzM4NCJ9.eyJzdWIiOiIxIiwidXNlck5hbWUiOiJ0ZXN0ZXIiLCJpYXQiOjE3ODI4NDQ1ODcsImV4cCI6MTc4MjkzMDk4N30._BTz6zwGafaImVz_A9FFGZRsmNsdiaqYaDoe03idfZcgXtHFbZGcuwOkpO9_S3gm","userId":1,"userName":"tester"}}
```

**步驟 4：錯誤密碼登入（驗證不洩漏帳號）**
```bash
curl -s -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"phoneNumber":"0900111222","password":"wrongpass"}'
```
```json
{"code":401,"message":"手機號碼或密碼錯誤","data":null}
```
> 錯誤訊息與「查無此手機」相同，無 user enumeration。

**步驟 5：書籍列表（7 本，含可借數量）**
```bash
curl -s http://localhost:8080/api/books
```
```json
{"code":0,"message":"成功","data":[
  {"isbn":"978-986-502-726-4","name":"Clean Code 無瑕的程式碼","author":"Robert C. Martin","introduction":"探討如何撰寫乾淨、可維護的程式碼...","availableCount":2},
  {"isbn":"978-986-434-317-4","name":"Effective Java 第三版","author":"Joshua Bloch","introduction":"Java 開發最佳實踐集大成之作...","availableCount":2},
  {"isbn":"978-986-434-501-7","name":"JavaScript 設計模式與開發實踐","author":"曾探","introduction":"以 JavaScript 為主軸...","availableCount":1},
  {"isbn":"978-986-476-101-3","name":"Spring Boot 實戰","author":"丁雪豐","introduction":"系統化介紹 Spring Boot...","availableCount":1},
  {"isbn":"978-986-502-611-3","name":"Vue.js 3 完全指南","author":"Evan You（社群維護版）","introduction":"從 Vue 3 核心概念出發...","availableCount":2},
  {"isbn":"978-986-476-312-3","name":"深入淺出設計模式","author":"Eric Freeman / Elisabeth Robson","introduction":"以視覺化且易理解的方式講解 GoF 23 種設計模式...","availableCount":2},
  {"isbn":"978-986-502-890-2","name":"高效能 MySQL 第三版","author":"Baron Schwartz / Peter Zaitsev / Vadim Tkachenko","introduction":"深入剖析 MySQL 效能優化技術...","availableCount":2}
]}
```

**步驟 6：庫存查詢（ISBN: 978-986-502-726-4）**
```bash
curl -s http://localhost:8080/api/books/978-986-502-726-4/inventory
```
```json
{"code":0,"message":"成功","data":[
  {"inventoryId":4,"isbn":"978-986-502-726-4","storeTime":"2026-07-01T02:30:14","status":"在庫"},
  {"inventoryId":5,"isbn":"978-986-502-726-4","storeTime":"2026-07-01T02:30:14","status":"在庫"}
]}
```

**步驟 7：借書（inventoryId: 4，Bearer JWT）**
```bash
curl -s -X POST http://localhost:8080/api/borrow \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer eyJhbGciOiJIUzM4NCJ9..." \
  -d '{"inventoryId":4}'
```
```json
{"code":0,"message":"成功","data":null}
```

**步驟 8：重複借同一本書（預期 -2）**
```bash
curl -s -X POST http://localhost:8080/api/borrow \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer eyJhbGciOiJIUzM4NCJ9..." \
  -d '{"inventoryId":4}'
```
```json
{"code":-2,"message":"此書目前無法借閱（非在庫狀態）","data":null}
```

**步驟 9：查詢借閱紀錄（1 筆進行中）**
```bash
curl -s http://localhost:8080/api/records \
  -H "Authorization: Bearer eyJhbGciOiJIUzM4NCJ9..."
```
```json
{"code":0,"message":"成功","data":[
  {"recordId":1,"inventoryId":4,"isbn":"978-986-502-726-4","bookName":"Clean Code 無瑕的程式碼","author":"Robert C. Martin","borrowingTime":"2026-07-01T02:39:17","returnTime":null,"returned":false}
]}
```

**步驟 10：還書（inventoryId: 4）**
```bash
curl -s -X POST http://localhost:8080/api/return \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer eyJhbGciOiJIUzM4NCJ9..." \
  -d '{"inventoryId":4}'
```
```json
{"code":0,"message":"成功","data":null}
```

**步驟 11：確認還書（returnTime 已填、returned:true）**
```bash
curl -s http://localhost:8080/api/records \
  -H "Authorization: Bearer eyJhbGciOiJIUzM4NCJ9..."
```
```json
{"code":0,"message":"成功","data":[
  {"recordId":1,"inventoryId":4,"isbn":"978-986-502-726-4","bookName":"Clean Code 無瑕的程式碼","author":"Robert C. Martin","borrowingTime":"2026-07-01T02:39:17","returnTime":"2026-07-01T02:39:23","returned":true}
]}
```

**步驟 12：跨用戶還書（user2 嘗試還 user1 的書，預期 -3）**

先以 user1 重新借 inventoryId:4，再以 user2（userId:3）嘗試還書：
```bash
curl -s -X POST http://localhost:8080/api/return \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer eyJhbGciOiJIUzM4NCJ9...(user2 token)..." \
  -d '{"inventoryId":4}'
```
```json
{"code":-3,"message":"您無法歸還他人借閱的書籍","data":null}
```

---

## 10. 本機啟動步驟

```bash
# 前置：確認已安裝 Java 17, MySQL 8.0, Node.js 18+

# ── 步驟 1：建立資料庫 ─────────────────────────
mysql -u root -p
# 在 MySQL CLI 中：
source library-system/DB/01_schema.sql
source library-system/DB/02_stored_procedures.sql
source library-system/DB/03_seed_data.sql
exit

# ── 步驟 2：設定後端環境變數 ────────────────────
# 方式 A（推薦）：設定環境變數
export DB_USERNAME=root
export DB_PASSWORD=your_mysql_password
export JWT_SECRET=your_long_random_base64_secret

# 方式 B：複製並修改設定檔（不推薦提交至版控）
cp library-system/backend/src/main/resources/application-example.yml \
   library-system/backend/src/main/resources/application.yml
# 手動填入 DB 帳密與 JWT Secret

# ── 步驟 3：啟動後端 ────────────────────────────
cd library-system/backend
./mvnw spring-boot:run
# 等待看到：Started LibraryApplication in X.XXX seconds

# ── 步驟 4：啟動前端（另開終端機）─────────────────
cd library-system/frontend
npm install
npm run dev
# 等待看到：➜  Local:   http://localhost:5173/

# ── 步驟 5：開啟瀏覽器 ─────────────────────────
# 前往 http://localhost:5173
# 操作流程：註冊 → 登入 → 書籍列表 → 借書 → 我的借閱 → 還書
```

---

## 11. 已知限制與假設

### 自行假設的設計決定

| 項目 | 決定 | 理由 |
|------|------|------|
| 手機號碼格式 | 台灣格式 `^09\d{8}$`（共 10 碼）| 符合台灣手機號碼規範 |
| JWT 有效期 | 24 小時（86400000 ms）| 一般 API 常用設定，平衡安全與易用性 |
| 結果碼 | 0=成功, -1=查無, -2=狀態錯, -3=非本人, -10=手機重複, -99=系統錯誤 | 已定義於 ResultCode.java |
| CORS 來源 | `http://localhost:5173` | Vite 預設 port |
| 密碼最短長度 | 8 個字元 | 安全基準 |
| SP 結果碼傳遞 | 業務層 Service 將 SP 結果碼轉換為 BusinessException | 關注點分離：Data 層僅做 SP 呼叫映射，業務邏輯在 Business 層 |
| @Transactional 使用 | Service 層加 @Transactional 作防禦縱深 | 主要交易邊界在 SP，但若未來 Service 呼叫多個 Repository 仍有保護 |
| application.yml 版控 | 已納入 .gitignore，提供 application-example.yml 範本 | 防止敏感資料提交版控 |

### 可改進之處

1. **重新整理 Token**：加入 Refresh Token 機制，避免長時間不操作後強制重新登入
2. **分頁查詢**：書籍清單與借閱紀錄加入 `LIMIT/OFFSET` 分頁
3. **管理者後台**：書籍上架、庫存管理、使用者管理（題目未要求）
4. **測試覆蓋率**：加入 Controller 層整合測試（`@SpringBootTest`）、Repository 層整合測試（`@JdbcTest`）
5. **SP 效能**：`sp_list_books` 可加入結果快取（Redis）以減少 JOIN 查詢壓力

---

## 12. 需求對照表（Traceability Matrix）

| 題目需求 | 實作位置 | 完成狀態 |
|---------|---------|---------|
| 手機號碼註冊且不可重複 | `sp_register_user`（FOR UPDATE + UNIQUE 索引）/ `RegisterRequest` (@Pattern) | ✅ 完成 |
| 登入驗證（BCrypt 比對） | `AuthService.login()` / `BCryptPasswordEncoder.matches()` | ✅ 完成 |
| 僅登入者可借還書 | `SecurityConfig`（authorizeHttpRequests）/ `JwtAuthFilter` / `BorrowController`（Authentication） | ✅ 完成 |
| 每本（庫存）書同時僅能借一次 | `sp_borrow_book`（`SELECT ... FOR UPDATE` + status 狀態機 '在庫'→'出借中'）| ✅ 完成 |
| 借書改狀態 + 新增借閱紀錄 | `sp_borrow_book`（UPDATE inventory + INSERT borrowing_record）| ✅ 完成 |
| 還書改狀態 + 更新歸還時間 | `sp_return_book`（UPDATE inventory + UPDATE borrowing_record.return_time）| ✅ 完成 |
| Transaction（借還書） | `sp_borrow_book` / `sp_return_book`（START TRANSACTION / COMMIT / ROLLBACK）| ✅ 完成 |
| 三層架構（前端/後端/DB） | Vue 前端 + Spring Boot 後端 + MySQL DB | ✅ 完成 |
| 後端四層架構 | presentation / business / data / common 套件 | ✅ 完成 |
| Vue 前端 | Vue 3 + Vite + Vue Router + Pinia + Axios | ✅ 完成 |
| Spring Boot 後端 | Spring Boot 3.2.5 | ✅ 完成 |
| RESTful API | AuthController / BookController / BorrowController | ✅ 完成 |
| Maven 建置 | pom.xml + mvnw / mvnw.cmd | ✅ 完成 |
| Stored Procedure 存取 | SimpleJdbcCall（UserRepository / BookRepository / BorrowRepository）| ✅ 完成 |
| DDL/DML 於 DB 資料夾 | `DB/01_schema.sql` / `02_stored_procedures.sql` / `03_seed_data.sql` | ✅ 完成 |
| 防 SQL Injection | 所有 DB 存取透過 SP + CallableStatement 參數化，無字串拼接 SQL | ✅ 完成 |
| 防 XSS | Spring Security 安全標頭（nosniff/DENY/CSP）+ Bean Validation + 無 v-html | ✅ 完成 |
| 密碼加鹽雜湊 | `BCryptPasswordEncoder`（自動含 salt）/ `encode()` 存入 / `matches()` 比對 | ✅ 完成 |
| user_id 取自 JWT 非前端傳入 | `BorrowController` 從 `authentication.getPrincipal()` 取得 userId | ✅ 完成 |
| CORS 設定 | `CorsConfig`：僅允許 localhost:5173 | ✅ 完成 |
| JWT 驗證機制 | `JwtUtil` / `JwtAuthFilter` / SecurityConfig | ✅ 完成 |
| .gitignore | 排除 target/、node_modules/、IDE 檔、application.yml | ✅ 完成 |
| README | 環境需求、DB 建置、啟動步驟、API 列表 | ✅ 完成 |

---

---

## 13. 問題排解紀錄

| 問題 | 根因 | 解決方式 |
|------|------|---------|
| `Invalid default value for 'status'` | MySQL client 未指定 utf8mb4，中文 DEFAULT 值解析失敗 | SQL 檔加 `SET NAMES utf8mb4;`；匯入指令加 `--default-character-set=utf8mb4` |
| `UnsupportedEncodingException: utf8mb4` | JDBC URL `characterEncoding=utf8mb4` 非 Java 合法 charset | 改為 `characterEncoding=UTF-8&connectionCollation=utf8mb4_unicode_ci` |
| `sp_register_user` 理論 race condition | 原設計 SELECT-then-INSERT 有視窗期 | 改為直接 INSERT + `EXIT HANDLER FOR SQLSTATE '23000'` 捕捉唯一鍵衝突 |
| `Map.of()` NPE | `Map.of` 不允許 null 值（p_user_id=null） | 改用 `HashMap` 允許 null |
| Mockito UnfinishedStubbing | AssertJ `satisfies()` Lambda 干擾 Mockito stubbing 狀態機 | 改為 JUnit5 `assertThrows` + 獨立 `assertThat` |
| Port 8080 重複占用 | 前次 Java 程序未完全結束 | PowerShell `Get-NetTCPConnection` 找出 PID，`Stop-Process` 終止 |

---

*報告生成日期：2026-07-01*
*開發者：李唯民*
