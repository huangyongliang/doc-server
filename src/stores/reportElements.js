import { defineStore } from 'pinia'
import { reportElementsApi } from '../api/reportElements'

export const useReportElementsStore = defineStore('reportElements', {
  state: () => ({
    elements: [],
    loading: false,
    error: null
  }),

  actions: {
    async fetchElements() {
      this.loading = true
      try {
        const response = await reportElementsApi.getAllElements()
        this.elements = response.data
        this.error = null
      } catch (err) {
        this.error = err.message
        console.error('获取报告元素失败:', err)
      } finally {
        this.loading = false
      }
    },

    async createElement(element) {
      try {
        const response = await reportElementsApi.createElement(element)
        this.elements.push(response.data)
        return response.data
      } catch (err) {
        this.error = err.message
        throw err
      }
    },

    async updateElement(id, elementDetails) {
      try {
        const response = await reportElementsApi.updateElement(id, elementDetails)
        const index = this.elements.findIndex(e => e.id === id)
        if (index !== -1) {
          this.elements[index] = response.data
        }
        return response.data
      } catch (err) {
        this.error = err.message
        throw err
      }
    },

    async deleteElement(id) {
      try {
        await reportElementsApi.deleteElement(id)
        this.elements = this.elements.filter(e => e.id !== id)
      } catch (err) {
        this.error = err.message
        throw err
      }
    },

    async fetchElementById(id) {
      try {
        console.log('Store: 获取元素详情, ID:', id)
        const response = await reportElementsApi.getElementById(id)
        console.log('Store: API响应:', response)
        return response.data
      } catch (err) {
        console.error('Store: 获取元素详情失败:', err)
        this.error = err.message || '获取元素详情失败'
        throw err
      }
    }
  }
})
