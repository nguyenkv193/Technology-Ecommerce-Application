import { createRouter, createWebHistory, type RouteRecordRaw } from 'vue-router'
import { useAdminAuthStore } from '@/stores/auth'

const routes: Array<RouteRecordRaw> = [
  {
    path: '/login',
    name: 'login',
    component: () => import('@/views/LoginView.vue'),
    meta: { public: true }
  },
  {
    path: '/',
    component: () => import('@/layouts/AdminLayout.vue'),
    meta: { requiresAuth: true },
    children: [
      {
        path: '',
        name: 'dashboard',
        component: () => import('@/views/DashboardView.vue'),
        meta: { title: 'Dashboard Tổng quan' }
      },
      {
        path: 'products',
        name: 'products',
        component: () => import('@/views/products/ProductListView.vue'),
        meta: { title: 'Quản lý Sản phẩm' }
      },
      {
        path: 'products/create',
        name: 'product-create',
        component: () => import('@/views/products/ProductFormView.vue'),
        meta: { title: 'Thêm sản phẩm mới' }
      },
      {
        path: 'products/:id/edit',
        name: 'product-edit',
        component: () => import('@/views/products/ProductFormView.vue'),
        meta: { title: 'Cập nhật sản phẩm' }
      },
      {
        path: 'categories',
        name: 'categories',
        component: () => import('@/views/categories/CategoryListView.vue'),
        meta: { title: 'Quản lý Danh mục' }
      },
      {
        path: 'brands',
        name: 'brands',
        component: () => import('@/views/brands/BrandListView.vue'),
        meta: { title: 'Quản lý Thương hiệu' }
      },
      {
        path: 'banners',
        name: 'banners',
        component: () => import('@/views/banners/BannerListView.vue'),
        meta: { title: 'Quản lý Banner & Slider' }
      },
      {
        path: 'news',
        name: 'news',
        component: () => import('@/views/news/NewsListView.vue'),
        meta: { title: 'Quản lý Tin công nghệ' }
      },
      {
        path: 'orders',
        name: 'orders',
        component: () => import('@/views/orders/OrderListView.vue'),
        meta: { title: 'Quản lý Đơn hàng' }
      },
      {
        path: 'users',
        name: 'users',
        component: () => import('@/views/users/UserListView.vue'),
        meta: { title: 'Quản lý Người dùng' }
      },
      {
        path: ':pathMatch(.*)*',
        name: 'not-found',
        component: () => import('@/views/NotFoundView.vue'),
        meta: { title: 'Không tìm thấy trang' }
      }
    ]
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

router.beforeEach(async (to, from, next) => {
  const authStore = useAdminAuthStore()

  // If visiting login while already authenticated as ADMIN, redirect to dashboard
  if (to.name === 'login') {
    if (authStore.token && !authStore.user) {
      await authStore.fetchProfile()
    }
    if (authStore.isAuthenticated) {
      return next('/')
    }
    return next()
  }

  // If route requires auth or is any protected route
  if (to.meta.requiresAuth || to.path !== '/login') {
    if (!authStore.token) {
      return next({ name: 'login' })
    }

    if (!authStore.user) {
      const profile = await authStore.fetchProfile()
      if (!profile || profile.role !== 'ADMIN') {
        return next({ name: 'login' })
      }
    }

    if (!authStore.isAuthenticated) {
      return next({ name: 'login' })
    }
  }

  next()
})

router.afterEach((to) => {
  const title = to.meta.title as string | undefined
  document.title = title ? `${title} | TechStore Admin` : 'TechStore Admin'
})

export default router
