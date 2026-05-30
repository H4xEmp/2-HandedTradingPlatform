import { createRouter, createWebHistory } from 'vue-router'
import Home from '../views/Home.vue'
import ProductList from '../views/ProductList.vue'
import ProductDetail from '../views/ProductDetail.vue'
import Publish from '../views/Publish.vue'
import Login from '../views/Login.vue'
import Register from '../views/Register.vue'
import RegisterMerchant from '../views/RegisterMerchant.vue'
import UserCenter from '../views/UserCenter.vue'
import Cart from '../views/Cart.vue'
import Orders from '../views/Orders.vue'
import ChatPage from '../views/Chat.vue'
import Messages from '../views/Messages.vue'
import Pending from '../views/Pending.vue'
import AdminLogin from '../views/admin/AdminLogin.vue'
import AdminLayout from '../views/admin/AdminLayout.vue'
import Dashboard from '../views/admin/Dashboard.vue'
import Users from '../views/admin/Users.vue'
import Products from '../views/admin/Products.vue'
import Merchants from '../views/admin/Merchants.vue'
import MerchantLevels from '../views/admin/MerchantLevels.vue'

const routes = [
  { path: '/', component: Home },
  { path: '/products', component: ProductList },
  { path: '/product/:id', component: ProductDetail },
  { path: '/publish', component: Publish, meta: { requiresAuth: true, requiresRole: 1 } },
  { path: '/login', component: Login },
  { path: '/register', component: Register },
  { path: '/register-merchant', component: RegisterMerchant },
  { path: '/pending', component: Pending },
  { path: '/user', component: UserCenter, meta: { requiresAuth: true } },
  { path: '/cart', component: Cart, meta: { requiresAuth: true } },
  { path: '/orders', component: Orders, meta: { requiresAuth: true } },
  { path: '/chat/:userId', component: ChatPage, meta: { requiresAuth: true } },
  { path: '/messages', component: Messages, meta: { requiresAuth: true } },
  { path: '/admin/login', component: AdminLogin },
  {
    path: '/admin',
    component: AdminLayout,
    meta: { requiresAuth: true, requiresRole: 2 },
    children: [
      { path: '', redirect: '/admin/dashboard' },
      { path: 'dashboard', component: Dashboard },
      { path: 'users', component: Users },
      { path: 'products', component: Products },
      { path: 'merchants', component: Merchants },
      { path: 'merchant-levels', component: MerchantLevels },
    ]
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

router.beforeEach((to, from, next) => {
  const token = localStorage.getItem('token')
  const role = parseInt(localStorage.getItem('role') || '0')
  if (to.meta.requiresAuth && !token) {
    return to.path.startsWith('/admin') ? next('/admin/login') : next('/login')
  }
  if (to.meta.requiresRole != null && role < to.meta.requiresRole) {
    return to.path.startsWith('/admin') ? next('/admin/login') : next('/')
  }
  next()
})

export default router

