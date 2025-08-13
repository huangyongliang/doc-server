import { defineStore } from 'pinia'
import { reportsApi } from '../api/reports'

export const useReportsStore = defineStore('reports', {
  state: () => ({
    reports: [],
    loading: false,
    error: null
  }),

  actions: {
    async fetchReports() {
      this.loading = true
      try {
        const response = await reportsApi.getAllReports()
        this.reports = response.data
        this.error = null
      } catch (err) {
        this.error = err.message
        console.error('获取报表失败:', err)
      } finally {
        this.loading = false
      }
    },

    async createReport(report) {
      try {
        const response = await reportsApi.createReport(report)
        this.reports.push(response.data)
        return response.data
      } catch (err) {
        this.error = err.message
        throw err
      }
    },

    async updateReport(id, reportDetails) {
      try {
        const response = await reportsApi.updateReport(id, reportDetails)
        const index = this.reports.findIndex(r => r.id === id)
        if (index !== -1) {
          this.reports[index] = response.data
        }
        return response.data
      } catch (err) {
        this.error = err.message
        throw err
      }
    },

    async deleteReport(id) {
      try {
        await reportsApi.deleteReport(id)
        this.reports = this.reports.filter(r => r.id !== id)
      } catch (err) {
        this.error = err.message
        throw err
      }
    }
  }
})
