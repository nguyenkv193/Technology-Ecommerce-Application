import { mount } from '@vue/test-utils'
import { afterEach, expect, it, vi } from 'vitest'
import { uploadAdminImage } from '@/api/uploads'
import ProductImages from '@/components/products/ProductImages.vue'

vi.mock('@/api/uploads', () => ({ uploadAdminImage: vi.fn() }))
afterEach(() => vi.restoreAllMocks())

async function selectPair() {
  vi.spyOn(URL, 'createObjectURL').mockReturnValueOnce('blob:a').mockReturnValueOnce('blob:b')
  const wrapper = mount(ProductImages, { props: { initialUrls: [], disabled: false } })
  const input = wrapper.get('input[type=file]')
  const files = ['a', 'b'].map(name => new File(['data'], name, { type: 'image/png' }))
  Object.defineProperty(input.element, 'files', { value: files })
  await input.trigger('change')
  expect(wrapper.findAll('img')).toHaveLength(2)
  expect(uploadAdminImage).not.toHaveBeenCalled()
  return wrapper
}

it('releases removed and cancelled previews without uploads', async () => {
  const revoke = vi.spyOn(URL, 'revokeObjectURL')
  const wrapper = await selectPair()
  await wrapper.get('button[aria-label]').trigger('click')
  expect(revoke).toHaveBeenCalledWith('blob:a')
  wrapper.unmount()
  expect(revoke).toHaveBeenCalledWith('blob:b')
  expect(uploadAdminImage).not.toHaveBeenCalled()
})

it('uploads cover first on save and retries only failed files', async () => {
  const wrapper = await selectPair()
  await wrapper.get('[aria-pressed=false]').trigger('click')
  const upload = vi.mocked(uploadAdminImage)
  upload.mockResolvedValueOnce('cover').mockRejectedValueOnce(new Error('offline')).mockResolvedValueOnce('other')
  await expect(wrapper.vm.resolveImages()).rejects.toThrow('offline')
  expect(await wrapper.vm.resolveImages()).toEqual([
    { url: 'cover', isThumbnail: true, sortOrder: 0 },
    { url: 'other', isThumbnail: false, sortOrder: 1 }
  ])
  expect(upload.mock.calls.map(([file]) => file.name)).toEqual(['b', 'a', 'a'])
  wrapper.unmount()
})
