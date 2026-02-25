import { api } from './index'

export interface PostRequest {
  content: string
  images?: string[]
  mood?: string
  isPublic: number
  daysToRetirement: number
}

export const treeholeApi = {
  getPublicPosts: (page = 1, size = 20) => api.get('/treehole/public', { page, size }),
  getMyPosts: (userId: number) => api.get('/treehole/mine', { userId }),
  publish: (userId: number, data: PostRequest) => api.post(`/treehole/publish?userId=${userId}`, data),
  delete: (id: number, userId: number) => api.delete(`/treehole/${id}?userId=${userId}`),
  like: (id: number, userId: number) => api.post(`/treehole/${id}/like?userId=${userId}`, {}),
  comment: (id: number, userId: number, content: string) => api.post(`/treehole/${id}/comment?userId=${userId}`, { content }),
  getComments: (id: number) => api.get(`/treehole/${id}/comments`)
}
