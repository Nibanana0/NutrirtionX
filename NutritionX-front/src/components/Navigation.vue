<template>
  <header class="bg-[#5a9367] text-[#f5f3ed] shadow-lg sticky top-0 z-50">
    <div class="container max-w-screen-xl mx-auto px-4 sm:px-5 md:px-8 py-3 xl:py-4">
      <div class="flex items-center justify-between gap-3">
        <!-- Logo和品牌 -->
        <div class="flex items-center gap-3 xl:gap-4 min-w-0">
          <div class="flex items-center gap-2 xl:gap-3 flex-nowrap shrink-0">
            <img src="/logo.png" alt="NututionX Logo" class="w-10 h-10 xl:w-12 xl:h-12 rounded-full shadow-sm shrink-0" />
            <h1 class="text-lg sm:text-xl xl:text-2xl font-bold whitespace-nowrap">NutritionX<span class="hidden xl:inline">-智能药食推荐与问答系统</span></h1>
          </div>
          
          <!-- 桌面导航 -->
          <nav class="hidden lg:flex items-center gap-1 xl:gap-1.5 ml-1 xl:ml-2 shrink-0">
            <button
              v-for="item in navItems"
              :key="item.id"
              @click="navigateTo(item.id)"
              :class="[
                'whitespace-nowrap text-sm xl:text-[15px] text-[#f5f3ed] hover:bg-[#6ba87f] px-2.5 xl:px-3 py-2 font-medium flex items-center justify-center rounded-lg transition-all duration-300 ease-in-out transform hover:scale-105',
                currentPage === item.id ? 'bg-[#6ba87f] shadow-lg scale-105' : 'hover:shadow-md'
              ]"
            >
              <component :is="item.icon" class="w-4 h-4 xl:w-[18px] xl:h-[18px] mr-1.5 shrink-0" />
              {{ item.label }}
            </button>
          </nav>
        </div>

        <!-- 用户信息和操作 -->
        <div class="flex items-center gap-2 xl:gap-3 shrink-0">
          <!-- 桌面端用户菜单 -->
          <div class="hidden md:flex items-center gap-2 xl:gap-3">
            <el-dropdown 
              trigger="click" 
              placement="bottom-end"
              @command="handleCommand"
              popper-class="user-menu-popper"
            >
              <span class="el-dropdown-link flex items-center gap-2 xl:gap-3 cursor-pointer">
                <!-- 头像 -->
                <el-avatar 
                  :size="40"
                  :src="avatarUrl"
                  class="border-2 border-white/30 shadow-sm shrink-0"
                />
                <!-- 用户名 -->
                <div class="flex flex-col items-start">
                  <span class="text-white font-medium text-base xl:text-lg whitespace-nowrap max-w-[96px] truncate">{{ username }}</span>
                </div>
                <!-- 下拉图标 -->
                <el-icon class="text-white"><arrow-down /></el-icon>
              </span>
              
              <template #dropdown>
                <el-dropdown-menu class="min-w-[200px]">
                  <!-- 用户信息头部 -->
                  <el-dropdown-item class="!p-0 !cursor-default">
                    <div class="flex items-center gap-3 px-4 py-3 border-b border-[#5a9367]/10">
                      <el-avatar 
                        :size="40"
                        :src="avatarUrl"
                        class="border-2 border-[#5a9367]/30"
                      />
                      <div>
                        <p class="text-sm font-medium text-[#5a9367]">{{ username }}</p>
                      </div>
                    </div>
                  </el-dropdown-item>
                  
                  <!-- 菜单项 -->
                  <el-dropdown-item command="uploadAvatar" divided class="!px-4 !py-3">
                    <div class="flex items-center gap-3 w-full">
                      <el-icon><Upload /></el-icon>
                      <span>上传头像</span>
                    </div>
                  </el-dropdown-item>
                  
                  <el-dropdown-item command="editNickname" class="!px-4 !py-3">
                    <div class="flex items-center gap-3 w-full">
                      <el-icon><Edit /></el-icon>
                      <span>修改昵称</span>
                    </div>
                  </el-dropdown-item>
                  
                  <el-dropdown-item command="changePassword" class="!px-4 !py-3">
                    <div class="flex items-center gap-3 w-full">
                      <el-icon><Key /></el-icon>
                      <span>更改密码</span>
                    </div>
                  </el-dropdown-item>
                  
                  <!-- 我的收藏 -->
                  <el-dropdown-item command="myFavorites" divided class="!px-4 !py-3">
                    <div class="flex items-center gap-3 w-full">
                      <el-icon><Heart /></el-icon>
                      <span>我的收藏</span>
                    </div>
                  </el-dropdown-item>
                  
                  <el-dropdown-item 
                    command="logout" 
                    divided
                    class="!px-4 !py-3 !text-red-600 hover:!text-red-700"
                  >
                    <div class="flex items-center gap-3 w-full">
                      <el-icon><LogOut /></el-icon>
                      <span>退出登录</span>
                    </div>
                  </el-dropdown-item>
                </el-dropdown-menu>
              </template>
            </el-dropdown>
          </div>

          <!-- 移动端菜单按钮：lg（1024px）以下显示 -->
          <button
            type="button"
            class="lg:hidden flex items-center justify-center w-10 h-10 rounded-lg hover:bg-[#6ba87f] transition-colors"
            :aria-label="isMobileMenuOpen ? '关闭菜单' : '打开菜单'"
            :aria-expanded="isMobileMenuOpen"
            @click="isMobileMenuOpen = !isMobileMenuOpen"
          >
            <X v-if="isMobileMenuOpen" class="w-6 h-6" />
            <Menu v-else class="w-6 h-6" />
          </button>
        </div>
      </div>

      <!-- 移动端菜单 -->
      <div v-if="isMobileMenuOpen" class="lg:hidden mt-4 bg-[#6ba87f] rounded-lg overflow-hidden">
        <div class="p-4 space-y-2">
          <button
            v-for="item in navItems"
            :key="item.id"
            @click="handleMobileNavigate(item.id)"
            :class="[
              'w-full flex items-center justify-start text-white hover:bg-[#5a9367] px-3 py-2 rounded-md',
              currentPage === item.id ? 'bg-[#5a9367]' : ''
            ]"
          >
            <component :is="item.icon" class="w-4 h-4 mr-3" />
            {{ item.label }}
          </button>
          
          <div class="pt-2 border-t border-white/20">
            <div class="flex items-center gap-3 px-4 py-3">
              <div class="w-8 h-8 border-2 border-white/30 rounded-full bg-white/20 flex items-center justify-center">
                <span class="text-white text-sm font-medium">
                  {{ username.charAt(0).toUpperCase() }}
                </span>
              </div>
              <div>
                <p class="text-base font-medium">{{ username }}</p>
              </div>
            </div>
            
            <button @click="handleCommand('uploadAvatar')" class="w-full flex items-center justify-start text-white hover:bg-[#5a9367] px-3 py-2 mt-1 rounded-md">
              <Upload class="w-4 h-4 mr-3" />
              上传头像
            </button>
            
            <button @click="handleCommand('editNickname')" class="w-full flex items-center justify-start text-white hover:bg-[#5a9367] px-3 py-2 mt-1 rounded-md">
              <Edit class="w-4 h-4 mr-3" />
              修改昵称
            </button>
            
            <button @click="handleCommand('changePassword')" class="w-full flex items-center justify-start text-white hover:bg-[#5a9367] px-3 py-2 mt-1 rounded-md">
              <Key class="w-4 h-4 mr-3" />
              更改密码
            </button>
            
            <button @click="handleCommand('myFavorites')" class="w-full flex items-center justify-start text-white hover:bg-[#5a9367] px-3 py-2 mt-1 rounded-md">
              <Heart class="w-4 h-4 mr-3" />
              我的收藏
            </button>
            
            <button
              @click="handleCommand('logout')"
              class="w-full flex items-center justify-start text-white hover:bg-[#5a9367] px-3 py-2 mt-1 rounded-md"
            >
              <LogOut class="w-4 h-4 mr-3" />
              退出登录
            </button>
          </div>
        </div>
      </div>
    </div>

    <!-- 浮窗组件 -->
    <!-- 上传头像浮窗 -->
    <el-dialog
      v-model="dialogVisible.uploadAvatar"
      title="上传头像"
      width="min(400px, 92vw)"
      :before-close="handleClose"
    >
      <div class="text-center">
        <p class="mb-4">请选择要上传的头像文件</p>
        <input ref="avatarInputRef" type="file" accept="image/*" class="hidden" @change="onAvatarFileChange" />
        <el-button type="primary" @click="handleUploadAvatar">选择文件</el-button>
      </div>
    </el-dialog>

    <!-- 修改昵称浮窗 -->
    <el-dialog
      v-model="dialogVisible.editNickname"
      title="修改昵称"
      width="min(400px, 92vw)"
      :before-close="handleClose"
    >
      <div>
        <el-input v-model="newNickname" placeholder="请输入新昵称" />
        <div class="mt-4 text-right">
          <el-button @click="dialogVisible.editNickname = false">取消</el-button>
          <el-button type="primary" @click="handleSaveNickname">保存</el-button>
        </div>
      </div>
    </el-dialog>

    <!-- 更改密码浮窗 -->
    <el-dialog
      v-model="dialogVisible.changePassword"
      title="更改密码"
      width="min(400px, 92vw)"
      :before-close="handleClose"
    >
      <div class="space-y-4">
        <el-input 
          v-model="passwordForm.oldPassword" 
          type="password" 
          placeholder="请输入原密码" 
          name="current-password"
          autocomplete="current-password"
        />
        <el-input 
          v-model="passwordForm.newPassword" 
          type="password" 
          placeholder="请输入新密码" 
          name="new-password"
          autocomplete="new-password"
        />
        <el-input 
          v-model="passwordForm.confirmPassword" 
          type="password" 
          placeholder="请确认新密码" 
          name="new-password-confirm"
          autocomplete="new-password"
        />
        <div class="mt-4 text-right">
          <el-button @click="dialogVisible.changePassword = false">取消</el-button>
          <el-button type="primary" @click="handleChangePassword">保存</el-button>
        </div>
      </div>
    </el-dialog>


  </header>
</template>

<script>
import { ref, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { 
  Home, Sprout, MessageCircle, Database, Camera, LogOut, 
  Upload, Edit, Key, Heart, Search, Menu, X
} from 'lucide-vue-next'
import { 
  ElDropdown, ElDropdownMenu, ElDropdownItem, ElAvatar, 
  ElIcon, ElDialog, ElButton, ElInput, ElMessage
} from 'element-plus'
import { ArrowDown } from '@element-plus/icons-vue'
import { updateUserNicknameService, updateUserPasswordService, uploadUserAvatarService, getUserAvatarService } from '@/api/user.js'
import { listFavoriteService } from '@/api/favorite'
import { useUserStore } from '@/stores/user'
import { uploadFileService } from '@/api/common.js'
import { resolveFoodImage, FOOD_PLACEHOLDER } from '@/utils/image'


export default {
  name: 'Navigation',
  components: {
    Home,
    Sprout,
    MessageCircle,
    Database,
    Camera,
    LogOut,
    Upload,
    Edit,
    Key,
    Heart,
    Search,
    Menu,
    X,
    ElDropdown,
    ElDropdownMenu,
    ElDropdownItem,
    ElAvatar,
    ElIcon,
    ElDialog,
    ElButton,
    ElInput,
    ArrowDown
  },
  props: {
    currentPage: {
      type: String,
      required: true
    },
    username: {
      type: String,
      required: true
    },
    onLogout: {
      type: Function,
      default: null
    }
  },
  emits: ['navigate', 'logout', 'nicknameUpdated'],
  setup(props, { emit }) {
    const router = useRouter()
    const isMobileMenuOpen = ref(false)
    const isUserMenuOpen = ref(false)
    
    const userStore = useUserStore()
    const avatarUrl = ref(userStore.user?.avatar || 'https://images.unsplash.com/photo-1472099645785-5658abf4ff4e?ixlib=rb-4.0.3&ixid=M3wxMjA3fDB8MHxwaG90by1wYWdlfHx8fGVufDB8fHx8fA%3D%3D&auto=format&fit=crop&w=100&h=100&q=80')
    const avatarInputRef = ref(null)
    
    // 浮窗状态
    const dialogVisible = ref({
      uploadAvatar: false,
      editNickname: false,
      changePassword: false,
      myFavorites: false
    })

    // 表单数据
    const newNickname = ref('')
    const passwordForm = ref({
      oldPassword: '',
      newPassword: '',
      confirmPassword: ''
    })

    // 我的收藏数据
    const favoriteSearch = ref('')
    const favorites = ref([
      {
        id: 1,
        name: '枸杞',
        category: '中药材',
        image: FOOD_PLACEHOLDER
      },
      {
        id: 2,
        name: '红枣',
        category: '干果',
        image: FOOD_PLACEHOLDER
      },
      {
        id: 3,
        name: '山药',
        category: '根茎类',
        image: FOOD_PLACEHOLDER
      }
    ])

    // 过滤收藏
    const filteredFavorites = computed(() => {
      if (!favoriteSearch.value) return favorites.value
      return favorites.value.filter(item => 
        item.name.toLowerCase().includes(favoriteSearch.value.toLowerCase()) ||
        item.category.toLowerCase().includes(favoriteSearch.value.toLowerCase())
      )
    })
    
    const navItems = [
      { id: 'home', label: '首页', icon: 'Home' },
      { id: 'recommendation', label: '药食推荐', icon: 'Sprout' },
      { id: 'consultation', label: '智能问答', icon: 'MessageCircle' },
      { id: 'tongue-diagnosis', label: '舌诊分析', icon: 'Camera' },
      { id: 'library', label: '食材百科', icon: 'Database' },
    ]

    // 导航到指定页面
    const navigateTo = (pageId) => {
      const routeMap = {
        home: '/',
        recommendation: '/recommendation',
        consultation: '/chat',
        'tongue-diagnosis': '/tongue-diagnosis',
        library: '/knowledge'
      }
      
      if (routeMap[pageId]) {
        router.push(routeMap[pageId])
      }
    }

    const handleMobileNavigate = (page) => {
      navigateTo(page)
      isMobileMenuOpen.value = false
    }

    const handleCommand = (command) => {
      // 移动端菜单里点任何一项后收起菜单
      isMobileMenuOpen.value = false
      // 关闭所有浮窗
      Object.keys(dialogVisible.value).forEach(key => {
        dialogVisible.value[key] = false
      })
      
      // 打开对应的浮窗
      if (command in dialogVisible.value) {
        dialogVisible.value[command] = true
      }
      
      switch (command) {
        case 'uploadAvatar':
          console.log('打开上传头像浮窗')
          break
        case 'editNickname':
          newNickname.value = props.username
          console.log('打开修改昵称浮窗')
          break
        case 'changePassword':
          // 重置密码表单，避免上次输入或浏览器自动填充残留
          passwordForm.value = {
            oldPassword: '',
            newPassword: '',
            confirmPassword: ''
          }
          console.log('打开更改密码浮窗')
          break
        case 'myFavorites':
          console.log('打开全局收藏抽屉')
          // 直接触发全局收藏抽屉
          window.dispatchEvent(new CustomEvent('globalFavoriteDrawer', {
            detail: { action: 'open' }
          }))
          break
        case 'logout':
          emit('logout')
          break
      }
    }

    const handleClose = (done) => {
      done()
    }

    const handleUploadAvatar = () => {
      const token = localStorage.getItem('token') || ''
      if (!token) {
        ElMessage.warning('请先登录后再上传头像')
        router.push('/login')
        return
      }
      if (avatarInputRef.value) {
        avatarInputRef.value.value = ''
        avatarInputRef.value.click()
      }
    }

    const onAvatarFileChange = async (e) => {
      const file = e.target.files && e.target.files[0]
      if (!file) return
      try {
        const res = await uploadUserAvatarService(file)
        const url = res.data || res // 兼容返回体已在拦截器处理的情况
        if (typeof url === 'string' && url) {
          avatarUrl.value = url
          userStore.updateAvatar(url)
          ElMessage.success('头像上传成功')
          dialogVisible.value.uploadAvatar = false
        } else {
          ElMessage.error('上传失败：返回数据格式不正确')
        }
      } catch (error) {
        if (error && error.response) {
          ElMessage.error(error.response.data?.message || '上传失败')
        } else if (error && error.message) {
          ElMessage.error(error.message)
        } else {
          ElMessage.error('上传失败')
        }
      }
    }

    // 组件挂载时从后端加载头像（以服务端为准）
    onMounted(async () => {
      try {
        const resp = await getUserAvatarService()
        const url = resp.data || resp
        if (typeof url === 'string' && url) {
          avatarUrl.value = url
          userStore.updateAvatar(url)
        }
      } catch (e) {
        // 静默失败，沿用本地存储或默认头像
        console.warn('获取用户头像失败', e)
      }
    })

    const handleSaveNickname = async () => {
      try {
        // 获取当前用户信息
        const userStore = useUserStore()
        const userId = userStore.user?.id || localStorage.getItem('userId') || 'current_user_id'
        
        // 调用修改昵称接口
        const response = await updateUserNicknameService({
          userId: userId,
          newNickname: newNickname.value
        })
        
        if (response.code === 0) {
          // 修改成功
          ElMessage.success('昵称修改成功！')
          
          // 更新用户状态管理中的用户名
          userStore.updateNickname(newNickname.value)
          
          // 通知父组件更新用户名显示
          emit('nicknameUpdated', newNickname.value)
          
          // 关闭浮窗
          dialogVisible.value.editNickname = false
        } else {
          // 后端返回错误
          ElMessage.error(response.message || '昵称修改失败')
        }
      } catch (error) {
        console.error('修改昵称失败:', error)
        
        if (error.code === 1) {
          // 前端校验错误
          ElMessage.error(error.message)
        } else if (error.response) {
          // 后端接口错误
          ElMessage.error(error.response.data?.message || '昵称修改失败')
        } else {
          // 网络错误或其他错误
          ElMessage.error('网络错误，请检查网络连接后重试')
        }
      }
    }

    const handleChangePassword = async () => {
      try {
        // 获取当前用户信息
        const userStore = useUserStore()
        const userId = userStore.user?.id || localStorage.getItem('userId') || 'current_user_id'
        
        // 校验新密码和确认密码是否一致
        if (passwordForm.value.newPassword !== passwordForm.value.confirmPassword) {
          ElMessage.error('新密码和确认密码不一致')
          return
        }
        
        // 调用修改密码接口
        const response = await updateUserPasswordService({
          userId: userId,
          oldPassword: passwordForm.value.oldPassword,
          newPassword: passwordForm.value.newPassword
        })
        
        if (response.code === 0) {
          // 修改成功
          ElMessage.success('密码修改成功！请重新登录')
          
          // 清空表单
          passwordForm.value = {
            oldPassword: '',
            newPassword: '',
            confirmPassword: ''
          }
          
          // 关闭浮窗
          dialogVisible.value.changePassword = false
          
          // 延迟执行退出登录，让用户看到成功提示
          setTimeout(() => {
            emit('logout')
          }, 1500)
        } else {
          // 后端返回错误
          ElMessage.error(response.message || '密码修改失败')
        }
      } catch (error) {
        console.error('修改密码失败:', error)
        
        if (error.code === 1) {
          // 前端校验错误
          ElMessage.error(error.message)
        } else if (error.response) {
          // 后端接口错误
          ElMessage.error(error.response.data?.message || '密码修改失败')
        } else {
          // 网络错误或其他错误
          ElMessage.error('网络错误，请检查网络连接后重试')
        }
      }
    }

    const viewFavoriteDetail = (item) => {
      console.log('查看收藏详情:', item)
      // 这里可以跳转到食材详情页面
    }

    // 加载收藏列表
    const loadFavorites = async () => {
      try {
        const userStore = useUserStore()
        const userId = userStore.user?.id || localStorage.getItem('userId') || null
        
        if (!userId) {
          ElMessage.warning('请先登录后再查看收藏')
          favorites.value = []
          return
        }
        
        const response = await listFavoriteService(userId)
        const list = response?.data || response || []
        
        // 转换后端数据结构为前端期望的格式
        favorites.value = list.map(item => ({
          id: item.foodId, // 后端返回的是foodId，前端需要id
          name: item.name || '未知食材',
          category: getCategoryFromWuxing(item.wuxing),
          image: resolveFoodImage(item.image)
        }))
        
        // 更新搜索过滤后的收藏列表
        filteredFavorites.value = favorites.value.filter(item => 
          item.name.toLowerCase().includes(favoriteSearch.value.toLowerCase()) ||
          item.category.toLowerCase().includes(favoriteSearch.value.toLowerCase())
        )
      } catch (error) {
        console.error('加载收藏列表失败:', error)
        ElMessage.error('加载收藏列表失败')
        favorites.value = []
      }
    }

    // 根据五行属性获取分类
    const getCategoryFromWuxing = (wuxing) => {
      const categoryMap = {
        '木': '蔬菜',
        '火': '水果', 
        '土': '肉类',
        '金': '蛋类',
        '水': '水产'
      }
      return categoryMap[wuxing] || '其他'
    }

    return {
      isMobileMenuOpen,
      isUserMenuOpen,
      avatarUrl,
      dialogVisible,
      newNickname,
      passwordForm,
      favoriteSearch,
      favorites,
      filteredFavorites,
      navItems,
      navigateTo,
      handleMobileNavigate,
      handleCommand,
      handleClose,
      handleUploadAvatar,
      handleSaveNickname,
      handleChangePassword,
      viewFavoriteDetail,
      avatarInputRef,
      onAvatarFileChange
    }
  }
}
</script>

<style scoped>
.user-menu-popper {
  z-index: 9999 !important;
}
</style>