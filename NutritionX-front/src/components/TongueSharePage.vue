<template>
  <div class="min-h-screen bg-[#f5f3ed]">
    <Navigation 
      :current-page="'tongue-diagnosis'" 
      :username="userStore.user?.username || ''"
      @navigate="$emit('navigate', $event)"
      @logout="handleLogout"
    />
    
    <div class="container mx-auto px-4 md:px-6 py-6 md:py-8">
      <div v-if="loading" class="text-center py-12">
        <div class="inline-block animate-spin rounded-full h-12 w-12 border-b-2 border-[#5a9367]"></div>
        <p class="mt-4 text-[#6b8e6f]">正在加载分享内容...</p>
      </div>

      <div v-else-if="error" class="text-center py-12">
        <div class="w-16 h-16 bg-red-100 rounded-full flex items-center justify-center mx-auto mb-4">
          <AlertCircle class="w-8 h-8 text-red-600" />
        </div>
        <h2 class="text-2xl font-semibold text-[#2d4a35] mb-2">分享链接无效</h2>
        <p class="text-[#6b8e6f]">{{ error }}</p>
        <el-button type="primary" @click="$router.push('/tongue-diagnosis')" class="mt-4">
          返回舌诊页面
        </el-button>
      </div>

      <div v-else-if="shareData" class="max-w-4xl mx-auto">
        <div class="text-center mb-8">
          <h2 class="text-3xl md:text-4xl text-[#5a9367] mb-4 font-bold tracking-tight font-serif">舌诊分析结果</h2>
          <p class="text-lg text-[#6b8e6f]">分享自：{{ formatDate(shareData.createdAt) }}</p>
        </div>

        <el-card shadow="hover" class="border-[#5a9367]/30">
          <template #header>
            <div class="flex items-center gap-2">
              <FileText class="h-5 w-5 text-[#5a9367]" />
              <span class="text-lg font-medium text-[#5a9367]">舌诊结果</span>
            </div>
          </template>

          <div class="space-y-4">
            <!-- 舌象图片 -->
            <div class="bg-[#f8f9f7] p-4 rounded-lg">
              <h3 class="text-[#5a9367] font-medium mb-3">舌象分析</h3>
              <div class="flex justify-center mb-4">
                <img 
                  :src="shareData.imageUrl" 
                  alt="舌象照片" 
                  class="max-w-full h-auto rounded-lg shadow-md"
                  style="max-height: 400px;"
                />
              </div>
            </div>

            <!-- 体质类型 -->
            <div class="bg-[#f8f9f7] p-4 rounded-lg">
              <h3 class="text-[#5a9367] font-medium mb-2">体质辨识</h3>
              <div class="flex items-center gap-2 mb-2">
                <el-tag type="success" size="large">{{ shareData.bodyType }}</el-tag>
              </div>
              <p class="text-sm text-[#6b8e6f]">{{ shareData.tcmConclusion }}</p>
            </div>

            <!-- 舌象特征 -->
            <div v-if="shareData.features" class="bg-[#f8f9f7] p-4 rounded-lg">
              <h3 class="text-[#5a9367] font-medium mb-3">舌象特征</h3>
              <div class="space-y-2">
                <div class="flex justify-between">
                  <span class="text-sm text-[#6b8e6f]">舌色：</span>
                  <span class="text-sm font-medium text-[#2d4a35]">{{ shareData.features.tongueColor }}</span>
                </div>
                <div class="flex justify-between">
                  <span class="text-sm text-[#6b8e6f]">舌苔：</span>
                  <span class="text-sm font-medium text-[#2d4a35]">{{ shareData.features.coatingColor }}</span>
                </div>
                <div class="flex justify-between">
                  <span class="text-sm text-[#6b8e6f]">舌形：</span>
                  <span class="text-sm font-medium text-[#2d4a35]">{{ shareData.features.tongueShape }}</span>
                </div>
                <div class="flex justify-between">
                  <span class="text-sm text-[#6b8e6f]">舌质：</span>
                  <span class="text-sm font-medium text-[#2d4a35]">{{ shareData.features.tongueMoisture }}</span>
                </div>
              </div>
            </div>

            <!-- 诊断结果 -->
            <div class="bg-[#f8f9f7] p-4 rounded-lg">
              <h3 class="text-[#5a9367] font-medium mb-3">诊断结果</h3>
              <p class="text-sm text-[#6b8e6f] whitespace-pre-wrap">{{ shareData.diagnosisResult }}</p>
            </div>

            <!-- 调理建议 -->
            <div v-if="shareData.advice" class="bg-[#f8f9f7] p-4 rounded-lg">
              <h3 class="text-[#5a9367] font-medium mb-3">调理建议</h3>
              <p class="text-sm text-[#6b8e6f] whitespace-pre-wrap">{{ shareData.advice }}</p>
            </div>

            <!-- 详细建议 -->
            <div v-if="shareData.recommendations" class="bg-[#f8f9f7] p-4 rounded-lg">
              <h3 class="text-[#5a9367] font-medium mb-3">详细建议</h3>
              <p class="text-sm text-[#6b8e6f] whitespace-pre-wrap">{{ shareData.recommendations }}</p>
            </div>

            <!-- 提示信息 -->
            <div class="bg-blue-50 border border-blue-200 rounded-lg p-4">
              <p class="text-sm text-blue-800">
                <strong>温馨提示：</strong>本结果仅供参考，不能替代专业医疗诊断。如有不适，请及时就医。
              </p>
            </div>
          </div>
        </el-card>

        <div class="text-center mt-6">
          <el-button type="primary" @click="$router.push('/tongue-diagnosis')">
            我也要体验舌诊
          </el-button>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { FileText, AlertCircle } from 'lucide-vue-next'
import { ElCard, ElButton, ElTag, ElMessage } from 'element-plus'
import { useUserStore } from '../stores/user'
import Navigation from './Navigation.vue'
import { getShareResultService } from '../api/tongueDiagnosis.js'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()

const emit = defineEmits(['navigate', 'logout'])

const loading = ref(true)
const error = ref('')
const shareData = ref(null)

// 格式化日期
const formatDate = (dateStr) => {
  if (!dateStr) return ''
  try {
    const date = new Date(dateStr)
    return date.toLocaleString('zh-CN', {
      year: 'numeric',
      month: '2-digit',
      day: '2-digit',
      hour: '2-digit',
      minute: '2-digit'
    })
  } catch (e) {
    return dateStr
  }
}

// 加载分享数据
const loadShareData = async () => {
  try {
    loading.value = true
    const shareCode = route.params.shareCode
    
    if (!shareCode) {
      error.value = '分享码不存在'
      return
    }

    const response = await getShareResultService(shareCode)
    
    if (response.code === 0 && response.data) {
      shareData.value = response.data
    } else {
      error.value = response.message || '分享链接已过期或不存在'
    }
  } catch (err) {
    console.error('加载分享数据失败:', err)
    error.value = '加载分享内容失败，请稍后重试'
  } finally {
    loading.value = false
  }
}

// 退出登录
const handleLogout = () => {
  userStore.logout()
  router.push('/login')
}

onMounted(() => {
  loadShareData()
})
</script>

<style scoped>
.container {
  max-width: 1200px;
}
</style>

