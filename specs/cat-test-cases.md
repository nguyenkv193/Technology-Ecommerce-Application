# CAT — Danh mục, Tìm kiếm & Chi tiết sản phẩm

**Trạng thái: bản đề xuất để duyệt, chưa chạy bộ ca dưới đây.** Branch `fixbug/cat-module` (tách từ `develop`). [Kế hoạch tổng thể](master-test-plan.md) · [API](api-inventory.md).

## Cách đọc và chuẩn bị

- Module P1 đầu tiên. Đảm bảo khách hàng tìm kiếm, lọc, sắp xếp, phân trang, quay lại (Back) và đổi biến thể sản phẩm ổn định, không lộ sản phẩm/biến thể `INACTIVE` ngoài ý muốn.
- Phạm vi & nguồn quy tắc:
  - Backend: [ProductController](../backend/src/main/java/com/project/techstore/product/controller/ProductController.java) (`/api/v1/products`, `/api/v1/products/suggestions`, `/api/v1/products/{id}`, `/api/v1/products/slug/{slug}`, `/api/v1/products/best-sellers`), [CategoryController](../backend/src/main/java/com/project/techstore/category/controller/CategoryController.java) (`/api/v1/categories`), [BrandController](../backend/src/main/java/com/project/techstore/brand/controller/BrandController.java) (`/api/v1/brands`), [ProductService](../backend/src/main/java/com/project/techstore/product/service/ProductService.java) (`filterProducts`, `getSearchSuggestions`, `getById`, `getBySlug`).
  - Frontend: [CatalogView](../frontend/src/views/CatalogView.vue), [ProductDetailView](../frontend/src/views/ProductDetailView.vue), [SearchBox](../frontend/src/components/SearchBox.vue), [CategoryMegaMenu](../frontend/src/components/CategoryMegaMenu.vue), [ProductCard](../frontend/src/components/ProductCard.vue), [catalogApi](../frontend/src/api/catalogApi.ts).

## 1. Public API Catalog & Tìm kiếm

| ID | Mức | Tầng | Điều kiện và bước | Kết quả mong đợi |
|---|---|---|---|---|
| CAT-01 | P1 | Spring MockMvc | Khách chưa đăng nhập gọi `GET /api/v1/categories`, `GET /api/v1/brands`, `GET /api/v1/products` | Trả `200` không cần token; mặc định `GET /api/v1/products` chỉ lọc `status = ACTIVE` |
| CAT-02 | P1 | Spring MockMvc | Tìm kiếm từ khóa có dấu / không phân biệt hoa thường (`keyword`); gọi `GET /api/v1/products/suggestions?keyword=...&limit=...`; thử biên `keyword` rỗng và `limit = 0` / `limit = 11` | Từ khóa hợp lệ trả `200` với kết quả khớp; `keyword` rỗng trả `400`; `limit` ngoài `[1..10]` trả `400` |
| CAT-03 | P1 | Spring MockMvc | Lọc kết hợp `categoryId`, `brandId`, `minPrice`, `maxPrice`, `sortBy` (`name`, `createdAt`), `sortDirection` (`ASC`, `DESC`); thử biên `page = -1`, `size = 0`, `size = 500` | Predicate lọc đúng tổ hợp; `page < 0` clamp về `0`, `size <= 0` clamp về `1`; sort áp dụng đúng |
| CAT-04 | P1 | Spring MockMvc | Gọi `GET /api/v1/products?status=INVALID` (C1) và lọc theo `minPrice`/`maxPrice` khi sản phẩm chỉ có biến thể `INACTIVE` khớp giá (C2) | `status=INVALID` vẫn không được bỏ qua điều kiện `status = ACTIVE` (lộ sản phẩm ẩn/nháp); subquery giá chỉ xét biến thể `ACTIVE` |
| CAT-05 | P1 | Spring MockMvc | Gọi `GET /api/v1/products/{id}` và `GET /api/v1/products/slug/{slug}` với dữ liệu hợp lệ và không tồn tại | Hợp lệ trả `200` kèm biến thể, ảnh, thông số, `soldCount`; không tồn tại trả `404` |

## 2. Giao diện Storefront (`SearchBox`, `CatalogView`, `ProductDetailView`, `MegaMenu`)

| ID | Mức | Tầng | Điều kiện và bước | Kết quả mong đợi |
|---|---|---|---|---|
| CAT-06 | P1 | Frontend Vitest | `SearchBox.vue`: gõ từ khóa gọi `getSearchSuggestions`, submit điều hướng `/products?keyword=...`, lưu/xóa lịch sử tìm kiếm, xóa từ khóa | Hiện gợi ý khi gõ, submit đúng query URL, quản lý lịch sử chính xác |
| CAT-07 | P1 | Frontend Vitest | `CatalogView.vue`: lọc kết hợp (keyword, category, brand, khoảng giá), sort, phân trang, trạng thái rỗng + nút `Xóa bộ lọc`, kiểm tra đồng bộ query lên URL khi lọc/chuyển trang (C3) | Gọi API đúng params; khi bấm Back trình duyệt giữ nguyên bộ lọc/trang đã chọn |
| CAT-08 | P1 | Frontend Vitest | `ProductDetailView.vue`: đổi biến thể kiểm tra giá bán, giá gốc, tồn kho, màu sắc, điểm thưởng, nút mua hàng khi `stock = 0`, chuyển ảnh gallery và hiển thị bảng thông số kỹ thuật | UI cập nhật đồng bộ theo `selectedVariant`, khóa/đổi trạng thái nút mua khi hết hàng |
| CAT-09 | P1 | Frontend Vitest | `CategoryMegaMenu.vue` & `ProductCard.vue`: điều hướng mega menu sang `/products?categoryId=...` / `brandId=...`; card hiển thị đúng giá/tên/tồn | Link điều hướng chính xác, dữ liệu card không lỗi khi thiếu ảnh hoặc giá khuyến mãi |

## 3. Kiểm thử E2E Storefront

| ID | Mức | Tầng | Điều kiện và bước | Kết quả mong đợi |
|---|---|---|---|---|
| CAT-10 | P1 | E2E Playwright | Trên Storefront (`3000`): tìm kiếm từ khóa có dấu, lọc kết hợp danh mục/giá, chuyển trang/xem chi tiết, đổi biến thể cập nhật giá & tồn, nhấn Back trình duyệt giữ bộ lọc, trạng thái rỗng khi tìm không có kết quả | Toàn bộ hành trình mượt mà, không mất bộ lọc khi quay lại, trạng thái rỗng rõ ràng |

## Rủi ro / nghi ngờ bug phát hiện sớm (cần duyệt trước khi sửa)

| Mã | Điều quan sát được | Đề xuất xử lý |
|---|---|---|
| C1 | Trong [ProductService.filterProducts](../backend/src/main/java/com/project/techstore/product/service/ProductService.java#L59-L66), nếu truyền `status=INVALID` thì `catch (IllegalArgumentException ignored)` nuốt lỗi và **không thêm predicate `status = ACTIVE`** → có thể lộ cả sản phẩm `INACTIVE`/`DRAFT` ra public API. | Khi `status` không hợp lệ thì fallback về `ProductStatus.ACTIVE` (hoặc trả `400 INVALID_REQUEST`). |
| C2 | Subquery khoảng giá (`minPrice`, `maxPrice`) trong [ProductService.filterProducts](../backend/src/main/java/com/project/techstore/product/service/ProductService.java#L89-L102) chưa lọc `variantRoot.get("status") == "ACTIVE"` → sản phẩm có thể lọt vào kết quả lọc giá do biến thể đã bị vô hiệu hóa. | Thêm predicate `cb.equal(variantRoot.get("status"), "ACTIVE")` trong subquery giá. |
| C3 | Trong [CatalogView.vue](../frontend/src/views/CatalogView.vue), `applyFilters()`, `selectPriceRange()`, `changePage()` chỉ gọi `fetchProducts()` mà không đồng bộ `router.replace({ query })` → khi vào chi tiết sản phẩm rồi bấm Back trình duyệt, các bộ lọc khoảng giá, sort, phân trang vừa chọn sẽ bị mất. | Đồng bộ state bộ lọc (`keyword`, `categoryId`, `brandId`, `minPrice`, `maxPrice`, `sortBy`, `sortDirection`, `page`) với URL query để reload/Back giữ nguyên trạng thái. |
