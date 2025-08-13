import { defineStore } from 'pinia'
import { reportTemplatesApi } from '../api/reportTemplates'

export const useReportTemplatesStore = defineStore('reportTemplates', {
  state: () => ({
    templates: [],
    loading: false,
    error: null
  }),

  actions: {
    async fetchTemplates() {
      this.loading = true
      try {
        const response = await reportTemplatesApi.getAllTemplates()
        this.templates = response.data
        this.error = null
      } catch (err) {
        this.error = err.message
        console.error('获取报告模板失败:', err)
      } finally {
        this.loading = false
      }
    },

    async createTemplate(template) {
      try {
        const response = await reportTemplatesApi.createTemplate(template)
        this.templates.push(response.data)
        return response.data
      } catch (err) {
        this.error = err.message
        throw err
      }
    },

    async updateTemplate(id, templateDetails) {
      try {
        const response = await reportTemplatesApi.updateTemplate(id, templateDetails)
        const index = this.templates.findIndex(t => t.id === id)
        if (index !== -1) {
          this.templates[index] = response.data
        }
        return response.data
      } catch (err) {
        this.error = err.message
        throw err
      }
    },

    async deleteTemplate(id) {
      try {
        await reportTemplatesApi.deleteTemplate(id)
        this.templates = this.templates.filter(t => t.id !== id)
      } catch (err) {
        this.error = err.message
        throw err
      }
    },

    async fetchTemplateById(id) {
      try {
        const response = await reportTemplatesApi.getTemplateById(id)
        return response.data
      } catch (err) {
        this.error = err.message
        throw err
      }
    }
  }
})
