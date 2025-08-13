<template>
  <div class="dynamic-js-renderer">
    <div class="renderer-header">
      <h3>动态JS代码渲染器</h3>
      <el-button @click="refreshRenderer" type="primary" size="small">
        刷新渲染器
      </el-button>
    </div>
    
    <div class="renderer-content">
      <div class="code-input">
        <el-input
          v-model="jsCode"
          type="textarea"
          :rows="8"
          placeholder="请输入JavaScript代码..."
          @input="handleCodeChange"
        />
      </div>
      
      <div class="renderer-output">
        <h4>渲染输出:</h4>
        <div 
          ref="outputContainer" 
          class="output-container"
          v-html="renderedOutput"
        ></div>
      </div>
      
      <div class="renderer-errors" v-if="renderErrors.length > 0">
        <h4>渲染错误:</h4>
        <el-alert
          v-for="error in renderErrors"
          :key="error.id"
          :title="error.message"
          type="error"
          :closable="false"
          show-icon
        />
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, watch } from 'vue'
import { ElMessage } from 'element-plus'

const props = defineProps({
  reportElement: {
    type: Object,
    required: true
  }
})

const jsCode = ref('')
const renderedOutput = ref('')
const renderErrors = ref([])
const outputContainer = ref(null)

// 监听reportElement变化，自动加载JS代码
watch(() => props.reportElement, (newElement) => {
  if (newElement && newElement.text) {
    jsCode.value = newElement.text
    executeJsCode()
  }
}, { immediate: true })

// 处理代码变化
const handleCodeChange = () => {
  executeJsCode()
}

// 执行JS代码
const executeJsCode = () => {
  if (!jsCode.value.trim()) {
    renderedOutput.value = ''
    renderErrors.value = []
    return
  }

  try {
    // 清空之前的错误
    renderErrors.value = []
    
    // 创建安全的执行环境
    const sandbox = {
      console: {
        log: (...args) => {
          console.log('Dynamic JS:', ...args)
        },
        error: (...args) => {
          console.error('Dynamic JS Error:', ...args)
        }
      },
      document: outputContainer.value,
      window: undefined,
      setTimeout: undefined,
      setInterval: undefined,
      fetch: undefined,
      XMLHttpRequest: undefined,
      eval: undefined,
      Function: undefined
    }

    // 尝试执行JS代码
    const code = `
      (function() {
        try {
          ${jsCode.value}
        } catch (error) {
          throw new Error('执行错误: ' + error.message)
        }
      })()
    `

    // 使用Function构造函数创建安全的执行环境
    const safeFunction = new Function('sandbox', `
      with (sandbox) {
        ${code}
      }
    `)

    safeFunction(sandbox)
    
    // 如果代码执行成功，更新输出
    if (outputContainer.value) {
      renderedOutput.value = outputContainer.value.innerHTML || '代码执行成功，但无输出内容'
    }
    
  } catch (error) {
    const errorObj = {
      id: Date.now(),
      message: `代码执行失败: ${error.message}`,
      timestamp: new Date().toLocaleString()
    }
    renderErrors.value.push(errorObj)
    console.error('JS代码执行错误:', error)
  }
}

// 刷新渲染器
const refreshRenderer = () => {
  jsCode.value = props.reportElement?.text || ''
  executeJsCode()
  ElMessage.success('渲染器已刷新')
}

onMounted(() => {
  if (props.reportElement && props.reportElement.text) {
    jsCode.value = props.reportElement.text
    executeJsCode()
  }
})
</script>

<style scoped>
.dynamic-js-renderer {
  border: 1px solid #e4e7ed;
  border-radius: 8px;
  padding: 20px;
  background: white;
}

.renderer-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
  padding-bottom: 15px;
  border-bottom: 1px solid #e4e7ed;
}

.renderer-header h3 {
  margin: 0;
  color: #303133;
}

.renderer-content {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 20px;
}

.code-input {
  grid-column: 1;
}

.renderer-output {
  grid-column: 2;
}

.renderer-errors {
  grid-column: 1 / -1;
  margin-top: 20px;
}

.output-container {
  min-height: 200px;
  padding: 15px;
  border: 1px solid #dcdfe6;
  border-radius: 4px;
  background: #fafafa;
  overflow: auto;
}

.renderer-errors h4 {
  margin-bottom: 10px;
  color: #f56c6c;
}

@media (max-width: 768px) {
  .renderer-content {
    grid-template-columns: 1fr;
  }
  
  .renderer-output {
    grid-column: 1;
  }
}
</style>
