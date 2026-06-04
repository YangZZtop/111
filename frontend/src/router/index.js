import { createRouter, createWebHistory } from 'vue-router'
import { getUser, isAdmin } from '../auth'

const routes = [
  { path: '/', redirect: '/reader/books' },

  // 读者端
  { path: '/reader/login', component: () => import('../views/reader/Login.vue') },
  { path: '/reader/register', component: () => import('../views/reader/Register.vue') },
  {
    path: '/reader',
    component: () => import('../layouts/ReaderLayout.vue'),
    children: [
      { path: 'books', component: () => import('../views/reader/BookList.vue') },
      { path: 'my', component: () => import('../views/reader/MyBorrows.vue'), meta: { auth: true } }
    ]
  },

  // 管理端
  { path: '/admin/login', component: () => import('../views/admin/Login.vue') },
  {
    path: '/admin',
    component: () => import('../layouts/AdminLayout.vue'),
    meta: { admin: true },
    children: [
      { path: '', redirect: '/admin/books' },
      { path: 'books', component: () => import('../views/admin/BookManage.vue') },
      { path: 'borrows', component: () => import('../views/admin/BorrowRecords.vue') }
    ]
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

router.beforeEach((to) => {
  if (to.meta.admin && !isAdmin()) return '/admin/login'
  if (to.meta.auth && !getUser()) return '/reader/login'
  return true
})

export default router
