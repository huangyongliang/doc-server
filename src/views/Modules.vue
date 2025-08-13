<template>
  <div class="modules-page">
    <div class="page-header">
      <h2>报告模块管理</h2>
      <el-button type="primary" @click="showCreateDialog = true">
        新建模块
      </el-button>
    </div>

    <el-table :data="modulesStore.modules" v-loading="modulesStore.loading" style="width: 100%" border>
      <el-table-column prop="id" label="ID" width="80" />
      <el-table-column prop="moduleId" label="模块ID" width="150" />
      <el-table-column prop="name" label="名称" width="200" />
      <el-table-column prop="description" label="描述" show-overflow-tooltip />
      <el-table-column prop="status" label="状态" width="100">
        <template #default="{ row }">
          <el-tag :type="row.status === 'active' ? 'success' : 'info'">
            {{ row.status === 'active' ? '活跃' : '非活跃' }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="elementOrder" label="元素顺序" width="100" />
      <el-table-column prop="createdTime" label="创建时间" width="180">
        <template #default="{ row }">
          {{ formatDateTime(row.createdTime) }}
        </template>
      </el-table-column>
      <el-table-column label="操作" width="200" fixed="right">
        <template #default="{ row }">
          <el-button size="small" @click="viewModule(row)">查看</el-button>
          <el-button size="small" type="primary" @click="editModule(row)">编辑</el-button>
          <el-button size="small" type="danger" @click="deleteModule(row)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>

    <el-dialog v-model="showCreateDialog" :title="isEditing ? '编辑模块' : '新建模块'" width="600px">
      <el-form ref="moduleFormRef" :model="moduleForm" :rules="moduleRules" label-width="100px">
        <el-form-item label="模块ID" prop="moduleId">
          <el-input v-model="moduleForm.moduleId" placeholder="请输入模块ID" />
        </el-form-item>
        
        <el-form-item label="名称" prop="name">
          <el-input v-model="moduleForm.name" placeholder="请输入模块名称" />
        </el-form-item>
        
        <el-form-item label="描述" prop="description">
          <el-input v-model="moduleForm.description" type="textarea" :rows="3" placeholder="请输入模块描述" />
        </el-form-item>
        
        <el-form-item label="状态" prop="status">
          <el-select v-model="moduleForm.status" placeholder="请选择状态">
            <el-option label="活跃" value="active" />
            <el-option label="非活跃" value="inactive" />
          </el-select>
        </el-form-item>
        
        <el-form-item label="元素顺序" prop="elementOrder">
          <el-input-number v-model="moduleForm.elementOrder" :min="1" placeholder="请输入元素顺序" />
        </el-form-item>
      </el-form>
      
      <template #footer>
        <el-button @click="showCreateDialog = false">取消</el-button>
        <el-button type="primary" @click="submitModule" :loading="submitting">
          {{ isEditing ? '更新' : '创建' }}
        </el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="showViewDialog" title="模块详情" width="800px">
      <div v-if="selectedModule" class="module-details">
        <el-descriptions :column="2" border>
          <el-descriptions-item label="ID">{{ selectedModule.id }}</el-descriptions-item>
          <el-descriptions-item label="模块ID">{{ selectedModule.moduleId }}</el-descriptions-item>
          <el-descriptions-item label="名称">{{ selectedModule.name }}</el-descriptions-item>
          <el-descriptions-item label="状态">
            <el-tag :type="selectedModule.status === 'active' ? 'success' : 'info'">
              {{ selectedModule.status === 'active' ? '活跃' : '非活跃' }}
            </el-tag>
          </el-descriptions-item>
          <el-descriptions-item label="描述" :span="2">{{ selectedModule.description }}</el-descriptions-item>
          <el-descriptions-item label="元素顺序">{{ selectedModule.elementOrder }}</el-descriptions-item>
          <el-descriptions-item label="创建时间">{{ formatDateTime(selectedModule.createdTime) }}</el-descriptions-item>
          <el-descriptions-item label="更新时间">{{ formatDateTime(selectedModule.updatedTime) }}</el-descriptions-item>
        </el-descriptions>
        
        <div v-if="selectedModule.elements && selectedModule.elements.length > 0" class="elements-section">
          <h3>包含的元素</h3>
          <el-table :data="selectedModule.elements" border>
            <el-table-column prop="elementId" label="元素ID" width="150" />
            <el-table-column prop="type" label="类型" width="100">
              <template #default="{ row }">
                <el-tag :type="getTypeTagType(row.type)">
                  {{ getTypeLabel(row.type) }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="description" label="描述" show-overflow-tooltip />
          </el-table>
        </div>
      </div>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { useReportModulesStore } from '../stores/reportModules'
import dayjs from 'dayjs'

const modulesStore = useReportModulesStore()

const showCreateDialog = ref(false)
const showViewDialog = ref(false)
const isEditing = ref(false)
const submitting = ref(false)
const selectedModule = ref(null)
const moduleFormRef = ref(null)

const moduleForm = ref({
  moduleId: '',
  name: '',
  description: '',
  status: 'active',
  elementOrder: 1
})

const moduleRules = {
  moduleId: [{ required: true, message: '请输入模块ID', trigger: 'blur' }],
  name: [{ required: true, message: '请输入模块名称', trigger: 'blur' }],
  status: [{ required: true, message: '请选择状态', trigger: 'change' }]
}

const formatDateTime = (dateTime) => {
  if (!dateTime) return '-'
  return dayjs(dateTime).format('YYYY-MM-DD HH:mm:ss')
}

const getTypeLabel = (type) => {
  const typeMap = {
    'text': '文本',
    'chart': '图表',
    'table': '表格',
    'form': '表单'
  }
  return typeMap[type] || type
}

const getTypeTagType = (type) => {
  const typeMap = {
    'text': 'info',
    'chart': 'success',
    'table': 'warning',
    'form': 'primary'
  }
  return typeMap[type] || 'info'
}

const resetForm = () => {
  moduleForm.value = {
    moduleId: '',
    name: '',
    description: '',
    status: 'active',
    elementOrder: 1
  }
}

const createModule = () => {
  isEditing.value = false
  resetForm()
  showCreateDialog.value = true
}

const editModule = (module) => {
  isEditing.value = true
  moduleForm.value = {
    moduleId: module.moduleId,
    name: module.name,
    description: module.description || '',
    status: module.status,
    elementOrder: module.elementOrder || 1
  }
  showCreateDialog.value = true
}

const viewModule = async (module) => {
  try {
    const response = await modulesStore.fetchModuleById(module.id)
    selectedModule.value = response
    showViewDialog.value = true
  } catch (error) {
    ElMessage.error('获取模块详情失败')
  }
}

const submitModule = async () => {
  try {
    submitting.value = true
    
    if (isEditing.value) {
      await modulesStore.updateModule(selectedModule.value.id, moduleForm.value)
      ElMessage.success('模块更新成功')
    } else {
      await modulesStore.createModule(moduleForm.value)
      ElMessage.success('模块创建成功')
    }
    
    showCreateDialog.value = false
    resetForm()
  } catch (error) {
    ElMessage.error(error.message || '操作失败')
  } finally {
    submitting.value = false
  }
}

const deleteModule = async (module) => {
  try {
    await ElMessageBox.confirm(
      `确定要删除模块 "${module.name}" 吗？`,
      '确认删除',
      {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }
    )
    
    await modulesStore.deleteModule(module.id)
    ElMessage.success('模块删除成功')
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error('删除模块失败')
    }
  }
}

onMounted(() => {
  modulesStore.fetchModules()
})
</script>

<style scoped>
.modules-page {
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

.module-details {
  padding: 20px 0;
}

.elements-section {
  margin-top: 30px;
  padding-top: 20px;
  border-top: 1px solid #e4e7ed;
}

.elements-section h3 {
  margin: 0 0 15px 0;
  color: #409eff;
}
</style>
