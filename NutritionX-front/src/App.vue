<template>
  <div class="min-h-screen bg-[#f5f3ed]">
    <router-view />
    <!-- 全局收藏抽屉 -->
    <GlobalFavoriteDrawer />
  </div>
</template>

<script>
import { ref } from 'vue'
import GlobalFavoriteDrawer from '@/components/GlobalFavoriteDrawer.vue'

export default {
  name: 'App',
  components: {
    GlobalFavoriteDrawer
  },
  setup() {
    return {
    }
  }
}
</script>