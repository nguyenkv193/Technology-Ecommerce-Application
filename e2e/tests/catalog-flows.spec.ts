import { expect, test, type Page } from '@playwright/test'

const sampleProducts = [
  {
    id: 1,
    name: 'Điện thoại Test 128GB',
    slug: 'dien-thoai-test-128gb',
    description: 'Smartphone test',
    category: { id: 10, name: 'Điện thoại', slug: 'dien-thoai' },
    brand: { id: 20, name: 'Apple', slug: 'apple' },
    status: 'ACTIVE',
    minPrice: 12_000_000,
    maxPrice: 18_000_000,
    totalStock: 5,
    thumbnailUrl: '',
    images: [],
    attributes: [{ id: 1, name: 'Chip', value: 'A18' }],
    variants: [
      { id: 11, productId: 1, sku: 'DT-128', name: '128GB', price: 12_000_000, stock: 5, status: 'ACTIVE' },
      { id: 12, productId: 1, sku: 'DT-256', name: '256GB', price: 18_000_000, stock: 2, status: 'ACTIVE' }
    ]
  }
]

async function mockCatalogApi(page: Page) {
  await page.route(/^https?:\/\/(?!localhost:300[01]\/)/, route => route.abort())
  await page.route('**/api/v1/**', async route => {
    const req = route.request()
    const url = new URL(req.url())
    const path = url.pathname.slice('/api/v1'.length)

    if (path === '/categories') {
      return route.fulfill({ json: { success: true, data: [{ id: 10, name: 'Điện thoại', slug: 'dien-thoai' }] } })
    }
    if (path === '/brands') {
      return route.fulfill({ json: { success: true, data: [{ id: 20, name: 'Apple', slug: 'apple' }] } })
    }
    if (path === '/products' && req.method() === 'GET') {
      const keyword = (url.searchParams.get('keyword') || '').toLowerCase()
      const maxPrice = url.searchParams.get('maxPrice') ? Number(url.searchParams.get('maxPrice')) : null
      const filtered = sampleProducts.filter(p => {
        if (keyword && !p.name.toLowerCase().includes(keyword)) return false
        if (maxPrice !== null && p.minPrice > maxPrice) return false
        return true
      })
      return route.fulfill({
        json: {
          success: true,
          data: { content: filtered, page: 0, size: 9, totalPages: 1, totalElements: filtered.length, last: true }
        }
      })
    }
    if (path === '/products/1') {
      return route.fulfill({ json: { success: true, data: sampleProducts[0] } })
    }
    if (path === '/products/1/storefront') {
      return route.fulfill({
        json: {
          success: true,
          data: {
            storySections: [],
            media: {},
            promotions: [],
            paymentOffers: [],
            bundleOffers: [],
            installmentPlans: [],
            tradeInOffers: [],
            cityAvailability: [],
            storePolicy: {},
            faqs: []
          }
        }
      })
    }
    if (path === '/reviews/product/1') {
      return route.fulfill({ json: { success: true, data: { content: [], totalPages: 0, totalElements: 0 } } })
    }
    if (path === '/reviews/product/1/summary') {
      return route.fulfill({ json: { success: true, data: { averageRating: 0, totalReviews: 0 } } })
    }
    if (path === '/cart') return route.fulfill({ json: { success: true, data: { items: [] } } })
    if (path === '/notifications/unread-count') return route.fulfill({ json: { success: true, data: 0 } })
    return route.fulfill({ json: { success: true, data: [] } })
  })
}

test('CAT-10 search, filter, variant switch and browser Back preserves URL filter', async ({ page }) => {
  await mockCatalogApi(page)
  await page.goto('/products?keyword=Điện+thoại', { waitUntil: 'domcontentloaded' })
  await expect(page.getByText('Điện thoại Test 128GB')).toBeVisible()

  // Apply price filter
  const priceBtn = page.getByRole('button', { name: 'Dưới 15 triệu' })
  if (await priceBtn.isVisible()) {
    await priceBtn.click()
  } else {
    await page.getByRole('button', { name: /Bộ lọc/ }).click()
    await page.getByRole('button', { name: 'Dưới 15 triệu' }).click()
    await page.getByRole('button', { name: 'Áp dụng bộ lọc' }).click()
  }

  // Navigate to product detail and switch variant
  await page.getByText('Điện thoại Test 128GB').first().click()
  await expect(page.getByText('12.000.000').first()).toBeVisible()
  await page.getByRole('button', { name: /256GB/ }).click()
  await expect(page.getByText('18.000.000').first()).toBeVisible()

  // Go back and expect maxPrice=15000000 preserved in URL
  await page.goBack()
  await expect(page).toHaveURL(/maxPrice=15000000/)
})

test('CAT-10 empty search state and reset filters', async ({ page }) => {
  await mockCatalogApi(page)
  await page.goto('/products?keyword=khong-ton-tai', { waitUntil: 'domcontentloaded' })
  await expect(page.getByText('Không tìm thấy sản phẩm phù hợp')).toBeVisible()
  await page.getByRole('button', { name: 'Xóa bộ lọc' }).click()
  await expect(page.getByText('Điện thoại Test 128GB')).toBeVisible()
})
