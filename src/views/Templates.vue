<template>
  <div class="templates-page">
    <div class="page-header">
      <h2>报告模板管理</h2>
      <el-button type="primary" @click="showCreateDialog = true">
        新建模板
      </el-button>
    </div>

    <el-table :data="templatesStore.templates" v-loading="templatesStore.loading" style="width: 100%" border>
      <el-table-column prop="id" label="ID" width="80" />
      <el-table-column prop="templateId" label="模板ID" width="150" />
      <el-table-column prop="name" label="名称" width="200" />
      <el-table-column prop="description" label="描述" show-overflow-tooltip />
      <el-table-column prop="version" label="版本" width="100" />
      <el-table-column prop="status" label="状态" width="100">
        <template #default="{ row }">
          <el-tag :type="row.status === 'active' ? 'success' : 'info'">
            {{ row.status === 'active' ? '活跃' : '非活跃' }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="moduleOrder" label="模块顺序" width="100" />
      <el-table-column prop="createdTime" label="创建时间" width="180">
        <template #default="{ row }">
          {{ formatDateTime(row.createdTime) }}
        </template>
      </el-table-column>
      <el-table-column label="操作" width="200" fixed="right">
        <template #default="{ row }">
          <el-button size="small" @click="viewTemplate(row)">查看</el-button>
          <el-button size="small" type="primary" @click="editTemplate(row)">编辑</el-button>
          <el-button size="small" type="danger" @click="deleteTemplate(row)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>

    <el-dialog v-model="showCreateDialog" :title="isEditing ? '编辑模板' : '新建模板'" width="600px">
      <el-form ref="templateFormRef" :model="templateForm" :rules="templateRules" label-width="100px">
        <el-form-item label="模板ID" prop="templateId">
          <el-input v-model="templateForm.templateId" placeholder="请输入模板ID" />
        </el-form-item>
        
        <el-form-item label="名称" prop="name">
          <el-input v-model="templateForm.name" placeholder="请输入模板名称" />
        </el-form-item>
        
        <el-form-item label="描述" prop="description">
          <el-input v-model="templateForm.description" type="textarea" :rows="3" placeholder="请输入模板描述" />
        </el-form-item>
        
        <el-form-item label="版本" prop="version">
          <el-input v-model="templateForm.version" placeholder="请输入版本号" />
        </el-form-item>
        
        <el-form-item label="状态" prop="status">
          <el-select v-model="templateForm.status" placeholder="请选择状态">
            <el-option label="活跃" value="active" />
            <el-option label="非活跃" value="inactive" />
          </el-select>
        </el-form-item>
        
        <el-form-item label="模块顺序" prop="moduleOrder">
          <el-input-number v-model="templateForm.moduleOrder" :min="1" placeholder="请输入模块顺序" />
        </el-form-item>
      </el-form>
      
      <template #footer>
        <el-button @click="showCreateDialog = false">取消</el-button>
        <el-button type="primary" @click="submitTemplate" :loading="submitting">
          {{ isEditing ? '更新' : '创建' }}
        </el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="showViewDialog" title="模板详情" width="800px">
      <div v-if="selectedTemplate" class="template-details">
        <el-descriptions :column="2" border>
          <el-descriptions-item label="ID">{{ selectedTemplate.id }}</el-descriptions-item>
          <el-descriptions-item label="模板ID">{{ selectedTemplate.templateId }}</el-descriptions-item>
          <el-descriptions-item label="名称">{{ selectedTemplate.name }}</el-descriptions-item>
          <el-descriptions-item label="版本">{{ selectedTemplate.version }}</el-descriptions-item>
          <el-descriptions-item label="状态">
            <el-tag :type="selectedTemplate.status === 'active' ? 'success' : 'info'">
              {{ selectedTemplate.status === 'active' ? '活跃' : '非活跃' }}
            </el-tag>
          </el-descriptions-item>
          <el-descriptions-item label="模块顺序">{{ selectedTemplate.moduleOrder }}</el-descriptions-item>
          <el-descriptions-item label="描述" :span="2">{{ selectedTemplate.description }}</el-descriptions-item>
          <el-descriptions-item label="创建时间">{{ formatDateTime(selectedTemplate.createdTime) }}</el-descriptions-item>
          <el-descriptions-item label="更新时间">{{ formatDateTime(selectedTemplate.updatedTime) }}</el-descriptions-item>
        </el-descriptions>
        
        <div v-if="selectedTemplate.modules && selectedTemplate.modules.length > 0" class="modules-section">
          <h3>包含的模块</h3>
          <el-table :data="selectedTemplate.modules" border>
            <el-table-column prop="moduleId" label="模块ID" width="150" />
            <el-table-column prop="name" label="名称" width="200" />
            <el-table-column prop="description" label="描述" show-overflow-tooltip />
            <el-table-column prop="status" label="状态" width="100">
              <template #default="{ row }">
                <el-tag :type="row.status === 'active' ? 'success' : 'info'" size="small">
                  {{ row.status === 'active' ? '活跃' : '非活跃' }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="elementOrder" label="元素顺序" width="100" />
          </el-table>
        </div>
      </div>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { useReportTemplatesStore } from '../stores/reportTemplates'
import dayjs from 'dayjs'

const templatesStore = useReportTemplatesStore()

const showCreateDialog = ref(false)
const showViewDialog = ref(false)
const isEditing = ref(false)
const submitting = ref(false)
const selectedTemplate = ref(null)
const templateFormRef = ref(null)

const templateForm = ref({
  templateId: '',
  name: '',
  description: '',
  version: '1.0.0',
  status: 'active',
  moduleOrder: 1
})

const templateRules = {
  templateId: [{ required: true, message: '请输入模板ID', trigger: 'blur' }],
  name: [{ required: true, message: '请输入模板名称', trigger: 'blur' }],
  status: [{ required: true, message: '请选择状态', trigger: 'change' }]
}

const formatDateTime = (dateTime) => {
  if (!dateTime) return '-'
  return dayjs(dateTime).format('YYYY-MM-DD HH:mm:ss')
}

const resetForm = () => {
  templateForm.value = {
    templateId: '',
    name: '',
    description: '',
    version: '1.0.0',
    status: 'active',
    moduleOrder: 1
  }
}

const createTemplate = () => {
  isEditing.value = false
  resetForm()
  showCreateDialog.value = true
}

const editTemplate = (template) => {
  isEditing.value = true
  templateForm.value = {
    templateId: template.templateId,
    name: template.name,
    description: template.description || '',
    version: template.version || '1.0.0',
    status: template.status,
    moduleOrder: template.moduleOrder || 1
  }
  showCreateDialog.value = true
}

const viewTemplate = async (template) => {
  try {
    const response = await templatesStore.fetchTemplateById(template.id)
    selectedTemplate.value = response
    showViewDialog.value = true
  } catch (error) {
    ElMessage.error('获取模板详情失败')
  }
}

const submitTemplate = async () => {
  try {
    submitting.value = true
    
    if (isEditing.value) {
      await templatesStore.updateTemplate(selectedTemplate.value.id, templateForm.value)
      ElMessage.success('模板更新成功')
    } else {
      await templatesStore.createTemplate(templateForm.value)
      ElMessage.success('模板创建成功')
    }
    
    showCreateDialog.value = false
    resetForm()
  } catch (error) {
    ElMessage.error(error.message || '操作失败')
  } finally {
    submitting.value = false
  }
}

const deleteTemplate = async (template) => {
  try {
    await ElMessageBox.confirm(
      `确定要删除模板 "${template.name}" 吗？`,
      '确认删除',
      {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }
    )
    
    await templatesStore.deleteTemplate(template.id)
    ElMessage.success('模板删除成功')
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error('删除模板失败')
    }
  }
}

onMounted(() => {
  templatesStore.fetchTemplates()
})
</script>

<style scoped>
.templates-page {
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

.template-details {
  padding: 20px 0;
}

.modules-section {
  margin-top: 30px;
  padding-top: 20px;
  border-top: 1px solid #e4e7ed;
}

.modules-section h3 {
  margin: 0 0 15px 0;
  color: #409eff;
}
</style>
