# P1 Batch 1 — Kết quả kiểm thử (`ADM-CAT`, `REV`, `WISH`, `NOTIFY`)

Branch: `fixbug/p1-remaining-modules` · Ngày hoàn tất: 2026-12-27 · [Kế hoạch tổng thể](master-test-plan.md)

## Tổng quan Regression sau khi sửa AC1, AC2, RV1

| Tầng | Bộ test | Baseline | Sau khi sửa |
|---|---|---|---|
| Spring MockMvc | `AdminCatalogFlowTest` + `ReviewWishlistNotifyFlowTest` + toàn bộ unit test liên quan (`category.*`, `brand.*`, `product.*`, `review.*`, `wishlist.*`) | `AdminCatalogFlowTest` 1/3 (fail AC1, AC2); `ReviewWishlistNotifyFlowTest` 3/4 (fail RV1) | **77/77 PASS** (`category` 18, `brand` 12, `product` 26, `review` 11, `wishlist` 10) |
| Admin Vitest | `ProductImages.spec.ts`, `CategoryListView.spec.ts`, `ProductListView.spec.ts` | — | **3/3 file (4/4 test) PASS** |

## Chi tiết lỗi đã phát hiện và khắc phục

| Mã | Module | Mức | Vấn đề | Fix & Commit |
|---|---|---|---|---|
| **AC1** | `ADM-CAT` | P1 (Security) | `CategoryController` các endpoint `POST`/`PUT`/`DELETE` thiếu `@PreAuthorize("hasRole('ADMIN')")` → `USER`/`STAFF` có thể tạo/sửa/xóa danh mục | `7abed21` — Thêm `@PreAuthorize("hasRole('ADMIN')")` cho `createCategory`, `updateCategory`, `deleteCategory` |
| **AC2** | `ADM-CAT` | P1 (Security) | `UploadController` cho phép bất kỳ user đã đăng nhập upload ảnh vào thư mục quản trị (`products`, `banners`, `brands`) | `95d2a4b` — Chặn `folder` thuộc `ADMIN_ONLY_FOLDERS` với role khác `ADMIN` (`403`) |
| **RV1** | `REV` | P1 | `ReviewService.getProductReviews` không giới hạn biên trên của `size` (truyền `size=500` tải toàn bộ) | `f9b0129` — Clamp `size` về `[1..100]` |

## Các module đã đạt không phát hiện lỗi mới ở MockMvc

- **`WISH`:** Guest `401`, thêm lặp idempotent, kiểm tra `isWishlisted`, tách biệt dữ liệu A/B, xóa rồi thêm lại hoạt động đúng.
- **`NOTIFY`:** Guest `401`, `unreadCount`, đánh dấu 1 thông báo idempotent, cô lập A/B (`404`), `markAllAsRead` cập nhật đúng số lượng và đưa `unreadCount` về `0`.

## Các commit trong Batch 1

- `f79c137` — `test(p1): add baseline Spring flow tests for ADM-CAT, REV, WISH, NOTIFY`
- `7abed21` — `fix(adm-cat): require ADMIN role on category create, update, and delete endpoints`
- `95d2a4b` — `fix(adm-cat): restrict admin upload folders to ADMIN role`
- `f9b0129` — `fix(rev): clamp maximum page size in product reviews listing`
