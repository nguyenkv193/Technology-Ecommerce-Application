import { expect, test } from '@playwright/test'

test('PAY-12 simulated VNPAY confirmation shows success result', async ({ page }) => {
  let confirmCalls = 0
  await page.route(/^https?:\/\/(?!localhost:300[01]\/)/, route => route.abort())
  await page.route('**/api/v1/payments/sandbox/confirm', async route => {
    confirmCalls++
    await new Promise(r => setTimeout(r, 300))
    return route.fulfill({ json: { success: true, data: { orderCode: 'ORDPAY1', paymentStatus: 'PAID' } } })
  })

  await page.goto('/payment/result?gateway=VNPAY&simulated=true&orderCode=ORDPAY1&amount=10000000', { waitUntil: 'domcontentloaded' })
  await expect(page.getByText('Sandbox Mô Phỏng')).toBeVisible()
  await page.getByRole('button', { name: 'Thanh toán thành công' }).click()
  await expect(page.getByRole('button', { name: 'Đang xử lý...' })).toBeDisabled()
  await expect(page.getByText('Thanh toán thành công!')).toBeVisible()
  expect(confirmCalls).toBe(1)
})

test('PAY-07 failed return URL shows incomplete payment message', async ({ page }) => {
  await page.route(/^https?:\/\/(?!localhost:300[01]\/)/, route => route.abort())
  await page.goto('/payment/result?gateway=VNPAY&status=failed&orderCode=ORDPAY2', { waitUntil: 'domcontentloaded' })
  await expect(page.getByText('Thanh toán chưa hoàn tất')).toBeVisible()
  await expect(page.getByText('ORDPAY2')).toBeVisible()
})
