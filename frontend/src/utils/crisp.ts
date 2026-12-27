import { storeConfig } from '@/storeConfig'

declare global {
  interface Window {
    $crisp?: unknown[][]
    CRISP_WEBSITE_ID?: string
    CRISP_RUNTIME_CONFIG?: {
      locale?: string
    }
  }
}

let crispGreeted = false

export function isCrispEnabled(): boolean {
  return Boolean((storeConfig.crisp || '').trim())
}

export function initCrisp(): void {
  const crispWebsiteId = (storeConfig.crisp || '').trim()
  if (!crispWebsiteId || document.getElementById('crisp-script')) return

  window.$crisp = window.$crisp || []
  window.CRISP_WEBSITE_ID = crispWebsiteId
  window.CRISP_RUNTIME_CONFIG = { locale: 'vi' }
  window.$crisp.push(['do', 'chat:hide'])
  window.$crisp.push([
    'on',
    'chat:closed',
    () => {
      window.$crisp?.push(['do', 'chat:hide'])
    }
  ])

  const script = document.createElement('script')
  script.id = 'crisp-script'
  script.async = true
  script.src = 'https://client.crisp.chat/l.js'
  document.head.appendChild(script)
}

export function openCrispChat(prefillMessage?: string): boolean {
  if (!isCrispEnabled()) return false

  initCrisp()
  window.$crisp = window.$crisp || []
  window.$crisp.push(['do', 'chat:show'])
  window.$crisp.push(['do', 'chat:open'])

  if (!crispGreeted) {
    crispGreeted = true
    window.$crisp.push([
      'do',
      'message:show',
      ['text', 'Xin chào! Nhân viên TechStore sẵn sàng hỗ trợ bạn. Bạn cần tư vấn sản phẩm hay đơn hàng nào ạ?']
    ])
  }

  const trimmed = prefillMessage?.trim()
  if (trimmed) {
    window.$crisp.push(['set', 'message:text', [trimmed]])
  }

  return true
}

export function __resetCrispStateForTest(): void {
  crispGreeted = false
}
