import { api } from './index'

export const userApi = {
  login: (code: string) => api.post('/user/login', { code }),
  getInfo: (userId: number) => api.get(`/user/info`, { userId }),
  updateProfile: (userId: number, data: any) => api.put(`/user/profile?userId=${userId}`, data)
}
