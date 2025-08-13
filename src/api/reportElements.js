import axios from 'axios'

const API_BASE_URL = '/api/report-elements'

export const reportElementsApi = {
  getAllElements() {
    return axios.get(API_BASE_URL)
  },

  getElementById(id) {
    return axios.get(`${API_BASE_URL}/${id}`)
  },

  createElement(element) {
    return axios.post(API_BASE_URL, element)
  },

  updateElement(id, elementDetails) {
    return axios.put(`${API_BASE_URL}/${id}`, elementDetails)
  },

  deleteElement(id) {
    return axios.delete(`${API_BASE_URL}/${id}`)
  },

  getElementsByType(type) {
    return axios.get(`${API_BASE_URL}/type/${type}`)
  }
}
