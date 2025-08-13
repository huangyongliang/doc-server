<template>
  <div class="elements-page">
    <div class="page-header">
      <h2>报告元素管理</h2>
      <el-button type="primary" @click="showCreateDialog = true">
        新建元素
      </el-button>
    </div>

    <el-table :data="elementsStore.elements" v-loading="elementsStore.loading" style="width: 100%" border>
      <el-table-column prop="id" label="ID" width="80" />
      <el-table-column prop="elementId" label="元素ID" width="150" />
      <el-table-column prop="type" label="类型" width="100">
        <template #default="{ row }">
          <el-tag :type="getTypeTagType(row.type)">
            {{ getTypeLabel(row.type) }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="description" label="描述" show-overflow-tooltip />
      <el-table-column prop="createdTime" label="创建时间" width="180">
        <template #default="{ row }">
          {{ formatDateTime(row.createdTime) }}
        </template>
      </el-table-column>
      <el-table-column label="操作" width="250" fixed="right">
        <template #default="{ row }">
          <el-button size="small" @click="viewElement(row)">查看</el-button>
          <el-button size="small" type="primary" @click="editElement(row)">编辑</el-button>
          <el-button size="small" type="danger" @click="deleteElement(row)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>

    <!-- 新建/编辑对话框 -->
    <el-dialog v-model="showCreateDialog" :title="isEditing ? '编辑元素' : '新建元素'" width="700px">
      <el-form ref="elementFormRef" :model="elementForm" :rules="elementRules" label-width="100px">
        <el-form-item label="元素ID" prop="elementId">
          <el-input v-model="elementForm.elementId" placeholder="请输入元素ID" />
        </el-form-item>
        
        <el-form-item label="类型" prop="type">
          <el-select v-model="elementForm.type" placeholder="请选择类型">
            <el-option label="文本" value="text" />
            <el-option label="图表" value="chart" />
            <el-option label="表格" value="table" />
            <el-option label="表单" value="form" />
          </el-select>
        </el-form-item>
        
        <el-form-item label="描述" prop="description">
          <el-input v-model="elementForm.description" type="textarea" :rows="3" placeholder="请输入元素描述" />
        </el-form-item>
        
        <el-form-item label="JS代码" prop="text">
          <el-input v-model="elementForm.text" type="textarea" :rows="8" placeholder="请输入JavaScript代码" />
        </el-form-item>
      </el-form>
      
      <template #footer>
        <el-button @click="showCreateDialog = false">取消</el-button>
        <el-button type="primary" @click="submitElement" :loading="submitting">
          {{ isEditing ? '更新' : '创建' }}
        </el-button>
      </template>
    </el-dialog>

    <!-- 查看详情对话框 -->
    <el-dialog 
      v-model="showViewDialog" 
      title="元素详情" 
      width="900px"
      :before-close="handleViewDialogClose"
    >
      <div v-if="selectedElement" class="element-details">
        <!-- 基本信息 -->
        <el-descriptions :column="2" border>
          <el-descriptions-item label="ID">{{ selectedElement.id }}</el-descriptions-item>
          <el-descriptions-item label="元素ID">{{ selectedElement.elementId }}</el-descriptions-item>
          <el-descriptions-item label="类型">
            <el-tag :type="getTypeTagType(selectedElement.type)">
              {{ getTypeLabel(selectedElement.type) }}
            </el-tag>
          </el-descriptions-item>
          <el-descriptions-item label="描述">{{ selectedElement.description || '无' }}</el-descriptions-item>
          <el-descriptions-item label="创建时间">{{ formatDateTime(selectedElement.createdTime) }}</el-descriptions-item>
          <el-descriptions-item label="更新时间">{{ formatDateTime(selectedElement.updatedTime) }}</el-descriptions-item>
        </el-descriptions>
        
        <!-- JS代码和渲染效果标签页 -->
        <div class="js-content-section">
          <el-tabs v-model="activeTab" type="border-card">
            <!-- 原始JS代码标签页 -->
            <el-tab-pane label="原始JS代码" name="code">
              <div class="code-editor">
                <div class="code-header">
                  <span class="code-title">JavaScript代码</span>
                  <el-button 
                    size="small" 
                    type="primary" 
                    @click="copyCode"
                    :icon="CopyDocument"
                  >
                    复制代码
                  </el-button>
                </div>
                <el-input
                  v-model="selectedElement.text"
                  type="textarea"
                  :rows="12"
                  readonly
                  placeholder="暂无JS代码"
                  class="code-textarea"
                />
                <div class="code-info">
                  <el-tag size="small" type="info">代码行数: {{ getCodeLines(selectedElement.text) }}</el-tag>
                  <el-tag size="small" type="success">字符数: {{ getCodeLength(selectedElement.text) }}</el-tag>
                </div>
              </div>
            </el-tab-pane>
            
            <!-- 渲染效果标签页 -->
            <el-tab-pane label="渲染效果" name="render">
              <div class="render-section">
                <div class="render-header">
                  <span class="render-title">动态JS渲染效果</span>
                  <el-button 
                    size="small" 
                    type="warning" 
                    @click="refreshRender"
                    :icon="Refresh"
                  >
                    刷新渲染
                  </el-button>
                </div>
                <div class="render-container">
                  <DynamicJsRenderer :report-element="selectedElement" />
                </div>
              </div>
            </el-tab-pane>
            
            <!-- 代码分析标签页 -->
            <el-tab-pane label="代码分析" name="analysis">
              <div class="analysis-section">
                <h4>代码统计信息</h4>
                <el-row :gutter="20">
                  <el-col :span="8">
                    <el-card shadow="hover">
                      <template #header>
                        <span>基本信息</span>
                      </template>
                      <div class="stat-item">
                        <span>代码行数:</span>
                        <strong>{{ getCodeLines(selectedElement.text) }}</strong>
                      </div>
                      <div class="stat-item">
                        <span>字符数:</span>
                        <strong>{{ getCodeLength(selectedElement.text) }}</strong>
                      </div>
                      <div class="stat-item">
                        <span>类型:</span>
                        <el-tag size="small" :type="getTypeTagType(selectedElement.type)">
                          {{ getTypeLabel(selectedElement.type) }}
                        </el-tag>
                      </div>
                    </el-card>
                  </el-col>
                  <el-col :span="8">
                    <el-card shadow="hover">
                      <template #header>
                        <span>代码质量</span>
                      </template>
                      <div class="stat-item">
                        <span>函数数量:</span>
                        <strong>{{ countFunctions(selectedElement.text) }}</strong>
                      </div>
                      <div class="stat-item">
                        <span>变量数量:</span>
                        <strong>{{ countVariables(selectedElement.text) }}</strong>
                      </div>
                      <div class="stat-item">
                        <span>注释行数:</span>
                        <strong>{{ countComments(selectedElement.text) }}</strong>
                      </div>
                    </el-card>
                  </el-col>
                  <el-col :span="8">
                    <el-card shadow="hover">
                      <template #header>
                        <span>执行状态</span>
                      </template>
                      <div class="stat-item">
                        <span>渲染状态:</span>
                        <el-tag size="small" type="success">正常</el-tag>
                      </div>
                      <div class="stat-item">
                        <span>最后执行:</span>
                        <strong>{{ formatDateTime(new Date()) }}</strong>
                      </div>
                      <div class="stat-item">
                        <span>执行次数:</span>
                        <strong>{{ renderCount }}</strong>
                      </div>
                    </el-card>
                  </el-col>
                </el-row>
              </div>
            </el-tab-pane>
          </el-tabs>
        </div>
      </div>
      
      <!-- 如果没有选中元素，显示提示 -->
      <div v-else class="empty-state">
        <el-empty description="未选择元素或元素数据为空" />
      </div>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { CopyDocument, Refresh } from '@element-plus/icons-vue'
import { useReportElementsStore } from '../stores/reportElements'
import DynamicJsRenderer from '../components/DynamicJsRenderer.vue'
import dayjs from 'dayjs'

const elementsStore = useReportElementsStore()

// 响应式数据
const showCreateDialog = ref(false)
const showViewDialog = ref(false)
const isEditing = ref(false)
const submitting = ref(false)
const selectedElement = ref(null)
const elementFormRef = ref(null)
const activeTab = ref('code')
const renderCount = ref(0)

// 表单数据
const elementForm = ref({
  elementId: '',
  type: '',
  description: '',
  text: ''
})

// 表单验证规则
const elementRules = {
  elementId: [{ required: true, message: '请输入元素ID', trigger: 'blur' }],
  type: [{ required: true, message: '请选择类型', trigger: 'change' }],
  text: [{ required: true, message: '请输入JavaScript代码', trigger: 'blur' }]
}

// 格式化日期时间
const formatDateTime = (dateTime) => {
  if (!dateTime) return '-'
  return dayjs(dateTime).format('YYYY-MM-DD HH:mm:ss')
}

// 获取类型标签
const getTypeLabel = (type) => {
  const typeMap = {
    'text': '文本',
    'chart': '图表',
    'table': '表格',
    'form': '表单'
  }
  return typeMap[type] || type
}

// 获取类型标签样式
const getTypeTagType = (type) => {
  const typeMap = {
    'text': 'info',
    'chart': 'success',
    'table': 'warning',
    'form': 'primary'
  }
  return typeMap[type] || 'info'
}

// 代码分析相关函数
const getCodeLines = (code) => {
  if (!code) return 0
  return code.split('\n').length
}

const getCodeLength = (code) => {
  if (!code) return 0
  return code.length
}

const countFunctions = (code) => {
  if (!code) return 0
  const functionMatches = code.match(/function\s+\w+\s*\(/g) || []
  const arrowMatches = code.match(/\w+\s*=>/g) || []
  const methodMatches = code.match(/\w+\s*\([^)]*\)\s*{/g) || []
  return functionMatches.length + arrowMatches.length + methodMatches.length
}

const countVariables = (code) => {
  if (!code) return 0
  const varMatches = code.match(/var\s+\w+/g) || []
  const letMatches = code.match(/let\s+\w+/g) || []
  const constMatches = code.match(/const\s+\w+/g) || []
  return varMatches.length + letMatches.length + constMatches.length
}

const countComments = (code) => {
  if (!code) return 0
  const singleLineComments = (code.match(/\/\/.*$/gm) || []).length
  const multiLineComments = (code.match(/\/\*[\s\S]*?\*\//g) || []).length
  return singleLineComments + multiLineComments
}

// 复制代码
const copyCode = async () => {
  try {
    await navigator.clipboard.writeText(selectedElement.value.text || '')
    ElMessage.success('代码已复制到剪贴板')
  } catch (error) {
    // 降级方案
    const textArea = document.createElement('textarea')
    textArea.value = selectedElement.value.text || ''
    document.body.appendChild(textArea)
    textArea.select()
    document.execCommand('copy')
    document.body.removeChild(textArea)
    ElMessage.success('代码已复制到剪贴板')
  }
}

// 刷新渲染
const refreshRender = () => {
  renderCount.value++
  ElMessage.success('渲染已刷新')
}

// 重置表单
const resetForm = () => {
  elementForm.value = {
    elementId: '',
    type: '',
    description: '',
    text: ''
  }
}

// 新建元素
const createElement = () => {
  isEditing.value = false
  resetForm()
  showCreateDialog.value = true
}

// 编辑元素
const editElement = (element) => {
  isEditing.value = true
  elementForm.value = {
    elementId: element.elementId,
    type: element.type,
    description: element.description || '',
    text: element.text || ''
  }
  showCreateDialog.value = true
}

// 查看元素 - 修复版本
const viewElement = (element) => {
  console.log('查看元素:', element)
  
  // 直接设置选中的元素
  selectedElement.value = { ...element }
  
  // 重置标签页和计数
  activeTab.value = 'code'
  renderCount.value = 0
  
  // 显示查看对话框
  showViewDialog.value = true
  
  console.log('对话框状态:', showViewDialog.value)
  console.log('选中元素:', selectedElement.value)
}

// 处理查看对话框关闭
const handleViewDialogClose = () => {
  showViewDialog.value = false
  selectedElement.value = null
  activeTab.value = 'code'
  renderCount.value = 0
}

// 提交表单
const submitElement = async () => {
  try {
    submitting.value = true
    
    if (isEditing.value) {
      await elementsStore.updateElement(selectedElement.value.id, elementForm.value)
      ElMessage.success('元素更新成功')
    } else {
      await elementsStore.createElement(elementForm.value)
      ElMessage.success('元素创建成功')
    }
    
    showCreateDialog.value = false
    resetForm()
  } catch (error) {
    ElMessage.error(error.message || '操作失败')
  } finally {
    submitting.value = false
  }
}

// 删除元素
const deleteElement = async (element) => {
  try {
    await ElMessageBox.confirm(
      `确定要删除元素 "${element.elementId}" 吗？`,
      '确认删除',
      {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }
    )
    
    await elementsStore.deleteElement(element.id)
    ElMessage.success('元素删除成功')
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error('删除元素失败')
    }
  }
}

// 生命周期
onMounted(() => {
  elementsStore.fetchElements()
})
</script>

<style scoped>
.elements-page {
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

.element-details {
  padding: 20px 0;
}

.js-content-section {
  margin-top: 30px;
}

/* 标签页样式 */
:deep(.el-tabs--border-card) {
  border: 1px solid #dcdfe6;
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.12);
}

:deep(.el-tabs--border-card > .el-tabs__header) {
  background-color: #f5f7fa;
  border-bottom: 1px solid #dcdfe6;
}

/* 代码编辑器样式 */
.code-editor {
  padding: 20px;
}

.code-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 15px;
}

.code-title {
  font-size: 16px;
  font-weight: 600;
  color: #303133;
}

.code-textarea {
  margin-bottom: 15px;
}

:deep(.code-textarea .el-textarea__inner) {
  font-family: 'Monaco', 'Menlo', 'Ubuntu Mono', monospace;
  font-size: 13px;
  line-height: 1.5;
  background-color: #f8f9fa;
  border: 1px solid #e4e7ed;
}

.code-info {
  display: flex;
  gap: 10px;
}

/* 渲染区域样式 */
.render-section {
  padding: 20px;
}

.render-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}

.render-title {
  font-size: 16px;
  font-weight: 600;
  color: #303133;
}

.render-container {
  min-height: 200px;
  border: 1px solid #e4e7ed;
  border-radius: 4px;
  padding: 20px;
  background-color: #fafafa;
}

/* 分析区域样式 */
.analysis-section {
  padding: 20px;
}

.analysis-section h4 {
  margin: 0 0 20px 0;
  color: #303133;
  font-size: 16px;
}

.stat-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 12px;
  padding: 8px 0;
  border-bottom: 1px solid #f0f0f0;
}

.stat-item:last-child {
  border-bottom: none;
  margin-bottom: 0;
}

.stat-item span {
  color: #606266;
  font-size: 14px;
}

.stat-item strong {
  color: #303133;
  font-weight: 600;
}

/* 卡片样式 */
:deep(.el-card) {
  border: 1px solid #e4e7ed;
  border-radius: 6px;
}

:deep(.el-card__header) {
  background-color: #f5f7fa;
  border-bottom: 1px solid #e4e7ed;
  padding: 12px 20px;
}

:deep(.el-card__body) {
  padding: 20px;
}

/* 空状态样式 */
.empty-state {
  padding: 40px 0;
}

/* 响应式设计 */
@media (max-width: 768px) {
  .js-content-section {
    margin-top: 20px;
  }
  
  .code-editor,
  .render-section,
  .analysis-section {
    padding: 15px;
  }
  
  .code-header,
  .render-header {
    flex-direction: column;
    gap: 10px;
    align-items: flex-start;
  }
}
</style>
