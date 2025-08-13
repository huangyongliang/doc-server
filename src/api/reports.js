import axios from 'axios'

const API_BASE_URL = '/api/reports'

export const reportsApi = {
  getAllReports() {
    return axios.get(API_BASE_URL)
  },

  getReportById(id) {
    return axios.get(`${API_BASE_URL}/${id}`)
  },

  createReport(report) {
    return axios.post(API_BASE_URL, report)
  },

  updateReport(id, reportDetails) {
    return axios.put(`${API_BASE_URL}/${id}`, reportDetails)
  },

  deleteReport(id) {
    return axios.delete(`${API_BASE_URL}/${id}`)
  }
}
