import { expect, test, type Page } from '@playwright/test'

const customer = {
  id: 101,
  fullName: 'Quynh Test',
  email: 'qa@example.com',
  phone: '0912345678',
  role: 'USER',
  status: 'ACTIVE'
}
const password = 'fixture-only'
const account = (page: Page) => page.locator('button').filter({ hasText: customer.fullName }).first()

async function mockCheckoutApi(page: Page, options?: { delayMs?: number }) {
  let checkoutCount = 0
  let items = [{
    id: 1, variantId: 10, productId: 100, productName: 'Laptop Pro',
    variantName: '16GB', sku: 'LP-16', price: 10000000, stock: 5,
    quantity: 1, subTotal: 10000000, thumbnailUrl: ''
  }]

  await page.route('**/provinces.open-api.vn/**', route => route.fulfill({ json: [] }))
  await page.route(/^https?:\/\/(?!localhost:300[01]\/|provinces\.open-api\.vn\/)/, route => route.abort())

  await page.route('**/api/v1/**', async route => {
    const req = route.request()
    const path = new URL(req.url()).pathname.slice('/api/v1'.length)
    const method = req.method()

    if (path === '/auth/login' && method === 'POST') {
      return route.fulfill({ json: { success: true, data: { accessToken: 'fixture-access', refreshToken: 'fixture-refresh', user: customer } } })
    }
    if (path === '/auth/me' && method === 'GET') {
      return route.fulfill({ json: { success: true, data: customer } })
    }
    if (path === '/users/addresses' && method === 'GET') {
      return route.fulfill({
        json: {
          success: true,
          data: [{
            id: 1, recipientName: 'Quynh Test', phone: '0912345678',
            province: 'HCM', district: 'Q1', ward: 'BN', addressDetail: '1 Le Loi',
            fullAddress: '1 Le Loi, BN, Q1, HCM', isDefault: true
          }]
        }
      })
    }
    if (path === '/cart' && method === 'GET') {
      return route.fulfill({
        json: {
          success: true,
          data: {
            id: 1, userId: customer.id, items,
            totalItems: items.reduce((s, i) => s + i.quantity, 0),
            totalPrice: items.reduce((s, i) => s + i.subTotal, 0)
          }
        }
      })
    }
    if (path === '/orders/checkout' && method === 'POST') {
      checkoutCount++
      if (options?.delayMs) await new Promise(r => setTimeout(r, options.delayMs))
      const body = req.postDataJSON()
      items = []
      return route.fulfill({
        status: 201,
        json: {
          success: true,
          data: {
            id: 500, orderCode: 'ORD2026TEST', recipientName: body.recipientName,
            shippingAddress: body.shippingAddress, finalAmount: 10000000,
            paymentMethod: body.paymentMethod || 'COD', items: []
          }
        }
      })
    }
    if (path === '/notifications/unread-count') return route.fulfill({ json: { success: true, data: 0 } })
    if (path === '/news') return route.fulfill({ json: { success: true, data: { content: [], totalPages: 0, totalElements: 0 } } })
    return route.fulfill({ json: { success: true, data: [] } })
  })

  return () => checkoutCount
}

async function login(page: Page) {
  await page.goto('/news', { waitUntil: 'domcontentloaded' })
  await page.getByRole('button', { name: 'Đăng nhập', exact: true }).click()
  await page.locator('form input[type=email]').fill(customer.email)
  await page.locator('form input[type=password]').fill(password)
  await page.locator('form input[type=checkbox]').check()
  await page.locator('form:has(input[type=email]) button[type=submit]').click()
  await expect(account(page)).toBeVisible()
}

test('CHK-04 (K2) rejects invalid phone before calling checkout API', async ({ page }) => {
  const getCount = await mockCheckoutApi(page)
  await login(page)
  await page.goto('/cart', { waitUntil: 'domcontentloaded' })
  await expect(page.getByText('Laptop Pro')).toBeVisible()
  await page.locator('input[type="tel"]').fill('0212345678')
  await page.getByRole('button', { name: 'Xác nhận đặt hàng' }).click()
  await expect(page.getByText(/không đúng định dạng/)).toBeVisible()
  expect(getCount()).toBe(0)
})

test('CHK-11 CHK-12 disables submit during checkout and shows order confirmation', async ({ page }) => {
  const getCount = await mockCheckoutApi(page, { delayMs: 400 })
  await login(page)
  await page.goto('/cart', { waitUntil: 'domcontentloaded' })
  await expect(page.getByText('Laptop Pro')).toBeVisible()
  const btn = page.getByRole('button', { name: 'Xác nhận đặt hàng' })
  await btn.click()
  await expect(page.getByRole('button', { name: 'Đang xử lý đơn hàng...' })).toBeDisabled()
  await expect(page.getByText('ORD2026TEST')).toBeVisible()
  expect(getCount()).toBe(1)
})
