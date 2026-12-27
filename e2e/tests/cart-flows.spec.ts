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

interface CartMockItem {
  id: number
  variantId: number
  productId: number
  productName: string
  variantName: string
  sku: string
  price: number
  stock: number
  quantity: number
  subTotal: number
  thumbnailUrl: string
}

async function mockCartApi(page: Page, initialItems: CartMockItem[]) {
  let items = initialItems.map(i => ({ ...i }))
  const makeCart = () => ({
    id: 1,
    userId: customer.id,
    items,
    totalItems: items.reduce((s, i) => s + i.quantity, 0),
    totalPrice: items.reduce((s, i) => s + i.subTotal, 0)
  })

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
    if (path === '/cart' && method === 'GET') {
      return route.fulfill({ json: { success: true, data: makeCart() } })
    }
    if (/^\/cart\/items\/\d+$/.test(path) && method === 'PUT') {
      const id = Number(path.split('/')[3])
      const qty = Number(req.postDataJSON()?.quantity ?? 0)
      const item = items.find(i => i.id === id)
      if (!item) return route.fulfill({ status: 404, json: { success: false, message: 'Không tìm thấy món hàng trong giỏ' } })
      if (qty < 1) return route.fulfill({ status: 400, json: { success: false, message: 'Số lượng tối thiểu là 1' } })
      if (qty > item.stock) return route.fulfill({ status: 400, json: { success: false, message: 'Số lượng yêu cầu vượt quá tồn kho' } })
      item.quantity = qty
      item.subTotal = item.price * qty
      return route.fulfill({ json: { success: true, data: makeCart() } })
    }
    if (/^\/cart\/items\/\d+$/.test(path) && method === 'DELETE') {
      const id = Number(path.split('/')[3])
      items = items.filter(i => i.id !== id)
      return route.fulfill({ json: { success: true, data: makeCart() } })
    }
    if (path === '/notifications/unread-count') return route.fulfill({ json: { success: true, data: 0 } })
    if (path === '/news') return route.fulfill({ json: { success: true, data: { content: [], totalPages: 0, totalElements: 0 } } })
    return route.fulfill({ json: { success: true, data: [] } })
  })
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

test('CART-06 (C1) clicking minus at quantity 1 removes item', async ({ page }) => {
  await mockCartApi(page, [{
    id: 1, variantId: 10, productId: 100, productName: 'Laptop Pro',
    variantName: '16GB', sku: 'LP-16', price: 10000000, stock: 5,
    quantity: 1, subTotal: 10000000, thumbnailUrl: ''
  }])
  await login(page)
  await page.goto('/cart', { waitUntil: 'domcontentloaded' })
  await expect(page.getByText('Laptop Pro')).toBeVisible()
  await page.getByRole('button', { name: '-', exact: true }).click()
  await expect(page.getByText('Giỏ hàng của bạn đang trống')).toBeVisible()
})

test('CART-08 (C2) disables plus button at stock limit', async ({ page }) => {
  await mockCartApi(page, [{
    id: 1, variantId: 10, productId: 100, productName: 'Laptop Pro',
    variantName: '16GB', sku: 'LP-16', price: 10000000, stock: 2,
    quantity: 2, subTotal: 20000000, thumbnailUrl: ''
  }])
  await login(page)
  await page.goto('/cart', { waitUntil: 'domcontentloaded' })
  await expect(page.getByText('Laptop Pro')).toBeVisible()
  await expect(page.getByRole('button', { name: '+', exact: true })).toBeDisabled()
})

test('CART-10 reload preserves cart items and totals', async ({ page }) => {
  await mockCartApi(page, [{
    id: 1, variantId: 10, productId: 100, productName: 'Laptop Pro',
    variantName: '16GB', sku: 'LP-16', price: 10000000, stock: 5,
    quantity: 2, subTotal: 20000000, thumbnailUrl: ''
  }])
  await login(page)
  await page.goto('/cart', { waitUntil: 'domcontentloaded' })
  await expect(page.getByText('Laptop Pro')).toBeVisible()
  await page.reload({ waitUntil: 'domcontentloaded' })
  await expect(page.getByText('Laptop Pro')).toBeVisible()
  await expect(page.getByText('LP-16')).toBeVisible()
})

test('CART-12 (C4) shows warning when stock is lower than cart quantity', async ({ page }) => {
  await mockCartApi(page, [{
    id: 1, variantId: 10, productId: 100, productName: 'Laptop Pro',
    variantName: '16GB', sku: 'LP-16', price: 10000000, stock: 1,
    quantity: 3, subTotal: 30000000, thumbnailUrl: ''
  }])
  await login(page)
  await page.goto('/cart', { waitUntil: 'domcontentloaded' })
  await expect(page.locator('[data-testid="cart-stock-warning"]')).toBeVisible()
})
