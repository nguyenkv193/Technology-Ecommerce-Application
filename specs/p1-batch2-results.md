# P1 Batch 2 — Kết quả kiểm thử (`CONTENT`, `AI`, `CHAT`, `UI`)

Branch: `fixbug/p1-remaining-modules` · Ngày hoàn tất: 2026-12-27 · [Kế hoạch tổng thể](master-test-plan.md)

## Tổng quan Regression sau khi sửa CT1 & UI1

| Tầng | Bộ test | Baseline | Sau khi sửa |
|---|---|---|---|
| Spring MockMvc | `ContentAiChatFlowTest` + `behavior.*`, `recommendation.*`, `chatbot.*` | `ContentAiChatFlowTest` 3/4 (fail CT1) | **31/31 PASS** (`banner` 4, `behavior` 10, `recommendation` 14, `chatbot` 3) |
| Frontend Vitest | `AuthModal.spec.ts` | — | **7/7 PASS** |
| Playwright E2E | `e2e/tests/ui-responsive-flows.spec.ts` (desktop + mobile) | 8/10 PASS (2 fail UI1) | **10/10 PASS** (sau rebuild Docker `frontend` + `backend`) |
| Python `pytest` (`aiservice`) | — | — | Bỏ qua do máy host chưa cài Python (`Python was not found`) |

## Chi tiết lỗi đã phát hiện và khắc phục

| Mã | Module | Mức | Vấn đề | Fix & Commit |
|---|---|---|---|---|
| **CT1** | `CONTENT` | P1 | `BannerService.create` và `BannerService.update` không kiểm tra `startDate > endDate` | `5f469a9` — Thêm `validateDateRange` trả `400 INVALID_REQUEST` |
| **UI1** | `UI` | P1 | `AuthModal.vue` nhấn phím `Escape` không đóng được modal (chỉ có `@keydown.esc` trên wrapper không focus, thiếu listener trên `window`) | `203cba4` — Bind `keydown` listener trên `window` khi modal mở và dọn khi đóng/unmount |

## Các module đạt contract không phát hiện lỗi mới ở MockMvc/E2E

- **`AI`:** `POST /behaviors/track`, `/trending-keywords`, `/my` (`401`/`200`), `/admin/analytics` (`403`/`200`), `/recommendation-training-data` kiểm tra `X-AI-Service-Key` (`401`/`200`), `/recommendations/similar/1` & `/me` chặn `limit=0` và `limit=51` (`400`), chấp nhận `limit=1` và `limit=50` (`200`).
- **`CHAT`:** `POST /chat` hợp lệ (`200`), message rỗng (`400`); `POST /chat/reindex` chặn khách (`401`) và `USER` (`403`), cho phép `ADMIN` (`200`).
- **`UI`:** Responsive không tràn ngang (`scrollWidth <= innerWidth + 2`) ở cả `320`, `390`, `768`, `1440` px (desktop + mobile); `prefers-reduced-motion: reduce` + API `500` không treo loading; phím `Escape` đóng modal đăng nhập.

## Các commit trong Batch 2

- `e714fac` — `test(p1): add baseline Spring flow tests for CONTENT, AI, CHAT`
- `abf9d07` — `test(ui): add responsive, keyboard, reduced-motion, and error-state Playwright suite`
- `5f469a9` — `fix(content): validate banner startDate is not after endDate` (**CT1**)
- `203cba4` — `fix(ui): bind Escape key listener on window to close AuthModal` (**UI1**)

## Ghi chú môi trường

- Máy host Windows chưa cài Python trong `PATH`, nên bộ `pytest` nội bộ của `aiservice` chưa chạy trực tiếp tại local. Có thể chạy trong container hoặc khi cài Python venv.
- Đã hoàn tất **17/17 module** trong [master-test-plan.md](master-test-plan.md).
