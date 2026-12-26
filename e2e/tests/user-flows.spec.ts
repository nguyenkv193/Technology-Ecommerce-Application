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

async function mockUserApi(page: Page) {
  let profile = { ...customer }
  const addresses: any[] = [
    {
      id: 1,
      recipientName: 'Quynh Default',
      phone: '0912345678',
      province: 'Thành phố Hồ Chí Minh',
      district: 'Quận 1',
      ward: 'Phường Bến Nghé',
      addressDetail: '123 Lê Lợi',
      fullAddress: '123 Lê Lợi, Phường Bến Nghé, Quận 1, Thành phố Hồ Chí Minh',
      isDefault: true
    }
  ]

  await page.route('**/provinces.open-api.vn/**', async route => {
    const url = route.request().url()
    if (url.includes('/p/79')) {
      return route.fulfill({ json: { districts: [{ code: 760, name: 'Quận 1' }] } })
    }
    if (url.includes('/d/760')) {
      return route.fulfill({ json: { wards: [{ code: 26734, name: 'Phường Bến Nghé' }] } })
    }
    return route.fulfill({ json: [{ code: 79, name: 'Thành phố Hồ Chí Minh' }] })
  })
  await page.route(/^https?:\/\/(?!localhost:300[01]\/|provinces\.open-api\.vn\/)/, route => route.abort())

  await page.route('**/api/v1/**', async route => {
    const req = route.request()
    const path = new URL(req.url()).pathname.slice('/api/v1'.length)
    const method = req.method()

    if (path === '/auth/login' && method === 'POST') {
      return route.fulfill({ json: { success: true, data: { accessToken: 'fixture-access', refreshToken: 'fixture-refresh', user: profile } } })
    }
    if (path === '/auth/me' && method === 'GET') {
      return route.fulfill({ json: { success: true, data: profile } })
    }
    if (path === '/users/profile' && method === 'PUT') {
      const body = req.postDataJSON()
      profile = { ...profile, fullName: body.fullName, phone: body.phone ?? profile.phone }
      return route.fulfill({ json: { success: true, data: profile } })
    }
    if (path === '/users/change-password' && method === 'POST') {
      const body = req.postDataJSON()
      if (body.currentPassword === 'wrong-pass') {
        return route.fulfill({ status: 401, json: { success: false, message: 'Mật khẩu hiện tại không chính xác' } })
      }
      return route.fulfill({ json: { success: true, message: 'Đổi mật khẩu thành công' } })
    }
    if (path === '/users/addresses' && method === 'GET') {
      return route.fulfill({ json: { success: true, data: addresses } })
    }
    if (path === '/users/addresses' && method === 'POST') {
      const body = req.postDataJSON()
      if (body.isDefault) addresses.forEach(a => (a.isDefault = false))
      const created = {
        id: addresses.length + 1,
        ...body,
        fullAddress: `${body.addressDetail}, ${body.ward}, ${body.district}, ${body.province}`
      }
      addresses.unshift(created)
      return route.fulfill({ status: 201, json: { success: true, data: created } })
    }
    if (/^\/users\/addresses\/\d+\/default$/.test(path) && method === 'PATCH') {
      const id = Number(path.split('/')[3])
      addresses.forEach(a => (a.isDefault = a.id === id))
      addresses.sort((a, b) => Number(b.isDefault) - Number(a.isDefault))
      return route.fulfill({ json: { success: true, data: addresses.find(a => a.id === id) } })
    }
    if (path === '/users/me/points-history') {
      return route.fulfill({ json: { success: true, data: [] } })
    }
    if (path === '/cart') {
      return route.fulfill({
        json: {
          success: true,
          data: {
            items: [{
              id: 1, variantId: 10, productId: 100, productName: 'Laptop Test',
              variantName: '16GB', sku: 'LP-16', price: 20000000, quantity: 1,
              subTotal: 20000000, thumbnailUrl: ''
            }]
          }
        }
      })
    }
    if (path === '/notifications/unread-count') return route.fulfill({ json: { success: true, data: 0 } })
    if (path === '/news') return route.fulfill({ json: { success: true, data: { content: [], totalPages: 0, totalElements: 0 } } })
    return route.fulfill({ json: { success: true, data: [] } })
  })
}

async function loginAsCustomer(page: Page) {
  await page.goto('/news', { waitUntil: 'domcontentloaded' })
  await page.getByRole('button', { name: 'Đăng nhập', exact: true }).click()
  await page.locator('form input[type=email]').fill(customer.email)
  await page.locator('form input[type=password]').fill(password)
  await page.locator('form input[type=checkbox]').check()
  await page.locator('form:has(input[type=email]) button[type=submit]').click()
  await expect(account(page)).toBeVisible()
}

test('USR-02 USR-03 USR-04 USR-05 profile validation and update', async ({ page }) => {
  await mockUserApi(page)
  await loginAsCustomer(page)
  await page.goto('/profile', { waitUntil: 'domcontentloaded' })
  await expect(page.locator('input[disabled]').first()).toHaveValue(customer.email)

  await page.locator('#phone').fill('0|12345678')
  await page.locator('[data-testid="profile-form"] button[type=submit]').click()
  await expect(page.getByText(/không đúng định dạng/)).toBeVisible()

  await page.locator('#fullName').fill('  Quynh Updated  ')
  await page.locator('#phone').fill('0987654321')
  await page.locator('[data-testid="profile-form"] button[type=submit]').click()
  await expect(page.getByText('Cập nhật thông tin thành công')).toBeVisible()
})

test('USR-08 USR-09 (U1) wrong current password keeps user logged in', async ({ page }) => {
  await mockUserApi(page)
  await loginAsCustomer(page)
  await page.goto('/profile?tab=password', { waitUntil: 'domcontentloaded' })

  await page.locator('#currentPassword').fill('wrong-pass')
  await page.locator('#newPassword').fill('NewPass123')
  await page.locator('#confirmPassword').fill('NewPass123')
  await page.locator('[data-testid="password-form"] button[type=submit]').click()

  await expect(page.getByText('Mật khẩu hiện tại không chính xác')).toBeVisible()
  expect(await page.evaluate(() => localStorage.getItem('techstore_access_token'))).toBe('fixture-access')
  await expect(account(page)).toBeVisible()
})

test('USR-22 USR-24 (U5) cart selects default address and prefills user.phone for new address', async ({ page }) => {
  await mockUserApi(page)
  await loginAsCustomer(page)
  await page.goto('/cart', { waitUntil: 'domcontentloaded' })

  await expect(page.getByText('Quynh Default')).toBeVisible()
  await page.getByText('Giao đến địa chỉ mới khác').click()
  await expect(page.locator('input[type="tel"]')).toHaveValue(customer.phone)
})
