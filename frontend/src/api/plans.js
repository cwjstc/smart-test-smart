import http from './http'

export const fetchPlans = (params) => http.get('/plans', { params })
export const fetchPlanDetail = (id) => http.get(`/plans/${id}`)
export const createPlan = (payload) => http.post('/plans', payload)
export const updatePlan = (id, payload) => http.put(`/plans/${id}`, payload)
export const deletePlan = (id) => http.delete(`/plans/${id}`)
export const fetchPlanStats = (planId) => http.get(`/plans/${planId}/stats`)
export const fetchPlanCases = (planId) => http.get(`/plans/${planId}/cases`)
export const addPlanCases = (planId, payload) => http.post(`/plans/${planId}/cases`, payload)
export const updatePlanCase = (planId, caseId, payload) =>
  http.put(`/plans/${planId}/cases/${caseId}`, payload)
