import http from './http'

export const fetchComments = (caseId) => http.get(`/cases/${caseId}/comments`)
export const createComment = (caseId, payload) => http.post(`/cases/${caseId}/comments`, payload)
