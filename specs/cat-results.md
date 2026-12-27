# CAT — Kết quả kiểm thử

Branch: `fixbug/cat-module` · Ngày chạy baseline: 2026-12-27 · [Test cases](cat-test-cases.md) · [Kế hoạch tổng thể](master-test-plan.md)

## Tổng quan Baseline (trước khi sửa lỗi)

| Tầng | Bộ test | Kết quả |
|---|---|---|
| Spring MockMvc | `com.project.techstore.product.CatalogFlowTest` | **4/6 PASS**, **2 FAIL** (`cat04a` — C1, `cat04b` — C2) |
| Frontend Vitest | `CatalogFlow`, `CatalogView`, `ProductDetailView`, `SearchBox`, `CategoryMegaMenu`, `ProductCard` | **37/38 PASS**, **1 FAIL** (`CAT-07` — C3) |
| Playwright E2E | `e2e/tests/catalog-flows.spec.ts` (desktop + mobile) | **2/4 PASS**, **2 FAIL** (`CAT-10` Back preserves filter — C3) |

## Chi tiết từng Test Case

| ID | Mức | Tầng | Baseline | Ghi chú |
|---|---|---|---|---|
| CAT-01 | P1 | Spring MockMvc | PASS | Public `/categories`, `/brands`, `/products` trả `200` không cần token |
| CAT-02 | P1 | Spring MockMvc | PASS | `/products/suggestions` tìm từ khóa có dấu, chặn `keyword` rỗng & `limit` ngoài `[1..10]` (`400`) |
| CAT-03 | P1 | Spring MockMvc | PASS | Lọc kết hợp, sort `name ASC`, `page=-1` clamp `0`, `size=0` clamp `1` |
| CAT-04 | P1 | Spring MockMvc | **FAIL (C1, C2)** | `cat04a`: `status=INVALID` bỏ qua điều kiện `status = ACTIVE` (`WantedButNotInvoked`); `cat04b`: subquery giá không lọc `variant.status = 'ACTIVE'` (`ArgumentsAreDifferent`) |
| CAT-05 | P1 | Spring MockMvc | PASS | Chi tiết theo ID và slug trả đầy đủ biến thể, ảnh, thông số, `soldCount`; ID/slug không tồn tại trả `404` |
| CAT-06 | P1 | Frontend Vitest | PASS | `SearchBox.spec.ts` 15/15 PASS |
| CAT-07 | P1 | Frontend Vitest | **FAIL (C3)** | `CatalogView.spec.ts` 3/3 PASS; `CatalogFlow.spec.ts` fail: bấm `Dưới 15 triệu` không gọi `router.replace` để lưu `maxPrice` vào URL |
| CAT-08 | P1 | Frontend Vitest | PASS | `ProductDetailView.spec.ts` 10/10 PASS + `CatalogFlow.spec.ts` đổi biến thể cập nhật giá & trạng thái hết hàng PASS |
| CAT-09 | P1 | Frontend Vitest | PASS | `CategoryMegaMenu.spec.ts` 3/3 PASS, `ProductCard.spec.ts` 5/5 PASS |
| CAT-10 | P1 | E2E Playwright | **FAIL (C3)** | Empty state & reset PASS (2/2); nhấn Back mất `maxPrice=15000000` trên URL (desktop + mobile) |

## Danh sách bug đã xác nhận

1. **C1 (Backend):** `ProductService.filterProducts` nuốt `IllegalArgumentException` khi `status` không hợp lệ và bỏ qua filter `ProductStatus.ACTIVE`.
2. **C2 (Backend):** `ProductService.filterProducts` subquery khoảng giá chưa lọc `variantRoot.get("status") = "ACTIVE"`.
3. **C3 (Frontend):** `CatalogView.vue` chưa đồng bộ bộ lọc (`keyword`, `categoryId`, `brandId`, `minPrice`, `maxPrice`, `sortBy`, `sortDirection`, `page`) lên URL query nên nhấn Back bị mất bộ lọc.
