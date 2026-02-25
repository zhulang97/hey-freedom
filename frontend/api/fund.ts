import { api } from './index'

export const fundApi = {
  getStats: (userId: number) => api.get('/fund/stats', { userId }),
  getRecords: (userId: number, page = 1, size = 20) => api.get('/fund/records', { userId, page, size }),
  addRecord: (userId: number, amount: number, note?: string) => api.post(`/fund/record?userId=${userId}&amount=${amount}`, { note })
}
