import { createRouter, createWebHistory } from 'vue-router'
import Home from '../views/Home.vue'
import Reports from '../views/Reports.vue'
import Templates from '../views/Templates.vue'
import Modules from '../views/Modules.vue'
import Elements from '../views/Elements.vue'

const routes = [
  {
    path: '/',
    name: 'Home',
    component: Home
  },
  {
    path: '/reports',
    name: 'Reports',
    component: Reports
  },
  {
    path: '/templates',
    name: 'Templates',
    component: Templates
  },
  {
    path: '/modules',
    name: 'Modules',
    component: Modules
  },
  {
    path: '/elements',
    name: 'Elements',
    component: Elements
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

export default router
