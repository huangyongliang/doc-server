import axios from 'axios'

const API_BASE_URL = '/api/report-modules'

export const reportModulesApi = {
  getAllModules() {
    return axios.get(API_BASE_URL)
  },

  getModuleById(id) {
    return axios.get(`${API_BASE_URL}/${id}`)
  },

  createModule(module) {
    return axios.post(API_BASE_URL, module)
  },

  updateModule(id, moduleDetails) {
    return axios.put(`${API_BASE_URL}/${id}`, moduleDetails)
  },

  deleteModule(id) {
    return axios.delete(`${API_BASE_URL}/${id}`)
  },

  getModulesByStatus(status) {
    return axios.get(`${API_BASE_URL}/status/${status}`)
  },

  addElementToModule(moduleId, elementId) {
    return axios.post(`${API_BASE_URL}/${moduleId}/elements/${elementId}`)
  },

  removeElementFromModule(moduleId, elementId) {
    return axios.delete(`${API_BASE_URL}/${moduleId}/elements/${elementId}`)
  }
}
