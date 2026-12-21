<template>
  <!-- 全局收藏抽屉 -->
  <el-drawer v-model="visible" title="我的收藏" size="40%" :append-to-body="true">
    <div v-if="favoriteList.length === 0" class="h-full flex flex-col items-center justify-center text-[#6b7280] gap-3">
      <Heart class="h-10 w-10 text-[#9ca3af]" />
      <p>还没有收藏的食材，去推荐列表里添加吧。</p>
    </div>
    <div v-else class="grid gap-4">
      <el-card
        v-for="fav in favoriteList"
        :key="fav.foodId"
        shadow="hover"
        class="favorite-card"
      >
        <div class="flex items-start gap-3">
          <img :src="fav.image || defaultImg" class="favorite-thumb" @error="onImgError" :alt="fav.name" />
          <div class="flex-1 space-y-2">
            <div class="flex items-center justify-between">
              <div>
                <h4 class="text-base font-semibold text-[#2d4a35]">{{ fav.name }}</h4>
                <p class="text-xs text-[#94a3b8]" v-if="fav.calories">{{ fav.calories }}</p>
              </div>
              <el-button type="danger" size="small" @click.stop="handleRemoveFavorite(fav.foodId)">
                <Heart class="h-3 w-3" /> 取消收藏
              </el-button>
            </div>
            <p class="text-sm text-[#6b7280]" v-if="fav.tcmEffect">功效：{{ fav.tcmEffect }}</p>
            <div class="flex flex-wrap gap-2 text-xs text-[#475569]">
              <span v-if="fav.tcmNature">性：{{ fav.tcmNature }}</span>
              <span v-if="fav.tcmFlavor">味：{{ fav.tcmFlavor }}</span>
              <span v-if="fav.wuxing">五行：{{ fav.wuxing }}</span>
            </div>
            <div class="grid gap-1 text-xs">
              <span v-if="fav.tcmSuitable" class="text-emerald-600">适宜：{{ fav.tcmSuitable }}</span>
              <span v-if="fav.tcmAvoid" class="text-red-600">忌口：{{ fav.tcmAvoid }}</span>
            </div>
            <p class="text-xs text-[#9ca3af]">收藏时间：{{ formatDateTime(fav.favoritedAt) }}</p>
          </div>
        </div>
      </el-card>
    </div>
  </el-drawer>
</template>

<script>
import { ref, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { Heart } from 'lucide-vue-next'
import { listFavoriteService, removeFavoriteService } from '@/api/favorite'

export default {
  name: 'GlobalFavoriteDrawer',
  components: {
    Heart
  },
  setup() {
    const visible = ref(false)
    const favoriteList = ref([])
    const defaultImg = 'https://images.unsplash.com/photo-1504674900247-0877df9cc836?auto=format&fit=crop&w=800&q=80'

    // 监听全局事件
    const handleGlobalFavoriteDrawer = (event) => {
      if (event.detail?.action === 'open') {
        open()
      } else if (event.detail?.action === 'close') {
        close()
      } else {
        toggle()
      }
    }

    const open = async () => {
      await refreshFavoriteList()
      visible.value = true
    }

    const close = () => {
      visible.value = false
    }

    const toggle = async () => {
      if (visible.value) {
        close()
      } else {
        await open()
      }
    }

    const refreshFavoriteList = async () => {
      try {
        const resp = await listFavoriteService()
        const list = resp?.data || resp || []
        favoriteList.value = list
      } catch (e) {
        console.error('加载收藏列表失败', e)
        ElMessage.error('加载收藏列表失败')
        favoriteList.value = []
      }
    }

    const handleRemoveFavorite = async (foodId) => {
      try {
        await removeFavoriteService(foodId)
        ElMessage.success('已取消收藏')
        await refreshFavoriteList()
      } catch (e) {
        console.error('取消收藏失败', e)
        ElMessage.error('取消收藏失败')
      }
    }

    const formatDateTime = (val) => {
      if (!val) return ''
      const date = new Date(val)
      if (Number.isNaN(date.getTime())) return val
      return date.toLocaleString()
    }

    const onImgError = (e) => {
      if (e && e.target) {
        e.target.src = defaultImg
      }
    }

    onMounted(() => {
      // 监听全局事件
      window.addEventListener('globalFavoriteDrawer', handleGlobalFavoriteDrawer)
    })

    return {
      visible,
      favoriteList,
      defaultImg,
      open,
      close,
      toggle,
      handleRemoveFavorite,
      formatDateTime,
      onImgError
    }
  }
}
</script>

<style scoped>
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