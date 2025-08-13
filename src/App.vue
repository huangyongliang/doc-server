<template>
  <div id="app">
    <el-container>
      <el-header>
        <div class="header-content">
          <h1>文档服务器管理系统</h1>
        </div>
      </el-header>
      <el-container>
        <el-aside width="200px">
          <el-menu
            :default-active="$route.path"
            router
            class="sidebar-menu"
          >
            <el-menu-item index="/">
              <el-icon><House /></el-icon>
              <span>首页</span>
            </el-menu-item>
            <el-menu-item index="/reports">
              <el-icon><Document /></el-icon>
              <span>报告管理</span>
            </el-menu-item>
            <el-menu-item index="/templates">
              <el-icon><Files /></el-icon>
              <span>模板管理</span>
            </el-menu-item>
            <el-menu-item index="/modules">
              <el-icon><Grid /></el-icon>
              <span>模块管理</span>
            </el-menu-item>
            <el-menu-item index="/elements">
              <el-icon><Box /></el-icon>
              <span>元素管理</span>
            </el-menu-item>
          </el-menu>
        </el-aside>
        <el-main>
          <router-view />
        </el-main>
      </el-container>
    </el-container>
  </div>
</template>

<script setup>
import { House, Document, Files, Grid, Box } from '@element-plus/icons-vue'
</script>

<style scoped>
#app {
  height: 100vh;
}

.el-header {
  background-color: #409eff;
  color: white;
  line-height: 60px;
}

.header-content {
  display: flex;
  align-items: center;
  justify-content: center;
}

.header-content h1 {
  margin: 0;
  font-size: 24px;
}

.el-aside {
  background-color: #f5f7fa;
}

.sidebar-menu {
  height: 100%;
  border-right: none;
}

.el-main {
  padding: 20px;
  background-color: #f0f2f5;
}
</style>
