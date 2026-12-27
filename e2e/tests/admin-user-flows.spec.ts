import { expect, test, type Page } from '@playwright/test'

const storefrontUrl = 'http://localhost:3000'
const adminUrl = 'http://localhost:3001'

const customer = {
  id: 201,
  fullName: 'Khach Block Test',
  email: 'block-qa@example.com',
  phone: '0912345678',
  role: 'USER',
  status: 'ACTIVE' as 'ACTIVE' | 'BLOCKED',
  authProvider: 'LOCAL',
  createdAt: '2026-11-10T10:00:00Z'
}

const adminUser = {
  id: 1,
  fullName: 'Admin QA',
  email: 'admin-qa@example.com',
  role: 'ADMIN',
  status: 'ACTIVE' as const,
  authProvider: 'LOCAL',
  createdAt: '2026-11-01T10:00:00Z'
}

const password = 'fixture-only'
const submit = (page: Page) => page.locator('form:has(input[type=email]) button[type=submit]')
const guestBtn = (page: Page) => page.getByRole('navigation').getByRole('button', { name: 'Đăng nhập', exact: true })
const customerMenuBtn = (page: Page) => page.locator('button').filter({ hasText: customer.fullName }).first()

test('ADMU-09 blocking customer in admin revokes storefront session until unblocked', async ({ page, context }) => {
  let customerStatus: 'ACTIVE' | 'BLOCKED' = 'ACTIVE'

  const setupRoutes = async (target: Page) => {
    await target.route(/^https?:\/\/(?!localhost:300[01]\/)/, route => route.abort())
    await target.route('**/api/v1/**', async route => {
      const req = route.request()
      const path = new URL(req.url()).pathname.slice('/api/v1'.length)
      const method = req.method()

      if (path === '/auth/login' && method === 'POST') {
        const body = req.postDataJSON()
        if (body.email === adminUser.email) {
          return route.fulfill({
            json: { success: true, data: { accessToken: 'admin-token', refreshToken: 'admin-refresh', user: adminUser } }
          })
        }
        if (body.email === customer.email) {
          if (customerStatus === 'BLOCKED') {
            return route.fulfill({
              status: 403,
              json: { success: false, message: 'Tài khoản của bạn đã bị khóa, vui lòng liên hệ quản trị viên' }
            })
          }
          return route.fulfill({
            json: { success: true, data: { accessToken: 'cust-token', refreshToken: 'cust-refresh', user: { ...customer, status: customerStatus } } }
          })
        }
      }

      if (path === '/auth/me' || path === '/users/profile') {
        const auth = req.headers()['authorization'] || ''
        if (auth.includes('admin-token')) {
          return route.fulfill({ json: { success: true, data: adminUser } })
        }
        if (customerStatus === 'BLOCKED') {
          return route.fulfill({
            status: 401,
            json: { success: false, message: 'Tài khoản đã bị khóa' }
          })
        }
        return route.fulfill({ json: { success: true, data: { ...customer, status: customerStatus } } })
      }

      if (path === '/users/admin' && method === 'GET') {
        return route.fulfill({
          json: {
            success: true,
            data: {
              content: [adminUser, { ...customer, status: customerStatus }],
              page: 0,
              size: 10,
              totalElements: 2,
              totalPages: 1,
              last: true
            }
          }
        })
      }

      if (path === `/users/admin/${customer.id}` && method === 'PATCH') {
        const body = req.postDataJSON()
        if (body.status === 'BLOCKED' || body.status === 'ACTIVE') {
          customerStatus = body.status
        }
        return route.fulfill({ json: { success: true, data: { ...customer, status: customerStatus } } })
      }

      if (path === '/cart') return route.fulfill({ json: { success: true, data: { items: [] } } })
      if (path === '/notifications/unread-count') return route.fulfill({ json: { success: true, data: 0 } })
      if (path === '/news') return route.fulfill({ json: { success: true, data: { content: [], totalPages: 0, totalElements: 0 } } })
      return route.fulfill({ json: { success: true, data: [] } })
    })
  }

  const office = await context.newPage()
  await setupRoutes(page)
  await setupRoutes(office)

  // 1. Customer logs in on Storefront
  await page.goto(`${storefrontUrl}/news`, { waitUntil: 'domcontentloaded' })
  await guestBtn(page).click()
  await page.locator('form input[type=email]').fill(customer.email)
  await page.locator('form input[type=password]').fill(password)
  await page.locator('form input[type=checkbox]').check()
  await submit(page).click()
  await expect(customerMenuBtn(page)).toBeVisible()

  // 2. Admin logs in and blocks customer
  await office.goto(`${adminUrl}/login`, { waitUntil: 'domcontentloaded' })
  await office.locator('#admin-login-email').fill(adminUser.email)
  await office.locator('#admin-login-password').fill(password)
  await submit(office).click()
  await expect(office).toHaveURL(`${adminUrl}/`)

  await office.goto(`${adminUrl}/users`, { waitUntil: 'domcontentloaded' })
  await expect(office.getByText(customer.fullName)).toBeVisible()

  const customerRow = office.locator('tr', { hasText: customer.email })
  await customerRow.getByRole('button', { name: 'Khóa', exact: true }).click()
  await expect(office.getByText('Khóa tài khoản người dùng?')).toBeVisible()
  await office.getByRole('button', { name: 'Khóa tài khoản', exact: true }).click()
  await expect(customerRow.getByText('Đã khóa')).toBeVisible()

  // 3. Storefront active session is revoked on next authenticated call
  await page.goto(`${storefrontUrl}/profile`, { waitUntil: 'domcontentloaded' })
  await expect(guestBtn(page)).toBeVisible()

  // 4. Customer tries to log in again while BLOCKED -> rejected
  await guestBtn(page).click()
  await page.locator('form input[type=email]').fill(customer.email)
  await page.locator('form input[type=password]').fill(password)
  await page.locator('form input[type=checkbox]').check()
  await submit(page).click()
  await expect(page.getByText(/đã bị khóa/i).first()).toBeVisible()
  await expect(customerMenuBtn(page)).toBeHidden()

  // 5. Admin unblocks customer
  await customerRow.getByRole('button', { name: 'Mở khóa', exact: true }).click()
  await expect(office.getByText('Mở khóa tài khoản người dùng?')).toBeVisible()
  await office.getByRole('dialog').getByRole('button', { name: 'Mở khóa', exact: true }).click()
  await expect(customerRow.getByText('Hoạt động')).toBeVisible()

  // 6. Customer can log in again
  await submit(page).click()
  await expect(customerMenuBtn(page)).toBeVisible()
})
