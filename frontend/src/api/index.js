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
  registerMerchant: data => api.post('/auth/register/merchant', data),
  logout: () => api.post('/auth/logout'),
  getInfo: () => api.get('/auth/info'),
  getUserById: id => api.get(`/auth/user/${id}`),
  updateInfo: data => api.put('/auth/info', data),
  updatePassword: data => api.put('/auth/password', data)
}

export const productApi = {
  list: params => api.get('/product/list', { params }),
  detail: id => api.get(`/product/detail/${id}`),
  create: data => api.post('/product/publish', data),
  update: data => api.put('/product/update', data),
  offShelf: id => api.put(`/product/offShelf/${id}`),
  delete: id => api.put(`/product/offShelf/${id}`),
  myList: params => api.get('/product/my', { params })
}

export const messageApi = {
  send: data => api.post('/messages/send', data),
  chat: (targetUserId, productId) => api.get(`/messages/chat/${targetUserId}`, { params: productId ? { productId } : {} }),
  conversations: () => api.get('/messages/conversations')
}

export const cartApi = {
  list: () => api.get('/cart'),
  add: (productId, quantity = 1) => api.post('/cart', { productId, quantity }),
  update: (id, quantity) => api.put(`/cart/${id}`, { quantity }),
  remove: id => api.delete(`/cart/${id}`),
  checkout: payload => api.post('/cart/checkout', payload)
}

export const orderApi = {
  buyerOrders: params => api.get('/order/buyer', { params }),
  sellerOrders: params => api.get('/order/seller', { params }),
  pay: id => api.post(`/order/pay/${id}`),
  ship: id => api.post(`/order/ship/${id}`),
  confirm: id => api.post(`/order/confirm/${id}`),
  cancel: id => api.post(`/order/cancel/${id}`),
  requestReturn: id => api.post(`/order/return/${id}`),
  reviewReturn: (id, approve) => api.post(`/order/return/${id}/review`, { approve })
}

export const walletApi = {
  balance: () => api.get('/wallet/balance'),
  records: () => api.get('/wallet/records'),
  recharge: data => api.post('/wallet/recharge', data),
  adminRecharge: data => api.post('/wallet/admin/recharge', data)
}

export const pointsApi = {
  balance: () => api.get('/points/balance'),
  records: () => api.get('/points/records')
}

export const reviewApi = {
  create: data => api.post('/review/add', data),
  productReviews: productId => api.get(`/review/product/${productId}`),
  userReviews: userId => api.get(`/review/user/${userId}`),
  buyerRating: userId => api.get(`/review/buyer-rating/${userId}`)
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
  allMerchants: () => api.get('/merchant/admin/all'),
  setMerchantLevel: (id, levelId) => api.put(`/merchant/admin/${id}/level`, { levelId }),
  approveMerchant: id => api.put(`/merchant/admin/${id}/approve`),
  rejectMerchant: (id, remark) => api.put(`/merchant/admin/${id}/reject`, { remark })
}

export default api
