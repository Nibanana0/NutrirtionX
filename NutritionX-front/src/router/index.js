import { createRouter, createWebHistory } from 'vue-router'
import { useUserStore } from '../stores/user'

// 使用动态导入避免异步组件问题
const HomePage = () => import('../components/HomePage.vue')
const AIChat = () => import('../components/ConsultationPage.vue')
const ServiceTypeSelection = () => import('../views/ServiceTypeSelection.vue')
const FoodKnowledge = () => import('../components/IngredientLibraryPage.vue')
const RecommendationPage = () => import('../components/RecommendationPage.vue')
const TongueDiagnosis = () => import('../components/TongueDiagnosisPage.vue')
const TongueShare = () => import('../components/TongueSharePage.vue')
const Login = () => import('../components/LoginPage.vue')

const routes = [
  {
    path: '/login',
    name: 'Login',
    component: Login,
    meta: { requiresAuth: false }
  },
  {
    path: '/',
    name: 'Home',
    component: HomePage,
    meta: { requiresAuth: true }
  },
  {
    path: '/chat',
    name: 'ServiceTypeSelection',
    component: ServiceTypeSelection,
    meta: { requiresAuth: true }
  },
  {
    path: '/chat/consultation',
    name: 'Chat',
    component: AIChat,
    meta: { requiresAuth: true }
  },
  {
    path: '/knowledge',
    name: 'Knowledge',
    component: FoodKnowledge,
    meta: { requiresAuth: true }
  },
  {
    path: '/recommendation',
    name: 'Recommendation',
    component: RecommendationPage,
    meta: { requiresAuth: true }
  },
  {
    path: '/tongue-diagnosis',
    name: 'TongueDiagnosis',
    component: TongueDiagnosis,
    meta: { requiresAuth: true }
  },
  {
    path: '/tongue-share/:shareCode',
    name: 'TongueShare',
    component: TongueShare,
    meta: { requiresAuth: false }
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

// 路由守卫
router.beforeEach((to, from, next) => {
  const userStore = useUserStore()
  
  // 恢复用户状态
  if (!userStore.user) userStore.restoreUser && userStore.restoreUser()
  
  // 如果访问的是登录页，直接放行
  if (to.path === '/login') {
    // 如果已经登录，重定向到首页
    if (userStore.isAuthenticated) {
      next('/')
    } else {
      next()
    }
  } else {
    // 访问其他页面，需要检查登录状态
    if (to.meta.requiresAuth && !userStore.isAuthenticated) {
      // 需要认证但未登录，重定向到登录页
      next('/login')
    } else {
      next()
    }
  }
})

export default router