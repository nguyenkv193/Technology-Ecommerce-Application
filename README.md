<div align="center">

# TechStore — Technology E-Commerce & AI Recommendation Platform

**Hệ thống thương mại điện tử thiết bị công nghệ tích hợp AI gợi ý sản phẩm cá nhân hóa, thanh toán đa cổng và tổng hợp tin tức tự động.**

[![CI Pipeline](https://img.shields.io/badge/CI-GitHub%20Actions-2088FF?style=flat-square&logo=github-actions&logoColor=white)](.github/workflows/ci.yml)
[![Java](https://img.shields.io/badge/Java-21-ED8B00?style=flat-square&logo=openjdk&logoColor=white)](backend/)
[![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.4-6DB33F?style=flat-square&logo=springboot&logoColor=white)](backend/)
[![Vue 3](https://img.shields.io/badge/Vue-3-4FC08D?style=flat-square&logo=vuedotjs&logoColor=white)](frontend/)
[![FastAPI](https://img.shields.io/badge/FastAPI-Python%203.12-009688?style=flat-square&logo=fastapi&logoColor=white)](aiservice/)
[![PostgreSQL](https://img.shields.io/badge/PostgreSQL-17-4169E1?style=flat-square&logo=postgresql&logoColor=white)](docker-compose.yml)

[Kiến trúc hệ thống](#kiến-trúc-hệ-thống) •
[Tính năng chính](#tính-năng-chính) •
[Hệ thống AI Gợi ý](#hệ-thống-ai-gợi-ý) •
[Cài đặt & Chạy nhanh](#cài-đặt--chạy-nhanh) •
[Cấu hình](#cấu-hình-biến-môi-trường) •
[Kiểm thử & CI/CD](#kiểm-thử--cicd)

</div>

---

> **Đề tài Đồ án Tốt nghiệp:** Nghiên cứu và xây dựng hệ thống thương mại điện tử về sản phẩm công nghệ tích hợp AI gợi ý sản phẩm (Content-Based Filtering), Chatbot tư vấn sản phẩm bằng RAG, hỗ trợ trực tuyến Crisp Chat và tổng hợp tin tức công nghệ tự động.

## Tổng quan

**TechStore** là hệ thống thương mại điện tử full-stack theo kiến trúc đa dịch vụ (Monorepo), tách biệt rõ ràng giữa **Storefront khách hàng**, **Backoffice Admin Portal**, **Backend Core API**, và **AI Recommendation Service**:

| Dịch vụ | Công nghệ | Cổng mặc định | Vai trò |
| :--- | :--- | :---: | :--- |
| **Storefront (`frontend/`)** | Vue 3, TypeScript, Vite, Pinia, Tailwind CSS | `3000` | Giao diện mua sắm, giỏ hàng, thanh toán, tin tức, tài khoản |
| **Admin Portal (`admin/`)** | Vue 3, TypeScript, Vite, Pinia, Tailwind CSS | `3001` | Quản trị sản phẩm, danh mục, đơn hàng, banner, người dùng, tin tức |
| **Backend Core (`backend/`)** | Spring Boot 3.4, Java 21, Spring Security, JPA, Flyway | `8080` | REST API, JWT & OAuth2, RAG Chatbot, thanh toán, crawler, thông báo |
| **AI Service (`aiservice/`)** | Python 3.12, FastAPI, Scikit-learn, SciPy Sparse | `8001` | Gợi ý sản phẩm bằng Content-Based Filtering (TF-IDF + Cosine Similarity) |
| **Database** | PostgreSQL 17 (Flyway migrations) | `5433` | Lưu trữ dữ liệu giao dịch, catalog, hành vi & thông báo |

---

## Kiến trúc hệ thống

```mermaid
flowchart LR
    User["Khách hàng (Vue 3 :3000)"] -->|/api/v1/*| BE["Backend Core (Spring Boot :8080)"]
    Admin["Quản trị viên (Vue 3 :3001)"] -->|/api/v1/*| BE
    BE -->|JPA / Flyway| DB[("PostgreSQL 17 :5433")]
    BE -->|POST /api/v1/recommend/*| AI["AI Service (FastAPI :8001)"]
    AI -->|Catalog Data| BE
    BE -->|Gemini / OpenAI API| LLM["RAG Chatbot (Embeddings + LLM)"]
    User -.->|Live Support| Crisp["Crisp Chat Widget"]
    BE -->|RSS & Jsoup Crawler| News["VnExpress / Thanh Niên / Tuổi Trẻ / VietnamNet / Znews / VTC"]
    BE -->|VNPay / MoMo / VietQR| Pay["Cổng thanh toán"]
```

---

## Tính năng chính

### 1. Storefront Khách hàng (`frontend/`)
- **Khám phá & Tìm kiếm sản phẩm:** MegaMenu danh mục động theo cấu hình từ Admin, tìm kiếm tức thì qua PostgreSQL Specification (tên, mô tả, thương hiệu, danh mục, khoảng giá theo biến thể SKU).
- **Trải nghiệm mua sắm:** Chọn biến thể sản phẩm, kính lúp soi ảnh, danh sách yêu thích (Wishlist), giỏ hàng, sổ địa chỉ Việt Nam, điểm thưởng TechRewards.
- **Thanh toán đa phương thức:**
  - **COD** (Thanh toán khi nhận hàng).
  - **VietQR** (Hiển thị mã QR chuyển khoản + theo dõi trạng thái qua SePay webhook).
  - **VNPay** (HMAC-SHA512, hỗ trợ Sandbox thật và chế độ mô phỏng).
  - **MoMo** (HMAC-SHA256 `captureWallet`, hỗ trợ Sandbox thật và chế độ mô phỏng).
  - Cho phép **đổi phương thức thanh toán** ngay trong modal chi tiết đơn hàng khi đơn đang chờ xử lý.
- **Chuông thông báo thời gian thực:** Tự động cập nhật badge chưa đọc khi Admin thay đổi trạng thái đơn hàng hoặc thanh toán (`/api/v1/notifications`).
- **Trợ lý AI (RAG) & Hỗ trợ trực tuyến (Crisp Chat):** Tích hợp widget chat kép (`ChatWidget`) cho phép khách hàng hỏi đáp thông tin sản phẩm, giá bán, tồn kho theo thời gian thực qua RAG Chatbot (`/api/v1/chat`) hoặc chuyển sang chat trực tiếp với nhân viên qua Crisp Live Support.
- **Tin tức công nghệ 24h (`/news`):** Tự động tổng hợp tin từ 10 nguồn RSS thuộc 6 đầu báo công nghệ Việt Nam, lọc theo chuyên mục, tìm kiếm, đọc bài viết và xem bài viết liên quan.

### 2. Backoffice Admin Portal (`admin/`)
- **Dashboard tổng quan:** Thống kê doanh thu, đơn hàng, tương tác người dùng và biểu đồ phân tích.
- **Quản lý Catalog & CMS:** Sản phẩm & biến thể SKU, thuộc tính kỹ thuật, Danh mục (kèm cấu hình MegaMenu), Thương hiệu, Banner & Slider.
- **Quản lý Đơn hàng & Người dùng:** Cập nhật trạng thái đơn hàng/thanh toán (tự động gửi thông báo tới khách hàng), quản lý tài khoản & phân quyền.
- **Quản lý Tin tức công nghệ (`/news`):** Kích hoạt batch crawl thủ công, ẩn/hiện hoặc xóa bài viết.

### 3. Backend Core (`backend/`)
- **Bảo mật:** Stateless JWT Bearer Authentication + Refresh Token Rotation + Google OAuth2 (one-time code exchange).
- **Database Migration:** Quản lý schema chuẩn hóa bằng Flyway (`V1` → `V25`, bao gồm bảng `product_embeddings` cho RAG).
- **Chatbot RAG (`/api/v1/chat`):** Truy xuất ngữ cảnh sản phẩm từ `product_embeddings` (Top-K theo độ tương đồng vector), kết hợp dữ liệu giá bán/tồn kho thực tế để sinh câu trả lời qua Gemini hoặc OpenAI; hỗ trợ rate limit theo user/IP và đồng bộ lại embedding (`POST /api/v1/chat/reindex`).
- **Batch Crawler (`TechNewsCrawlerService`):** Tự động thu thập tin tức công nghệ định kỳ mỗi 2 giờ (`@Scheduled`) từ 10 RSS feeds (6 đầu báo, tối đa 35 bài/nguồn) kết hợp `Jsoup` (có `Safelist` chống XSS và chống trùng theo `source_url`), đồng thời cho phép Admin kích hoạt thủ công qua `POST /api/v1/admin/news/crawl`.
- **API Documentation:** Tích hợp OpenAPI / Swagger UI tại `http://localhost:8080/swagger-ui/index.html`.

---

## Hệ thống AI Gợi ý

### Kiến trúc & Fallback an toàn
Mục **Gợi Ý Dành Riêng Cho Bạn** (`GET /api/v1/recommendations/me`) và **Sản phẩm tương tự** (`GET /api/v1/recommendations/similar/{productId}`) sử dụng duy nhất mô hình **Content-Based Filtering** (`TF-IDF` + `Cosine Similarity` trên tên, thương hiệu, danh mục, mô tả và thuộc tính kỹ thuật) với cơ chế graceful degradation:
- **Người dùng có lịch sử tương tác:** Backend trích xuất lịch sử hành vi mới nhất từ JWT và gọi AI Service (`strategy=content_based`) để tính độ tương đồng với hồ sơ sở thích người dùng.
- **Khách vãng lai / Chưa có lịch sử / AI timeout:**
  - **Gợi Ý Dành Riêng Cho Bạn (`/recommendations/me`):** Fallback thẳng sang danh sách sản phẩm đang mở bán còn hàng trong catalog (`source: "catalog"`), tránh trùng lặp với mục Sản phẩm bán chạy trên trang chủ.
  - **Sản phẩm tương tự (`/recommendations/similar/{productId}`):** Fallback sang sản phẩm bán chạy cùng danh mục (`best_seller`), sau đó đến catalog cùng danh mục.
- **Lọc chất lượng:** Loại bỏ sản phẩm đã tương tác, sản phẩm trùng, ngừng bán hoặc hết hàng toàn bộ biến thể `ACTIVE`.

### Vòng đời & Huấn luyện mô hình (`aiservice/`)
- **Trọng số hành vi ngầm (Implicit Preference):** Xem `1`, Thêm giỏ `3`, Yêu thích `4`, Mua hàng `5`; đánh giá `4★–5★` đóng góp dương. Điểm được nén logarit và suy giảm theo thời gian (half-life 30 ngày).
- **Bảo mật dữ liệu:** Backend xuất ma trận tương tác qua `GET /api/v1/behaviors/recommendation-training-data` bảo vệ bằng khóa nội bộ `X-AI-Service-Key`, không gửi thông tin định danh cá nhân (tên/email) sang AI Service.
- **Atomic Model Swap:** AI Service tự refresh catalog mỗi `300s` (retry `10s` khi backend chưa sẵn sàng); nếu quá `900s` không cập nhật thành công, `/ready` trả `503` để backend fallback an toàn.
- **Đánh giá offline:**
  ```powershell
  cd aiservice
  python evaluate_recommenders.py --k 10
  ```
  Xuất các chỉ số `Precision@K`, `Recall@K`, `NDCG@K` bằng global temporal cutoff cho 4 chiến lược: Popularity baseline, Content-Based, Collaborative và Hybrid.

---

## Cài đặt & Chạy nhanh

### Cách 1: Docker Compose (Khuyên dùng)

```powershell
# 1. Tạo file cấu hình môi trường
Copy-Item .env.example .env

# 2. Khởi tạo và chạy toàn bộ hệ thống
docker compose up -d --build
```

Sau khi khởi động thành công:
- **Storefront (Khách hàng):** http://localhost:3000
- **Admin Portal:** http://localhost:3001
- **Backend Swagger UI:** http://localhost:8080/swagger-ui/index.html
- **AI Service Readiness:** http://localhost:8001/ready
- **PostgreSQL 17:** `localhost:5433`

### Cách 2: Chạy Development cục bộ

Yêu cầu: **Java 21**, **Node.js 20+**, **Python 3.12**, **Docker** (cho PostgreSQL).

```powershell
# 1. Khởi động PostgreSQL
docker compose up -d postgres
```

```powershell
# 2. Chạy Backend (port 8080)
cd backend
.\gradlew.bat bootRun
```

```powershell
# 3. Chạy AI Service (port 8001)
cd aiservice
python -m venv .venv
.\.venv\Scripts\python.exe -m pip install -r requirements.txt
.\.venv\Scripts\python.exe -m uvicorn app.main:app --host 0.0.0.0 --port 8001
```

```powershell
# 4. Chạy Storefront Frontend (port 3000 / 5173)
cd frontend
npm ci
npm run dev
```

```powershell
# 5. Chạy Admin Portal
cd admin
npm ci
npm run dev
```

---

## Cấu hình biến môi trường

Tham khảo đầy đủ tại [`.env.example`](.env.example). Các nhóm biến chính:

| Nhóm | Biến môi trường | Mô tả |
| :--- | :--- | :--- |
| **Database** | `DB_NAME`, `DB_USERNAME`, `DB_PASSWORD`, `DB_HOST_PORT` | Thông số kết nối PostgreSQL |
| **JWT** | `JWT_SECRET`, `JWT_ACCESS_TOKEN_EXPIRATION`, `JWT_REFRESH_TOKEN_EXPIRATION` | Khóa ký và thời hạn token |
| **AI Service** | `AI_SERVICE_URL`, `AI_TIMEOUT_MS`, `AI_INTERNAL_API_KEY`, `AI_REFRESH_SECONDS` | Kết nối Backend ↔ FastAPI và khóa nội bộ đồng bộ dữ liệu |
| **Chatbot RAG** | `CHATBOT_ENABLED`, `CHATBOT_PROVIDER`, `CHATBOT_API_KEY`, `CHATBOT_CHAT_MODEL`, `CHATBOT_EMBEDDING_MODEL`, `CHATBOT_TOP_K`, `CHATBOT_RATE_LIMIT_PER_MINUTE` | Cấu hình LLM/Embedding (Gemini hoặc OpenAI) và giới hạn tần suất chat |
| **Crisp Chat** | `VITE_CRISP_WEBSITE_ID` | Website ID kích hoạt kênh hỗ trợ trực tuyến Crisp Live Support trên Storefront |
| **Google OAuth2** | `OAUTH2_GOOGLE_ENABLED`, `GOOGLE_CLIENT_ID`, `GOOGLE_CLIENT_SECRET`, `VITE_GOOGLE_OAUTH_ENABLED` | Đăng nhập Google OIDC (tùy chọn) |
| **VietQR / SePay** | `VITE_VIETQR_BANK_ID`, `VITE_VIETQR_ACCOUNT_NO`, `SEPAY_WEBHOOK_API_KEY` | Tạo mã QR chuyển khoản & webhook đối soát |
| **VNPay / MoMo** | `VNPAY_TMN_CODE`, `VNPAY_HASH_SECRET`, `VNPAY_PAY_URL`, `MOMO_PARTNER_CODE`, `MOMO_ACCESS_KEY`, `MOMO_SECRET_KEY` | Tích hợp cổng thanh toán Sandbox/Production (tự chạy mô phỏng nếu để trống) |

---

## Kiểm thử & CI/CD

### Chạy kiểm thử cục bộ

```powershell
# Backend (JUnit 5 + Mockito + H2 in-memory)
cd backend
.\gradlew.bat test --no-daemon

# Frontend (Vitest + Vue TypeScript check)
cd frontend
npm test -- --run
npm run build

# Admin Portal (TypeScript + Vite build)
cd admin
npm run build

# AI Service (Pytest)
cd aiservice
.\.venv\Scripts\python.exe -m pytest -q -p no:cacheprovider
```

### GitHub Actions CI/CD
Pipeline tại [`.github/workflows/ci.yml`](.github/workflows/ci.yml) tự động chạy trên mỗi push/PR:
- Kiểm tra build & typecheck Frontend, unit test & JAR Backend, unit test AI Service, cấu hình Docker Compose và build Docker images.
- Khi nhánh mặc định vượt qua toàn bộ `CI gate`, pipeline tự động publish Docker images lên GHCR (`sha` và `latest`). Xem chi tiết tại [`docs/ci-cd.md`](docs/ci-cd.md).

---

## Cấu trúc thư mục

```text
Technology-Ecommerce-Application/
├── admin/                  # Backoffice Admin Portal (Vue 3 + TypeScript)
├── aiservice/              # AI Recommendation Service (FastAPI + Scikit-learn)
├── backend/                # Backend Core API (Spring Boot 3.4 + Java 21 + Flyway)
├── docs/                   # Tài liệu kỹ thuật & hướng dẫn CI/CD
├── frontend/               # Storefront Khách hàng (Vue 3 + TypeScript)
├── .env.example            # Mẫu biến môi trường
├── docker-compose.yml      # Orchestration toàn bộ services
└── README.md
```
