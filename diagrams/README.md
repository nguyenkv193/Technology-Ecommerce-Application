# THƯ MỤC THIẾT KẾ KIẾN TRÚC & SƠ ĐỒ HỆ THỐNG TECHSTORE (DIAGRAMS)

> **Kiến trúc hệ thống thực tế**: Spring Boot 3.4, PostgreSQL 17 (Tìm kiếm & CSDL quan hệ chuẩn hóa), Vue 3, FastAPI AI Recommender, Cổng thanh toán VNPay.  
> **Phong cách sơ đồ**: 100% Trắng Đen (Black & White), nền `#FFFFFF`, viền đen `#000000`, chuẩn mực đồ án & tài liệu kỹ thuật.

---

## 1. Cấu Trúc Thư Mục

```text
diagrams/
├── context/
│   └── context_diagram.drawio      # Sơ đồ Ngữ cảnh (Context Diagram - DFD Mức 0)
├── fdd/
│   └── fdd.drawio                  # Sơ đồ Phân cấp Chức năng (Functional Decomposition Diagram)
├── erd/
│   └── erd.drawio                  # Sơ đồ Quan hệ Thực thể CSDL PostgreSQL 17 (16 bảng)
├── usecase/
│   └── usecase.drawio              # Sơ đồ Use Case toàn hệ thống & chi tiết từng phân hệ
└── swimlane/
    └── swimlane.drawio             # Sơ đồ Phân làn trách nhiệm (Activity / Cross-Functional)
```

---

## 2. Hướng Dẫn Mở File Draw.io

1. **Khuyên dùng (VS Code / Cursor)**:
   - Cài extension **Draw.io Integration** (tác giả Henning Dieterichs).
   - Mở trực tiếp bất kỳ file `.drawio` nào để xem và chỉnh sửa kéo thả trực tiếp không cần mạng.
2. **Web Browser ([app.diagrams.net](https://app.diagrams.net))**:
   - Truy cập https://app.diagrams.net
   - Chọn **Open Existing Diagram** $\rightarrow$ Chọn file tương ứng từ thư mục `diagrams/...`.

---

## 3. Nội Dung Chi Tiết Các Sơ Đồ

### 1. `context/context_diagram.drawio` (Sơ đồ Ngữ cảnh)
- **Tiến trình trung tâm**: `[0] Hệ thống Thương mại Điện tử TechStore`.
- **Tác nhân con người**:
  - `Khách hàng (Customer)`: Đăng ký, đăng nhập, tìm kiếm sản phẩm, giỏ hàng, đặt hàng, đánh giá, wishlist.
  - `Quản trị viên (Admin)`: Quản lý sản phẩm/danh mục/biến thể, cập nhật đơn hàng, phân quyền người dùng, xem báo cáo doanh thu & health metrics.
- **Hệ thống ngoài**:
  - `VNPay Gateway`: Xử lý thanh toán trực tuyến & IPN Webhook.
  - `Google Identity`: Xác thực OAuth2 SSO.
  - `FastAPI AI Recommender`: Tiếp nhận log hành vi & trả về danh sách gợi ý sản phẩm.

### 2. `fdd/fdd.drawio` (Sơ đồ Phân cấp Chức năng)
- Gồm **5 Phân hệ cấp 1** và **24 Chức năng chi tiết cấp 2**:
  - `1.0 Phân hệ Quản lý Tài khoản & Hồ sơ (Auth & Profile)` (5 chức năng)
  - `2.0 Phân hệ Quản lý Danh mục & Sản phẩm (Catalog & Search)` (5 chức năng)
  - `3.0 Phân hệ Quản lý Giỏ hàng & Bán hàng (Cart & Orders)` (6 chức năng)
  - `4.0 Phân hệ Tương tác & Trí tuệ Nhân tạo (Interactions & AI)` (4 chức năng)
  - `5.0 Phân hệ Quản trị & Báo cáo Hệ thống (Admin & Operations)` (4 chức năng)

### 3. `erd/erd.drawio` (Sơ đồ Quan hệ Thực thể)
- Chuẩn hóa theo Crow's Foot Notation, phản ánh 100% các thực thể JPA trong PostgreSQL 17:
  - `users`, `addresses`, `categories`, `brands`, `products`, `product_variants`, `product_images`, `product_attributes`, `product_storefront_contents`, `carts`, `cart_items`, `orders`, `order_items`, `product_reviews`, `wishlists`, `user_behaviors`.

### 4. `usecase/usecase.drawio` (Sơ đồ Use Case)
- Gồm 6 trang thiết kế chi tiết:
  - *Trang 1*: Tổng thể toàn hệ thống (Full System View)
  - *Trang 2*: Phân hệ Xác thực & Tài khoản
  - *Trang 3*: Phân hệ Khám phá & Tìm kiếm (PostgreSQL Native Search)
  - *Trang 4*: Phân hệ Giỏ hàng & Thanh toán
  - *Trang 5*: Phân hệ Tương tác & Gợi ý AI
  - *Trang 6*: Phân hệ Cổng Quản trị Admin

### 5. `swimlane/swimlane.drawio` (Sơ đồ Phân làn Trách nhiệm)
- *Trang 1*: **Quy trình Đặt hàng, Thanh toán & Giao nhận (4 làn)**:
  - Khách hàng $\leftrightarrow$ Hệ thống TechStore Backend $\leftrightarrow$ Cổng VNPay $\leftrightarrow$ Quản trị viên/Vận hành.
- *Trang 2*: **Quy trình Xác thực Google OAuth2 SSO (3 làn)**:
  - Khách hàng (Vue 3 Client) $\leftrightarrow$ TechStore Backend $\leftrightarrow$ Google Identity Server.
