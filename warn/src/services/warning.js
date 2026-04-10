import api from './api'

export function listWarnings() {
  return api.get('/warnings')
}

export function listDispatchWarnings() {
  return api.get('/warnings/dispatch')
}

export function listPushWarnings() {
  return api.get('/warnings/push')
}

export function getWarningById(id) {
  return api.get(`/warnings/${id}`)
}

export function createWarning(payload) {
  return api.post('/warnings', payload)
}

export function createDispatchWarning(payload) {
  return api.post('/warnings/dispatch', payload)
}

export function createPushWarning(payload) {
  return api.post('/warnings/push', payload)
}

export function updateWarning(id, payload) {
  return api.put(`/warnings/${id}`, payload)
}

export function updateDispatchWarning(id, payload) {
  return api.put(`/warnings/dispatch/${id}`, payload)
}

export function updatePushWarning(id, payload) {
  return api.put(`/warnings/push/${id}`, payload)
}

export function deleteWarning(id) {
  return api.delete(`/warnings/${id}`)
}
