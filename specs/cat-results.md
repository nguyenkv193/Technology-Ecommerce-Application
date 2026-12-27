# CAT — Kết quả kiểm thử

Branch: `fixbug/cat-module` · Ngày hoàn tất: 2026-12-27 · [Test cases](cat-test-cases.md) · [Kế hoạch tổng thể](master-test-plan.md)

## Tổng quan Regression sau khi sửa C1–C3

| Tầng | Bộ test | Baseline | Sau khi sửa |
|---|---|---|---|
| Spring MockMvc | `product.*`, `category.*`, `brand.*` | `CatalogFlowTest` 4/6 (2 fail: C1, C2) | **53/53 PASS** (`product.*` 23, `category.*` 18, `brand.*` 12) |
| Frontend Vitest | Toàn bộ suite `frontend` | 37/38 PASS (1 fail: C3) | **31/31 file (150/150 test) PASS** |
| Playwright E2E | `e2e/tests/catalog-flows.spec.ts` (desktop + mobile) | 2/4 PASS (2 fail: C3) | **4/4 PASS** (sau rebuild Docker `backend` + `frontend`) |

## Chi tiết từng Test Case

| ID | Mức | Tầng | Baseline | Sau fix | Ghi chú |
|---|---|---|---|---|---|
| CAT-01 | P1 | Spring MockMvc | PASS | **PASS** | Public `/categories`, `/brands`, `/products` trả `200` không cần token |
| CAT-02 | P1 | Spring MockMvc | PASS | **PASS** | `/products/suggestions` tìm từ khóa có dấu, chặn `keyword` rỗng & `limit` ngoài `[1..10]` (`400`) |
| CAT-03 | P1 | Spring MockMvc | PASS | **PASS** | Lọc kết hợp, sort `name ASC`, `page=-1` clamp `0`, `size=0` clamp `1` |
| CAT-04 | P1 | Spring MockMvc | FAIL (C1, C2) | **PASS** | Fix `c0c8921`: fallback `ProductStatus.ACTIVE` khi `status` không hợp lệ & lọc `variant.status = 'ACTIVE'` trong subquery khoảng giá |
| CAT-05 | P1 | Spring MockMvc | PASS | **PASS** | Chi tiết theo ID và slug trả đầy đủ biến thể, ảnh, thông số, `soldCount`; ID/slug không tồn tại trả `404` |
| CAT-06 | P1 | Frontend Vitest | PASS | **PASS** | `SearchBox.spec.ts` 15/15 PASS |
| CAT-07 | P1 | Frontend Vitest | FAIL (C3) | **PASS** | Fix `27371d7`: đồng bộ bộ lọc, sort, trang lên URL query trong `CatalogView.vue` |
| CAT-08 | P1 | Frontend Vitest | PASS | **PASS** | `ProductDetailView.spec.ts` 10/10 + `CatalogFlow.spec.ts` đổi biến thể PASS |
| CAT-09 | P1 | Frontend Vitest | PASS | **PASS** | `CategoryMegaMenu.spec.ts` 3/3, `ProductCard.spec.ts` 5/5 PASS |
| CAT-10 | P1 | E2E Playwright | FAIL (C3) | **PASS** | Desktop & Mobile: tìm kiếm, lọc giá, đổi biến thể, Back giữ `maxPrice=15000000`, empty state & reset |

## Các commit đã thực hiện

- `9229898` — `test(cat): add CAT baseline test suite and results`
- `c0c8921` — `fix(cat): enforce ACTIVE status fallback and filter active variants in price range` (C1, C2)
- `27371d7` — `fix(cat): sync catalog filters, sort, and page with URL query` (C3)

## Ghi chú mở rộng cho các bước sau

- `CategoryController` các endpoint `POST`/`PUT`/`DELETE` chưa có `@PreAuthorize("hasRole('ADMIN')")` → kiểm tra ở **`ADM-CAT`**.
- Có thể bổ sung kiểm tra live không mock (PostgreSQL) cho: `getById`/`getBySlug` với sản phẩm `DRAFT`/`INACTIVE`, `sortBy=relevance`, và tìm kiếm tiếng Việt không dấu.
