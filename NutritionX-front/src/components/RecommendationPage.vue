<template>
  <div class="min-h-screen bg-[#f5f3ed]">
    <Navigation 
      :current-page="'recommendation'" 
      :username="userStore.user?.username || ''"
      @navigate="$emit('navigate', $event)"
      @logout="handleLogout"
    />
    
    <div class="container mx-auto px-4 md:px-6 py-6 md:py-8">
      <!-- 环境信息卡片 -->
      <div class="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-4 gap-4 md:gap-6 mb-6 md:mb-8">
        <!-- 节气信息 -->
        <el-card shadow="hover" class="border-[#5a9367]/30 flex-1 min-w-0">
          <template #header>
            <div class="flex items-center gap-2">
              <Sparkles class="h-5 w-5 text-[#5a9367]" />
              <span class="text-base font-medium text-[#5a9367]">当前节气</span>
            </div>
          </template>
          <div class="space-y-3">
            <p class="text-2xl font-semibold text-[#2d4a35]">{{ currentSolarTerm }}</p>
            <p class="text-sm text-[#6b8e6f]">距{{ nextSolarTerm }}还有{{ daysToNext }}天</p>
            <el-tag type="success" size="small">宜温补养阴，润肺健脾</el-tag>
          </div>
        </el-card>

        <!-- 用户健康信息 -->
        <el-card shadow="hover" class="border-[#5a9367]/30">
          <template #header>
            <div class="flex items-center justify-between">
              <div class="flex items-center gap-2">
                <Activity class="h-5 w-5 text-[#5a9367]" />
                <span class="text-base font-medium text-[#5a9367]">健康状况</span>
              </div>
              <el-button 
                v-if="hasHealthInfo" 
                size="small" 
                type="primary" 
                text 
                @click="healthDrawerVisible = true"
                class="!text-[#5a9367] hover:!text-[#6ba87f]"
              >
                编辑
              </el-button>
            </div>
          </template>
          <div class="space-y-3">
            <!-- 未填写健康信息时的提示 -->
            <div v-if="!hasHealthInfo" class="text-center py-4">
              <div class="flex flex-col items-center gap-2">
                <Activity class="h-8 w-8 text-[#9ca3af]" />
                <p class="text-sm text-[#6b7280]">尚未填写健康信息</p>
                <el-button 
                  size="small" 
                  type="primary" 
                  @click="healthDrawerVisible = true"
                  class="!bg-[#5a9367] !border-[#5a9367] hover:!bg-[#6ba87f]"
                >
                  立即填写
                </el-button>
              </div>
            </div>
            
            <!-- 已填写健康信息时的显示 -->
            <div v-else class="space-y-3">
              <!-- BMI指数 -->
              <div v-if="healthForm.height && healthForm.weight" class="bg-[#f8f9f7] rounded-lg p-3">
                <div class="flex items-center justify-between">
                  <div class="flex items-center gap-2">
                    <Activity class="h-4 w-4 text-[#5a9367]" />
                    <span class="text-sm font-medium text-[#374151]">BMI指数</span>
                  </div>
                  <span :class="bmiClass" class="text-sm font-semibold">{{ bmiValue }}</span>
                </div>
                <div class="mt-2">
                  <el-progress 
                    :percentage="bmiPercentage" 
                    :show-text="false" 
                    :stroke-width="6"
                    :color="bmiColor"
                  />
                  <div class="flex justify-between text-xs text-[#6b7280] mt-1">
                    <span>偏瘦</span>
                    <span>正常</span>
                    <span>偏胖</span>
                  </div>
                </div>
              </div>
              
              <!-- 当前病症 -->
              <div v-if="healthForm.symptoms" class="flex items-start gap-2">
                <AlertCircle class="h-4 w-4 text-[#d97706] mt-0.5" />
                <div>
                  <p class="text-xs text-[#6b7280]">当前病症</p>
                  <p class="text-sm text-[#374151] leading-relaxed">{{ healthForm.symptoms }}</p>
                </div>
              </div>
              
              <!-- 用药情况 -->
              <div v-if="healthForm.medications" class="flex items-start gap-2">
                <Pill class="h-4 w-4 text-[#2563eb] mt-0.5" />
                <div>
                  <p class="text-xs text-[#6b7280]">用药情况</p>
                  <p class="text-sm text-[#374151] leading-relaxed">{{ healthForm.medications }}</p>
                </div>
              </div>
              
              <!-- 没有填写病症和用药时的提示 -->
              <div v-if="!healthForm.symptoms && !healthForm.medications" class="text-center py-2">
                <p class="text-sm text-[#6b7280]">暂无健康信息记录</p>
              </div>
            </div>
          </div>
        </el-card>

        <!-- 日期时间 -->
        <el-card shadow="hover" class="border-[#5a9367]/30 flex-1 min-w-0">
          <template #header>
            <div class="flex items-center gap-2">
              <Calendar class="h-5 w-5 text-[#5a9367]" />
              <span class="text-base font-medium text-[#5a9367]">今天</span>
            </div>
          </template>
          <div class="space-y-2">
            <p class="text-2xl font-semibold text-[#2d4a35]">{{ dateStr }}</p>
            <div class="flex items-center gap-2">
              <Clock class="h-4 w-4 text-[#6b8e6f]" />
              <span class="text-sm text-[#6b8e6f]">{{ timeStr }}</span>
            </div>
          </div>
        </el-card>

        <!-- 当季养生建议 -->
        <el-card shadow="hover" class="border-[#5a9367]/30 flex-1 min-w-0">
          <template #header>
            <div class="flex items-center gap-2">
              <Sparkles class="h-5 w-5 text-[#5a9367]" />
              <span class="text-base font-medium text-[#5a9367]">当季养生建议</span>
            </div>
          </template>
          <div class="space-y-2">
            <p class="text-sm text-[#6b8e6f]">当前季节：<span class="font-medium text-[#2d4a35]">{{ currentSeasonName }}</span></p>
            <ul class="list-disc pl-5 space-y-1 text-sm text-[#374151]">
              <li v-for="(tip, idx) in seasonAdvice.tips" :key="idx">{{ tip }}</li>
            </ul>
          </div>
        </el-card>
      </div>

      <!-- 推荐食材区域 -->
      <el-card class="mb-8 border-[#5a9367]/30" shadow="hover">
        <template #header>
          <div class="flex flex-col lg:flex-row lg:items-center lg:justify-between gap-3">
            <div class="flex items-center gap-2 md:gap-3 flex-wrap">
              <TrendingUp class="h-5 w-5 md:h-6 md:w-6 text-[#5a9367] shrink-0" />
              <h2 class="text-xl md:text-2xl font-semibold text-[#2d4a35]">今日推荐食材</h2>
              <span class="text-xs md:text-sm text-[#6b8e6f]">基于当前季节与用户健康状况为您推荐</span>
            </div>
            <div class="flex flex-wrap items-center gap-2 md:gap-3">
              <el-button 
                size="large"
                @click="openGlobalFavoriteDrawer"
                class="flex items-center gap-2 !border-green-200 !text-green-700"
                plain
              >
                <Heart class="h-4 w-4" />
                <span>收藏夹 ({{ favorites.size }})</span>
              </el-button>
              <el-button 
                size="large"
                @click="healthDrawerVisible = true"
                class="flex items-center gap-2 !bg-green-600 !hover:bg-green-700 !border-green-600 !hover-border-green-700 !text-white shadow-md"
              >
                <Activity class="h-4 w-4" />
                <span>录入健康信息以获取个性化推荐</span>
              </el-button>
            </div>
          </div>
        </template>

        <!-- 提示信息 -->
        <el-alert 
          v-if="!hasHealthInfo"
          type="info" 
          :closable="false"
          class="mb-6"
        >
          <template #title>
            <div class="flex items-center gap-2">
              <Info class="h-4 w-4" />
              <span>获取个性化推荐</span>
            </div>
          </template>
          <div>
            当前为您展示的是基于<span class="font-semibold">{{ currentSeasonName }}</span>的通用食材推荐。
            完善您的健康信息后，系统将根据您的<span class="font-semibold">体质、症状、用药情况</span>等为您提供更精准的个性化食材推荐。
          </div>
          <template #action>
            <el-button 
              type="primary" 
              size="small"
              @click="healthDrawerVisible = true"
              class="flex items-center gap-1"
            >
              <Activity class="h-3 w-3" />
              <span>完善健康信息</span>
            </el-button>
          </template>
        </el-alert>

        <div class="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-6">
          <el-card 
            v-for="food in recommendations" 
            :key="food.id || food.name"
            shadow="hover"
            class="food-card h-full flex flex-col"
            :body-style="{ padding: '0' }"
          >
          <div class="food-cover">
            <img :src="resolveFoodImage(food.image)" :alt="food.name" @error="handleFoodImageError" />
            <div class="cover-tag">
              <el-tag type="success" size="small">推荐</el-tag>
            </div>
            <div class="cover-fav">
              <el-button 
                @click.stop="toggleFavorite(food.id, food.id && favorites.has(food.id))"
                :type="(food.id && favorites.has(food.id)) ? 'danger' : 'default'"
                :disabled="!food.id"
                size="small"
                circle
              >
                <Heart class="h-4 w-4" :class="{'fill-current': food.id && favorites.has(food.id)}" />
              </el-button>
            </div>
          </div>
          <div class="p-4 flex-1 flex flex-col gap-3">
            <div class="flex items-start justify-between">
              <div>
                <h3 class="text-lg font-semibold text-[#2d4a35]">{{ food.name }}</h3>
                <p class="text-xs text-[#6b7280]" v-if="food.calories">{{ food.calories }}</p>
              </div>
              <div class="flex flex-col items-end gap-2">
                <el-tag :type="getNatureType(food.tcmNature)" size="small" v-if="food.tcmNature">
                  {{ food.tcmNature }}性
                </el-tag>
                <el-tag :type="getWuxingType(food.wuxing)" size="small" effect="plain" v-if="food.wuxing">
                  {{ food.wuxing }}行
                </el-tag>
              </div>
            </div>
            <div class="text-xs text-[#6b7280] flex flex-wrap gap-2" v-if="food.tcmFlavor">
              <span>味：{{ food.tcmFlavor }}</span>
            </div>
            <p class="text-sm text-[#374151] leading-relaxed" v-if="food.tcmEffect">
              {{ food.tcmEffect }}
            </p>
            <div class="grid gap-1 text-sm">
              <p v-if="food.tcmSuitable" class="text-emerald-600">适宜：{{ food.tcmSuitable }}</p>
              <!-- <p v-if="food.tcmAvoid" class="text-red-600">忌口：{{ food.tcmAvoid }}</p> -->
            </div>
            <div class="recommend-reason">
              <p class="text-xs text-[#9ca3af] uppercase tracking-wide">推荐理由</p>
              <p class="text-sm text-[#374151] leading-relaxed">{{ food.reason }}</p>
            </div>
            <div class="card-footer text-xs text-[#6b7280]">
              <span>季节：{{ currentSeasonName }}</span>
              <span v-if="currentSolarTerm">当前节气：{{ currentSolarTerm }}</span>
            </div>
          </div>
        </el-card>
        </div>
      </el-card>

      <!-- 避免食材区域 -->
      <el-card class="mb-8 border-[#dc2626]/30" shadow="hover">
        <template #header>
          <div class="flex items-center gap-3">
            <XCircle class="h-6 w-6 text-[#dc2626]" />
            <h2 class="text-2xl font-semibold text-[#2d4a35]">今日避免食材</h2>
            <span class="text-sm text-[#6b8e6f]">基于当前季节和健康状况为您提醒</span>
          </div>
        </template>

        <div class="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-6">
          <el-card 
            v-for="food in avoidFoods" 
            :key="food.id || food.name"
            shadow="hover"
            class="food-card h-full flex flex-col"
            :body-style="{ padding: '0' }"
          >
          <div class="food-cover avoid">
            <img :src="resolveFoodImage(food.image)" :alt="food.name" @error="handleFoodImageError" />
            <div class="cover-tag">
              <el-tag type="danger" size="small">避免</el-tag>
            </div>
            <div class="cover-fav">
              <el-button 
                @click.stop="toggleFavorite(food.id, food.id && favorites.has(food.id))"
                :type="(food.id && favorites.has(food.id)) ? 'danger' : 'default'"
                :disabled="!food.id"
                size="small"
                circle
              >
                <Heart class="h-4 w-4" :class="{'fill-current': food.id && favorites.has(food.id)}" />
              </el-button>
            </div>
          </div>
          <div class="p-4 flex-1 flex flex-col gap-3">
            <div class="flex items-start justify-between">
              <div>
                <h3 class="text-lg font-semibold text-[#2d4a35]">{{ food.name }}</h3>
                <p class="text-xs text-[#dc2626] font-medium" v-if="food.calories">{{ food.calories }}</p>
              </div>
              <span class="text-sm text-[#dc2626]" v-if="food.tcmNature">{{ food.tcmNature }}性</span>
            </div>
            <div class="text-xs text-[#6b7280] flex flex-wrap gap-2" v-if="food.tcmFlavor">
              <span>味：{{ food.tcmFlavor }}</span>
            </div>
            <p class="text-sm text-[#374151] leading-relaxed" v-if="food.tcmEffect">
              {{ food.tcmEffect }}
            </p>
            <div class="grid gap-1 text-sm">
              <!-- <p v-if="food.tcmSuitable" class="text-emerald-600">适宜：{{ food.tcmSuitable }}</p> -->
              <p v-if="food.tcmAvoid" class="text-red-600">忌口：{{ food.tcmAvoid }}</p>
            </div>
            <div class="recommend-reason">
              <p class="text-xs text-[#9ca3af] uppercase tracking-wide">避免理由</p>
              <p class="text-sm text-[#374151] leading-relaxed">{{ food.reason }}</p>
            </div>
            <div class="card-footer text-xs text-[#6b7280]">
              <span>季节：{{ currentSeasonName }}</span>
              <span v-if="currentSolarTerm">当前节气：{{ currentSolarTerm }}</span>
            </div>
          </div>
        </el-card>
        </div>
      </el-card>


    </div>

    <!-- 健康信息抽屉 -->
    <el-drawer
      v-model="healthDrawerVisible"
      title="完善健康信息"
      :size="'min(600px, 92%)'"
      direction="rtl"
    >
      <div class="health-form p-6">
        <el-form :model="healthForm" label-width="120px">
          <!-- 基本信息 -->
          <el-form-item label="性别">
            <el-radio-group v-model="healthForm.gender">
              <el-radio label="male">男</el-radio>
              <el-radio label="female">女</el-radio>
            </el-radio-group>
          </el-form-item>

          <el-form-item label="年龄">
            <el-input-number 
              v-model="healthForm.age" 
              :min="1" 
              :max="120" 
              placeholder="请输入年龄"
            />
          </el-form-item>

          <el-form-item label="身高(cm)">
            <el-input-number 
              v-model="healthForm.height" 
              :min="50" 
              :max="250" 
              placeholder="请输入身高"
            />
          </el-form-item>

          <el-form-item label="体重(kg)">
            <el-input-number 
              v-model="healthForm.weight" 
              :min="3" 
              :max="200" 
              placeholder="请输入体重"
            />
          </el-form-item>

          <!-- 健康状况 -->
          <el-form-item label="当前病症">
            <el-input
              v-model="healthForm.symptoms"
              type="textarea"
              :rows="3"
              placeholder="请输入您当前的身体症状，如：感冒，发烧等"
            />
          </el-form-item>

          <el-form-item label="慢性疾病">
            <el-input
              v-model="healthForm.chronicDiseases"
              type="textarea"
              :rows="2"
              placeholder="请输入您患有的慢性疾病，如：高血压、糖尿病等"
            />
          </el-form-item>

          <el-form-item label="用药情况">
            <el-input
              v-model="healthForm.medications"
              type="textarea"
              :rows="2"
              placeholder="请输入您正在服用的药物"
            />
          </el-form-item>

     

          <el-form-item label="食物过敏">
            <el-input
              v-model="healthForm.allergies"
              type="textarea"
              :rows="2"
              placeholder="请输入您对哪些食物过敏"
            />
          </el-form-item>


  

          <!-- 提交按钮 -->
          <el-form-item>
            <el-button 
              type="primary" 
              @click="saveHealthInfo"
              class="w-full"
            >
              保存健康信息
            </el-button>
          </el-form-item>
        </el-form>
      </div>
    </el-drawer>
  </div>
</template>

<script>
import { ref, onMounted, onUnmounted, computed, watch } from 'vue'
import { useRouter } from 'vue-router'
import { useUserStore } from '../stores/user'
import { resolveFoodImage, handleFoodImageError } from '@/utils/image'
import {
  Calendar,
  Cloud,
  MapPin,
  Clock,
  TrendingUp,
  Activity,
  Pill,
  AlertCircle,
  XCircle,
  Heart,
  Info,
  Sparkles,
} from 'lucide-vue-next'
import { ElMessage, ElLoading } from 'element-plus'
import Navigation from './Navigation.vue'
import { 
  createHealthInfoService,
  getHealthInfoByUserId,
  getMyHealthInfo
} from '../api/userHealth'
import { generateRecommendations, getLatestRecommendations } from '@/api/recommendation'
import { addFavoriteService, removeFavoriteService, listFavoriteService } from '@/api/favorite'

export default {
  name: 'RecommendationPage',
  components: {
    Navigation,
    Calendar,
    Cloud,
    MapPin,
    Clock,
    TrendingUp,
    Activity,
    Pill,
    AlertCircle,
    XCircle,
    Heart,
    Info,
    Sparkles,
  },
  emits: ['navigate', 'logout', 'openGlobalFavoriteDrawer'],
  setup(props, { emit }) {
    const userStore = useUserStore()
    const router = useRouter()
    const favorites = ref(new Set())
    const healthDrawerVisible = ref(false)
    const recommendations = ref([])
    const avoidFoods = ref([])
    const loading = ref(false)
    const favoriteList = ref([])
    
    // 打开全局收藏抽屉
    const openGlobalFavoriteDrawer = () => {
      window.dispatchEvent(new CustomEvent('globalFavoriteDrawer', {
        detail: { action: 'open' }
      }))
    }

    // 日期与时间
    const dateStr = ref(new Date().toLocaleDateString())
    const timeStr = ref(new Date().toLocaleTimeString())

    // 节气（简化版：按常见二十四节气日期近似划分）
    const currentSolarTerm = ref('')
    const nextSolarTerm = ref('')
    const daysToNext = ref(0)
    const solarTermTable = [
      { m: 1, items: [{ d: 6, name: '小寒' }, { d: 20, name: '大寒' }] },
      { m: 2, items: [{ d: 4, name: '立春' }, { d: 19, name: '雨水' }] },
      { m: 3, items: [{ d: 6, name: '惊蛰' }, { d: 21, name: '春分' }] },
      { m: 4, items: [{ d: 5, name: '清明' }, { d: 20, name: '谷雨' }] },
      { m: 5, items: [{ d: 6, name: '立夏' }, { d: 21, name: '小满' }] },
      { m: 6, items: [{ d: 6, name: '芒种' }, { d: 21, name: '夏至' }] },
      { m: 7, items: [{ d: 7, name: '小暑' }, { d: 22, name: '大暑' }] },
      { m: 8, items: [{ d: 7, name: '立秋' }, { d: 23, name: '处暑' }] },
      { m: 9, items: [{ d: 7, name: '白露' }, { d: 23, name: '秋分' }] },
      { m: 10, items: [{ d: 8, name: '寒露' }, { d: 23, name: '霜降' }] },
      { m: 11, items: [{ d: 7, name: '立冬' }, { d: 22, name: '小雪' }] },
      { m: 12, items: [{ d: 7, name: '大雪' }, { d: 22, name: '冬至' }] },
    ]
    const computeSolarTerm = () => {
      const now = new Date()
      const m = now.getMonth() + 1
      const d = now.getDate()
      const row = solarTermTable.find(x => x.m === m)
      if (!row) { currentSolarTerm.value = ''; nextSolarTerm.value=''; daysToNext.value = 0; return }
      const first = new Date(now.getFullYear(), m - 1, row.items[0].d)
      const second = new Date(now.getFullYear(), m - 1, row.items[1].d)
      let cur, nxt
      if (d < row.items[0].d) { cur = solarTermTable[(m + 10) % 12].items[1].name; nxt = row.items[0].name; }
      else if (d < row.items[1].d) { cur = row.items[0].name; nxt = row.items[1].name; }
      else { cur = row.items[1].name; const nextRow = solarTermTable[m % 12]; nxt = nextRow.items[0].name }
      currentSolarTerm.value = cur
      nextSolarTerm.value = nxt
      // 计算到下个节气的天数（近似）
      let nextDate
      if (d < row.items[0].d) nextDate = first
      else if (d < row.items[1].d) nextDate = second
      else {
        const nextRow = solarTermTable[m % 12]
        nextDate = new Date(now.getFullYear(), (m % 12), nextRow.items[0].d)
      }
      const diff = Math.ceil((nextDate - now) / (1000 * 60 * 60 * 24))
      daysToNext.value = diff > 0 ? diff : 0
    }

    const currentSeasonName = computed(() => {
      const m = new Date().getMonth() + 1
      if ([3,4,5].includes(m)) return '春'
      if ([6,7,8].includes(m)) return '夏'
      if ([9,10,11].includes(m)) return '秋'
      return '冬'
    })
    const seasonAdvice = computed(() => ({
      tips: [
        '规律作息，饮食清淡',
        '均衡膳食，适量运动',
        '注意体感与气候变化'
      ]
    }))

    // 标签类型辅助
    const getNatureType = (nature) => {
      const map = { '寒': 'info', '凉': 'primary', '平': 'success', '温': 'warning', '热': 'danger' }
      return map[nature] || 'info'
    }
    const getWuxingType = (wuxing) => {
      const map = { '木': 'success', '火': 'danger', '土': 'warning', '金': 'info', '水': 'primary' }
      return map[wuxing] || 'info'
    }

    // BMI 指标
    const bmiValue = computed(() => {
      const h = Number(healthForm.value.height)
      const w = Number(healthForm.value.weight)
      if (!h || !w) return ''
      const v = w / Math.pow(h / 100, 2)
      return v ? v.toFixed(1) : ''
    })
    const bmiClass = computed(() => {
      const v = Number(bmiValue.value)
      if (!v) return 'text-gray-500'
      if (v < 18.5) return 'text-blue-600'
      if (v < 24) return 'text-green-600'
      if (v < 28) return 'text-yellow-600'
      return 'text-red-600'
    })
    const bmiPercentage = computed(() => {
      const v = Number(bmiValue.value)
      if (!v) return 0
      // 线性映射 15-32 到 0-100
      const min = 15, max = 32
      return Math.max(0, Math.min(100, Math.round(((v - min) / (max - min)) * 100)))
    })
    const bmiColor = computed(() => {
      const v = Number(bmiValue.value)
      if (!v) return '#9ca3af'
      if (v < 18.5) return '#60a5fa'
      if (v < 24) return '#10b981'
      if (v < 28) return '#f59e0b'
      return '#ef4444'
    })

    let timerId

    const getUserId = () => {
      const realId = userStore.user?.id || userStore.user?.userId || userStore.user?.userID
      if (realId) return realId
      const name = userStore.user?.username
      if (!name) return null
      let hash = 0
      for (let i = 0; i < name.length; i++) {
        hash = ((hash << 5) - hash) + name.charCodeAt(i)
        hash |= 0
      }
      const synthetic = Math.abs(hash) + 1000
      userStore.updateUserInfo && userStore.updateUserInfo({ id: synthetic })
      return synthetic
    }

    // 预填充健康信息
    const healthForm = ref({
      gender: 'male',
      age: null,
      height: null,
      weight: null,
      symptoms: '',
      chronicDiseases: '',
      medications: '',
      allergies: '',
      foodRestrictions: '',
      tastePreferences: [],
    })

    const hasHealthInfo = computed(() => {
      const h = healthForm.value
      return !!(h.age || h.height || h.weight || h.symptoms || h.medications || h.chronicDiseases || h.allergies)
    })

    const applyHealthVO = (vo) => {
      if (!vo) return
      healthForm.value.gender = vo.gender || healthForm.value.gender
      healthForm.value.age = vo.age ?? healthForm.value.age
      healthForm.value.height = vo.height ?? healthForm.value.height
      healthForm.value.weight = vo.weight ?? healthForm.value.weight
      healthForm.value.symptoms = vo.symptoms || ''
      healthForm.value.chronicDiseases = vo.chronicDiseases || ''
      healthForm.value.medications = vo.medications || ''
      healthForm.value.allergies = vo.allergies || ''
    }

    const prefillHealth = async () => {
      try {
        const me = await getMyHealthInfo()
        const vo = me?.data || me
        if (vo) { applyHealthVO(vo) }
        if (!vo) {
          const uid = getUserId()
          if (uid) {
            const resp = await getHealthInfoByUserId(uid)
            applyHealthVO(resp?.data || resp)
          }
        }
      } catch (e) {}
    }

    watch(healthDrawerVisible, async (v) => { if (v) await prefillHealth() })

    const loadFoodRecommendations = async () => {
      loading.value = true
      try {
        const resp = await getLatestRecommendations()
        const data = resp?.data || resp
        const mapItem = (it) => {
          const numId = Number(it.foodId)
          return {
            id: !Number.isNaN(numId) && numId > 0 ? numId : null,
            name: it.name,
            image: it.image || '',
            benefits: it.benefits || '',
            calories: it.calories || '',
            tcmNature: it.tcmNature || '',
            tcmFlavor: it.tcmFlavor || '',
            tcmEffect: it.tcmEffect || '',
            tcmSuitable: it.tcmSuitable || '',
            tcmAvoid: it.tcmAvoid || '',
            wuxing: it.wuxing || '',
            reason: it.reason || ''
          }
        }
        recommendations.value = Array.isArray(data?.recommends) ? data.recommends.map(mapItem) : []
        avoidFoods.value = Array.isArray(data?.avoids) ? data.avoids.map(mapItem) : []
        if (recommendations.value.length === 0 && avoidFoods.value.length === 0) {
          ElMessage.info('暂无推荐记录，先录入健康信息试试')
        }
      } catch (e) {
        console.error('加载食材推荐失败', e)
        ElMessage.error('加载推荐失败')
      } finally {
        loading.value = false
      }
    }

    const FAVORITE_KEY = 'recommendation-favorites'
    const restoreFavorites = async () => {
      try {
        // 不传递 userId，让后端从 token 中获取
        const resp = await listFavoriteService()
        const list = resp?.data || resp || []
        // 确保 foodId 是有效的数字
        const validIds = list
          .map(item => {
            const id = item?.foodId || item?.id
            const numId = Number(id)
            return (!Number.isNaN(numId) && numId > 0) ? numId : null
          })
          .filter(id => id !== null)
        favorites.value = new Set(validIds)
        favoriteList.value = list
        persistFavoritesLocal()
      } catch (e) {
        console.error('恢复收藏列表失败', e)
        // 回退到本地
        const stored = localStorage.getItem(FAVORITE_KEY)
        if (stored) {
          try {
            favorites.value = new Set(JSON.parse(stored).map(Number).filter(id => id && id > 0))
          } catch (err) {
            favorites.value = new Set()
          }
        }
      }
    }
    const persistFavoritesLocal = () => {
      localStorage.setItem(FAVORITE_KEY, JSON.stringify(Array.from(favorites.value)))
    }
    const refreshFavoriteList = async () => {
      try {
        // 不传递 userId，让后端从 token 中获取
        const resp = await listFavoriteService()
        const list = resp?.data || resp || []
        // 确保 foodId 是有效的数字
        const validIds = list
          .map(item => {
            const id = item?.foodId || item?.id
            const numId = Number(id)
            return (!Number.isNaN(numId) && numId > 0) ? numId : null
          })
          .filter(id => id !== null)
        favoriteList.value = list
        favorites.value = new Set(validIds)
        persistFavoritesLocal()
      } catch (e) {
        console.error('加载收藏列表失败', e)
        ElMessage.error('加载收藏列表失败')
      }
    }
    const formatDateTime = (val) => {
      if (!val) return ''
      const date = new Date(val)
      if (Number.isNaN(date.getTime())) return val
      return date.toLocaleString()
    }
    const toggleFavorite = async (foodId, isFavorite) => {
      const normalizedId = Number(foodId)
      if (!normalizedId || Number.isNaN(normalizedId) || normalizedId <= 0) {
        ElMessage.warning('缺少食材ID，暂无法收藏');
        return;
      }
      
      // 先更新 UI 状态（乐观更新）
      const wasFavorite = favorites.value.has(normalizedId)
      if (isFavorite) {
        favorites.value.delete(normalizedId)
      } else {
        favorites.value.add(normalizedId)
      }
      favorites.value = new Set(favorites.value)
      
      try {
        if (isFavorite) {
          await removeFavoriteService(normalizedId)
          ElMessage.success('已取消收藏')
        } else {
          await addFavoriteService(normalizedId)
          ElMessage.success('收藏成功')
        }
        persistFavoritesLocal()
        // 由于已实现全局收藏抽屉，这里不再需要刷新本地列表
      } catch (e) {
        console.error('收藏操作失败', e)
        const errorMsg = e?.response?.data?.message || e?.message || '收藏操作失败，请稍后重试'
        ElMessage.error(errorMsg)
        // 操作失败时回滚状态
        if (wasFavorite) {
          favorites.value.add(normalizedId)
        } else {
          favorites.value.delete(normalizedId)
        }
        favorites.value = new Set(favorites.value)
        persistFavoritesLocal()
      }
    }



    onMounted(async () => {
      if (!userStore.user) userStore.restoreUser && userStore.restoreUser()
      timerId = setInterval(() => { timeStr.value = new Date().toLocaleTimeString() }, 1000)
      computeSolarTerm()
      await prefillHealth()
      await restoreFavorites()
      await loadFoodRecommendations()
      
      // 监听打开全局收藏抽屉的事件
      const handleGlobalFavoriteDrawer = (event) => {
        if (event.detail?.action === 'open') {
          openGlobalFavoriteDrawer()
        }
      }
      window.addEventListener('globalFavoriteDrawer', handleGlobalFavoriteDrawer)
      // 将事件监听器存储在全局变量中以便清理
      window._handleGlobalFavoriteDrawer = handleGlobalFavoriteDrawer
      
      // 检查 URL 参数，如果需要打开收藏抽屉
      const urlParams = new URLSearchParams(window.location.search)
      if (urlParams.get('openFavoriteDrawer') === 'true') {
        setTimeout(() => {
          openGlobalFavoriteDrawer()
          // 清除 URL 参数
          const url = new URL(window.location)
          url.searchParams.delete('openFavoriteDrawer')
          window.history.replaceState({}, '', url)
        }, 1000)
      }
    })

    onUnmounted(() => {
      if (timerId) clearInterval(timerId)
      // 清理事件监听器
      window.removeEventListener('globalFavoriteDrawer', window._handleGlobalFavoriteDrawer)
    })

    const handleLogout = async () => {
      try {
        await userStore.logout()
        router.push('/login')
      } catch (error) {
        console.error('退出登录失败:', error)
      }
    }

    const saveHealthInfo = async () => {
      if (!healthForm.value.age || !healthForm.value.height || !healthForm.value.weight) {
        ElMessage.warning('请填写年龄、身高和体重')
        return
      }
      const userId = getUserId()
      if (!userId) {
        ElMessage.warning('请先登录后再生成推荐')
        return
      }
      const loadingInstance = ElLoading.service({ lock: true, text: '正在保存并生成推荐...', background: 'rgba(0, 0, 0, 0.7)' })
      try {
        await createHealthInfoService(healthForm.value)
        localStorage.setItem('healthInfo', JSON.stringify(healthForm.value))
        await generateRecommendations({ ...healthForm.value, userId })
        ElMessage.success('已生成最新的个性化推荐')
        healthDrawerVisible.value = false
        await loadFoodRecommendations()
      } catch (error) {
        console.error('保存/生成失败:', error)
        ElMessage.error('保存或生成失败，请稍后重试')
      } finally {
        loadingInstance.close()
      }
    }

    return {
      userStore,
      router,
      favorites,
      healthDrawerVisible,
      recommendations,
      avoidFoods,
      loading,
      healthForm,
      hasHealthInfo,
      favoriteList,
      handleLogout,
      saveHealthInfo,
      loadFoodRecommendations,
      dateStr,
      timeStr,
      currentSeasonName,
      seasonAdvice,
      currentSolarTerm,
      nextSolarTerm,
      daysToNext,
      getNatureType,
      getWuxingType,
      resolveFoodImage,
      handleFoodImageError,
      toggleFavorite,
      openGlobalFavoriteDrawer,
      formatDateTime,
      bmiValue,
      bmiClass,
      bmiPercentage,
      bmiColor,
    }
  }
}
</script>

<style scoped>
/* 健康信息表单样式 */
:deep(.el-drawer__header) {
  margin-bottom: 20px;
  padding-bottom: 20px;
  border-bottom: 1px solid #e5e7eb;
}

:deep(.el-drawer__body) {
  padding: 0;
}

.health-form :deep(.el-form-item__label) {
  font-weight: 500;
  color: #374151;
}

.health-form :deep(.el-input-number) {
  width: 100%;
}

.health-form :deep(.el-input-number .el-input__inner) {
  text-align: left;
}

.health-form :deep(.el-button--primary) {
  background-color: #5a9367;
  border-color: #5a9367;
}

.health-form :deep(.el-button--primary:hover) {
  background-color: #6ba87f;
  border-color: #6ba87f;
}

/* 健康信息按钮样式 */
:deep(.el-button.flex.items-center.gap-2) {
  background-color: #16a34a !important;
  border-color: #16a34a !important;
  color: white !important;
}

:deep(.el-button.flex.items-center.gap-2:hover) {
  background-color: #15803d !important;
  border-color: #15803d !important;
}

/* 健康信息按钮样式 */
:deep(.el-button.flex.items-center.gap-2) {
  background-color: #16a34a !important;
  border-color: #16a34a !important;
  color: white !important;
}

:deep(.el-button.flex.items-center.gap-2:hover) {
  background-color: #15803d !important;
  border-color: #15803d !important;
}

.health-form :deep(.el-checkbox__input.is-checked .el-checkbox__inner) {
  background-color: #5a9367;
  border-color: #5a9367;
}

.health-form :deep(.el-checkbox__input.is-checked + .el-checkbox__label) {
  color: #5a9367;
}

.health-form :deep(.el-radio__input.is-checked .el-radio__inner) {
  background-color: #5a9367;
  border-color: #5a9367;
}

.health-form :deep(.el-radio__input.is-checked + .el-radio__label) {
  color: #5a9367;
}

/* 食材卡片样式 */
.food-card {
  border-radius: 16px;
  border: 1px solid rgba(148, 163, 184, 0.25);
  background: #fff;
  transition: transform 0.25s ease, box-shadow 0.25s ease;
}
.food-card:hover {
  transform: translateY(-6px);
  box-shadow: 0 25px 45px -20px rgba(15, 118, 110, 0.35);
}
.food-cover {
  position: relative;
  width: 100%;
  height: 200px;
  overflow: hidden;
}
.food-cover img {
  width: 100%;
  height: 100%;
  object-fit: cover;
  transition: transform 0.35s ease;
  display: block;
}
.food-card:hover .food-cover img {
  transform: scale(1.06);
}
.food-cover.avoid::after {
  content: '';
  position: absolute;
  inset: 0;
  background: linear-gradient(180deg, rgba(220, 38, 38, 0.08), rgba(220, 38, 38, 0.18));
}
.cover-tag {
  position: absolute;
  top: 14px;
  left: 14px;
}
.cover-fav {
  position: absolute;
  top: 14px;
  right: 14px;
}
.recommend-reason {
  background: rgba(16, 185, 129, 0.15);
  border-radius: 12px;
  padding: 12px;
  border: 1px solid rgba(16, 185, 129, 0.25);
}
.avoid .recommend-reason {
  background: rgba(249, 115, 22, 0.18);
  border-color: rgba(249, 115, 22, 0.3);
}
.card-footer {
  display: flex;
  justify-content: space-between;
  align-items: center;
  border-top: 1px solid rgba(148, 163, 184, 0.25);
  padding-top: 10px;
  margin-top: auto;
}

.food-card .el-tag {
  border-radius: 9999px;
}

.favorite-card {
  border-radius: 14px;
  border: 1px solid rgba(148, 163, 184, 0.25);
}

.favorite-thumb {
  width: 80px;
  height: 80px;
  border-radius: 12px;
  object-fit: cover;
}
</style>