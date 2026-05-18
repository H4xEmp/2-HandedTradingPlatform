import axios from 'axios'

const api = axios.create({ baseURL: '/api' })

api.interceptors.request.use(config => {
  const token = localStorage.getItem('token')
  if (token) config.headers.Authorization = `Bearer ${token}`
  return config
})

api.interceptors.response.use(
  res => res.data,
  err => {
    if (err.response?.status === 401) {
      localStorage.removeItem('token')
      window.location.href = '/login'
    }
    return Promise.reject(err)
  }
)

export const authApi = {
  login: data => api.post('/auth/login', data),
  register: data => api.post('/auth/register', data),
  logout: () => api.post('/auth/logout'),
  getInfo: () => api.get('/auth/info'),
  updateInfo: data => api.put('/auth/info', data),
  updatePassword: data => api.put('/auth/password', data)
}

export const productApi = {
  list: params => api.get('/products', { params }),
  detail: id => api.get(`/products/${id}`),
  create: data => api.post('/products', data),
  update: (id, data) => api.put(`/products/${id}`, data),
  delete: id => api.delete(`/products/${id}`),
  myList: () => api.get('/products/my')
}

export const messageApi = {
  send: data => api.post('/messages', data),
  list: () => api.get('/messages')
}

export const cartApi = {
  list: () => api.get('/cart'),
  add: (productId, quantity = 1) => api.post('/cart', { productId, quantity }),
  update: (id, quantity) => api.put(`/cart/${id}`, { quantity }),
  remove: id => api.delete(`/cart/${id}`),
  checkout: cartItemIds => api.post('/cart/checkout', { cartItemIds })
}

export const adminApi = {
  // 用户管理
  pendingUsers: () => api.get('/admin/user/pending'),
  listUsers: params => api.get('/admin/user/list', { params }),
  approveUser: id => api.put(`/admin/user/${id}/approve`),
  rejectUser: id => api.put(`/admin/user/${id}/reject`),
  updateUser: (id, data) => api.put(`/admin/user/${id}`, data),
  deleteUser: id => api.delete(`/admin/user/${id}`),
  // 商品审核
  pendingProducts: params => api.get('/admin/product/pending', { params }),
  approveProduct: id => api.put(`/admin/product/${id}/approve`),
  rejectProduct: id => api.put(`/admin/product/${id}/reject`),
  // 商家审核
  pendingMerchants: () => api.get('/merchant/admin/pending'),
  approveMerchant: id => api.put(`/merchant/admin/${id}/approve`),
  rejectMerchant: (id, remark) => api.put(`/merchant/admin/${id}/reject`, { remark })
}

export default api
