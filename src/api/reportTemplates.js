import axios from 'axios'

const API_BASE_URL = '/api/report-templates'

export const reportTemplatesApi = {
  getAllTemplates() {
    return axios.get(API_BASE_URL)
  },

  getTemplateById(id) {
    return axios.get(`${API_BASE_URL}/${id}`)
  },

  createTemplate(template) {
    return axios.post(API_BASE_URL, template)
  },

  updateTemplate(id, templateDetails) {
    return axios.put(`${API_BASE_URL}/${id}`, templateDetails)
  },

  deleteTemplate(id) {
    return axios.delete(`${API_BASE_URL}/${id}`)
  },

  getTemplatesByStatus(status) {
    return axios.get(`${API_BASE_URL}/status/${status}`)
  },

  addModuleToTemplate(templateId, moduleId) {
    return axios.post(`${API_BASE_URL}/${templateId}/modules/${moduleId}`)
  },

  removeModuleFromTemplate(templateId, moduleId) {
    return axios.delete(`${API_BASE_URL}/${templateId}/modules/${moduleId}`)
  }
}
