<template>
  <div class="min-h-screen bg-[#f5f3ed]">
    <Navigation 
      :current-page="'chat'" 
      :username="userStore.user?.username || ''"
      @navigate="$emit('navigate', $event)"
      @logout="handleLogout"
    />
    
    <div class="container mx-auto px-4 md:px-8 lg:px-12 py-12 fade-in max-w-screen-2xl">
      <div class="space-y-8 min-h-[calc(100vh-60px)] flex flex-col">
        <div class="text-center space-y-2 mt-4">
          <h1 class="text-3xl md:text-[32px] font-bold text-[#5a9367]">智能问答服务</h1>
          <p class="text-sm md:text-[15px] text-[#5a9367]">选择合适的咨询模式，立即进入问答体验</p>
        </div>

        <div class="bg-[#f8faf9] rounded-3xl px-5 md:px-8 py-8 md:py-10 flex-1 flex">
          <div class="w-full max-w-7xl mx-auto">
            <el-row :gutter="26" align="stretch" justify="center">
              <el-col
                v-for="option in serviceOptions"
                :key="option.type"
                :xs="24"
                :sm="12"
                :md="8"
                class="mb-5"
              >
                <el-card
                  shadow="hover"
                  class="h-full relative overflow-hidden card-hover"
                  :style="{ border: `2px solid ${option.borderColor}`, borderRadius: '8px' }"
                  :body-style="{ padding: '26px', minHeight: 'clamp(340px, 36vh, 420px)', backgroundColor: option.bgColor }"
                  @click="selectServiceType(option.type)"
                >
                  <div class="relative h-full flex flex-col">
                    <div class="space-y-4 flex flex-col items-start text-left mx-auto w-full max-w-[380px]">
                      <div class="flex items-center gap-3">
                        <div class="w-16 h-16 rounded-lg flex items-center justify-center text-white bg-[#5a9367]">
                          <component :is="option.icon" class="h-8 w-8" />
                        </div>
                        <div>
                          <h2 class="text-[18px] font-semibold text-[#2d4a35] leading-6">{{ option.title }}</h2>
                          <p class="text-xs text-[#6b8e6f] mt-1 leading-5">{{ option.subtitle }}</p>
                        </div>
                      </div>

                      <p class="text-[#4a6a52] leading-7 text-sm line-clamp-2">{{ option.description }}</p>

                      <div class="flex flex-wrap gap-2">
                        <span
                          v-for="(tag, idx) in option.tags"
                          :key="idx"
                          class="px-3 py-1 text-xs text-[#2d4a35] bg-white/80 rounded-full border border-[#5a9367]/15"
                        >
                          {{ tag }}
                        </span>
                      </div>

                      <div class="text-sm text-[#4a6a52]">
                        <div class="flex items-center gap-2">
                          <CheckCircle class="h-4 w-4 text-[#5a9367] mt-0.5" />
                          <span>{{ option.tagline }}</span>
                        </div>
                      </div>

                      <div class="grid grid-cols-1 gap-3 w-full">
                        <div
                          v-for="(feature, idx) in option.features"
                          :key="idx"
                          class="flex items-center gap-2 text-sm text-[#2d4a35]"
                        >
                          <CheckCircle class="h-4 w-4 text-[#5a9367] mt-0.5" />
                          <span>{{ feature }}</span>
                        </div>
                      </div>
                    </div>
                    <div class="mt-auto pt-4 w-full flex justify-end">
                      <el-button
                        size="default"
                        type="text"
                        class="!h-10 !text-[#5a9367] !border-none !bg-transparent hover:!bg-transparent hover:!text-[#4f825b] !px-0 flex items-center gap-2"
                        style="color: #5a9367;"
                      >
                        <ArrowRight class="h-4 w-4" />
                        点击以进入该服务
                      </el-button>
                    </div>
                  </div>
                </el-card>
              </el-col>
            </el-row>
          </div>
        </div>

        <div class="bg-[#f8faf9] rounded-2xl px-4 md:px-6 py-3 text-center text-sm text-[#4a6a52]">
          温馨提示：可随时返回本页更换服务类型；问答仅供健康建议，必要时请及时就医。
        </div>

        <div class="text-center text-xs text-[#6b8e6f]">
          免责声明：本系统提供的内容仅供参考，不构成医疗诊断或治疗意见，请遵循专业医生建议。
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { useRouter } from 'vue-router'
import { Bot, Wind, Activity, Baby, CheckCircle, ArrowRight } from 'lucide-vue-next'
import Navigation from '../components/Navigation.vue'
import { useUserStore } from '../stores/user'

const router = useRouter()
const userStore = useUserStore()

const emit = defineEmits(['navigate', 'logout'])

const serviceOptions = [
  {
    type: 'health',
    title: '养生助手',
    subtitle: '日常养护 · 预防先行',
    description: '日常饮食与作息的简洁建议，注重预防与节气调理。',
    tagline: '适合健康与亚健康人群',
    tags: ['每日建议', '节气提示', '轻量对话'],
    features: ['日常养护', '节气提示'],
    accent: 'bg-[#5a9367]',
    bgColor: '#e8f5e9',
    borderColor: '#a5d6a7',
    icon: Wind
  },
  {
    type: 'subhealth',
    title: '中医调理',
    subtitle: '辨证调养 · 针对症状',
    description: '聚焦常见不适，提供辨证分析与药食同源调养。',
    tagline: '适合需要针对性调理的人群',
    tags: ['辨证分析', '药食同源', '阶段调理'],
    features: ['体质辨识', '药食同源'],
    accent: 'bg-[#5a9367]',
    bgColor: '#e3f2fd',
    borderColor: '#90caf9',
    icon: Activity
  },
  {
    type: 'child',
    title: '儿童养生',
    subtitle: '成长护航 · 营养均衡',
    description: '成长与免疫力建议，兼顾口味与营养，家长易执行。',
    tagline: '适合儿童与青少年',
    tags: ['亲子友好', '成长营养', '易执行'],
    features: ['四季保健', '成长营养'],
    accent: 'bg-[#5a9367]',
    bgColor: '#fff3e0',
    borderColor: '#ffcc80',
    icon: Baby
  }
]

// 处理退出登录
const handleLogout = async () => {
  try {
    await userStore.logout()
    // 退出登录后跳转到登录页
    router.push('/login')
  } catch (error) {
    console.error('退出登录失败:', error)
  }
}

// 选择服务类型并跳转到聊天页面
const selectServiceType = (type) => {
  // 将选择的服务类型存储到sessionStorage中
  sessionStorage.setItem('selectedServiceType', type)
  // 跳转到聊天页面
  router.push('/chat/consultation')
}
</script>

<style scoped>
/* 自定义动画 */
@keyframes fadeInUp {
  from {
    opacity: 0;
    transform: translateY(30px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}

.container {
  animation: fadeInUp 0.6s ease-out;
}

.fade-in {
  animation: fadeInUp 0.6s ease-out;
}

.card-hover {
  transition: border-color 0.2s ease, box-shadow 0.2s ease, transform 0.2s ease;
}

.card-hover:hover {
  box-shadow: 0 10px 20px -12px rgba(90, 147, 103, 0.25);
  transform: translateY(-2px);
}

/* 确保卡片边框显示 */
.card-hover :deep(.el-card) {
  border: inherit !important;
  border-radius: inherit !important;
}

.feature-tag {
  border-color: rgba(90, 147, 103, 0.2) !important;
  color: #2d4a35 !important;
  background: #f5f3ed !important;
  border-radius: 9999px !important;
  font-size: 12px !important;
}

.feature-tag :deep(.el-tag__content) {
  display: inline-flex;
  align-items: center;
  gap: 4px;
}

@media (max-width: 640px) {
  .card-hover :deep(.el-card__body) {
    padding: 16px !important;
  }
  .feature-tag {
    font-size: 12px !important;
  }
}
</style>