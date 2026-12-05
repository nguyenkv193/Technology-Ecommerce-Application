# ĐẶC TẢ YÊU CẦU PHẦN MỀM (SRS - SOFTWARE REQUIREMENTS SPECIFICATION)

**Đề tài**: Nghiên cứu và xây dựng hệ thống thương mại điện tử về sản phẩm công nghệ tích hợp AI trong phân tích hành vi người dùng và gợi ý sản phẩm.  
**Dự án**: Technology Ecommerce Application  
**Phiên bản**: 1.0  
**Chuẩn tài liệu**: Dựa trên tiêu chuẩn IEEE 830-1998  

---

## 1. TỔNG QUAN DỰ ÁN (INTRODUCTION)

### 1.1. Mục đích
Tài liệu Đặc tả Yêu cầu Phần mềm (SRS) này mô tả toàn bộ các yêu cầu chức năng (Functional Requirements) và phi chức năng (Non-Functional Requirements) của hệ thống Thương mại Điện tử chuyên biệt cho sản phẩm công nghệ. Tài liệu là căn cứ cho đội ngũ phát triển, kiểm thử, quản lý dự án và bảo vệ đồ án tốt nghiệp.

### 1.2. Phạm vi hệ thống
Hệ thống bao gồm 3 phân hệ chính:
1. **Customer Storefront (Frontend Khách hàng)**: Giao diện Web SPA (Vue 3, Vite, Pinia, Tailwind CSS) cho phép người dùng duyệt danh mục, tìm kiếm đa tiêu chí, xem chi tiết cấu hình biến thể sản phẩm, đặt hàng, đánh giá và nhận gợi ý cá nhân hóa từ AI.
2. **Backoffice Admin Portal (Cổng Quản trị)**: Giao diện Web SPA độc lập dành cho ban quản trị quản lý sản phẩm, thương hiệu, danh mục, đơn hàng, khách hàng và giám sát đồng bộ chỉ mục tìm kiếm.
3. **Backend & AI Engine**:
   - Backend API (Spring Boot 3.4, Java 21, PostgreSQL, Elasticsearch) xử lý nghiệp vụ lõi, bảo mật JWT/OAuth2, outbox đồng bộ dữ liệu tìm kiếm và ghi nhận hành vi ngầm (implicit feedback).
   - AI Microservice (FastAPI, Scikit-learn, Sparse Matrices) phân tích đặc trưng nội dung (Content-Based), lọc cộng tác sản phẩm (Item-Item Collaborative Filtering) và mô hình lai (Hybrid Recommender).

---

## 2. CÁC TÁC NHÂN HỆ THỐNG (ACTORS & ROLES)

| Tác nhân (Actor) | Mô tả vai trò |
| :--- | :--- |
| **Khách vãng lai (Guest)** | Người dùng chưa đăng nhập. Có thể xem danh mục, tìm kiếm sản phẩm, xem chi tiết biến thể, nhận gợi ý theo sản phẩm bán chạy/sản phẩm tương tự và tạo đơn hàng COD cơ bản. |
| **Khách hàng thành viên (Customer)** | Người dùng đã đăng ký/đăng nhập hệ thống (bằng tài khoản/mật khẩu hoặc Google OAuth2). Có giỏ hàng riêng, danh sách yêu thích (Wishlist), lịch sử đơn hàng, quyền đánh giá sản phẩm đã mua và nhận gợi ý cá nhân hóa (Personalized Recommendations) dựa trên lịch sử tương tác. |
| **Quản trị viên (Admin)** | Quản lý toàn bộ vòng đời sản phẩm, thương hiệu, danh mục, duyệt và cập nhật trạng thái đơn hàng, quản lý tài khoản người dùng, kích hoạt tái đánh chỉ mục tìm kiếm (Elasticsearch Reindexing). |
| **Hệ thống AI (AI Recommendation Engine)** | Tác nhân hệ thống định kỳ đồng bộ ma trận tương tác User-Item và thông số sản phẩm từ Backend để huấn luyện mô hình và trả về danh sách gợi ý cho từng cá nhân hoặc theo sản phẩm tương đồng. |

---

## 3. SƠ ĐỒ USE CASE HỆ THỐNG (USE CASE DIAGRAMS)

> Để đảm bảo tính tường minh và trực quan theo chuẩn công nghệ phần mềm, hệ thống Use Case được phân rã thành **1 Sơ đồ Tổng quan cấp phân hệ** và **5 Sơ đồ Chi tiết theo từng phân hệ nghiệp vụ**.  
> Toàn bộ file PlantUML và Vector SVG được lưu tại: [`docs/diagrams/`](diagrams/).

---

### 3.1. Sơ đồ Use Case Tổng quan Cấp Phân hệ (Package Level)
Mô tả tương tác giữa các tác nhân chính với 5 khối phân hệ nghiệp vụ cốt lõi.

> - 📄 PlantUML: [`docs/diagrams/usecase-overview.puml`](diagrams/usecase-overview.puml)  
> - 🖼️ Vector SVG: [`docs/diagrams/usecase-overview.svg`](diagrams/usecase-overview.svg)

![Sơ đồ Use Case Tổng quan](diagrams/usecase-overview.svg)

```mermaid
flowchart LR
    Guest["👤 Khách vãng lai"]
    Customer["👤 Khách hàng"]
    Admin["👨‍💼 Quản trị viên"]
    VNPay["🏦 Cổng VNPay"]
    AISys["🤖 AI Engine"]

    Customer ---|> Guest

    subgraph System ["HỆ THỐNG THƯƠNG MẠI ĐIỆN TỬ TECHSTORE"]
        direction TB
        P1["📦 Phân hệ 1: Xác thực & Hồ sơ cá nhân"]
        P2["📦 Phân hệ 2: Catalog & Tìm kiếm thông minh"]
        P3["📦 Phân hệ 3: Giỏ hàng, Đặt hàng & Thanh toán"]
        P4["📦 Phân hệ 4: Gợi ý AI & Tương tác hành vi"]
        P5["📦 Phân hệ 5: Cổng quản trị (Admin Portal)"]
    end

    Guest --- P1
    Guest --- P2
    Customer --- P1
    Customer --- P2
    Customer --- P3
    Customer --- P4
    Admin --- P1
    Admin --- P5
    P3 --- VNPay
    P4 --- AISys
```

---

### 3.2. Phân hệ 1: Xác thực và Quản lý tài khoản (Authentication & User Profile)
Mô tả các chức năng đăng ký, đăng nhập đa phương thức (Local + Google OAuth2), cơ chế cấp mới token và quản lý thông tin khách hàng.

> - 📄 PlantUML: [`docs/diagrams/usecase-auth.puml`](diagrams/usecase-auth.puml)  
> - 🖼️ Vector SVG: [`docs/diagrams/usecase-auth.svg`](diagrams/usecase-auth.svg)

![Use Case Xác thực và Tài khoản](diagrams/usecase-auth.svg)

```mermaid
flowchart LR
    Customer["Customer"]

    subgraph AuthSubsystem ["Phân hệ Xác thực & Quản lý Tài khoản"]
        direction TB
        UC_Reg(["Đăng ký tài khoản"])
        UC_Login(["Đăng nhập"])
        UC_LoginGoogle(["Đăng nhập qua Google"])
        UC_Profile(["Cập nhật hồ sơ"])
        UC_Pass(["Đổi mật khẩu"])
        UC_Addr(["Quản lý sổ địa chỉ"])
    end

    GoogleAuth["&laquo;Google Identity&raquo;"]

    Customer --> UC_Reg
    Customer --> UC_Login
    Customer --> UC_Profile
    Customer --> UC_Pass
    Customer --> UC_Addr

    UC_LoginGoogle -.->|&laquo;extend&raquo;| UC_Login
    UC_LoginGoogle <-- GoogleAuth
```

---

### 3.3. Phân hệ 2: Catalog và Tìm kiếm thông minh (Catalog & Smart Search)
Mô tả duyệt sản phẩm, lọc theo thông số, chọn cấu hình biến thể (SKU) và cơ chế tìm kiếm toàn văn Elasticsearch có dự phòng (Fallback).

> - 📄 PlantUML: [`docs/diagrams/usecase-catalog.puml`](diagrams/usecase-catalog.puml)  
> - 🖼️ Vector SVG: [`docs/diagrams/usecase-catalog.svg`](diagrams/usecase-catalog.svg)

![Use Case Catalog và Tìm kiếm](diagrams/usecase-catalog.svg)

```mermaid
flowchart LR
    Customer["Customer"]

    subgraph CatalogSubsystem ["Phân hệ Catalog & Tìm kiếm thông minh"]
        direction TB
        UC_Cat(["Xem danh mục"])
        UC_Detail(["Xem chi tiết sản phẩm"])
        UC_Variant(["Chọn biến thể cấu hình"])
        UC_Search(["Tìm kiếm sản phẩm"])
        UC_Filter(["Lọc theo giá & thương hiệu"])
    end

    ES["&laquo;Elasticsearch&raquo;"]

    Customer --> UC_Cat
    Customer --> UC_Detail
    Customer --> UC_Search

    UC_Detail -.->|&laquo;include&raquo;| UC_Variant
    UC_Filter -.->|&laquo;extend&raquo;| UC_Search
    UC_Filter -.->|&laquo;extend&raquo;| UC_Cat

    UC_Search <-- ES
```

---

### 3.4. Phân hệ 3: Giỏ hàng, Đặt hàng và Thanh toán (Cart, Checkout & Payment)
Mô tả luồng mua sắm, kiểm tra tồn kho thời gian thực, lựa chọn thanh toán COD hoặc qua cổng thanh toán trực tuyến VNPay.

> - 📄 PlantUML: [`docs/diagrams/usecase-order.puml`](diagrams/usecase-order.puml)  
> - 🖼️ Vector SVG: [`docs/diagrams/usecase-order.svg`](diagrams/usecase-order.svg)

![Use Case Giỏ hàng và Đơn hàng](diagrams/usecase-order.svg)

```mermaid
flowchart LR
    Customer["Customer"]

    subgraph OrderSubsystem ["Phân hệ Giỏ hàng, Đặt hàng & Thanh toán"]
        direction TB
        UC_Cart(["Xem giỏ hàng"])
        UC_Track(["Theo dõi đơn hàng"])
        UC_Order(["Đặt hàng"])
        UC_Stock(["Kiểm tra tồn kho"])
        UC_Addr(["Chọn địa chỉ giao hàng"])
        UC_Pay(["Thanh toán"])
        UC_Coupon(["Áp dụng mã giảm giá"])
    end

    VNPay["&laquo;Payment Gateway&raquo;"]

    Customer --> UC_Cart
    Customer --> UC_Track
    Customer --> UC_Order

    UC_Order -.->|&laquo;include&raquo;| UC_Stock
    UC_Order -.->|&laquo;include&raquo;| UC_Addr
    UC_Order -.->|&laquo;include&raquo;| UC_Pay

    UC_Coupon -.->|&laquo;extend&raquo;| UC_Order

    UC_Pay <-- VNPay
```

---

### 3.5. Phân hệ 4: Gợi ý thông minh AI và Tương tác (AI Recommendation & Engagement)
Mô tả luồng thu thập hành vi người dùng (Implicit Feedback), huấn luyện mô hình kết hợp (Hybrid = Content-Based + Item-Item Collaborative Filtering) và trả gợi ý cá nhân hóa.

> - 📄 PlantUML: [`docs/diagrams/usecase-ai.puml`](diagrams/usecase-ai.puml)  
> - 🖼️ Vector SVG: [`docs/diagrams/usecase-ai.svg`](diagrams/usecase-ai.svg)

![Use Case Gợi ý AI và Tương tác](diagrams/usecase-ai.svg)

```mermaid
flowchart LR
    Customer["Customer"]

    subgraph AISubsystem ["Phân hệ Gợi ý thông minh AI & Tương tác"]
        direction TB
        UC_Best(["Xem sản phẩm bán chạy"])
        UC_Similar(["Xem sản phẩm tương tự"])
        UC_Personal(["Xem gợi ý dành riêng"])
        UC_Behavior(["Ghi nhận hành vi ngầm"])
        UC_Wishlist(["Yêu thích sản phẩm"])
        UC_Review(["Đánh giá sao & nhận xét"])
    end

    AISys["&laquo;AI Service&raquo;"]

    Customer --> UC_Best
    Customer --> UC_Similar
    Customer --> UC_Personal
    Customer --> UC_Wishlist
    Customer --> UC_Review

    UC_Personal -.->|&laquo;include&raquo;| UC_Behavior

    UC_Personal <-- AISys
    UC_Similar <-- AISys
    UC_Behavior <-- AISys
```

---

### 3.6. Phân hệ 5: Cổng Quản trị Hệ thống (Admin Backoffice Portal)
Mô tả các nghiệp vụ quản lý danh mục, biến thể sản phẩm, đơn hàng, người dùng và điều phối đồng bộ tìm kiếm.

> - 📄 PlantUML: [`docs/diagrams/usecase-admin.puml`](diagrams/usecase-admin.puml)  
> - 🖼️ Vector SVG: [`docs/diagrams/usecase-admin.svg`](diagrams/usecase-admin.svg)

![Use Case Quản trị hệ thống](diagrams/usecase-admin.svg)

```mermaid
flowchart LR
    Admin["Admin"]

    subgraph AdminSubsystem ["Phân hệ Cổng Quản trị Admin"]
        direction TB
        UC_CatBrand(["Quản lý danh mục & thương hiệu"])
        UC_Prod(["Quản lý sản phẩm"])
        UC_Variant(["Cấu hình biến thể SKU & Kho"])
        UC_Outbox(["Đồng bộ tìm kiếm Outbox"])
        UC_Order(["Xử lý đơn hàng"])
        UC_Report(["Xem thống kê doanh thu"])
    end

    ES["&laquo;Elasticsearch&raquo;"]

    Admin --> UC_CatBrand
    Admin --> UC_Prod
    Admin --> UC_Order
    Admin --> UC_Report

    UC_Prod -.->|&laquo;include&raquo;| UC_Variant
    UC_Prod -.->|&laquo;include&raquo;| UC_Outbox

    UC_Outbox <-- ES
```

---

## 4. ĐẶC TẢ YÊU CẦU CHỨC NĂNG (FUNCTIONAL REQUIREMENTS)

### 4.1. Phân hệ Xác thực & Quản lý người dùng (Authentication & User Profile)

| Mã FR | Tên chức năng | Tác nhân | Mô tả chi tiết |
| :--- | :--- | :--- | :--- |
| **FR-AUTH-01** | Đăng ký tài khoản | Guest | Đăng ký bằng Email, Mật khẩu và Họ tên. Hệ thống kiểm tra trùng email và mã hóa mật khẩu bằng BCrypt. |
| **FR-AUTH-02** | Đăng nhập hệ thống | Guest | Hỗ trợ xác thực tài khoản cục bộ (Email/Mật khẩu) và xác thực qua mạng xã hội Google (OAuth2). Trả về JWT Access Token và Refresh Token. |
| **FR-AUTH-03** | Làm mới Token | Customer, Admin | Tự động cấp lại Access Token mới dựa trên Refresh Token hợp lệ khi Access Token hết hạn mà không bắt người dùng đăng nhập lại. |
| **FR-AUTH-04** | Quản lý sổ địa chỉ | Customer | Thêm, sửa, xóa các địa chỉ nhận hàng; đánh dấu một địa chỉ làm mặc định khi đặt hàng. |
| **FR-AUTH-05** | Quản lý hồ sơ | Customer | Thay đổi họ tên, số điện thoại, avatar, mật khẩu tài khoản. |

---

### 4.2. Phân hệ Quản lý Danh mục, Sản phẩm & Tìm kiếm (Catalog & Search)

| Mã FR | Tên chức năng | Tác nhân | Mô tả chi tiết |
| :--- | :--- | :--- | :--- |
| **FR-PROD-01** | Duyệt danh mục | Guest, Customer | Hiển thị danh mục theo phân cấp cây, lọc theo slug thân thiện URL (Điện thoại, Laptop, Phụ kiện...). |
| **FR-PROD-02** | Xem chi tiết sản phẩm & biến thể | Guest, Customer | Xem thông tin chi tiết: hình ảnh, thông số kỹ thuật (RAM, ROM, CPU...), lựa chọn biến thể màu sắc/dung lượng với giá tiền và tồn kho tương ứng. |
| **FR-PROD-03** | Tìm kiếm đa tiêu chí (Elasticsearch) | Guest, Customer | Tìm kiếm từ khóa theo tên, mô tả, thương hiệu, danh mục, SKU. Hỗ trợ bộ lọc kết hợp: mức giá, thương hiệu, danh mục; sắp xếp theo độ liên quan, ngày tạo, giá bán. |
| **FR-PROD-04** | Cơ chế dự phòng tìm kiếm (Search Fallback) | Hệ thống | Khi dịch vụ Elasticsearch gặp sự cố, hệ thống tự động fallback về câu truy vấn JPA/PostgreSQL để người dùng không bị gián đoạn trải nghiệm. |
| **FR-PROD-05** | Đồng bộ Outbox tìm kiếm | Hệ thống | Khi Admin thêm/sửa/xóa sản phẩm, sự kiện được ghi vào bảng `product_search_outbox` trong cùng transaction với PostgreSQL, sau đó worker xử lý đồng bộ sang Elasticsearch nhằm đảm bảo tính nhất quán dữ liệu. |

---

### 4.3. Phân hệ Giỏ hàng & Xử lý Đơn hàng (Cart & Order Management)

| Mã FR | Tên chức năng | Tác nhân | Mô tả chi tiết |
| :--- | :--- | :--- | :--- |
| **FR-CART-01** | Quản lý giỏ hàng | Customer | Thêm biến thể sản phẩm (SKU) vào giỏ, cập nhật số lượng, xóa sản phẩm, kiểm tra tồn kho theo thời gian thực. |
| **FR-ORD-01** | Tạo đơn hàng (Checkout) | Customer | Chọn địa chỉ giao hàng, chọn phương thức thanh toán: COD (Thanh toán khi nhận hàng) hoặc Chuyển khoản trực tuyến qua cổng VNPay. |
| **FR-ORD-02** | Xử lý thanh toán VNPay | Customer, Hệ thống | Tạo URL thanh toán VNPay; nhận IPN callback từ VNPay để xác thực chữ ký số, cập nhật trạng thái đơn sang `PAID` và trừ kho. |
| **FR-ORD-03** | Quản lý trạng thái đơn hàng | Admin, Customer | Vòng đời đơn hàng tuân thủ quy trình: `PENDING` -> `PROCESSING` -> `SHIPPED` -> `DELIVERED` hoặc `CANCELLED`. Chỉ cho phép hủy đơn khi đơn ở trạng thái `PENDING`. |
| **FR-ORD-04** | Theo dõi lịch sử đơn | Customer | Khách hàng theo dõi chi tiết tình trạng đơn hàng, mã vận đơn và thông tin thanh toán. |

---

### 4.4. Phân hệ Tương tác & Đánh giá (Review & Wishlist)

| Mã FR | Tên chức năng | Tác nhân | Mô tả chi tiết |
| :--- | :--- | :--- | :--- |
| **FR-REV-01** | Đánh giá sản phẩm | Customer | Khách hàng đã mua hàng thành công (`DELIVERED`) được phép đánh giá điểm sao (1 - 5 sao) và để lại bình luận nhận xét. |
| **FR-REV-02** | Xem danh sách đánh giá | Guest, Customer | Hiển thị điểm trung bình và danh sách các đánh giá có nhãn xác nhận đã mua hàng (Verified Purchase). |
| **FR-WISH-01** | Quản lý danh sách yêu thích | Customer | Thêm/xóa sản phẩm khỏi danh sách Wishlist để lưu lại xem sau. |

---

### 4.5. Phân hệ Gợi ý thông minh & Phân tích hành vi (AI Recommendation System)

| Mã FR | Tên chức năng | Tác nhân | Mô tả chi tiết |
| :--- | :--- | :--- | :--- |
| **FR-REC-01** | Thu thập hành vi ngầm (Implicit Feedback) | Hệ thống | Tự động ghi nhận nhật ký tương tác: Xem chi tiết (trọng số 1), Thêm giỏ hàng (trọng số 3), Thêm Wishlist (trọng số 4), Mua hàng (trọng số 5). Áp dụng hàm suy giảm theo thời gian (Time-decay, chu kỳ bán rã 30 ngày). |
| **FR-REC-02** | Gợi ý cá nhân hóa (Personalized Recommendation) | Customer | Tại trang chủ (mục "Gợi ý dành riêng cho bạn"), Backend gọi sang AI Service áp dụng mô hình lai (Hybrid): kết hợp Content-Based (thông số kỹ thuật sản phẩm) và Item-Item Collaborative Filtering (hành vi người dùng tương đồng). |
| **FR-REC-03** | Gợi ý sản phẩm tương tự (Similar Products) | Guest, Customer | Tại trang chi tiết sản phẩm, gợi ý các sản phẩm có cùng thuộc tính, phân khúc cấu hình dựa trên thuật toán Content-Based Cosine Similarity. |
| **FR-REC-04** | Fallback gợi ý chịu lỗi (Recommendation Fallback) | Hệ thống | Khi khách vãng lai chưa có lịch sử tương tác, hoặc khi dịch vụ AI gặp lỗi/timeout quá thời gian quy định, hệ thống tự động fallback sang danh sách **Sản phẩm bán chạy nhất (Best Sellers)** hoặc sản phẩm nổi bật từ catalog PostgreSQL mà không làm vỡ giao diện. |

---

### 4.6. Phân hệ Quản trị hệ thống (Admin Backoffice)

| Mã FR | Tên chức năng | Tác nhân | Mô tả chi tiết |
| :--- | :--- | :--- | :--- |
| **FR-ADM-01** | Quản lý Danh mục & Thương hiệu | Admin | CRUD danh mục sản phẩm, quản lý thứ tự hiển thị, tải lên logo thương hiệu công nghệ. |
| **FR-ADM-02** | Quản lý Sản phẩm & Biến thể SKU | Admin | Thêm mới sản phẩm, tải nhiều hình ảnh, cấu hình thông số kỹ thuật dạng key-value, quản lý các biến thể (màu sắc, cấu hình, giá niêm yết, số lượng tồn kho, mã SKU). |
| **FR-ADM-03** | Quản lý đơn hàng & Vận chuyển | Admin | Tra cứu đơn hàng theo mã, lọc theo trạng thái, duyệt đơn, chuyển trạng thái giao hàng và in phiếu xuất kho. |
| **FR-ADM-04** | Quản trị chỉ mục tìm kiếm | Admin | Kích hoạt tái tạo toàn bộ index tìm kiếm trên Elasticsearch (`POST /api/v1/admin/search/reindex-products`) từ dữ liệu chuẩn của PostgreSQL. |
| **FR-ADM-05** | Thống kê báo cáo | Admin | Thống kê doanh thu theo thời gian, top sản phẩm bán chạy, số lượng đơn hàng cần xử lý. |

---

## 5. ĐẶC TẢ KỊCH BẢN USE CASE TIÊU BIỂU (USE CASE SPECIFICATIONS)

### 5.1. Use Case UC-REC: Nhận gợi ý sản phẩm cá nhân hóa

* **Tác nhân chính**: Khách hàng (Customer).
* **Điều kiện tiên quyết**: Khách hàng đã đăng nhập tài khoản trên Storefront.
* **Luồng sự kiện chính (Main Flow)**:
  1. Khách hàng truy cập trang chủ hệ thống.
  2. Frontend gửi request `GET /api/v1/recommendations/me?limit=4` kèm JWT Bearer Token.
  3. Backend trích xuất `userId` từ token, truy vấn bảng hành vi lấy danh sách các sản phẩm tương tác gần nhất kèm điểm trọng số đã tính suy giảm thời gian.
  4. Backend gọi API nội bộ của AI Microservice (`POST /api/v1/recommend/user?strategy=hybrid`).
  5. AI Service tính toán điểm số kết hợp giữa đặc trưng sản phẩm (Content) và ma trận tương tác chéo (Item-Item CF), trả về danh sách ID sản phẩm kèm điểm tin cậy `score`.
  6. Backend lọc loại bỏ các sản phẩm đã mua hoặc hết hàng, truy vấn thông tin chi tiết và trả về Frontend dạng envelope `ApiResponse` với `data.source = 'hybrid'`.
  7. Frontend hiển thị khối "Gợi ý dành riêng cho bạn" với nhãn giải thích lý do gợi ý.
* **Luồng thay thế / Ngoại lệ (Alternative & Exception Flow)**:
  * *Ngoại lệ 1 (Người dùng mới - Cold Start)*: Nếu người dùng chưa có hành vi tương tác, hệ thống tự động trả về danh sách sản phẩm bán chạy nhất (`best_seller`).
  * *Ngoại lệ 2 (AI Service Offline/Timeout)*: Nếu AI Service không phản hồi trong 500ms, Backend tự động kích hoạt fallback sang truy vấn sản phẩm bán chạy từ PostgreSQL và trả về `data.fallbackReason = 'ai_service_unavailable'`.

---

### 5.2. Use Case UC-CHECKOUT: Đặt hàng và Thanh toán qua Cổng VNPay

* **Tác nhân chính**: Khách hàng (Customer).
* **Điều kiện tiên quyết**: Giỏ hàng có ít nhất 1 sản phẩm còn hàng trong kho.
* **Luồng sự kiện chính (Main Flow)**:
  1. Khách hàng nhấn "Tiến hành đặt hàng" từ trang Giỏ hàng.
  2. Khách hàng chọn địa chỉ nhận hàng và tích chọn phương thức "Thanh toán qua cổng VNPay".
  3. Khách hàng xác nhận "Đặt hàng".
  4. Backend kiểm tra lại tồn kho tức thời (optimistic lock), khởi tạo đơn hàng với trạng thái `PENDING` và trạng thái thanh toán `UNPAID`.
  5. Backend sinh URL thanh toán VNPay có gắn mã đơn hàng, số tiền và chữ ký HMAC-SHA512 rồi trả về Frontend.
  6. Khách hàng được chuyển hướng sang cổng thanh toán VNPay để quét mã QR / nhập thẻ ngân hàng.
  7. Sau khi hoàn tất thanh toán, VNPay gọi URL IPN của Backend.
  8. Backend kiểm tra chữ ký xác thực, đối soát số tiền:
     - Nếu thành công: Cập nhật đơn hàng sang `PAID`, trừ tồn kho thực tế, xóa sản phẩm khỏi giỏ hàng.
     - Backend ghi nhận sự kiện hành vi `BUY` vào hệ thống AI.
  9. Khách hàng được chuyển hướng về trang thông báo "Đặt hàng thành công".

---

## 6. ĐẶC TẢ YÊU CẦU PHI CHỨC NĂNG (NON-FUNCTIONAL REQUIREMENTS - NFR)

### 6.1. Hiệu năng (Performance)
* **Thời gian phản hồi API**: 
  - Các API đọc danh mục, xem chi tiết sản phẩm phản hồi < 200ms với 95% request (P95).
  - API tìm kiếm Elasticsearch phản hồi < 150ms đối với kho dữ liệu 100.000 sản phẩm.
  - API gợi ý cá nhân hóa AI phản hồi < 300ms.
* **Tính đồng thời**: Hệ thống chịu tải tối thiểu 200 người dùng thao tác đồng thời (concurrent users) trên cấu hình máy chủ thông thường.

### 6.2. Bảo mật (Security)
* **Xác thực & Ủy quyền**: Áp dụng chuẩn JWT (JSON Web Token) với thuật toán HMAC-SHA256. Mật khẩu người dùng được băm một chiều bằng chuẩn BCrypt với hệ số Salt an toàn.
* **Bảo vệ dữ liệu & API**:
  - Endpoint quản trị Admin được kiểm tra quyền hạn nghiêm ngặt theo vai trò (`ROLE_ADMIN`).
  - Endpoint đào tạo AI nội bộ được bảo vệ bằng Header bí mật `X-AI-Service-Key`, không cho phép truy cập từ mạng ngoài (Public Internet).
  - Không truyền thông tin nhạy cảm của khách hàng (mật khẩu, email, họ tên) sang AI Service; chỉ trao đổi ID số định danh vô danh (anonymized IDs).

### 6.3. Độ sẵn sàng & Chịu lỗi (Availability & Fault Tolerance)
* **Tính độc lập giữa các Service (Graceful Degradation)**:
  - Nếu AI Service ngừng hoạt động, Storefront và Backend vẫn hoạt động 100% bình thường (tự động chuyển sang fallback sản phẩm bán chạy).
  - Nếu Elasticsearch gặp sự cố, hệ thống tự động chuyển sang tìm kiếm bằng câu lệnh `LIKE/ILIKE` trên PostgreSQL.
* **Đảm bảo tính nhất quán (Eventual Consistency)**: Cơ chế Transactional Outbox đảm bảo các thao tác cập nhật sản phẩm không bao giờ làm mất dữ liệu đồng bộ sang Elasticsearch.

### 6.4. Khả năng mở rộng & Bảo trì (Maintainability & Scalability)
* Mã nguồn tổ chức theo mô hình phân tầng chuẩn mực (Controller - Service - Repository).
* Kiến trúc container hóa toàn diện với Docker và Docker Compose, dễ dàng triển khai trên VPS hoặc cụm Kubernetes.
* Có sẵn tài liệu Swagger UI tự động tại `/swagger-ui/index.html` để phục vụ phát triển và kiểm thử API.

