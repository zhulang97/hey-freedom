import { api } from './index'

export const wishApi = {
  getList: (userId: number) => api.get('/wish/list', { userId }),
  add: (userId: number, content: string) => api.post('/wish/add', { userId }, { content }),
  toggle: (wishId: number, userId: number) => api.put('/wish/toggle', { wishId, userId }),
  delete: (wishId: number, userId: number) => api.delete(`/wish/${wishId}`, { userId })
}
