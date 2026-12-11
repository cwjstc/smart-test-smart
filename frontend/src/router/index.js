import { createRouter, createWebHistory } from 'vue-router'
import Layout from '../views/Layout.vue'
import Home from '../views/Home.vue'
import Login from '../views/Login.vue'
import CaseLibrary from '../views/CaseLibrary.vue'
import CaseDetail from '../views/CaseDetail.vue'
import PlanList from '../views/PlanList.vue'
import PlanDetail from '../views/PlanDetail.vue'
import UserManage from '../views/UserManage.vue'

const routes = [
  { path: '/login', component: Login },
  {
    path: '/',
    component: Layout,
    children: [
      { path: '', redirect: '/home' },
      { path: 'home', component: Home },
      { path: 'cases', component: CaseLibrary },
      { path: 'cases/:id', component: CaseDetail },
      { path: 'plans', component: PlanList },
      { path: 'plans/:id', component: PlanDetail },
      { path: 'users', component: UserManage }
    ]
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

router.beforeEach((to) => {
  const token = localStorage.getItem('token')
  if (to.path !== '/login' && !token) {
    return '/login'
  }
  return true
})

export default router
