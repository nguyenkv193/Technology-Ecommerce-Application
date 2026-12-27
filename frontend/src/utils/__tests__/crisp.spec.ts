import { describe, it, expect, beforeEach, vi } from 'vitest'

vi.mock('@/storeConfig', () => ({
  storeConfig: {
    crisp: 'test-website-id'
  }
}))

import { openCrispChat, isCrispEnabled, __resetCrispStateForTest } from '../crisp'

describe('crisp helper', () => {
  beforeEach(() => {
    window.$crisp = undefined
    window.CRISP_WEBSITE_ID = undefined
    window.CRISP_RUNTIME_CONFIG = undefined
    document.getElementById('crisp-script')?.remove()
    __resetCrispStateForTest()
  })

  it('reports enabled when crisp website id is configured', () => {
    expect(isCrispEnabled()).toBe(true)
  })

  it('opens Crisp chat, greets only once, and prefills the message input', () => {
    const first = openCrispChat('Tôi muốn tư vấn trả góp cho iPhone 17.')
    expect(first).toBe(true)
    expect(window.$crisp).toContainEqual(['do', 'chat:show'])
    expect(window.$crisp).toContainEqual(['do', 'chat:open'])
    expect(window.$crisp).toContainEqual([
      'do',
      'message:show',
      ['text', 'Xin chào! Nhân viên TechStore sẵn sàng hỗ trợ bạn. Bạn cần tư vấn sản phẩm hay đơn hàng nào ạ?']
    ])
    expect(window.$crisp).toContainEqual([
      'set',
      'message:text',
      ['Tôi muốn tư vấn trả góp cho iPhone 17.']
    ])

    const greetingCountFirst = window.$crisp!.filter(cmd => cmd[0] === 'do' && cmd[1] === 'message:show').length
    expect(greetingCountFirst).toBe(1)

    openCrispChat('Tôi muốn tư vấn thu cũ đổi mới.')
    const greetingCountSecond = window.$crisp!.filter(cmd => cmd[0] === 'do' && cmd[1] === 'message:show').length
    expect(greetingCountSecond).toBe(1)
    expect(window.$crisp).toContainEqual([
      'set',
      'message:text',
      ['Tôi muốn tư vấn thu cũ đổi mới.']
    ])
  })
})
