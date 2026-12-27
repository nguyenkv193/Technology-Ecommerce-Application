import { describe, it, expect, vi, beforeEach } from 'vitest'
import { mount, flushPromises } from '@vue/test-utils'
import CategoryMegaMenu from '../CategoryMegaMenu.vue'

vi.mock('vue-router', () => ({
  useRoute: () => ({ fullPath: '/' })
}))

vi.mock('@/api/catalogApi', () => ({
  catalogApi: {
    getCategories: vi.fn().mockResolvedValue({
      success: true,
      data: [{ id: 1, name: 'Laptop', slug: 'laptop' }]
    }),
    getBrands: vi.fn().mockResolvedValue({
      success: true,
      data: [{ id: 1, name: 'Apple', slug: 'apple', logoUrl: '/brands/apple.svg' }]
    }),
    getProducts: vi.fn().mockResolvedValue({
      success: true,
      data: { content: [] }
    })
  }
}))

describe('CategoryMegaMenu.vue', () => {
  beforeEach(() => {
    document.body.innerHTML = ''
  })

  it('renders menu trigger button with "Danh mục"', () => {
    const wrapper = mount(CategoryMegaMenu, {
      global: {
        stubs: {
          routerLink: { template: '<a><slot /></a>' },
          teleport: true
        }
      }
    })

    const triggerBtn = wrapper.find('button[aria-label="Mở danh mục thiết bị"]')
    expect(triggerBtn.exists()).toBe(true)
    expect(triggerBtn.text()).toContain('Danh mục')
  })

  it('toggles menu open and close on button click', async () => {
    const wrapper = mount(CategoryMegaMenu, {
      global: {
        stubs: {
          routerLink: { template: '<a><slot /></a>' },
          teleport: true
        }
      }
    })

    const triggerBtn = wrapper.find('button[aria-label="Mở danh mục thiết bị"]')
    
    // Initially closed
    expect(wrapper.text()).not.toContain('Danh mục sản phẩm')

    // Click to open
    await triggerBtn.trigger('click')
    await flushPromises()
    expect(wrapper.text()).toContain('Danh mục sản phẩm')
    expect(wrapper.text()).toContain('Chuyên trang thương hiệu')

    // Click again to close
    await triggerBtn.trigger('click')
    await wrapper.vm.$nextTick()
    expect(wrapper.text()).not.toContain('Danh mục sản phẩm')
  })

  it('closes menu when Escape key is pressed', async () => {
    const wrapper = mount(CategoryMegaMenu, {
      attachTo: document.body,
      global: {
        stubs: {
          routerLink: { template: '<a><slot /></a>' },
          teleport: true
        }
      }
    })

    const triggerBtn = wrapper.find('button[aria-label="Mở danh mục thiết bị"]')
    await triggerBtn.trigger('click')
    await wrapper.vm.$nextTick()
    expect(wrapper.text()).toContain('Danh mục sản phẩm')

    // Press Escape
    const event = new KeyboardEvent('keydown', { key: 'Escape' })
    document.dispatchEvent(event)
    await wrapper.vm.$nextTick()

    expect(wrapper.text()).not.toContain('Danh mục sản phẩm')
    wrapper.unmount()
  })

  it('applies hover-intent delay and avoids closing on click right after hover open', async () => {
    vi.useFakeTimers()
    const origMatchMedia = window.matchMedia
    window.matchMedia = vi.fn().mockImplementation((query) => ({
      matches: true,
      media: query,
      onchange: null,
      addListener: vi.fn(),
      removeListener: vi.fn(),
      addEventListener: vi.fn(),
      removeEventListener: vi.fn(),
      dispatchEvent: vi.fn()
    }))

    try {
      const wrapper = mount(CategoryMegaMenu, {
        global: {
          stubs: {
            routerLink: { template: '<a><slot /></a>' },
            teleport: true
          }
        }
      })

      const container = wrapper.find('.category-menu')
      const triggerBtn = wrapper.find('button[aria-label="Mở danh mục thiết bị"]')

      // Brief pass-through before 180ms should not open the menu
      await container.trigger('mouseenter')
      vi.advanceTimersByTime(100)
      await container.trigger('mouseleave')
      vi.advanceTimersByTime(200)
      await wrapper.vm.$nextTick()
      expect(wrapper.text()).not.toContain('Danh mục sản phẩm')

      // Sustained hover >= 180ms opens the menu
      await container.trigger('mouseenter')
      vi.advanceTimersByTime(180)
      await wrapper.vm.$nextTick()
      expect(wrapper.text()).toContain('Danh mục sản phẩm')

      // Immediate click right after hover-open keeps it open
      vi.advanceTimersByTime(50)
      await triggerBtn.trigger('click')
      await wrapper.vm.$nextTick()
      expect(wrapper.text()).toContain('Danh mục sản phẩm')

      // Subsequent click closes it normally
      await triggerBtn.trigger('click')
      await wrapper.vm.$nextTick()
      expect(wrapper.text()).not.toContain('Danh mục sản phẩm')
    } finally {
      window.matchMedia = origMatchMedia
      vi.useRealTimers()
    }
  })
})
