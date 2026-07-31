import axios from 'axios'

/**
 * Axios instance with JWT interceptor.
 * All API calls through this instance automatically attach Bearer token.
 * Demonstrates Week 7 Axios interceptors pattern.
 */
const api = axios.create({
  baseURL: '/',          // Vite proxy routes /api and /auth to localhost:9090
  timeout: 15000,
  headers: { 'Content-Type': 'application/json' },
})

// ── Request Interceptor — auto-attach JWT Bearer token ────────────────────
api.interceptors.request.use(
  config => {
    const token = localStorage.getItem('fintrack_token')
    if (token) {
      config.headers.Authorization = `Bearer ${token}`
    }
    return config
  },
  error => Promise.reject(error)
)

// ── Response Interceptor — handle 401 globally ────────────────────────────
api.interceptors.response.use(
  response => response,
  error => {
    if (error.response?.status === 401) {
      // Clear stale credentials and redirect to login
      localStorage.removeItem('fintrack_token')
      localStorage.removeItem('fintrack_user')
      window.location.href = '/login'
    }
    return Promise.reject(error)
  }
)

// ── Auth API ──────────────────────────────────────────────────────────────
export const authApi = {
  login:    data => api.post('/auth/login', data),
  register: data => api.post('/auth/register', data),
  validate: ()   => api.get('/auth/validate'),
}

// ── Customer API ──────────────────────────────────────────────────────────
export const customerApi = {
  getAll:   ()          => api.get('/api/customers'),
  getById:  id          => api.get(`/api/customers/${id}`),
  create:   data        => api.post('/api/customers', data),
  update:   (id, data)  => api.put(`/api/customers/${id}`, data),
  delete:   id          => api.delete(`/api/customers/${id}`),
  search:   name        => api.get(`/api/customers/search?name=${name}`),
  getVip:   ()          => api.get('/api/customers/vip'),
}

// ── Account API ───────────────────────────────────────────────────────────
export const accountApi = {
  getAll:          ()               => api.get('/api/accounts'),
  getById:         id               => api.get(`/api/accounts/${id}`),
  getByCustomerId: customerId       => api.get(`/api/accounts/customer/${customerId}`),
  open:            data             => api.post('/api/accounts', data),
  deposit:         (id, amount)     => api.post(`/api/accounts/${id}/deposit`, { amount }),
  withdraw:        (id, amount)     => api.post(`/api/accounts/${id}/withdraw`, { amount }),
  close:           id               => api.delete(`/api/accounts/${id}`),
  getTotalBalance: customerId       => api.get(`/api/accounts/customer/${customerId}/total-balance`),
}

// ── Transaction API ───────────────────────────────────────────────────────
export const transactionApi = {
  getAll:             ()                     => api.get('/api/transactions'),
  getByAccountId:     accountId              => api.get(`/api/transactions/account/${accountId}`),
  getMonthlyStatement:(accountId, year, month) =>
      api.get(`/api/transactions/account/${accountId}/statement?year=${year}&month=${month}`),
  transfer:           data                   => api.post('/api/transactions/transfer', data),
  record:             data                   => api.post('/api/transactions', data),
}

// ── Loan API ──────────────────────────────────────────────────────────────
export const loanApi = {
  getAll:         ()                             => api.get('/api/loans'),
  getById:        id                             => api.get(`/api/loans/${id}`),
  getByCustomerId:customerId                     => api.get(`/api/loans/customer/${customerId}`),
  apply:          data                           => api.post('/api/loans', data),
  calculateEmi:   (amount, rate, tenure)         =>
      api.get(`/api/loans/calculate-emi?amount=${amount}&rate=${rate}&tenure=${tenure}`),
  getDueSoon:     ()                             => api.get('/api/loans/due-soon'),
}

export default api
