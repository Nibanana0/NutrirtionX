<template>
  <div class="min-h-screen bg-[#f5f3ed]" :class="{ 'slide-in': isSlidingIn }">
    <!-- 顶部导航栏 -->
    <Navigation 
      :current-page="'home'" 
      :username="userStore.user?.username || ''"
      @navigate="$emit('navigate', $event)"
      @logout="handleLogout"
    />

    <!-- 欢迎区域 -->
    <section class="container max-w-screen-xl mx-auto px-4 sm:px-5 md:px-8 py-10 md:py-16">
      <div class="text-center mb-10 md:mb-16">
        <h2 class="text-3xl md:text-5xl text-[#5a9367] mb-4 font-bold tracking-tight font-serif leading-tight">欢迎来到药食推荐与问答平台</h2>
        <p class="text-base md:text-xl text-[#6b8e6f] max-w-2xl mx-auto leading-relaxed font-sans font-medium px-2">
          传承千年中医养生智慧，运用现代科技为您提供个性化的药食建议
        </p>
        <div class="mt-6 md:mt-8 flex items-center justify-center gap-3 md:gap-4 text-[#6b8e6f] text-sm md:text-base font-sans">
          <BookOpen class="w-5 h-5 md:w-6 md:h-6 shrink-0" />
          <span class="font-light">让食物成为您的良药，让良药融入您的饮食</span>
        </div>
      </div>

      <!-- 功能模块卡片 -->
      <div class="grid grid-cols-1 sm:grid-cols-2 xl:grid-cols-4 gap-5 md:gap-6 max-w-screen-xl mx-auto pb-4">
        <div 
          v-for="module in modules" 
          :key="module.id"
          class="p-6 xl:p-7 hover:shadow-xl transition-all duration-300 border border-[#5a9367]/20 bg-white cursor-pointer flex flex-col rounded-xl w-full shadow-sm"
          @click="navigateTo(module.id)"
        >
          <!-- 图标和标题水平排列 -->
          <div class="flex items-center gap-3 xl:gap-4 mb-6">
            <div :class="`${module.color} w-14 h-14 xl:w-16 xl:h-16 rounded-lg flex items-center justify-center flex-shrink-0`">
              <component :is="module.icon" class="w-7 h-7 xl:w-8 xl:h-8 text-[#f5f3ed]" />
            </div>
            <h3 class="text-xl xl:text-2xl text-[#5a9367] font-semibold tracking-wide whitespace-nowrap">{{ module.title }}</h3>
          </div>
          <div class="mb-6 flex-grow">
            <div class="text-[#6b8e6f] text-lg leading-relaxed font-normal italic border-l-4 border-[#5a9367]/30 pl-4 py-3 bg-[#f8f9f7] rounded-r-lg">
              <div class="space-y-3">
                <div v-for="(line, lineIndex) in module.description.split('\n\n')" 
                     :key="lineIndex" 
                     :class="{ 'text-right text-base not-italic text-[#5a9367] font-medium': lineIndex > 0, 'text-center': lineIndex === 0 }">
                  {{ line }}
                </div>
              </div>
            </div>
          </div>
          <button
            class="w-full bg-[#5a9367] hover:bg-[#6ba87f] text-[#f5f3ed] py-2 px-4 rounded-md transition-colors"
          >
            了解更多
          </button>
        </div>
      </div>

      <!-- 底部信息 -->
      <div class="mt-12 md:mt-20 text-center text-[#6b8e6f]">
        <div class="max-w-3xl mx-auto bg-white p-6 md:p-8 rounded-xl border border-[#5a9367]/20">
          <h3 class="text-xl md:text-2xl text-[#5a9367] mb-4">药食同源理念</h3>
          <p class="leading-relaxed text-sm md:text-base">
            药食同源是中医养生的重要理念，强调许多食物既是美味佳肴，也具有药用价值。
            通过科学合理的饮食调理，可以达到预防疾病、增强体质的目的。
            本平台结合传统中医理论与现代营养学知识，为您提供专业的药食建议。
          </p>
        </div>
      </div>
    </section>
  </div>
</template>

<script>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { useUserStore } from '../stores/user'
import Navigation from './Navigation.vue'
import { Leaf, BookOpen, MessageCircle, Database, Camera, Library } from 'lucide-vue-next'

export default {
  name: 'HomePage',
  components: {
    Navigation,
    Leaf,
    BookOpen,
    MessageCircle,
    Database,
    Library,
    Camera
  },
  emits: ['navigate', 'logout'],
  setup(props, { emit }) {
    const userStore = useUserStore()
    const router = useRouter()
    const isSlidingIn = ref(false)
    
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
    const modules = ref([
      {
        id: 'recommendation',
        title: '药食推荐',
        description: '"上工治未病，不治已病"。\
\
         ——《黄帝内经》',
        icon: 'Leaf',
        color: 'bg-[#5a9367]',
      },
      {
        id: 'consultation',
        title: '智能问答',
        description: '"药补不如食补，食补不如气补"。\
\
         ——《本草纲目》',
        icon: 'MessageCircle',
        color: 'bg-[#6ba87f]',
      },
      {
        id: 'tongue-diagnosis',
        title: '舌诊分析',
        description: '"舌为心之苗，脾之外候"。\
\
         ——《伤寒杂病论》',
        icon: 'Camera',
        color: 'bg-[#7db88e]',
      },
      {
        id: 'library',
        title: '食材百科',
        description: '"食能排邪而安脏腑，悦神爽志以资气血。"\
\
         ——《食疗本草》',
        icon: 'BookOpen',
        color: 'bg-[#6b8e6f]',
      },
    ])

    // 导航到指定页面
    const navigateTo = (pageId) => {
      const routeMap = {
        recommendation: '/recommendation',
        consultation: '/chat',
        'tongue-diagnosis': '/tongue-diagnosis',
        library: '/knowledge'
      }
      
      if (routeMap[pageId]) {
        router.push(routeMap[pageId])
      }
    }

    // 组件挂载后触发滑动动画
    onMounted(() => {
      setTimeout(() => {
        isSlidingIn.value = true
      }, 50)
    })

    return {
      userStore,
      modules,
      isSlidingIn,
      navigateTo,
      handleLogout
    }
  }
}
</script>

<style scoped>
/* 滑动动画效果 */
.slide-in {
  animation: slideDown 0.8s ease-out forwards;
}

@keyframes slideDown {
  0% {
    opacity: 0;
    transform: translateY(-30px);
  }
  100% {
    opacity: 1;
    transform: translateY(0);
  }
}

/* 为各个部分添加延迟动画 */
.slide-in .text-center {
  animation: fadeInUp 0.6s ease-out 0.2s both;
}

.slide-in .grid {
  animation: fadeInUp 0.6s ease-out 0.4s both;
}

.slide-in .mt-20 {
  animation: fadeInUp 0.6s ease-out 0.6s both;
}

@keyframes fadeInUp {
  0% {
    opacity: 0;
    transform: translateY(20px);
  }
  100% {
    opacity: 1;
    transform: translateY(0);
  }
}
</style>