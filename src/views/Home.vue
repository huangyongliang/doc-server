<template>
  <div class="home-page">
    <el-row :gutter="20">
      <el-col :span="8">
        <el-card class="stat-card">
          <div class="stat-content">
            <div class="stat-icon">
              <el-icon size="40"><Document /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-number">{{ stats.reports }}</div>
                             <div class="stat-label">总报告数</div>
            </div>
          </div>
        </el-card>
      </el-col>
      
      <el-col :span="8">
        <el-card class="stat-card">
          <div class="stat-content">
            <div class="stat-icon">
              <el-icon size="40"><Files /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-number">{{ stats.templates }}</div>
              <div class="stat-label">模板数量</div>
            </div>
          </div>
        </el-card>
      </el-col>
      
      <el-col :span="8">
        <el-card class="stat-card">
          <div class="stat-content">
            <div class="stat-icon">
              <el-icon size="40"><Grid /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-number">{{ stats.modules }}</div>
              <div class="stat-label">模块数量</div>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="20" style="margin-top: 20px;">
      <el-col :span="12">
        <el-card>
          <template #header>
            <div class="card-header">
              <span>最近创建的报告</span>
            </div>
          </template>
          <div v-if="recentReports.length > 0">
            <div v-for="report in recentReports" :key="report.id" class="recent-item">
              <div class="item-main">
                <span class="item-name">{{ report.name }}</span>
                <span class="item-time">{{ formatDateTime(report.createdTime) }}</span>
              </div>
              <div class="item-status">
                <el-tag :type="report.status === 'active' ? 'success' : 'info'" size="small">
                  {{ report.status === 'active' ? '活跃' : '非活跃' }}
                </el-tag>
              </div>
            </div>
          </div>
                     <div v-else class="empty-state">
             暂无报告数据
           </div>
        </el-card>
      </el-col>
      
      <el-col :span="12">
        <el-card>
          <template #header>
            <div class="card-header">
              <span>系统信息</span>
            </div>
          </template>
          <div class="system-info">
            <div class="info-item">
              <span class="info-label">系统名称:</span>
              <span class="info-value">文档服务器管理系统</span>
            </div>
            <div class="info-item">
              <span class="info-label">版本:</span>
              <span class="info-value">1.0.0</span>
            </div>
            <div class="info-item">
              <span class="info-label">技术栈:</span>
              <span class="info-value">Vue3 + Element Plus + Spring Boot</span>
            </div>
                         <div class="info-item">
               <span class="info-label">主要功能:</span>
               <span class="info-value">报告管理、动态JS渲染、模板管理</span>
             </div>
          </div>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { Document, Files, Grid } from '@element-plus/icons-vue'
import { useReportsStore } from '../stores/reports'
import { useReportElementsStore } from '../stores/reportElements'
import { useReportModulesStore } from '../stores/reportModules'
import { useReportTemplatesStore } from '../stores/reportTemplates'
import dayjs from 'dayjs'

const reportsStore = useReportsStore()
const reportElementsStore = useReportElementsStore()
const reportModulesStore = useReportModulesStore()
const reportTemplatesStore = useReportTemplatesStore()

const stats = ref({
  reports: 0,
  templates: 0,
  modules: 0
})

const recentReports = ref([])

const formatDateTime = (dateTime) => {
  if (!dateTime) return '-'
  return dayjs(dateTime).format('MM-DD HH:mm')
}

onMounted(async () => {
  try {
    await Promise.all([
      reportsStore.fetchReports(),
      reportElementsStore.fetchElements(),
      reportModulesStore.fetchModules(),
      reportTemplatesStore.fetchTemplates()
    ])
    
    stats.value.reports = reportsStore.reports.length
    stats.value.templates = reportTemplatesStore.templates.length
    stats.value.modules = reportModulesStore.modules.length
    
    recentReports.value = reportsStore.reports
      .sort((a, b) => new Date(b.createdTime) - new Date(a.createdTime))
      .slice(0, 5)
  } catch (error) {
    console.error('获取数据失败:', error)
  }
})
</script>

<style scoped>
.home-page {
  padding: 20px;
}

.stat-card {
  margin-bottom: 20px;
}

.stat-content {
  display: flex;
  align-items: center;
  padding: 20px;
}

.stat-icon {
  color: #409eff;
  margin-right: 20px;
}

.stat-info {
  flex: 1;
}

.stat-number {
  font-size: 32px;
  font-weight: bold;
  color: #303133;
  line-height: 1;
}

.stat-label {
  font-size: 14px;
  color: #909399;
  margin-top: 8px;
}

.card-header {
  font-weight: bold;
  color: #303133;
}

.recent-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 12px 0;
  border-bottom: 1px solid #f0f0f0;
}

.recent-item:last-child {
  border-bottom: none;
}

.item-main {
  flex: 1;
}

.item-name {
  font-weight: 500;
  color: #303133;
  margin-right: 15px;
}

.item-time {
  font-size: 12px;
  color: #909399;
}

.empty-state {
  text-align: center;
  color: #909399;
  padding: 40px 0;
}

.system-info {
  padding: 10px 0;
}

.info-item {
  display: flex;
  justify-content: space-between;
  padding: 8px 0;
  border-bottom: 1px solid #f0f0f0;
}

.info-item:last-child {
  border-bottom: none;
}

.info-label {
  font-weight: 500;
  color: #606266;
}

.info-value {
  color: #303133;
}
</style>
