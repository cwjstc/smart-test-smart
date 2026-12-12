import http from './http'

export const login = (payload) => http.post('/auth/login', payload)
export const register = (payload) => http.post('/auth/register', payload)

export const fetchUsers = (params) => http.get('/users', { params })
export const fetchUsersManage = (params) => http.get('/users/manage', { params })
export const createUser = (payload) => http.post('/users', payload)
export const updateUser = (id, payload) => http.put(`/users/${id}`, payload)
export const resetUserPassword = (id, payload) => http.put(`/users/${id}/password`, payload)
export const updateUserStatus = (id, payload) => http.put(`/users/${id}/status`, payload)
export const deleteUser = (id) => http.delete(`/users/${id}`)

export const fetchFolderTree = () => http.get('/folders/tree')
export const createFolder = (payload) => http.post('/folders', payload)
export const updateFolder = (id, payload) => http.put(`/folders/${id}`, payload)
export const deleteFolder = (id) => http.delete(`/folders/${id}`)

export const fetchCases = (params) => http.get('/cases', { params })
export const fetchCaseDetail = (id) => http.get(`/cases/${id}`)
export const createCase = (payload) => http.post('/cases', payload)
export const updateCase = (id, payload) => http.put(`/cases/${id}`, payload)
export const deleteCase = (id) => http.delete(`/cases/${id}`)
export const batchDeleteCases = (payload) => http.post('/cases/batch/delete', payload)
export const batchMoveCases = (payload) => http.post('/cases/batch/move-folder', payload)
export const importCasesExcel = (formData, params) =>
  http.post('/cases/import/excel', formData, { params })
export const exportCasesExcel = (params) => http.get('/cases/export/excel', { params, responseType: 'blob' })
export const importCasesXmind = (formData, params) =>
  http.post('/cases/import/xmind', formData, { params })

export const fetchCaseComments = (caseId) => http.get(`/cases/${caseId}/comments`)
export const createCaseComment = (caseId, payload) => http.post(`/cases/${caseId}/comments`, payload)

export const fetchPlans = (params) => http.get('/plans', { params })
export const fetchPlanDetail = (id) => http.get(`/plans/${id}`)
export const createPlan = (payload) => http.post('/plans', payload)
export const updatePlan = (id, payload) => http.put(`/plans/${id}`, payload)
export const deletePlan = (id) => http.delete(`/plans/${id}`)
export const fetchPlanStats = (planId) => http.get(`/plans/${planId}/stats`)

export const addPlanCases = (planId, payload) => http.post(`/plans/${planId}/cases`, payload)
export const updatePlanCase = (planId, caseId, payload) => http.put(`/plans/${planId}/cases/${caseId}`, payload)
export const fetchPlanCases = (planId) => http.get(`/plans/${planId}/cases`)
export const removePlanCases = (planId, payload) => http.post(`/plans/${planId}/cases/remove`, payload)
