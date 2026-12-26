import { defineConfig } from '@playwright/test'
import config from './playwright.config'

export default defineConfig(config, {
  outputDir: './test-results-video',
  reporter: [['list'], ['html', { open: 'never', outputFolder: 'playwright-report-video' }]],
  use: { video: 'on' },
})
