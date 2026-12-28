<template>
  <div class="login-page min-h-screen w-full flex justify-center bg-gray-100">
    <div class="login-container w-full min-h-screen flex overflow-hidden">
      <!-- 左侧插画区域：小屏隐藏，避免两栏各 50% 把表单挤没 -->
      <div class="login-illustration hidden lg:flex w-1/2 illustration-bg flex-col justify-center items-center p-10 xl:p-16 relative">
        <div class="login-bg-overlay absolute inset-0 opacity-20">
          <img src="https://ai-public.mastergo.com/ai/img_res/2a28dca6bffc1a6439e65bd42d0c2d4d.jpg" alt="药食同源插画" class="w-full h-full object-cover object-center">
        </div>
        <!-- 绿色遮罩层 -->
        <div class="login-green-mask absolute inset-0"></div>
        
        <!-- 标题区域 -->
        <div class="login-title-area relative z-10 text-center mb-10 xl:mb-14" style="max-width: 420px ;">
          <h1 class="login-main-title text-5xl xl:text-6xl font-['Pacifico'] text-primary mb-4 xl:mb-6 drop-shadow-sm" style="color: #2d5940;">药食同源</h1>
          <p class="login-subtitle text-lg xl:text-2xl font-light tracking-wide" style="color: #3d4a42;">Natural Harmony, Healthy Living</p>
        </div>
        
        <!-- 特性卡片区域 -->
        <div class="login-features relative z-10 grid grid-cols-2 gap-4 xl:gap-6 mb-10 xl:mb-14" style="max-width: 420px ;">
          <div class="login-feature-card bg-white bg-opacity-90 rounded-2xl p-5 xl:p-7 flex flex-col items-center shadow-lg hover:shadow-xl transition-all duration-300 hover:scale-105">
            <Sprout class="w-9 h-9 xl:w-11 xl:h-11 mb-3" style="color: #3d6b55;" />
            <h3 class="login-feature-title font-semibold text-base xl:text-lg mb-1" style="color: #2d3748;">天然食材</h3>
            <p class="login-feature-desc text-sm xl:text-base" style="color: #4a5568;">精选优质原料</p>
          </div>
          <div class="login-feature-card bg-white bg-opacity-90 rounded-2xl p-5 xl:p-7 flex flex-col items-center shadow-lg hover:shadow-xl transition-all duration-300 hover:scale-105">
            <FlaskConical class="w-9 h-9 xl:w-11 xl:h-11 mb-3" style="color: #3d6b55;" />
            <h3 class="login-feature-title font-semibold text-base xl:text-lg mb-1" style="color: #2d3748;">传统工艺</h3>
            <p class="login-feature-desc text-sm xl:text-base" style="color: #4a5568;">古法炮制技艺</p>
          </div>
          <div class="login-feature-card bg-white bg-opacity-90 rounded-2xl p-5 xl:p-7 flex flex-col items-center shadow-lg hover:shadow-xl transition-all duration-300 hover:scale-105">
            <Heart class="w-9 h-9 xl:w-11 xl:h-11 mb-3" style="color: #3d6b55;" />
            <h3 class="login-feature-title font-semibold text-base xl:text-lg mb-1" style="color: #2d3748;">养生之道</h3>
            <p class="login-feature-desc text-sm xl:text-base" style="color: #4a5568;">平衡身心健康</p>
          </div>
          <div class="login-feature-card bg-white bg-opacity-90 rounded-2xl p-5 xl:p-7 flex flex-col items-center shadow-lg hover:shadow-xl transition-all duration-300 hover:scale-105">
            <Leaf class="w-9 h-9 xl:w-11 xl:h-11 mb-3" style="color: #3d6b55;" />
            <h3 class="login-feature-title font-semibold text-base xl:text-lg mb-1" style="color: #2d3748;">绿色环保</h3>
            <p class="login-feature-desc text-sm xl:text-base" style="color: #4a5568;">可持续发展理念</p>
          </div>
        </div>
        
        <!-- 底部引用区域 -->
        <div class="login-quote text-center relative z-10" style="max-width: 420px;">
          <p class="login-quote-text text-base xl:text-xl italic font-medium mb-2" style="color: #2d3748;">"药补不如食补,食补不如神补"</p>
          <p class="login-quote-source text-sm xl:text-base" style="color: #4a5568;">——《黄帝内经》</p>
        </div>
      </div>
      
      <!-- 右侧表单区域：小屏占满整屏 -->
      <div class="login-form-area w-full lg:w-1/2 bg-white flex items-center justify-center px-5 sm:px-10 lg:px-10 xl:px-20 py-8 sm:py-12 lg:py-10 xl:py-16">
        <div class="login-form-wrapper w-full" style="max-width: 420px;">
          <!-- 小屏品牌头：插画隐藏后补一个品牌标识，避免登录页没有产品信息 -->
          <div class="lg:hidden flex flex-col items-center text-center mb-6">
            <img src="/logo.png" alt="NutritionX Logo" class="w-14 h-14 rounded-full shadow-sm mb-3" />
            <h1 class="text-2xl font-bold text-[#5a9367] tracking-wide">NutritionX</h1>
            <p class="text-sm text-[#6b8e6f] mt-1">智能药食推荐与问答系统</p>
          </div>
          <!-- 标签切换 -->
          <el-tabs v-model="activeTab" class="login-tabs">
            <el-tab-pane label="登录" name="login">
              <!-- 登录表单 -->
              <div class="form-container">
                <el-form :model="loginForm" class="login-form" label-position="top">
                  <el-form-item label="用户名">
                    <el-input 
                      v-model="loginForm.username" 
                      placeholder="请输入用户名"
                      size="large"
                      :prefix-icon="User"
                    />
                  </el-form-item>
                  
                  <el-form-item label="密码" class="mt-5">
                    <el-input 
                      v-model="loginForm.password" 
                      type="password"
                      placeholder="请输入密码"
                      size="large"
                      :prefix-icon="Lock"
                      show-password
                    />
                  </el-form-item>
                  
                  <!-- 首次使用提示 -->
                  <div class="first-use-hint text-center mt-4 mb-2">
                    <span class="text-gray-500 text-sm">首次使用请点击</span>
                    <el-link 
                      type="primary" 
                      :underline="false" 
                      class="text-sm font-medium"
                      @click="activeTab = 'register'"
                    >
                      注册按钮
                    </el-link>
                  </div>
                  
                  <el-button 
                    type="primary" 
                    size="large"
                    class="login-btn w-full mt-6"
                    @click="handleLogin"
                  >
                    登录
                  </el-button>
                </el-form>
              </div>
            </el-tab-pane>
            
            <el-tab-pane label="注册" name="register">
              <!-- 注册表单 -->
              <div class="form-container">
                <el-form :model="registerForm" class="login-form" label-position="top">
                  <el-form-item label="用户名">
                    <el-input 
                      v-model="registerForm.username" 
                      placeholder="请输入用户名"
                      size="large"
                      :prefix-icon="User"
                    />
                  </el-form-item>
                  
                  <el-form-item label="密码" class="mt-5">
                    <el-input 
                      v-model="registerForm.password" 
                      type="password"
                      placeholder="请输入密码"
                      size="large"
                      :prefix-icon="Lock"
                      show-password
                    />
                  </el-form-item>
                  
                  <el-form-item label="确认密码" class="mt-5">
                    <el-input 
                      v-model="registerForm.confirmPassword" 
                      type="password"
                      placeholder="请再次输入密码"
                      size="large"
                      :prefix-icon="Lock"
                      show-password
                    />
                  </el-form-item>
                  
                  <el-button 
                    type="primary" 
                    size="large"
                    class="login-btn w-full mt-8"
                    @click="handleRegister"
                  >
                    注册
                  </el-button>
                </el-form>
              </div>
            </el-tab-pane>
          </el-tabs>
          
          <!-- 底部信息 -->
          <el-divider class="my-10" />
          
          <div class="login-footer text-center">
            <p class="text-gray-500 text-sm">
              继续使用即表示您同意我们的
              <el-link type="primary" :underline="false">服务条款</el-link>
              和
              <el-link type="primary" :underline="false">隐私政策</el-link>
            </p>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script>
import { User, Lock, Message } from '@element-plus/icons-vue'
import { Sprout, FlaskConical, Heart, Leaf } from 'lucide-vue-next'
import { useUserStore } from '../stores/user'
import { useTokenStore } from '../stores/token'
import { ElMessage } from 'element-plus'
import { userRegisterService, userLoginService } from '../api/user'

export default {
  name: 'Login',
  components: {
    Sprout,
    FlaskConical,
    Heart,
    Leaf
  },
  emits: ['login'],
  data() {
    return {
      activeTab: 'login',
      loginForm: {
        username: '',
        password: ''
      },
      registerForm: {
        username: '',
        password: '',
        confirmPassword: ''
      },
      User,
      Lock,
      Message
    }
  },
  
  created() {
    // 初始化用户和token存储
    this.userStore = useUserStore()
    this.tokenStore = useTokenStore()
  },
  methods: {
    async handleLogin() {
      if (!this.loginForm.username || !this.loginForm.password) {
        ElMessage.warning('请填写完整的登录信息')
        return
      }
      
      try {
        // 调用后端登录接口
        const resp = await userLoginService({
          username: this.loginForm.username,
          password: this.loginForm.password
        })
        // 经过拦截器，成功时 resp 为统一结构 { code, message, data }
        const token = resp && resp.data
        if (!token || typeof token !== 'string') {
          throw new Error('登录响应异常')
        }
        this.tokenStore.setToken({ token, username: this.loginForm.username })
        
        // 设置用户信息
        this.userStore.setUser({
          username: this.loginForm.username,
          avatar: 'https://cube.elemecdn.com/0/88/03b0d39583f48206768a7534e55bcpng.png'
        })
        
        ElMessage.success('登录成功！')
        
        // 添加淡出动画效果
        document.querySelector('.login-page').classList.add('fade-out')
        
        // 动画完成后跳转到首页
        setTimeout(() => {
          this.$router.push('/')
        }, 600)
      } catch (error) {
        // 统一错误提示由拦截器处理，这里仅保证不继续“假登录”
        console.error('登录失败:', error)
      }
    },
    async handleRegister() {
      if (!this.registerForm.username || !this.registerForm.password || !this.registerForm.confirmPassword) {
        ElMessage.warning('请填写完整的注册信息')
        return
      }
      
      if (this.registerForm.password !== this.registerForm.confirmPassword) {
        ElMessage.error('两次密码输入不一致')
        return
      }
      
      try {
        // 调用后端注册接口
        const result = await userRegisterService({
          username: this.registerForm.username,
          password: this.registerForm.password
        })
        
        ElMessage.success('注册成功，请登录')
        
        // 注册成功后切换到登录页面
        this.activeTab = 'login'
        this.loginForm.username = this.registerForm.username
        
        // 清空注册表单
        this.registerForm = {
          username: '',
          password: '',
          confirmPassword: ''
        }
      } catch (error) {
        // 错误提示已由拦截器或前端校验处理
        console.error('注册失败:', error)
      }
    }
  }
}
</script>

<style scoped>
/* 药食同源主题配置 */
.login-page {
  --primary-color: #4F8B6F;
  --secondary-color: #F3F4F6;
  --button-radius: 4px;
  width: 100%;
  min-height: 100vh;
  min-height: 100dvh;
  margin: 0;
  padding: 0;
  overflow-x: hidden;
}

.login-container {
  width: 100%;
  min-height: 100vh;
  min-height: 100dvh;
  margin: 0;
  padding: 0;
}

.login-illustration {
  min-width: 0;
}

.login-form-area {
  min-width: 0;
}

/* Element Plus 主题色覆盖 */
.login-page :deep(.el-tabs__item) {
  font-size: 18px;
  font-weight: 600;
  padding: 0 24px;
}

.login-page :deep(.el-tabs__active-bar) {
  background-color: var(--primary-color);
}

.login-page :deep(.el-tabs__item.is-active) {
  color: var(--primary-color);
}

.login-page :deep(.el-tabs__item:hover) {
  color: var(--primary-color);
}

.login-page :deep(.el-input__wrapper) {
  box-shadow: 0 0 0 1px #dcdfe6 inset;
  border-radius: 8px;
  padding: 8px 12px;
}

.login-page :deep(.el-input__wrapper:hover) {
  box-shadow: 0 0 0 1px #c0c4cc inset;
}

.login-page :deep(.el-input__wrapper.is-focus) {
  box-shadow: 0 0 0 1px var(--primary-color) inset;
}

.login-page :deep(.el-button--large) {
  height: 48px;
  font-size: 16px;
}

.login-page :deep(.el-button--primary) {
  background-color: var(--primary-color);
  border-color: var(--primary-color);
  border-radius: 8px;
  font-weight: 600;
}

.login-page :deep(.el-button--primary:hover),
.login-page :deep(.el-button--primary:focus) {
  background-color: #3d6b55;
  border-color: #3d6b55;
}

.login-page :deep(.el-link.el-link--primary) {
  color: var(--primary-color);
}

.login-page :deep(.el-link.el-link--primary:hover) {
  color: #3d6b55;
}

.login-page :deep(.el-form-item__label) {
  color: #606266;
  font-weight: 500;
  font-size: 14px;
}

.login-page :deep(.el-divider) {
  margin: 40px 0;
}

/* 小屏：表单占满宽度，收紧 Element Plus 默认间距，避免挤压 */
@media (max-width: 1023px) {
  .login-page :deep(.el-tabs__item) {
    font-size: 16px;
    padding: 0 16px;
  }

  .login-page :deep(.el-tabs__header) {
    margin-bottom: 18px;
  }

  .login-page :deep(.el-divider) {
    margin: 24px 0;
  }

  .login-page :deep(.el-form-item) {
    margin-bottom: 14px;
  }

  .login-page :deep(.el-button--large) {
    height: 46px;
  }
}

/* 左侧标题样式优化 */
.login-page .login-main-title {
  font-family: 'Noto Serif SC', 'Songti SC', 'STSong', serif;
  font-weight: 700;
  letter-spacing: 0.1em;
  text-shadow: 2px 2px 4px rgba(0, 0, 0, 0.1);
}

.login-page .login-subtitle {
  font-family: 'Playfair Display', Georgia, serif;
  font-style: italic;
  letter-spacing: 0.05em;
  text-shadow: 1px 1px 3px rgba(0, 0, 0, 0.08);
}

.login-page .login-feature-title {
  font-family: 'Noto Serif SC', 'Songti SC', 'STSong', serif;
  font-weight: 600;
  letter-spacing: 0.05em;
}

.login-page .login-feature-desc {
  font-weight: 400;
  letter-spacing: 0.02em;
}

.login-page .login-quote-text {
  font-family: 'Noto Serif SC', 'Songti SC', 'STSong', serif;
  font-weight: 500;
  letter-spacing: 0.08em;
  line-height: 1.6;
}

.login-page .login-quote-source {
  font-family: 'Noto Serif SC', 'Songti SC', 'STSong', serif;
  letter-spacing: 0.05em;
}

/* 左侧样式保持不变 */
.login-page .illustration-bg {
  background: linear-gradient(135deg, #d1e7dd 0%, #c8e0d4 50%, #b8d6c8 100%);
  position: relative;
}

/* 绿色遮罩层 */
.login-page .login-green-mask {
  background-color: rgba(224, 250, 233, 0.65);
  pointer-events: none;
  z-index: 1;
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
}

.login-page .login-bg-overlay {
  z-index: 0;
  position: absolute;
}

.login-page .login-bg-overlay img {
  filter: blur(3px);
}

/* 确保内容在最上层 */
.login-page .login-title-area,
.login-page .login-features,
.login-page .login-quote {
  position: relative;
  z-index: 10;
}

.login-page .login-feature-card {
  backdrop-filter: blur(10px);
  border-radius: 16px;
}

.login-page .text-primary {
  color: var(--primary-color);
}

/* 响应式圆角配置 */
.login-page .rounded-button {
  border-radius: var(--button-radius);
}

/* 登录页面淡出动画 */
.fade-out {
  animation: fadeOutUp 0.6s ease-out forwards;
}

@keyframes fadeOutUp {
  0% {
    opacity: 1;
    transform: translateY(0);
  }
  100% {
    opacity: 0;
    transform: translateY(-30px);
  }
}
</style>
