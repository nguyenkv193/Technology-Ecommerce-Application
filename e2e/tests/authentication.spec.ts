import { test, expect } from '@playwright/test'

test('guest can open login and switch to registration', async ({ page }) => {
  await page.goto('/')
  await page.getByRole('button', { name: 'Đăng nhập', exact: true }).click()
  await expect(page.getByPlaceholder('name@example.com')).toBeVisible()
  await expect(page.getByPlaceholder('••••••••', { exact: true })).toHaveAttribute('type', 'password')
  await page.getByRole('button', { name: 'Đăng ký', exact: true }).click()
  await expect(page.getByPlaceholder('Nguyễn Văn A')).toBeVisible()
})
