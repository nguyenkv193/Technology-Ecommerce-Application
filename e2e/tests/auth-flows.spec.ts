import { expect, test, type Page } from '@playwright/test'

const admin = 'http://localhost:3001'
const customer = { id: 101, fullName: 'Quynh Test', email: 'qa@example.com', role: 'USER', status: 'ACTIVE' }
const manager = { ...customer, id: 102, email: 'manager@example.com', role: 'ADMIN' }
const password = 'fixture-only'
const submit = (page: Page) => page.locator('form:has(input[type=email]) button[type=submit]')
const terms = (page: Page) => page.locator('form input[type=checkbox]')
const guest = (page: Page) => page.getByRole('button', { name: 'Đăng nhập', exact: true })
const account = (page: Page) => page.locator('button').filter({ hasText: customer.fullName }).first()

// Browser contracts only. No credentials or writes are sent to a running API.
async function api(page: Page, user = customer) {
  const calls: string[] = []
  await page.route(/^https?:\/\/(?!localhost:300[01]\/)/, route => route.abort())
  await page.route('**/api/v1/**', async route => {
    const path = new URL(route.request().url()).pathname.slice('/api/v1'.length)
    calls.push(path)
    const data = ['/auth/login', '/auth/register', '/auth/oauth2/exchange'].includes(path)
      ? { accessToken: 'fixture-access', refreshToken: 'fixture-refresh', user }
      : ['/auth/me', '/users/profile'].includes(path) ? user
      : path === '/cart' ? { items: [] }
      : path === '/notifications/unread-count' ? 0
      : path === '/news' ? { content: [], totalPages: 0, totalElements: 0 } : []
    await route.fulfill({ status: path === '/auth/register' ? 201 : 200, json: { success: true, data } })
  })
  return calls
}

async function open(page: Page, register = false) {
  await page.goto('/news', { waitUntil: 'domcontentloaded' })
  await guest(page).click()
  if (register) {
    await page.getByRole('button', { name: 'Đăng ký', exact: true }).click()
    await page.getByLabel('Họ và tên').fill(customer.fullName)
  }
  await page.locator('form input[type=email]').fill(customer.email)
  await page.locator('form input[type=password]').fill(password)
}

async function login(page: Page) {
  await open(page)
  await terms(page).check()
  await submit(page).click()
  await expect(account(page)).toBeVisible()
}

async function logout(page: Page) {
  await account(page).click()
  await page.getByRole('button', { name: 'Đăng xuất', exact: true }).click()
  await expect(guest(page)).toBeVisible()
}

test('LOG-01 fresh login has no preset account', async ({ page }) => {
  await api(page)
  await page.goto('/news', { waitUntil: 'domcontentloaded' })
  await guest(page).click()
  await expect(terms(page)).not.toBeChecked()
  // Never display the preset password in assertion messages.
  expect(await page.locator('form input[type=password]').inputValue().then(v => v.length)).toBe(0)
  await expect(page.locator('form input[type=email]')).toHaveValue('')

  const field = page.getByLabel('Mật khẩu', { exact: true })
  await page.locator('form input[type=email]').fill(customer.email)
  await field.fill(password)
  await field.locator('..').locator('button').click()
  await expect(field).toHaveAttribute('type', 'text')
  await terms(page).check()
  await page.getByTitle('Đóng (Esc)').click()
  await expect(field).toBeHidden()
  await guest(page).click()
  await expect(field).toHaveAttribute('type', 'password')
  await expect(field).toHaveValue('')
  await expect(page.locator('form input[type=email]')).toHaveValue('')
  await expect(terms(page)).not.toBeChecked()
})

for (const register of [true, false]) {
  test(register ? 'REG-01 REG-11 REG-12 registration' : 'LOG-02 LOG-04 login', async ({ page }) => {
    const calls = await api(page)
    await open(page, register)
    const path = register ? '/auth/register' : '/auth/login'
    await expect(submit(page)).toBeDisabled()
    expect(calls).not.toContain(path)
    await terms(page).check()
    if (register) {
      let release!: () => void
      const gate = new Promise<void>(resolve => { release = resolve })
      await page.route('**/auth/register', async route => { await gate; await route.fallback() })
      const request = page.waitForRequest('**/auth/register')
      await submit(page).click()
      await request
      try {
        await expect(submit(page)).toBeDisabled()
        await submit(page).evaluate(button => (button as HTMLButtonElement).click())
      } finally { release() }
    }
    else await submit(page).click()
    await expect(account(page)).toBeVisible()
    expect(calls.filter(p => p === path)).toHaveLength(1)
    await page.reload({ waitUntil: 'domcontentloaded' })
    await expect(account(page)).toBeVisible()
    await expect.poll(() => calls.includes('/auth/me')).toBe(true)
  })

  test(register ? 'REG-04 invalid fields' : 'LOG-03 invalid fields', async ({ page }) => {
    const calls = await api(page)
    await open(page, register)
    await terms(page).check()
    if (register) await page.getByLabel('Họ và tên').clear()
    await page.locator('form input[type=email]').fill('bad')
    await page.locator('form input[type=password]').fill('short')
    await submit(page).click()
    await expect(page.locator('.modal-card form')).toContainText('không đúng định dạng')
    await expect(page.locator('.modal-card form')).toContainText('ít nhất 6')
    if (register) await expect(page.locator('.modal-card form')).toContainText('Vui lòng nhập họ và tên')
    expect(calls.some(p => p.startsWith('/auth/'))).toBeFalsy()
  })
}

for (const phone of ['0312345678', '+84 312 345 678']) {
  test((phone.startsWith('+') ? 'REG-10' : 'REG-08') + ' phone matches backend contract', async ({ page }) => {
    await api(page)
    await open(page, true)
    await page.getByLabel('Số điện thoại').fill(phone)
    await terms(page).check()
    const request = page.waitForRequest('**/auth/register')
    await submit(page).click()
    expect((await request).postDataJSON().phone).toBe(phone.replace(/\s/g, ''))
  })
}

test('LOG-08 connection failure and retry', async ({ page }) => {
  await api(page)
  await page.route('**/auth/login', route => route.abort(), { times: 1 })
  await open(page)
  await terms(page).check()
  await submit(page).click()
  await expect(page.getByText(/Không thể kết nối/).first()).toBeVisible()
  await page.locator('form input[type=password]').fill('retry-fixture')
  await submit(page).click()
  await expect(account(page)).toBeVisible()
})

test('LOG-10 visibility and support', async ({ page }) => {
  await api(page)
  await open(page)
  const field = page.getByLabel('Mật khẩu', { exact: true })
  for (const type of ['text', 'password']) {
    await field.locator('..').locator('button').click()
    await expect(field).toHaveAttribute('type', type)
    await expect(field).toHaveValue(password)
  }
  await page.getByText('Quên mật khẩu?').click()
  await expect(page.getByText(/support@techstore.vn/).first()).toBeVisible()
})

test('LOG-11 logout clears guest session', async ({ page }) => {
  await api(page)
  await login(page)
  await logout(page)
  await page.reload({ waitUntil: 'domcontentloaded' })
  await expect(guest(page)).toBeVisible()
  expect(await page.evaluate(() => ['techstore_access_token','techstore_refresh_token','techstore_user']
    .every(k => localStorage.getItem(k) === null))).toBe(true)
})

test('GGL-01 consent before Google redirect', async ({ page }) => {
  await api(page)
  await page.route('**/oauth2/authorization/google', route => route.fulfill({ body: 'Google stub', contentType: 'text/html' }))
  await open(page)
  const google = page.getByText('Tiếp tục với Google')
  await google.click()
  await expect(page.getByText(/Vui lòng xác nhận đồng ý/).first()).toBeVisible()
  await terms(page).check()
  await google.click()
  await expect(page).toHaveURL(/\/oauth2\/authorization\/google$/)
})

test('GGL-07 exchange and clear URL', async ({ page }) => {
  const calls = await api(page)
  await page.goto('/oauth2/callback?code=fixture')
  await expect(page).toHaveURL('http://localhost:3000/')
  await expect(account(page)).toBeVisible()
  expect(calls.filter(p => p === '/auth/oauth2/exchange')).toHaveLength(1)
})

test('GGL-08 cancelled or missing code', async ({ page }) => {
  const calls = await api(page)
  for (const query of ['', '?error=cancelled']) {
    await page.goto('/oauth2/callback' + query)
    await expect(page.getByText('Đăng nhập chưa thành công')).toBeVisible()
  }
  expect(calls).not.toContain('/auth/oauth2/exchange')
})

test('ADM-01 guest redirected', async ({ page }) => {
  await api(page)
  for (const path of ['/users', '/orders']) {
    await page.goto(admin + path)
    await expect(page).toHaveURL(admin + '/login')
  }
})

async function adminLogin(page: Page, user = manager) {
  await api(page, user)
  await page.goto(admin + '/login')
  await page.locator('#admin-login-email').fill(user.email)
  await page.locator('#admin-login-password').fill(password)
  await submit(page).click()
}

test('ADM-02 reject ordinary user', async ({ page }) => {
  await adminLogin(page, customer)
  await expect(page.getByText(/không có quyền truy cập/).first()).toBeVisible()
  expect(await page.evaluate(() => localStorage.getItem('techstore_admin_token'))).toBeNull()
})

test('ADM-03 opening login with existing admin session', async ({ page }) => {
  await adminLogin(page)
  await expect(page).toHaveURL(admin + '/')
  await page.goto(admin + '/login')
  await expect(page).toHaveURL(admin + '/')
})

test('ADM-05 admin expiry', async ({ page }) => {
  await adminLogin(page)
  await expect(page).toHaveURL(admin + '/')
  await page.route('**/users/profile', route => route.fulfill({ status: 401, json: { success: false } }))
  await page.reload({ waitUntil: 'domcontentloaded' })
  await expect(page).toHaveURL(admin + '/login')
  expect(await page.evaluate(() => localStorage.getItem('techstore_admin_token'))).toBeNull()
})

test('ADM-06 separate admin and customer origins', async ({ page, context }) => {
  await api(page)
  await login(page)
  const office = await context.newPage()
  await adminLogin(office)
  await expect(office).toHaveURL(admin + '/')
  await logout(page)
  await office.reload()
  await expect(office).toHaveURL(admin + '/')
  expect(await office.evaluate(() => !!localStorage.getItem('techstore_admin_token'))).toBe(true)
})


test('SES-05 unauthorized profile clears session', async ({ page }) => {
  await api(page)
  await login(page)
  await page.route('**/auth/me', route => route.fulfill({ status: 401, json: { success: false } }))
  await page.reload({ waitUntil: 'domcontentloaded' })
  await expect(guest(page)).toBeVisible()
  expect(await page.evaluate(() => localStorage.getItem('techstore_refresh_token'))).toBeNull()
})

test('SES-06 transient outage should not erase session', async ({ page }) => {
  await api(page)
  await login(page)
  await page.route('**/auth/me', route => route.abort())
  const failed = page.waitForEvent('requestfailed', req => req.url().endsWith('/auth/me'))
  await page.reload({ waitUntil: 'domcontentloaded' })
  await failed
  await page.unroute('**/auth/me')
  await page.reload({ waitUntil: 'domcontentloaded' })
  await expect(account(page)).toBeVisible()
})

test('SES-07 switching users after logout', async ({ page }) => {
  await api(page)
  await login(page)
  await logout(page)
  const other = { ...customer, id: 103, fullName: 'Second User', email: 'other@example.com' }
  await api(page, other)
  await open(page)
  await page.locator('form input[type=email]').fill(other.email)
  await terms(page).check()
  await submit(page).click()
  await expect(page.locator('button').filter({ hasText: other.fullName }).first()).toBeVisible()
  await page.goto('/profile', { waitUntil: 'domcontentloaded' })
  await expect(page.locator('input[disabled]').first()).toHaveValue(other.email)
  for (const path of ['/cart', '/wishlist']) {
    await page.goto(path, { waitUntil: 'domcontentloaded' })
    await expect(page.locator('button').filter({ hasText: other.fullName }).first()).toBeVisible()
    await expect(account(page)).toHaveCount(0)
  }
  await expect(account(page)).toHaveCount(0)
})

test('REG-05 REG-06 reject invalid trimmed name lengths', async ({ page }) => {
  const calls = await api(page)
  await open(page, true)
  await terms(page).check()
  for (const [value, error] of [
    ['   ', 'Vui lòng nhập họ và tên'],
    [' A ', 'Họ và tên tối thiểu 2 ký tự'],
    ['A'.repeat(101), 'Họ và tên tối đa 100 ký tự'],
  ]) {
    await page.getByLabel('Họ và tên').fill(value)
    await submit(page).click()
    await expect(page.locator('.modal-card form')).toContainText(error)
  }
  expect(calls).not.toContain('/auth/register')
})

for (const length of [2, 51, 100]) {
  test('REG-05 submits trimmed name of length ' + length, async ({ page }) => {
    await api(page)
    await open(page, true)
    const name = length === 2 ? 'An' : 'An  ' + 'A'.repeat(length - 4)
    await page.getByLabel('Họ và tên').fill('  ' + name + '\u00a0')
    await terms(page).check()
    const request = page.waitForRequest('**/auth/register', { timeout: 7000 })
    await submit(page).click()
    expect((await request).postDataJSON().fullName).toBe(name)
    await expect(account(page)).toBeVisible()
  })
}

for (const length of [5, 6, 32, 33]) {
  test('REG-07 registration password length ' + length, async ({ page }) => {
    const calls = await api(page)
    await open(page, true)
    await page.getByLabel('Mật khẩu đăng ký').fill('a'.repeat(length))
    await terms(page).check()
    await submit(page).click()
    if (length === 5 || length === 33) {
      const error = length === 5 ? 'Mật khẩu phải chứa ít nhất 6 ký tự' : 'Mật khẩu tối đa 32 ký tự'
      await expect(page.locator('.modal-card form')).toContainText(error)
      expect(calls).not.toContain('/auth/register')
    } else {
      await expect(account(page)).toBeVisible()
      expect(calls.filter(path => path === '/auth/register')).toHaveLength(1)
    }
  })
}

test('REG-09 invalid phone rejected by client', async ({ page }) => {
  const calls = await api(page)
  await open(page, true)
  await terms(page).check()
  for (const phone of ['0|12345678', '+84|12345678']) {
    await page.getByLabel('Số điện thoại').fill(phone)
    await submit(page).click()
    await expect(page.locator('.modal-card form')).toContainText('Số điện thoại không hợp lệ')
  }
  expect(calls).not.toContain('/auth/register')
})
