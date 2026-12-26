import { defineStore } from 'pinia'
import type { Product } from '@/types'

export const useProductCache = defineStore('productCache', {
  state: () => ({ last: null as Product | null, expiresAt: 0 }),
  actions: {
    get(id: number) {
      return this.last?.id === id && Date.now() < this.expiresAt ? this.last : null
    },
    save(product: Product) {
      this.last = product
      this.expiresAt = Date.now() + 30_000
    }
  }
})
