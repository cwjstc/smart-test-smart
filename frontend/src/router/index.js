import { createRouter, createWebHistory } from 'vue-router'

const Layout = () => import('../views/Layout.vue')
const Home = () => import('../views/Home.vue')
const Login = () => import('../views/Login.vue')
const CaseLibrary = () => import('../views/CaseLibrary.vue')
const CaseDetail = () => import('../views/CaseDetail.vue')
const PlanList = () => import('../views/PlanList.vue')
const PlanDetail = () => import('../views/PlanDetail.vue')
const UserManage = () => import('../views/UserManage.vue')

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
