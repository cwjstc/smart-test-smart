import http from './http'

export const fetchUsers = (params) => http.get('/users', { params })
export const fetchUsersManage = (params) => http.get('/users/manage', { params })
export const createUser = (payload) => http.post('/users', payload)
export const updateUser = (id, payload) => http.put(`/users/${id}`, payload)
export const resetUserPassword = (id, payload) => http.put(`/users/${id}/password`, payload)
export const deleteUser = (id) => http.delete(`/users/${id}`)
export const updateUserStatus = (id, payload) => http.put(`/users/${id}/status`, payload)
export const fetchUserDetail = (id) => http.get(`/users/${id}`)
