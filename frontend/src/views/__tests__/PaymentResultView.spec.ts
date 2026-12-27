import { beforeEach, describe, expect, it, vi } from 'vitest'
import { mount, flushPromises } from '@vue/test-utils'
import PaymentResultView from '../PaymentResultView.vue'
import { orderApi } from '@/api/orderApi'

let mockQuery: Record<string, string> = {}

vi.mock('vue-router', () => ({
  useRoute: () => ({ query: mockQuery })
}))
vi.mock('@/api/orderApi', () => ({
  orderApi: { confirmSandboxPayment: vi.fn() }
}))
vi.mock('vue-sonner', () => ({
  toast: { success: vi.fn(), error: vi.fn(), info: vi.fn() }
}))

describe('PaymentResultView.vue (PAY-12 / P4)', () => {
  beforeEach(() => {
    vi.clearAllMocks()
    mockQuery = {
      gateway: 'VNPAY',
      simulated: 'true',
      orderCode: 'ORDPAY1',
      amount: '10000000'
    }
  })

  it('PAY-12 (P4): guards submitSimulated against duplicate clicks before DOM updates', async () => {
    let resolveConfirm!: (value: any) => void
    vi.mocked(orderApi.confirmSandboxPayment).mockReturnValueOnce(new Promise(resolve => { resolveConfirm = resolve }))

    const wrapper = mount(PaymentResultView, {
      global: { stubs: { routerLink: { template: '<a><slot /></a>' } } }
    })

    const btn = wrapper.findAll('button').find(b => b.text().includes('Thanh toán thành công'))!
    btn.trigger('click')
    btn.trigger('click')
    await flushPromises()

    expect(orderApi.confirmSandboxPayment).toHaveBeenCalledTimes(1)

    resolveConfirm({ success: true, data: {} })
    await flushPromises()
    expect(wrapper.text()).toContain('Thanh toán thành công!')
  })

  it('shows failure card when simulated payment is cancelled', async () => {
    vi.mocked(orderApi.confirmSandboxPayment).mockResolvedValueOnce({ success: true, data: {} } as any)
    const wrapper = mount(PaymentResultView, {
      global: { stubs: { routerLink: { template: '<a><slot /></a>' } } }
    })

    const failBtn = wrapper.findAll('button').find(b => b.text().includes('Hủy / Thất bại'))!
    await failBtn.trigger('click')
    await flushPromises()
    expect(wrapper.text()).toContain('Thanh toán chưa hoàn tất')
  })
})
