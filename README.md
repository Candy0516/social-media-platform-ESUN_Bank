# 簡易社群媒體平台

實作：

- 前端：Vue 3 + Vite，由 Nginx 提供靜態頁面（Web Server）
- 後端：Java 21 + Spring Boot 3.5.16（Application Server）
- 資料庫：MySQL 8.4（Relational Database）
- API：RESTful API
- 專案工具：Maven
- 資料存取：全部透過 MySQL Stored Procedure
- 驗證：手機號碼 + 密碼登入，JWT Bearer Token
- 交易：刪除文章時，同一個 Transaction 依序刪除留言與文章
- 防護：Prepared/Bound Parameters、BCrypt、輸入驗證、HTML 標籤移除、Vue escaping、CSP

## 1. 三層式架構

```text
Browser
  ↓ HTTP
Nginx + Vue（Web Server / 展示）
  ↓ RESTful API
Spring Boot（Application Server）
  ├─ controller：展示層
  ├─ service：業務層
  ├─ repository：資料層
  └─ common/config/security：共用層
  ↓ CALL Stored Procedure（參數綁定）
MySQL（Database Server）
```

## 2. 最快啟動方式：Docker

先安裝 Docker Desktop，在專案根目錄執行：

```bash
docker compose up --build
```

瀏覽器開啟：

```text
http://localhost:8088
```

示範帳號：

```text
手機：0912345678
密碼：Demo1234!
```

停止：

```bash
docker compose down
```

連同資料庫資料一起重建：

```bash
docker compose down -v
docker compose up --build
```

> `DB` 內的 SQL 僅會在 MySQL volume 第一次建立時自動執行。修改 SQL 後需 `docker compose down -v` 才會重新初始化。

## 3. 在 VS Code 手動啟動

### 需要安裝

1. JDK 21
2. VS Code 的 Microsoft `Extension Pack for Java`
3. VS Code 的 `Vue - Official`（Volar）
4. Maven 3.9+
5. Node.js
6. MySQL 8.4（或只用 Docker 啟動 MySQL）

直接用 VS Code 開啟專案根目錄時，也可以接受 `.vscode/extensions.json` 顯示的建議擴充套件。

### 建立資料庫

依序執行：

```text
DB/01_DDL.sql
DB/02_STORED_PROCEDURES.sql
DB/03_DML.sql
DB/04_GRANT_APP_USER.sql
```

### 啟動後端

```bash
cd backend
mvn spring-boot:run
```

預設資料庫連線：

```text
URL      jdbc:mysql://localhost:3306/social_platform
Username social_user
Password social_password
```

可用環境變數覆寫：`DB_URL`、`DB_USERNAME`、`DB_PASSWORD`、`JWT_SECRET_BASE64`。

### 啟動前端

另外開一個 VS Code Terminal：

```bash
cd frontend
npm install
npm run dev
```

瀏覽器開啟：

```text
http://localhost:5173
```

## 4. RESTful API

| Method | Path | 驗證 | 功能 |
|---|---|---:|---|
| POST | `/api/auth/register` | 否 | 手機註冊 |
| POST | `/api/auth/login` | 否 | 手機登入並取得 JWT |
| GET | `/api/posts` | 否 | 列出所有文章與留言 |
| GET | `/api/posts/{postId}` | 否 | 取得單篇文章 |
| POST | `/api/posts` | 是 | 新增文章 |
| PUT | `/api/posts/{postId}` | 是、限本人 | 編輯文章 |
| DELETE | `/api/posts/{postId}` | 是、限本人 | 交易式刪除留言及文章 |
| POST | `/api/posts/{postId}/comments` | 是 | 新增留言 |

受保護 API 的 Header：

```http
Authorization: Bearer <JWT>
Content-Type: application/json
```

## 5. 資料庫檔案

```text
DB/
├─ 01_DDL.sql                  # Database / Table / PK / FK / Index
├─ 02_STORED_PROCEDURES.sql    # 所有 CRUD Stored Procedures
├─ 03_DML.sql                  # 示範帳號、文章、留言
└─ 04_GRANT_APP_USER.sql       # 建立最小權限 Application DB 帳號
```

圖片欄位以 `http/https URL` 儲存，而非把大型圖片二進位直接存入資料庫。

## 6. Transaction 實作位置

`backend/src/main/java/com/example/socialplatform/service/PostService.java`

`delete()` 標記 `@Transactional(rollbackFor = Exception.class)`，流程為：

1. 驗證文章存在且登入者為作者。
2. 呼叫 `sp_comment_delete_by_post_for_owner` 刪除留言。
3. 呼叫 `sp_post_delete` 刪除文章。
4. 任一步驟丟出例外，Spring 會 rollback 同一連線上的兩個異動。

Stored Procedure 內沒有 `COMMIT`，因此交易由 Application Server 統一管理。

## 7. SQL Injection 與 XSS 防護

### SQL Injection

- Repository 不組合使用者輸入到 SQL 字串。
- Application DB 帳號只授予 `EXECUTE`，不直接授予資料表 CRUD 權限。
- `JdbcTemplate` 查詢使用 `?` 綁定參數。
- 寫入 Stored Procedure 使用 `SimpleJdbcCall` 與 `MapSqlParameterSource` 綁定參數。
- Stored Procedure 內不建立 Dynamic SQL。

### XSS

- 後端以 jsoup parser 將發文、留言、自我介紹及使用者名稱轉成純文字。
- 圖片網址只接受 `http` 或 `https`，拒絕 `javascript:`、`data:` 等 scheme。
- Vue 僅使用 `{{ value }}` 插值，沒有使用 `v-html`。
- Nginx 設定 Content-Security-Policy、X-Frame-Options、nosniff 等 Header。

## 個人資料功能

登入後首頁會顯示個人資料卡，可查看封面圖片、名稱、手機、Email 與自我介紹，並可按「編輯個人資料」修改名稱、Email、封面圖片網址及自我介紹。

新增 API：

- `GET /api/profile`：取得目前登入使用者資料。
- `PUT /api/profile`：修改目前登入使用者資料。

資料庫仍透過 Stored Procedure 存取：`sp_user_find_by_id`、`sp_user_update_profile`。
