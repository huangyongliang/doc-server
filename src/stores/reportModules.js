import { defineStore } from 'pinia'
import { reportModulesApi } from '../api/reportModules'

export const useReportModulesStore = defineStore('reportModules', {
  state: () => ({
    modules: [],
    loading: false,
    error: null
  }),

  actions: {
    async fetchModules() {
      this.loading = true
      try {
        const response = await reportModulesApi.getAllModules()
        this.modules = response.data
        this.error = null
      } catch (err) {
        this.error = err.message
        console.error('获取报告模块失败:', err)
      } finally {
        this.loading = false
      }
    },

    async createModule(module) {
      try {
        const response = await reportModulesApi.createModule(module)
        this.modules.push(response.data)
        return response.data
      } catch (err) {
        this.error = err.message
        throw err
      }
    },

    async updateModule(id, moduleDetails) {
      try {
        const response = await reportModulesApi.updateModule(id, moduleDetails)
        const index = this.modules.findIndex(m => m.id === id)
        if (index !== -1) {
          this.modules[index] = response.data
        }
        return response.data
      } catch (err) {
        this.error = err.message
        throw err
      }
    },

    async deleteModule(id) {
      try {
        await reportModulesApi.deleteModule(id)
        this.modules = this.modules.filter(m => m.id !== id)
      } catch (err) {
        this.error = err.message
        throw err
      }
    },

    async fetchModuleById(id) {
      try {
        const response = await reportModulesApi.getModuleById(id)
        return response.data
      } catch (err) {
        this.error = err.message
        throw err
      }
    }
  }
})
