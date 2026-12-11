import http from './http'

export const fetchCases = (params) => http.get('/cases', { params })
export const fetchCaseDetail = (id) => http.get(`/cases/${id}`)
export const createCase = (payload) => http.post('/cases', payload)
export const updateCase = (id, payload) => http.put(`/cases/${id}`, payload)
export const deleteCase = (id) => http.delete(`/cases/${id}`)
export const batchDeleteCases = (payload) => http.post('/cases/batch/delete', payload)
export const batchMoveCases = (payload) => http.post('/cases/batch/move-folder', payload)
export const importCasesExcel = (formData, params) =>
  http.post('/cases/import/excel', formData, {
    params,
    headers: { 'Content-Type': 'multipart/form-data' }
  })
export const exportCasesExcel = () =>
  http.get('/cases/export/excel', { responseType: 'blob' })
