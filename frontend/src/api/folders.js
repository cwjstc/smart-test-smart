import http from './http'

export const fetchFolderTree = () => http.get('/folders/tree')
export const createFolder = (payload) => http.post('/folders', payload)
export const updateFolder = (id, payload) => http.put(`/folders/${id}`, payload)
export const deleteFolder = (id) => http.delete(`/folders/${id}`)
