<template>
  <div class="reports-page">
    <div class="page-header">
      <h2>报告管理</h2>
      <el-button type="primary" @click="showCreateDialog = true">
        新建报告
      </el-button>
    </div>

    <el-table :data="reportsStore.reports" v-loading="reportsStore.loading" style="width: 100%" border>
      <el-table-column prop="id" label="ID" width="80" />
      <el-table-column prop="reportId" label="报告ID" width="150" />
      <el-table-column prop="name" label="名称" width="200" />
      <el-table-column prop="description" label="描述" show-overflow-tooltip />
      <el-table-column prop="status" label="状态" width="100">
        <template #default="{ row }">
          <el-tag :type="row.status === 'active' ? 'success' : 'info'">
            {{ row.status === 'active' ? '活跃' : '非活跃' }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="createdTime" label="创建时间" width="180">
        <template #default="{ row }">
          {{ formatDateTime(row.createdTime) }}
        </template>
      </el-table-column>
      <el-table-column label="操作" width="200" fixed="right">
        <template #default="{ row }">
          <el-button size="small" @click="viewReport(row)">查看</el-button>
          <el-button size="small" type="primary" @click="editReport(row)">编辑</el-button>
          <el-button size="small" type="danger" @click="deleteReport(row)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>

    <el-dialog v-model="showCreateDialog" :title="isEditing ? '编辑报告' : '新建报告'" width="600px">
      <el-form ref="reportFormRef" :model="reportForm" :rules="reportRules" label-width="100px">
        <el-form-item label="报告ID" prop="reportId">
          <el-input v-model="reportForm.reportId" placeholder="请输入报告ID" />
        </el-form-item>
        <el-form-item label="名称" prop="name">
          <el-input v-model="reportForm.name" placeholder="请输入报告名称" />
        </el-form-item>
        <el-form-item label="描述" prop="description">
          <el-input v-model="reportForm.description" type="textarea" :rows="3" placeholder="请输入报告描述" />
        </el-form-item>
        <el-form-item label="状态" prop="status">
          <el-select v-model="reportForm.status" placeholder="请选择状态">
            <el-option label="活跃" value="active" />
            <el-option label="非活跃" value="inactive" />
          </el-select>
        </el-form-item>
        <el-form-item label="模板ID" prop="templateId">
          <el-input v-model="reportForm.templateId" placeholder="请输入模板ID" />
        </el-form-item>
      </el-form>
      
      <template #footer>
        <el-button @click="showCreateDialog = false">取消</el-button>
        <el-button type="primary" @click="submitReport" :loading="submitting">
          {{ isEditing ? '更新' : '创建' }}
        </el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="showViewDialog" title="报告详情" width="800px">
      <div v-if="selectedReport" class="report-details">
        <el-descriptions :column="2" border>
          <el-descriptions-item label="ID">{{ selectedReport.id }}</el-descriptions-item>
          <el-descriptions-item label="报告ID">{{ selectedReport.reportId }}</el-descriptions-item>
          <el-descriptions-item label="名称">{{ selectedReport.name }}</el-descriptions-item>
          <el-descriptions-item label="状态">
            <el-tag :type="selectedReport.status === 'active' ? 'success' : 'info'">
              {{ selectedReport.status === 'active' ? '活跃' : '非活跃' }}
            </el-tag>
          </el-descriptions-item>
          <el-descriptions-item label="描述" :span="2">{{ selectedReport.description }}</el-descriptions-item>
          <el-descriptions-item label="创建时间">{{ formatDateTime(selectedReport.createdTime) }}</el-descriptions-item>
          <el-descriptions-item label="更新时间">{{ formatDateTime(selectedReport.updatedTime) }}</el-descriptions-item>
        </el-descriptions>
        
        <div v-if="selectedReport.template && selectedReport.template.modules" class="js-renderer-section">
          <h3>动态JS代码渲染</h3>
          <div v-for="module in selectedReport.template.modules" :key="module.id" class="module-section">
            <h4>模块: {{ module.name }}</h4>
            <div v-for="element in module.elements" :key="element.id" class="element-section">
              <h5>元素: {{ element.name || element.elementId }}</h5>
              <DynamicJsRenderer :report-element="element" />
            </div>
          </div>
        </div>
      </div>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { useReportsStore } from '../stores/reports'
import DynamicJsRenderer from '../components/DynamicJsRenderer.vue'
import dayjs from 'dayjs'

const reportsStore = useReportsStore()

const showCreateDialog = ref(false)
const showViewDialog = ref(false)
const isEditing = ref(false)
const submitting = ref(false)
const selectedReport = ref(null)
const reportFormRef = ref(null)

const reportForm = ref({
  reportId: '',
  name: '',
  description: '',
  status: 'active',
  templateId: ''
})

const reportRules = {
  reportId: [{ required: true, message: '请输入报表ID', trigger: 'blur' }],
  name: [{ required: true, message: '请输入报表名称', trigger: 'blur' }],
  status: [{ required: true, message: '请选择状态', trigger: 'change' }],
  templateId: [{ required: true, message: '请输入模板ID', trigger: 'blur' }]
}

const formatDateTime = (dateTime) => {
  if (!dateTime) return '-'
  return dayjs(dateTime).format('YYYY-MM-DD HH:mm:ss')
}

const resetForm = () => {
  reportForm.value = {
    reportId: '',
    name: '',
    description: '',
    status: 'active',
    templateId: ''
  }
}

const createReport = () => {
  isEditing.value = false
  resetForm()
  showCreateDialog.value = true
}

const editReport = (report) => {
  isEditing.value = true
  reportForm.value = {
    reportId: report.reportId,
    name: report.name,
    description: report.description || '',
    status: report.status,
    templateId: report.template?.id || ''
  }
  showCreateDialog.value = true
}

const viewReport = async (report) => {
  try {
    const response = await reportsStore.fetchReportById(report.id)
    selectedReport.value = response
    showViewDialog.value = true
  } catch (error) {
    ElMessage.error('获取报告详情失败')
  }
}

const submitReport = async () => {
  try {
    submitting.value = true
    
    if (isEditing.value) {
      await reportsStore.updateReport(selectedReport.value.id, reportForm.value)
      ElMessage.success('报告更新成功')
    } else {
      await reportsStore.createReport(reportForm.value)
      ElMessage.success('报告创建成功')
    }
    
    showCreateDialog.value = false
    resetForm()
  } catch (error) {
    ElMessage.error(error.message || '操作失败')
  } finally {
    submitting.value = false
  }
}

const deleteReport = async (report) => {
  try {
    await ElMessageBox.confirm(
      `确定要删除报告 "${report.name}" 吗？`,
      '确认删除',
      {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }
    )
    
    await reportsStore.deleteReport(report.id)
    ElMessage.success('报告删除成功')
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error('删除报告失败')
    }
  }
}

onMounted(() => {
  reportsStore.fetchReports()
})
</script>

<style scoped>
.reports-page {
  background: white;
  border-radius: 8px;
  padding: 20px;
}

.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}

.page-header h2 {
  margin: 0;
  color: #303133;
}

.report-details {
  padding: 20px 0;
}

.js-renderer-section {
  margin-top: 30px;
  padding-top: 20px;
  border-top: 1px solid #e4e7ed;
}

.module-section {
  margin-bottom: 25px;
  padding: 15px;
  border: 1px solid #e4e7ed;
  border-radius: 6px;
  background: #fafafa;
}

.module-section h4 {
  margin: 0 0 15px 0;
  color: #409eff;
  border-bottom: 1px solid #e4e7ed;
  padding-bottom: 8px;
}

.element-section {
  margin-bottom: 20px;
  padding: 15px;
  border: 1px solid #dcdfe6;
  border-radius: 4px;
  background: white;
}

.element-section h5 {
  margin: 0 0 15px 0;
  color: #606266;
}
</style>
