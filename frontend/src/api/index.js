import axios from 'axios'

const instance = axios.create({
  baseURL: '/api',
  timeout: 10000
})

instance.interceptors.response.use(
  response => response.data,
  error => {
    console.error('API Error:', error)
    return Promise.reject(error)
  }
)

export const userAPI = {
  login: (data) => instance.post('/user/login', data),
  register: (data) => instance.post('/user/register', data),
  getUser: (id) => instance.get(`/user/${id}`)
}

export const productAPI = {
  getAll: () => instance.get('/product'),
  getById: (id) => instance.get(`/product/${id}`),
  create: (data) => instance.post('/product', data),
  update: (id, data) => instance.put(`/product/${id}`, data),
  delete: (id) => instance.delete(`/product/${id}`)
}

export const orderAPI = {
  create: (data) => instance.post('/order', data),
  getById: (id) => instance.get(`/order/${id}`),
  getByUserId: (userId) => instance.get(`/order/user/${userId}`),
  updateStatus: (id, status) => instance.put(`/order/${id}/status`, { params: { status } })
}