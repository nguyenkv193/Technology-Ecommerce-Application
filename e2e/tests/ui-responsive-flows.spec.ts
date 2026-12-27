import { expect, test, type Page } from '@playwright/test'

async function mockUiApi(page: Page, productsStatus = 200) {
  await page.route(/^https?:\/\/(?!localhost:300[01]\/)/, route => route.abort())
  await page.route('**/api/v1/**', async route => {
    const path = new URL(route.request().url()).pathname.slice('/api/v1'.length)
    if (path === '/products' && productsStatus !== 200) {
      return route.fulfill({ status: productsStatus, json: { success: false, message: 'Server error' } })
    }
    if (path === '/products') {
      return route.fulfill({
        json: { success: true, data: { content: [], page: 0, size: 9, totalPages: 1, totalElements: 0, last: true } }
      })
    }
    if (path === '/categories' || path === '/brands' || path === '/banners') {
      return route.fulfill({ json: { success: true, data: [] } })
    }
    if (path === '/news') {
      return route.fulfill({ json: { success: true, data: { content: [], totalPages: 0, totalElements: 0 } } })
    }
    if (path === '/cart') return route.fulfill({ json: { success: true, data: { items: [] } } })
    if (path === '/notifications/unread-count') return route.fulfill({ json: { success: true, data: 0 } })
    return route.fulfill({ json: { success: true, data: [] } })
  })
}

for (const width of [320, 390, 768, 1440]) {
  test(`UI responsive no horizontal overflow at ${width}px`, async ({ page }) => {
    await page.setViewportSize({ width, height: 800 })
    await mockUiApi(page)
    await page.goto('/', { waitUntil: 'domcontentloaded' })
    await expect(page.locator('header, nav').first()).toBeVisible()
    const homeOverflow = await page.evaluate(() => document.documentElement.scrollWidth - window.innerWidth)
    expect(homeOverflow).toBeLessThanOrEqual(2)

    await page.goto('/products', { waitUntil: 'domcontentloaded' })
    await expect(page.getByText('Danh Mục Sản Phẩm Công Nghệ')).toBeVisible()
    const catalogOverflow = await page.evaluate(() => document.documentElement.scrollWidth - window.innerWidth)
    expect(catalogOverflow).toBeLessThanOrEqual(2)
  })
}

test('UI keyboard Escape closes login modal and reduced-motion + API 500 does not hang', async ({ page }) => {
  await page.emulateMedia({ reducedMotion: 'reduce' })
  await mockUiApi(page, 500)
  await page.goto('/products', { waitUntil: 'domcontentloaded' })
  await expect(page.getByText('Không tìm thấy sản phẩm phù hợp')).toBeVisible()

  await page.getByRole('navigation').getByRole('button', { name: 'Đăng nhập', exact: true }).click()
  const emailInput = page.locator('form input[type=email]')
  await expect(emailInput).toBeVisible()
  await page.keyboard.press('Escape')
  await expect(emailInput).toBeHidden()
})
