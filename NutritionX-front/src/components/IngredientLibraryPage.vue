<template>
  <div class="min-h-screen bg-[#f5f3ed]">
    <Navigation 
      :current-page="'library'" 
      :username="userStore.user?.username || ''"
      @navigate="$emit('navigate', $event)"
      @logout="handleLogout"
    />
    
    <div class="container mx-auto px-6 py-8">
  <div class="space-y-6">
    <!-- 搜索和筛选区域 -->
    <div class="bg-white p-6 rounded-lg border border-gray-200">
      <div class="flex flex-col md:flex-row gap-4 items-start md:items-center justify-between">
        <div class="flex-1 w-full md:w-auto">
          <el-input
            v-model="searchQuery"
            placeholder="搜索食材名称或功效..."
            size="large"
            :prefix-icon="Search"
            clearable
          />
        </div>
        
        <div class="flex gap-2 flex-wrap">
          <el-button
            v-for="category in categories"
            :key="category"
            @click="setActiveCategory(category)"
            :type="activeCategory === category ? 'primary' : 'default'"
            size="large"
            class="flex items-center gap-2"
          >
            <component :is="categoryIcons[category]" class="h-4 w-4 flex-shrink-0" />
            <span class="whitespace-nowrap">{{ category }}</span>
          </el-button>
        </div>
      </div>
    </div>

    <!-- 加载状态 -->
    <div v-if="loading" class="flex justify-center items-center py-12">
      <el-icon class="is-loading" :size="40">
        <Loading />
      </el-icon>
      <span class="ml-2 text-gray-500">加载中...</span>
    </div>

    <!-- 食材列表 -->
    <div v-else class="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-6">
      <el-card
        v-for="food in filteredFoods"
        :key="food.id"
        shadow="hover"
        class="food-card h-full flex flex-col"
        :body-style="{ padding: '0' }"
      >
        <!-- 食材图片 -->
        <div class="relative bg-gray-100 overflow-hidden food-cover">
          <img
            :src="food.image || defaultImg"
            :alt="food.name"
            class="w-full h-full object-cover transition-transform hover:scale-105 food-cover-img"
            @error="onImgError"
            loading="lazy"
          />
          <!-- 分类标签 - 左上角 -->
          <div class="absolute top-3 left-3">
            <el-tag :type="getCategoryType(food.category)" size="small">
              {{ food.category }}
            </el-tag>
          </div>
          <!-- 收藏按钮 - 右上角，仿照推荐页面 -->
          <div class="cover-fav">
            <el-button 
              @click.stop="toggleFavorite(food.id, food.id && favorites.has(Number(food.id)))"
              :type="(food.id && favorites.has(Number(food.id))) ? 'danger' : 'default'"
              :disabled="!food.id || favoriteLoading"
              size="small"
              circle
            >
              <Heart class="h-4 w-4" :class="{'fill-current': food.id && favorites.has(Number(food.id))}" />
            </el-button>
          </div>
        </div>

        <!-- 食材内容 -->
        <div class="p-4 flex-1 flex flex-col">
          <!-- 食材头部 -->
          <div class="flex items-center justify-between mb-3">
            <h3 class="text-lg font-semibold text-gray-900">{{ food.name }}</h3>
            <el-tag type="success" size="small">
              {{ food.season.join('、') }}时令
            </el-tag>
          </div>
          
          <div class="flex items-center gap-2 text-sm text-gray-600 mb-4">
            <el-icon><Star /></el-icon>
            <span>{{ food.calories }}</span>
          </div>

          <!-- 营养信息 -->
          <div class="mb-4">
            <p class="text-sm text-gray-700 mb-2">{{ food.benefits }}</p>
            <div class="flex flex-wrap gap-1">
              <el-tag
                v-for="nutrient in food.nutrition"
                :key="nutrient"
                type="info"
                size="small"
                effect="plain"
              >
                {{ nutrient }}
              </el-tag>
            </div>
          </div>

          <!-- 中医属性 -->
          <div class="space-y-3">
            <div class="grid grid-cols-2 gap-2 text-sm">
              <div>
                <span class="text-gray-500">性味：</span>
                <el-tag :type="getNatureType(food.tcmNature)" size="small">
                  {{ food.tcmNature }}性 {{ food.tcmFlavor }}
                </el-tag>
              </div>
              <div>
                <span class="text-gray-500">五行：</span>
                <el-tag :type="getWuxingType(food.wuxing)" size="small">
                  {{ food.wuxing }}行
                </el-tag>
              </div>
            </div>

            <div>
              <span class="text-gray-500 text-sm">归经：</span>
              <div class="flex flex-wrap gap-1 mt-1">
                <el-tag
                  v-for="meridian in food.tcmMeridian"
                  :key="meridian"
                  type="info"
                  size="small"
                  effect="plain"
                >
                  {{ meridian }}经
                </el-tag>
              </div>
            </div>

            <div>
              <p class="text-sm text-gray-700">{{ food.tcmEffect }}</p>
            </div>

            <div class="grid grid-cols-2 gap-2 text-sm mt-auto">
              <div>
                <span class="text-gray-500">适宜：</span>
                <span class="text-emerald-600">{{ food.tcmSuitable }}</span>
              </div>
              <div v-if="food.tcmAvoid">
                <span class="text-gray-500">禁忌：</span>
                <span class="text-red-600">{{ food.tcmAvoid }}</span>
              </div>
            </div>
          </div>
        </div>
      </el-card>
    </div>

    <!-- 分页控件 -->
    <div v-if="!loading && total > 0" class="flex justify-center items-center mt-8 mb-8 py-4">
      <el-pagination
        v-model:current-page="pageNum"
        v-model:page-size="pageSize"
        :page-sizes="[12, 24, 48, 96]"
        :total="total"
        layout="total, sizes, prev, pager, next, jumper"
        @size-change="handleSizeChange"
        @current-change="handlePageChange"
        background
        :hide-on-single-page="false"
      />
      <div class="ml-4 text-sm text-gray-500">
        共 {{ total }} 条，第 {{ pageNum }} / {{ Math.ceil(total / pageSize) }} 页
      </div>
    </div>

    <!-- 回到顶部 -->
    <el-backtop :right="40" :bottom="40" :text="回到顶部"/>

    <!-- 空状态 -->
    <div v-if="!loading && filteredFoods.length === 0" class="text-center py-12">
      <el-empty description="没有找到匹配的食材" :image-size="200">
        <template #image>
          <Sparkles class="h-12 w-12 text-gray-300 mx-auto mb-4" />
        </template>
        <p class="text-sm text-gray-400 mt-2">尝试调整搜索条件或选择其他分类</p>
      </el-empty>
    </div>
  </div>
</div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, onUnmounted, watch } from 'vue'
import Navigation from './Navigation.vue'
import { Search, Apple, Fish, Beef, Egg, Carrot, Sparkles, Heart } from 'lucide-vue-next'
import { Star, Loading } from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'
import { listFoodsService } from '@/api/foods.js'
import { addFavoriteService, removeFavoriteService, listFavoriteService } from '@/api/favorite'

import { useUserStore } from '../stores/user'
import { useRouter } from 'vue-router'

const userStore = useUserStore()
const router = useRouter()

const emit = defineEmits(['navigate', 'logout'])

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

const searchQuery = ref('')
const activeCategory = ref('全部')
const activeSeason = ref('全部')
const activeWuxing = ref('全部')

// 分页相关
const pageNum = ref(1)
const pageSize = ref(12)
const total = ref(0)

const loading = ref(false)
const foods = ref([])
const defaultImg = 'https://via.placeholder.com/600x360?text=%E9%A3%9F%E6%9D%90'

// 防抖定时器
let searchDebounceTimer = null

const categories = ['全部', '蔬菜', '水果', '水产', '肉类', '蛋类']
const seasons = ['全部', '春', '夏', '秋', '冬', '全年']
const wuxings = ['全部', '木', '火', '土', '金', '水']

const categoryIcons = {
  '全部': Sparkles,
  '蔬菜': Carrot,
  '水果': Apple,
  '水产': Fish,
  '肉类': Beef,
  '蛋类': Egg
}

// 收藏相关数据
const favorites = ref(new Set())
const favoriteLoading = ref(false)

// 加载用户收藏列表（不传 userId，让后端从 token 中获取）
const loadUserFavorites = async () => {
  try {
    const response = await listFavoriteService()
    const favoriteList = response?.data || response || []
    
    // 将收藏的食材ID添加到Set中（后端返回的是foodId字段）
    const favoriteIds = new Set(
      favoriteList
        .map(item => {
          const id = item?.foodId || item?.id
          const numId = Number(id)
          return (!Number.isNaN(numId) && numId > 0) ? numId : null
        })
        .filter(id => id !== null)
    )
    favorites.value = favoriteIds
  } catch (error) {
    console.error('加载收藏列表失败:', error)
    favorites.value = new Set()
  }
}

// 切换收藏状态
const toggleFavorite = async (foodId, isFavorited) => {
  const normalizedId = Number(foodId)
  if (!normalizedId || Number.isNaN(normalizedId) || normalizedId <= 0) {
    ElMessage.warning('缺少食材ID，暂无法收藏')
    return
  }
  
  if (favoriteLoading.value) return
  
  // 先更新 UI 状态（乐观更新）
  const wasFavorite = favorites.value.has(normalizedId)
  if (isFavorited) {
    favorites.value.delete(normalizedId)
  } else {
    favorites.value.add(normalizedId)
  }
  favorites.value = new Set(favorites.value)
  
  favoriteLoading.value = true
  try {
    if (isFavorited) {
      // 取消收藏
      await removeFavoriteService(normalizedId)
      ElMessage.success('取消收藏成功')
    } else {
      // 添加收藏
      await addFavoriteService(normalizedId)
      ElMessage.success('收藏成功')
    }
  } catch (error) {
    console.error('收藏操作失败:', error)
    const errorMsg = error?.response?.data?.message || error?.message || '操作失败，请稍后重试'
    ElMessage.error(errorMsg)
    // 操作失败时回滚状态
    if (wasFavorite) {
      favorites.value.add(normalizedId)
    } else {
      favorites.value.delete(normalizedId)
    }
    favorites.value = new Set(favorites.value)
  } finally {
    favoriteLoading.value = false
  }
}

// 兼容旧 mock 数据结构的映射函数
const mapServerToView = (item) => ({
  id: item.id, // 保持为数字类型，便于收藏功能使用
  name: item.name,
  category: item.category,
  season: [], // 详情接口才有多值，这里列表不展示
  nutrition: [],
  benefits: item.benefits || '',
  calories: item.calories || '',
  tcmNature: item.tcmNature || '',
  tcmFlavor: item.tcmFlavor || '',
  tcmMeridian: [],
  tcmEffect: item.tcmEffect || '',
  tcmSuitable: item.tcmSuitable || '',
  tcmAvoid: item.tcmAvoid || '',
  wuxing: item.wuxing || '',
  image: item.image || ''
})

const loadFoods = async () => {
  loading.value = true
  try {
    const params = {
      keyword: searchQuery.value.trim(),
      category: activeCategory.value === '全部' ? '' : activeCategory.value,
      season: activeSeason.value === '全部' ? '' : activeSeason.value,
      wuxing: activeWuxing.value === '全部' ? '' : activeWuxing.value,
      pageNum: pageNum.value,
      pageSize: pageSize.value
    }
    console.log('请求参数:', params)
    const resp = await listFoodsService(params)
    console.log('响应数据:', resp)
    
    // 处理响应数据
    const page = resp?.data || resp
    if (!page) {
      console.error('响应数据格式错误:', resp)
      ElMessage.error('数据格式错误')
      total.value = 0
      foods.value = []
      return
    }
    
    const records = page.records || []
    foods.value = records.map(mapServerToView)
    
    // 确保 total 正确赋值（MyBatis Plus 的 Page 对象使用 total 字段）
    total.value = page.total !== undefined && page.total !== null ? page.total : 0
    
    console.log('分页数据加载成功:', { 
      pageNum: pageNum.value, 
      pageSize: pageSize.value, 
      total: total.value, 
      recordsCount: records.length,
      currentPage: page.current,
      totalPages: page.pages
    })
  } catch (e) {
    console.error('加载食材列表失败', e)
    ElMessage.error('加载食材失败: ' + (e?.message || '未知错误'))
    total.value = 0
    foods.value = []
  } finally {
    loading.value = false
  }
}

onMounted(async () => {
  await loadFoods()
  await loadUserFavorites()
})

// 防抖搜索函数
const debouncedLoadFoods = () => {
  if (searchDebounceTimer) {
    clearTimeout(searchDebounceTimer)
  }
  searchDebounceTimer = setTimeout(() => {
    pageNum.value = 1 // 搜索时重置到第一页
    loadFoods()
  }, 300) // 300ms 防抖
}

// 监听搜索和筛选条件变化（带防抖）
watch([searchQuery, activeCategory, activeSeason, activeWuxing], () => {
  debouncedLoadFoods()
})

// 监听分页变化（立即加载，不需要防抖）
watch([pageNum], () => {
  // 分页变化时立即加载
  loadFoods()
}, { immediate: false })

// 分页处理函数
const handleSizeChange = (val) => {
  pageSize.value = val
  pageNum.value = 1 // 改变每页数量时重置到第一页
  loadFoods()
}

const handlePageChange = (val) => {
  pageNum.value = val
  // loadFoods 会通过 watch 自动触发
}

// 组件卸载时清理定时器
onUnmounted(() => {
  if (searchDebounceTimer) {
    clearTimeout(searchDebounceTimer)
    searchDebounceTimer = null
  }
})

/* 移除本地模拟数据，全部从后端获取 */
/* const foodData = [
  {
    id: '2',
    name: '菠菜',
    category: '蔬菜',
    season: ['春', '秋', '冬'],
    nutrition: ['铁', '维生素A', '维生素C', '叶酸'],
    benefits: '补血养血，明目护眼，增强体质',
    calories: '23千卡/100g',
    tcmNature: '凉',
    tcmFlavor: '甘',
    tcmMeridian: ['肠', '胃'],
    tcmEffect: '养血止血，敛阴润燥，通利肠胃',
    tcmSuitable: '阴虚体质、血虚体质',
    tcmAvoid: '脾胃虚寒者慎食',
    wuxing: '木',
    image: 'https://images.unsplash.com/photo-1576045057995-568f588f82fb?w=400&h=300&fit=crop',
  },
  {
    id: '3',
    name: '胡萝卜',
    category: '蔬菜',
    season: ['秋', '冬'],
    nutrition: ['β-胡萝卜素', '维生素A', '膳食纤维'],
    benefits: '保护视力，增强免疫力，润肠通便',
    calories: '41千卡/100g',
    tcmNature: '平',
    tcmFlavor: '甘',
    tcmMeridian: ['肺', '脾'],
    tcmEffect: '健脾化滞，养肝明目，清热解毒',
    tcmSuitable: '各类体质均可',
    wuxing: '土',
    image: 'https://images.unsplash.com/photo-1445282768818-728615cc910a?w=400&h=300&fit=crop',
  },
  {
    id: '4',
    name: '苹果',
    category: '水果',
    season: ['秋', '冬'],
    nutrition: ['维生素C', '膳食纤维', '钾', '多酚'],
    benefits: '促进消化，降低胆固醇，美容养颜',
    calories: '52千卡/100g',
    tcmNature: '凉',
    tcmFlavor: '甘、酸',
    tcmMeridian: ['脾', '肺'],
    tcmEffect: '生津止渴，润肺除烦，健脾益胃',
    tcmSuitable: '阴虚体质、燥热体质',
    tcmAvoid: '脾胃虚寒者不宜多食',
    wuxing: '金',
    image: 'https://images.unsplash.com/photo-1568702846914-96b305d2aaeb?w=400&h=300&fit=crop',
  },
  {
    id: '5',
    name: '香蕉',
    category: '水果',
    season: ['全年'],
    nutrition: ['钾', '维生素B6', '维生素C', '膳食纤维'],
    benefits: '补充能量，促进肠道健康，稳定情绪',
    calories: '89千卡/100g',
    tcmNature: '寒',
    tcmFlavor: '甘',
    tcmMeridian: ['脾', '胃', '大肠'],
    tcmEffect: '清热润肠，解毒通便，养阴生津',
    tcmSuitable: '实热体质、便秘者',
    tcmAvoid: '脾胃虚寒、肾功能不全者慎食',
    wuxing: '土',
    image: 'https://images.unsplash.com/photo-1571771894821-ce9b6c11b08e?w=400&h=300&fit=crop',
  },
  {
    id: '6',
    name: '蓝莓',
    category: '水果',
    season: ['夏'],
    nutrition: ['花青素', '维生素C', '维生素K', '锰'],
    benefits: '抗氧化，保护视力，改善记忆力',
    calories: '57千卡/100g',
    tcmNature: '平',
    tcmFlavor: '甘、酸',
    tcmMeridian: ['肝', '肾'],
    tcmEffect: '益肝明目，滋阴补肾，抗氧化',
    tcmSuitable: '各类体质均可',
    wuxing: '水',
    image: 'https://images.unsplash.com/photo-1498557850523-fd3d118b962e?w=400&h=300&fit=crop',
  },
  {
    id: '7',
    name: '三文鱼',
    category: '水产',
    season: ['全年'],
    nutrition: ['Omega-3', '优质蛋白', '维生素D', 'B族维生素'],
    benefits: '保护心血管，促进大脑发育，抗炎症',
    calories: '208千卡/100g',
    tcmNature: '温',
    tcmFlavor: '甘',
    tcmMeridian: ['脾', '胃'],
    tcmEffect: '补虚劳，健脾胃，暖中和气',
    tcmSuitable: '气虚体质、阳虚体质',
    tcmAvoid: '湿热体质、过敏体质慎食',
    wuxing: '水',
    image: 'https://images.unsplash.com/photo-1519708227418-c8fd9a32b7a2?w=400&h=300&fit=crop',
  },
  {
    id: '8',
    name: '虾',
    category: '水产',
    season: ['全年'],
    nutrition: ['优质蛋白', '硒', '维生素B12', '磷'],
    benefits: '增强免疫力，保护心脏健康，促进生长发育',
    calories: '99千卡/100g',
    tcmNature: '温',
    tcmFlavor: '甘、咸',
    tcmMeridian: ['肝', '肾'],
    tcmEffect: '补肾壮阳，通乳托毒，养血固精',
    tcmSuitable: '肾虚体质、产后体虚',
    tcmAvoid: '过敏体质、痛风患者忌食',
    wuxing: '水',
    image: 'https://images.unsplash.com/photo-1587332219082-65c8c0a0d5b8?w=400&h=300&fit=crop',
  },
  {
    id: '9',
    name: '鸡胸肉',
    category: '肉类',
    season: ['全年'],
    nutrition: ['优质蛋白', '维生素B6', '烟酸', '硒'],
    benefits: '增肌减脂，提供能量，增强免疫力',
    calories: '165千卡/100g',
    tcmNature: '温',
    tcmFlavor: '甘',
    tcmMeridian: ['脾', '胃'],
    tcmEffect: '温中益气，补精填髓，健脾养胃',
    tcmSuitable: '气虚体质、阳虚体质',
    wuxing: '金',
    image: 'https://images.unsplash.com/photo-1604503468505-3f228a3edcd3?w=400&h=300&fit=crop',
  },
  {
    id: '10',
    name: '牛肉',
    category: '肉类',
    season: ['全年'],
    nutrition: ['优质蛋白', '铁', '锌', 'B族维生素'],
    benefits: '补血养血，增强体力，促进肌肉生长',
    calories: '250千卡/100g',
    tcmNature: '温',
    tcmFlavor: '甘',
    tcmMeridian: ['脾', '胃'],
    tcmEffect: '补脾胃，益气血，强筋骨',
    tcmSuitable: '气血虚弱、体质虚弱者',
    tcmAvoid: '湿热体质、皮肤病患者慎食',
    wuxing: '土',
    image: 'https://images.unsplash.com/photo-1546833999-b9f581a1996d?w=400&h=300&fit=crop',
  },
  {
    id: '11',
    name: '鸡蛋',
    category: '蛋类',
    season: ['全年'],
    nutrition: ['优质蛋白', '卵磷脂', '维生素A', '维生素D'],
    benefits: '健脑益智，保护视力，增强免疫力',
    calories: '147千卡/100g',
    tcmNature: '平',
    tcmFlavor: '甘',
    tcmMeridian: ['心', '肾'],
    tcmEffect: '滋阴润燥，养血安胎，补心安神',
    tcmSuitable: '各类体质均可',
    tcmAvoid: '高胆固醇者适量食用',
    wuxing: '土',
    image: 'https://images.unsplash.com/photo-1582722872445-44dc5f7e3c8f?w=400&h=300&fit=crop',
  }
]
*/

const filteredFoods = computed(() => foods.value)

const setActiveCategory = (category) => {
  activeCategory.value = category
}

const handleSeasonChange = (val) => {
  activeSeason.value = val
}

const handleWuxingChange = (val) => {
  activeWuxing.value = val
}

const onImgError = (e) => {
  if (e && e.target) {
    e.target.src = defaultImg
  }
}

// 使用回到顶部按钮，已移除分页控件

// Element UI 类型映射函数
const getCategoryType = (category) => {
  const typeMap = {
    '蔬菜': 'success',
    '水果': 'warning',
    '水产': 'info',
    '肉类': 'danger',
    '蛋类': 'primary'
  }
  return typeMap[category] || 'info'
}

const getNatureType = (nature) => {
  const typeMap = {
    '寒': 'info',
    '凉': 'primary',
    '平': 'success',
    '温': 'warning',
    '热': 'danger'
  }
  return typeMap[nature] || 'info'
}

const getWuxingType = (wuxing) => {
  const typeMap = {
    '木': 'success',
    '火': 'danger',
    '土': 'warning',
    '金': 'info',
    '水': 'primary'
  }
  return typeMap[wuxing] || 'info'
}
</script>

<style scoped>
/* 统一图片展示区域尺寸，避免不同图片比例导致卡片不一致 */
.food-cover {
  position: relative;
  height: 192px; /* 等同于 h-48 */
}
.food-cover-img {
  width: 100%;
  height: 100%;
  object-fit: cover;
  display: block;
}

/* 收藏按钮样式 - 右上角，仿照推荐页面 */
.cover-fav {
  position: absolute;
  top: 14px;
  right: 14px;
  z-index: 10;
}

/* 将分类按钮的蓝色改为绿色 */
:deep(.el-button--primary) {
  background-color: #4F8B6F !important;
  border-color: #4F8B6F !important;
}

:deep(.el-button--primary:hover) {
  background-color: #3d6b55 !important;
  border-color: #3d6b55 !important;
}

:deep(.el-button--primary:focus) {
  background-color: #3d6b55 !important;
  border-color: #3d6b55 !important;
}
</style>