<template>
  <div class="min-h-screen bg-[#f5f3ed]">
    <Navigation 
      :current-page="'consultation'" 
      :username="userStore.user?.username || ''"
      @navigate="$emit('navigate', $event)"
      @logout="handleLogout"
    />
    
    <div 
      class="container mx-auto px-4 py-6 md:px-6 md:py-8"
      :style="{ '--service-button-hover': serviceConfig.buttonHoverColor }"
    >
      <!-- 合并后的卡片：快捷提问 + 聊天区域 -->
      <el-card 
        :style="{ border: `2px solid ${serviceConfig.borderColor}`, borderRadius: '8px' }"
        shadow="hover"
      >
        <template #header>
          <div 
            class="flex items-center justify-between p-4 rounded-t-lg"
            :style="{ backgroundColor: serviceConfig.bgColor }"
          >
            <div class="flex items-center gap-3">
              <div class="relative">
                <component :is="serviceConfig.icon" :class="['h-6 w-6']" :style="{ color: serviceConfig.primaryColor }" />
                <div 
                  class="absolute -top-1 -right-1 w-3 h-3 rounded-full animate-pulse"
                  :style="{ backgroundColor: serviceConfig.primaryColor }"
                ></div>
              </div>
              <div>
                <h2 class="text-2xl font-semibold text-[#2d4a35]">{{ serviceConfig.title }}</h2>
                <span class="text-sm text-[#6b8e6f]">
                  {{ serviceConfig.subtitle }}
                </span>
              </div>
            </div>
          </div>
        </template>
        
        <!-- 快捷提问区域 -->
        <div class="mb-6">
          <div class="flex items-center justify-between mb-4">
            <div class="flex items-center gap-2">
              <Sparkles :class="['h-5 w-5']" :style="{ color: serviceConfig.primaryColor }" />
              <span class="text-lg font-medium text-[#2d4a35]">快捷提问</span>
            </div>
            <div class="flex gap-2">
              <el-button 
                size="large" 
                @click="switchAssistant"
                :style="{ 
                  backgroundColor: serviceConfig.buttonColor + ' !important', 
                  borderColor: serviceConfig.buttonColor + ' !important', 
                  color: 'white !important' 
                }"
                :class="['transition-all duration-300 shadow-md', 'service-button']"
              >
                <RefreshCw class="h-5 w-5" />
                更换助手
              </el-button>
              <el-button 
                size="large" 
                @click="clearChat"
                :style="{ 
                  backgroundColor: serviceConfig.buttonColor + ' !important', 
                  borderColor: serviceConfig.buttonColor + ' !important', 
                  color: 'white !important' 
                }"
                :class="['transition-all duration-300 shadow-md', 'service-button']"
              >
                <Trash2 class="h-5 w-5" />
                清空对话
              </el-button>
              <el-button 
                size="large" 
                @click="showHistory"
                :style="{ 
                  backgroundColor: serviceConfig.buttonColor + ' !important', 
                  borderColor: serviceConfig.buttonColor + ' !important', 
                  color: 'white !important' 
                }"
                :class="['transition-all duration-300 shadow-md', 'service-button']"
              >
                <History class="h-5 w-5" />
                历史记录
              </el-button>
            </div>
          </div>
          <div class="flex flex-wrap gap-4">
            <el-button 
              v-for="(question, index) in quickQuestions" 
              :key="index"
              @click="handleSend(question.text)"
              :style="{ 
                backgroundColor: serviceConfig.buttonColor, 
                borderColor: serviceConfig.buttonColor 
              }"
              :class="['flex-1 min-w-0 shadow-md transition-all duration-300', 'service-button']"
              type="primary"
            >
              <component :is="question.icon" class="h-4 w-4" />
              <span class="text-sm font-medium ml-2">{{ question.text }}</span>
            </el-button>
          </div>
        </div>

        <!-- 聊天区域 -->
        <div class="flex flex-col h-[60vh] min-h-[360px] max-h-[560px] bg-white rounded-lg shadow-sm border border-[#e5e7eb]">
          <!-- 消息列表 -->
          <div ref="messagesContainer" class="flex-1 overflow-y-auto p-4 md:p-6 space-y-4">
            <div 
              v-for="message in messages" 
              :key="message.id"
              :class="[
                'flex items-start gap-3',
                message.role === 'user' ? 'flex-row-reverse' : 'flex-row'
              ]"
            >
              <!-- 头像 - 仅系统消息显示 -->
              <div 
                v-if="message.role !== 'user'"
                class="flex-shrink-0 w-8 h-8 rounded-full overflow-hidden shadow-sm flex items-center justify-center"
                :style="{ 
                  backgroundColor: serviceConfig.bgColor,
                  border: `2px solid ${serviceConfig.borderColor}`
                }"
              >
                <component :is="serviceConfig.icon" :style="{ color: serviceConfig.primaryColor }" class="h-5 w-5" />
              </div>
              
              <!-- 消息内容 -->
              <div 
                :class="[
                  message.role === 'user' 
                    ? 'max-w-[85%] md:max-w-[70%] rounded-lg p-4 transition-all duration-300 transform hover:scale-[1.02] shadow-md'
                    : 'w-full rounded-lg p-4 transition-all duration-300 transform hover:scale-[1.02] border shadow-sm'
                ]"
                :style="message.role === 'user' 
                  ? { backgroundColor: serviceConfig.buttonColor }
                  : { backgroundColor: serviceConfig.bgColor, borderColor: serviceConfig.borderColor }"
              >
                <!-- 消息头部 - 仅系统消息显示 -->
                <div v-if="message.role !== 'user'" class="flex items-center justify-between mb-2">
                  <span class="text-[#374151] font-medium text-sm">
                    食疗顾问
                  </span>
                </div>

                <!-- 消息正文 or 思考中（合并显示在同一气泡） -->
                <template v-if="message.role !== 'user' && (!message.content || message.content === '')">
                  <div class="flex items-center gap-3 text-[#374151]">
                    <span class="text-sm">正在思考...</span>
                    <div class="flex gap-1">
                      <div class="w-2 h-2 bg-[#5a9367] rounded-full animate-bounce"></div>
                      <div class="w-2 h-2 bg-[#5a9367] rounded-full animate-bounce" style="animation-delay: 0.1s"></div>
                      <div class="w-2 h-2 bg-[#5a9367] rounded-full animate-bounce" style="animation-delay: 0.2s"></div>
                    </div>
                  </div>
                </template>
                <template v-else>
                  <div v-if="message.role === 'user'" class="text-white whitespace-pre-wrap text-sm leading-relaxed font-normal">{{ message.content }}</div>
                  <div v-else class="text-[#1f2937] whitespace-pre-wrap text-sm leading-relaxed font-normal" v-html="formatMarkdown(message.content)"></div>
                </template>
              </div>
            </div>
          </div>
          
          <!-- 加载状态移除，思考中合并到助手气泡内 -->
        </div>

        <!-- 历史记录弹窗 -->
        <el-dialog v-model="historyVisible" title="历史记录" width="min(800px, 92vw)">
          <div v-if="historyItems.length === 0" class="text-sm text-gray-500">暂无历史记录</div>
          <div v-else class="space-y-4 max-h-[420px] overflow-y-auto pr-1">
            <div v-for="item in historyItems" :key="item.backendId || item.memoryId" class="flex items-center justify-between p-4 border rounded-lg hover:bg-gray-50 transition">
              <div class="min-w-0 pr-4">
                <div class="text-base font-semibold text-gray-900 truncate">{{ item.title }}</div>
              </div>
              <div class="flex-shrink-0 flex gap-2">
                <el-button size="default" type="primary" @click="loadHistory(item.backendId || item.memoryId)">继续提问</el-button>
              </div>
            </div>
          </div>
          <template #footer>
            <div class="flex w-full justify-between items-center gap-3">
              <el-button @click="clearAllHistory" plain>清空全部</el-button>
              <div>
                <el-button @click="historyVisible = false">关闭</el-button>
              </div>
            </div>
          </template>
        </el-dialog>

        <!-- 输入区域 -->
        <div class="border-t border-[#e5e7eb] p-4">
          <div class="flex gap-3">
            <el-input
              v-model="input"
              type="textarea"
              :rows="2"
              placeholder="请输入您的问题，例如：秋季适合吃什么食材？"
              @keypress="handleKeyPress"
              class="flex-1"
              :style="{ 
                '--el-input-focus-border-color': '#5a9367',
                '--el-input-border-color': '#dcdfe6'
              }"
            />
            <el-button 
              @click="handleSend()" 
              :disabled="!input.trim() || isLoading"
              :style="{ 
                backgroundColor: serviceConfig.buttonColor + ' !important', 
                borderColor: serviceConfig.buttonColor + ' !important', 
                color: 'white !important' 
              }"
              :class="['transition-all duration-300', 'service-button']"
              size="large"
            >
              <Send class="h-4 w-4" />
            </el-button>
          </div>
        </div>
      </el-card>
    </div>
  </div>
</template>

<script setup>
import { ref, nextTick, onMounted, onUnmounted, computed } from 'vue'
import MarkdownIt from 'markdown-it'
import DOMPurify from 'dompurify'
import { Send, Bot, Sparkles, Heart, Wind, Droplets, Trash2, History, AlertCircle, Pill, Utensils, Activity, CheckCircle, Baby, RefreshCw } from 'lucide-vue-next'
import Navigation from './Navigation.vue'
import { chatService, generateMemoryId, saveConversation, getConversation, getFallbackResponse, getConversations, deleteConversation, clearAllConversations, apiListConversations, apiSaveConversation, apiDeleteConversation, apiClearConversations } from '../api/chat.js'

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

// 初始化欢迎消息将在组件挂载时根据服务类型设置
const messages = ref([])

const input = ref('')
const isLoading = ref(false)
const messagesContainer = ref(null)
const memoryId = ref(generateMemoryId()) // 生成会话记忆ID

// 新增：用户类型选择 - 'health' 为健康人群，'subhealth' 为亚健康人群，'child' 为儿童养生
// 从sessionStorage中获取用户选择的服务类型，如果没有则默认为'health'
const userType = ref(sessionStorage.getItem('selectedServiceType') || 'health')

// 服务类型配置
const serviceConfig = computed(() => {
  const configs = {
    health: {
      title: '养生助手',
      subtitle: '专为健康人群提供养生、预防、保健建议',
      icon: Wind,
      primaryColor: '#5a9367',
      bgColor: '#e8f5e9',
      borderColor: '#a5d6a7',
      buttonColor: '#5a9367',
      buttonHoverColor: '#6ba87f',
      iconBgColor: '#e8f5e9',
      welcomeMessage: '您好！我是您的养生助手。我可以为您提供日常养生、饮食调理、运动建议、作息指导等服务。\n\n您可以问我：\n• "秋季适合吃什么食材？"\n• "如何进行节气养生？"\n• "补气养血的食疗方法有哪些？"\n• "适合健康人群的运动建议？"'
    },
    subhealth: {
      title: '中医调理',
      subtitle: '专为亚健康人群提供症状分析、体质辨识和调理方案',
      icon: Activity,
      primaryColor: '#2196f3',
      bgColor: '#e3f2fd',
      borderColor: '#90caf9',
      buttonColor: '#2196f3',
      buttonHoverColor: '#1976d2',
      iconBgColor: '#e3f2fd',
      welcomeMessage: '您好！我是您的中医调理专家。我可以为您提供症状分析、体质辨识、调理方案等服务。\n\n您可以问我：\n• "感冒了应该如何调理？"\n• "脾胃虚弱怎么调理？"\n• "失眠症状的中医调理方法？"\n• "如何判断自己的体质？"'
    },
    child: {
      title: '儿童养生',
      subtitle: '专为儿童与青少年提供成长护航、营养均衡建议',
      icon: Baby,
      primaryColor: '#ff9800',
      bgColor: '#fff3e0',
      borderColor: '#ffcc80',
      buttonColor: '#ff9800',
      buttonHoverColor: '#f57c00',
      iconBgColor: '#fff3e0',
      welcomeMessage: '您好！我是您的儿童养生顾问。我可以为您的孩子提供成长营养、免疫力提升、四季保健等服务。\n\n您可以问我：\n• "儿童春季如何增强免疫力？"\n• "孩子挑食怎么办？"\n• "儿童成长发育需要哪些营养？"\n• "如何为孩子制定健康的饮食计划？"'
    }
  }
  return configs[userType.value] || configs.health
})

// 历史记录 UI 状态
const historyVisible = ref(false)
const historyItems = ref([])
const isLoggedIn = ref(!!localStorage.getItem('token'))

// 新增：根据用户类型动态生成快捷提问
const quickQuestions = computed(() => {
  if (userType.value === 'health') {
    // 健康人群快捷提问
    return [
      { icon: Wind, text: '秋季养生食材' },
      { icon: Heart, text: '补气养血食疗' },
      { icon: Droplets, text: '滋阴润燥方案' },
      { icon: Sparkles, text: '体质调理建议' },
      { icon: Activity, text: '节气养生方法' },
      { icon: Utensils, text: '健康饮食搭配' }
    ]
  } else if (userType.value === 'subhealth') {
    // 亚健康人群快捷提问
    return [
      { icon: AlertCircle, text: '感冒症状调理' },
      { icon: Pill, text: '脾胃虚弱调理' },
      { icon: Heart, text: '失眠症状调理' },
      { icon: Droplets, text: '咳嗽症状调理' },
      { icon: Sparkles, text: '体质辨识分析' },
      { icon: Utensils, text: '食疗调理方案' }
    ]
  } else {
    // 儿童养生快捷提问
    return [
      { icon: Baby, text: '儿童春季保健' },
      { icon: Heart, text: '增强免疫力' },
      { icon: Utensils, text: '营养均衡搭配' },
      { icon: Activity, text: '成长发育建议' },
      { icon: Sparkles, text: '四季保健方法' },
      { icon: CheckCircle, text: '健康饮食习惯' }
    ]
  }
})

// 新增：根据用户类型生成系统提示词
const getSystemPrompt = () => {
  if (userType.value === 'health') {
    return '你是一位专业的中医养生助手，擅长为健康人群提供养生、预防、保健方面的建议。请用通俗易懂的语言回答用户的问题，重点关注养生食材、节气养生、饮食调理、运动建议和作息指导。'
  } else if (userType.value === 'subhealth') {
    return '你是一位经验丰富的中医调理专家，擅长为亚健康人群提供症状分析、体质辨识和调理方案。请用专业的中医术语回答用户的问题，重点关注症状分析、体质辨识、中药调理、食疗建议、艾灸和推拿等方法。'
  } else {
    return '你是一位专业的儿童养生顾问，擅长为儿童与青少年提供成长营养、免疫力提升、四季保健等方面的建议。请用温和、易懂的语言回答家长的问题，重点关注儿童营养搭配、成长发育、免疫力提升、健康饮食习惯培养等方面。'
  }
}
const scrollToBottom = () => {
  nextTick(() => {
    if (messagesContainer.value) {
      messagesContainer.value.scrollTop = messagesContainer.value.scrollHeight
    }
  })
}

const handleSend = async (question) => {
  const content = question || input.value
  if (!content.trim()) return

  const userMessage = {
    id: Date.now().toString(),
    role: 'user',
    content,
    timestamp: new Date()
  }

  messages.value = [...messages.value, userMessage]

  // 保存用户消息到本地存储
  saveConversation(memoryId.value, {
    messages: messages.value,
    lastUpdated: new Date().toISOString()
  })

  input.value = ''
  isLoading.value = true

  try {
    // 创建临时的助手消息用于流式更新
    const assistantMessageId = (Date.now() + 1).toString();
    const assistantMessage = {
      id: assistantMessageId,
      role: 'assistant',
      content: '',
      timestamp: new Date()
    }
    messages.value = [...messages.value, assistantMessage]
    
    // 调用AI服务接口（使用流式回调）
    // 新增：根据用户类型调整系统提示词
    const response = await chatService(memoryId.value, content, {
      systemPrompt: getSystemPrompt() // 传递系统提示词
    }, (data) => {
      if (data.done) {
        // 流式传输完成
        return
      }
      
      // 更新助手消息内容
      if (data.content) {
        messages.value = messages.value.map(msg => 
          msg.id === assistantMessageId 
            ? { ...msg, content: msg.content + data.content } 
            : msg
        )
        
        // 滚动到最新消息
        scrollToBottom()
      }
    })
    
    // 确保最后的消息是完整的
    if (response.success) {
      // 处理响应内容 - 使用flattenObjectToString处理各种格式
      const responseContent = flattenObjectToString(response.data)
      
      // 如果响应内容为空，提供默认响应
      if (!responseContent || responseContent.trim() === '') {
        const fallbackResponse = await getFallbackResponse(content)
        // 更新助手消息内容
        messages.value = messages.value.map(msg => 
          msg.id === assistantMessageId 
            ? { ...msg, content: fallbackResponse.data } 
            : msg
        )
        
        // 保存会话记录到本地存储
        saveConversation(memoryId.value, {
          messages: messages.value,
          lastUpdated: new Date().toISOString()
        })
        return
      }
      
      // 如果没有流式输出，则一次性更新完整内容
      if (messages.value[messages.value.length - 1].content === '') {
        messages.value = messages.value.map(msg => 
          msg.id === assistantMessageId 
            ? { ...msg, content: responseContent } 
            : msg
        )
      }
      
      // 保存会话（仅当有用户消息时）
      if (hasUserMessage(messages.value)) {
        saveConversation(memoryId.value, {
          messages: messages.value,
          lastUpdated: new Date().toISOString()
        })
        await persistCurrentConversation()
      }
    } else {
      // 处理API错误
      const errorMessage = `抱歉，AI咨询服务暂时不可用。错误信息：${response.message || '未知错误'}`
      messages.value = messages.value.map(msg => 
        msg.id === assistantMessageId 
          ? { ...msg, content: errorMessage } 
          : msg
      )
    }
  } catch (error) {
    console.error('发送消息失败:', error)
    const errorMessage = `抱歉，AI服务暂时不可用。错误信息：${error.message || '网络连接异常'}`
    // 更新最后一条消息为错误消息
    const lastMessageId = messages.value[messages.value.length - 1].id
    messages.value = messages.value.map(msg => 
      msg.id === lastMessageId 
        ? { ...msg, role: 'assistant', content: errorMessage } 
        : msg
    )
  } finally {
    isLoading.value = false
    // 滚动到最新消息
    scrollToBottom()
  }
}

// 流式输出函数
const streamOutput = async (messageId, content) => {
  let accumulatedContent = '';
  const delay = 30; // 每个字符之间的延迟（毫秒）
  
  for (let i = 0; i < content.length; i++) {
    accumulatedContent += content[i];
    // 更新消息内容
    messages.value = messages.value.map(msg => 
      msg.id === messageId 
        ? { ...msg, content: accumulatedContent } 
        : msg
    )
    
    // 滚动到最新消息
    scrollToBottom()
    
    // 等待一小段时间以实现打字机效果
    await new Promise(resolve => setTimeout(resolve, delay));
  }
}

// 递归展平对象为字符串的函数
function flattenObjectToString(obj) {
  // 处理null或undefined
  if (obj === null || obj === undefined) return '';
  
  // 如果是字符串，直接返回
  if (typeof obj === 'string') return obj;
  
  // 如果是数组，递归处理每个元素
  if (Array.isArray(obj)) {
    return obj.map(item => flattenObjectToString(item)).join('');
  }
  
  // 如果是对象，检查是否为字符对象（如{"0":"你","1":"好"}）
  if (typeof obj === 'object') {
    // 检查是否为字符对象格式
    const keys = Object.keys(obj);
    const isCharObject = keys.length > 0 && keys.every(key => /^\d+$/.test(key));
    
    if (isCharObject) {
      // 按数字键排序并连接值
      return Object.entries(obj)
        .sort((a, b) => parseInt(a[0]) - parseInt(b[0]))
        .map(([_, value]) => flattenObjectToString(value))
        .join('');
    } else {
      // 普通对象，递归处理值
      return Object.entries(obj)
        .sort((a, b) => {
          // 更健壮的数字键排序
          const numA = parseInt(a[0]);
          const numB = parseInt(b[0]);
          return isNaN(numA) || isNaN(numB) ? 0 : numA - numB;
        })
        .map(([_, value]) => flattenObjectToString(value))
        .join('');
    }
  }
  
  // 其他类型转换为字符串
  return String(obj);
}

// 更换助手 - 跳转到服务选择页面
const switchAssistant = () => {
  router.push('/chat')
}

const clearChat = () => {
  // 使用服务配置中的欢迎语
  messages.value = [
    {
      id: '1',
      role: 'assistant',
      content: serviceConfig.value.welcomeMessage,
      timestamp: new Date()
    }
  ]
  // 生成新的会话记忆ID
  memoryId.value = generateMemoryId()
}

const showHistory = async () => {
  const items = []
  if (isLoggedIn.value) {
    try {
      const res = await apiListConversations()
      const list = Array.isArray(res?.data) ? res.data : res
      list.forEach(row => {
        let preview = ''
        let derivedTitle = ''
        try {
          const obj = JSON.parse(row.messages || '{}')
          const firstUser = (obj.messages || []).find(m => m.role === 'user')
          derivedTitle = (firstUser?.content || '').slice(0, 24)
          const last = (obj.messages || []).slice(-1)[0]
          preview = last?.content || ''
        } catch {}
        if (!derivedTitle) return
        items.push({
          source: 'backend',
          backendId: row.id,
          memoryId: row.memoryId,
          lastUpdated: row.lastUpdated,
          title: derivedTitle || row.title || `会话 ${row.memoryId}`,
          preview
        })
      })
    } catch (e) {
      // 后端失败则回退本地
    }
  }
  if (items.length === 0) {
    const all = getConversations() || {}
    Object.values(all).forEach(c => {
      const first = c.conversation?.messages?.find(m => m.role === 'user')
      if (!first?.content) return
      items.push({
        source: 'local',
        memoryId: c.id,
        lastUpdated: c.lastUpdated || new Date().toISOString(),
        title: c.conversation?.messages?.find(m => m.role === 'user')?.content?.slice(0, 24) || `会话 ${c.id}`,
        preview: ''
      })
    })
  }
  historyItems.value = items.sort((a, b) => new Date(b.lastUpdated) - new Date(a.lastUpdated))
  historyVisible.value = true
}



const handleKeyPress = (e) => {
  if (e.key === 'Enter' && !e.shiftKey) {
    e.preventDefault()
    handleSend()
  }
}

async function loadHistory(id) {
  // 切换前先保存当前会话到历史
  await persistCurrentConversation()
  // 先尝试在弹窗数据中找到该项
  const item = historyItems.value.find(i => i.backendId === id || i.memoryId === id)
  if (item && item.source === 'backend') {
    // 拉取明细，恢复消息列表
    try {
      const detail = await fetch(`/api/conversations/${item.backendId}`, {
        method: 'GET',
        headers: { 'Authorization': localStorage.getItem('token') ? `Bearer ${localStorage.getItem('token')}` : '' }
      }).then(r => r.json())
      const data = detail?.data || detail
      if (data?.messages) {
        try {
          const parsed = JSON.parse(data.messages)
          messages.value = parsed.messages || []
        } catch {
          messages.value = []
        }
      } else {
        messages.value = []
      }
      memoryId.value = item.memoryId
      // 将载入的会话也写一份本地缓存，便于离线浏览
      saveConversation(memoryId.value, { messages: messages.value, lastUpdated: new Date().toISOString() })
    } catch {
      // 明细失败则仅切换 memoryId
      memoryId.value = item.memoryId
    }
  } else {
    const c = getConversation(id)
    if (c) {
      messages.value = c.messages || []
      memoryId.value = id
    }
  }
  historyVisible.value = false
  nextTick(scrollToBottom)
}

async function removeHistory(id) {
  const item = historyItems.value.find(i => i.backendId === id || i.memoryId === id)
  if (item?.source === 'backend') {
    await apiDeleteConversation(item.backendId)
    historyItems.value = historyItems.value.filter(i => i.backendId !== item.backendId)
  } else {
    deleteConversation(id)
    historyItems.value = historyItems.value.filter(i => i.memoryId !== id)
  }
}

async function clearAllHistory() {
  if (isLoggedIn.value) {
    await apiClearConversations()
  }
  clearAllConversations()
  historyItems.value = []
}

function deriveTitleFromMessages(msgs) {
  const firstUser = (msgs || []).find(m => m.role === 'user')
  return (firstUser?.content || '未命名会话').slice(0, 24)
}

function hasUserMessage(msgs) {
  return Array.isArray(msgs) && msgs.some(m => m.role === 'user' && m.content && m.content.trim() !== '')
}

async function renameHistory(item) {
  if (!isLoggedIn.value || item.source !== 'backend') return
  const title = prompt('输入新的标题', item.title || '')
  if (title == null) return
  await apiSaveConversation({ memoryId: item.memoryId, title, messagesJson: null })
  await showHistory()
}

// 持久化当前会话：登录则云端 + 本地；未登录仅本地
async function persistCurrentConversation() {
  try {
    if (!hasUserMessage(messages.value)) return
    // 本地保存
    saveConversation(memoryId.value, {
      messages: messages.value,
      lastUpdated: new Date().toISOString()
    })
    // 云端保存
    if (isLoggedIn.value) {
      const title = deriveTitleFromMessages(messages.value)
      await apiSaveConversation({
        memoryId: memoryId.value,
        title,
        messagesJson: JSON.stringify({ messages: messages.value })
      })
    }
  } catch (e) {
    // 忽略持久化错误
  }
}

// 页面关闭/刷新时自动保存（本地保证，云端尽力）
onMounted(() => {
  // 初始化欢迎消息
  if (messages.value.length === 0) {
    messages.value = [
      {
        id: '1',
        role: 'assistant',
        content: serviceConfig.value.welcomeMessage,
        timestamp: new Date()
      }
    ]
  }
  
  const handler = () => {
    try {
      // 本地
      if (hasUserMessage(messages.value)) {
        saveConversation(memoryId.value, { messages: messages.value, lastUpdated: new Date().toISOString() })
      }
      // 云端（使用 fetch keepalive，避免被阻断）
      if (isLoggedIn.value && hasUserMessage(messages.value)) {
        const body = JSON.stringify({
          memoryId: memoryId.value,
          title: deriveTitleFromMessages(messages.value),
          messagesJson: JSON.stringify({ messages: messages.value })
        })
        fetch('/api/conversations', {
          method: 'POST',
          keepalive: true,
          headers: {
            'Content-Type': 'application/json',
            'Authorization': localStorage.getItem('token') ? `Bearer ${localStorage.getItem('token')}` : ''
          },
          body
        })
      }
    } catch {}
  }
  window.addEventListener('beforeunload', handler)
  // 存到实例上以便移除
  ;(window)._chatUnloadHandler = handler
})

onUnmounted(() => {
  const handler = (window)._chatUnloadHandler
  if (handler) window.removeEventListener('beforeunload', handler)
})

function formatDate(iso) {
  try {
    const d = new Date(iso)
    const y = d.getFullYear()
    const m = String(d.getMonth() + 1).padStart(2, '0')
    const dd = String(d.getDate()).padStart(2, '0')
    const hh = String(d.getHours()).padStart(2, '0')
    const mm = String(d.getMinutes()).padStart(2, '0')
    return `${y}-${m}-${dd} ${hh}:${mm}`
  } catch {
    return iso
  }
}

// markdown-it + DOMPurify 渲染（完整 Markdown 支持）
const md = new MarkdownIt({
  html: false,     // 禁止原始 HTML，避免 XSS
  linkify: true,   // 自动链接
  breaks: true     // 换行转 <br>
})

function formatMarkdown(raw) {
  if (!raw || typeof raw !== 'string') return ''
  const normalized = normalizeForMarkdown(raw)
  const rendered = md.render(normalized)
  return DOMPurify.sanitize(rendered, { USE_PROFILES: { html: true } })
}

// 预处理：
// 1) 修正无空格标题（如"###二" -> "### 二"）
// 2) 归一化中英文破折号/全角短横为列表标记（－/—/– -> - ）
// 3) 将“三行/四行一组”的文本规范化为 Markdown 表格（食材/性味归经/功效[/适宜搭配]）
function normalizeForMarkdown(input) {
  try {
    let text = input
      // 修正无空格标题
      .replace(/^(#{1,6})([^#\s])/gm, (_, h, rest) => `${h} ${rest}`)
      // 归一化 CJK 短横/破折号 为 markdown 无序列表标记
      .replace(/^[\t ]*[－—–]\s*/gm, '- ')
      // 统一全角空格为普通空格
      .replace(/\u3000/g, ' ')

    // 仅在明显不含管道表格且包含表头关键词时尝试转换
    if (text.includes('|') || (!text.includes('食材') || !text.includes('性味归经') || !text.includes('功效'))) {
      return text
    }

    const lines = text.split(/\r?\n/)
      .map(l => l.replace(/\t+/g, '\t').trimEnd())

    const out = []
    let i = 0
    let convertedAny = false

    while (i < lines.length) {
      const line = lines[i]
      // 发现可能的表格标题区域（支持3列或4列，第四列为“适宜搭配”）
      const is3Head = /^(食材)\s*$/.test(line)
        && i + 2 < lines.length
        && /^(性味归经)\s*$/.test(lines[i + 1].replace(/^\t+/, ''))
        && /^(功效)\s*$/.test(lines[i + 2].replace(/^\t+/, ''))
      const is4Head = /^(食材)\s*$/.test(line)
        && i + 3 < lines.length
        && /^(性味归经)\s*$/.test(lines[i + 1].replace(/^\t+/, ''))
        && /^(功效)\s*$/.test(lines[i + 2].replace(/^\t+/, ''))
        && /^(适宜搭配)\s*$/.test(lines[i + 3].replace(/^\t+/, ''))

      if (is3Head || is4Head) {
        // 跳过三行表头原文本
        i += (is4Head ? 4 : 3)
        const groupSize = (is4Head ? 4 : 3)
        // 开始收集数据行：按组（名称、性味归经、功效[, 适宜搭配]），允许前导制表符
        const rows = []
        while (i < lines.length) {
          // 跳过空行
          while (i < lines.length && lines[i].trim() === '') i++
          if (i >= lines.length) break
          const fields = []
          for (let k = 0; k < groupSize; k++) {
            fields.push((lines[i + k] || '').replace(/^\t+/, '').trim())
          }
          if (fields.some(f => !f)) break
          rows.push(fields)
          i += groupSize
        }
        if (rows.length > 0) {
          convertedAny = true
          if (groupSize === 3) {
            out.push('| 食材 | 性味归经 | 功效 |')
            out.push('| --- | --- | --- |')
          } else {
            out.push('| 食材 | 性味归经 | 功效 | 适宜搭配 |')
            out.push('| --- | --- | --- | --- |')
          }
          rows.forEach(cols => {
            // 转义竖线，避免破坏表格
            const esc = (s) => String(s).replace(/\|/g, '\\|')
            out.push(`| ${cols.map(esc).join(' | ')} |`)
          })
          continue
        }
      }
      out.push(line)
      i++
    }

    return convertedAny ? out.join('\n') : text
  } catch (_) {
    return input
  }
}

</script>

<style scoped>
/* 自定义滚动条样式 */
:deep(.el-scrollbar__wrap) {
  scrollbar-width: thin;
  scrollbar-color: #cbd5e1 #f1f5f9;
}

:deep(.el-scrollbar__wrap::-webkit-scrollbar) {
  width: 6px;
}

:deep(.el-scrollbar__wrap::-webkit-scrollbar-track) {
  background: #f1f5f9;
  border-radius: 3px;
}

:deep(.el-scrollbar__wrap::-webkit-scrollbar-thumb) {
  background: #cbd5e1;
  border-radius: 3px;
}

:deep(.el-scrollbar__wrap::-webkit-scrollbar-thumb:hover) {
  background: #94a3b8;
}

/* 消息气泡动画 */
.message-enter-active {
  transition: all 0.3s ease-out;
}

.message-enter-from {
  opacity: 0;
  transform: translateY(10px);
}

/* 渐变背景动画 */
@keyframes gradientShift {
  0% { background-position: 0% 50%; }
  50% { background-position: 100% 50%; }
  100% { background-position: 0% 50%; }
}

.gradient-animate {
  background: linear-gradient(-45deg, #f5f3ed, #f0f7f0, #e8f5e8, #f5f3ed);
  background-size: 400% 400%;
  animation: gradientShift 15s ease infinite;
}

/* 强制绿色按钮样式 */
:deep(.el-button.bg-green-500\!important) {
  background-color: #10b981 !important;
  border-color: #10b981 !important;
  color: white !important;
}

:deep(.el-button.bg-green-500\!important:hover) {
  background-color: #059669 !important;
  border-color: #059669 !important;
}

/* 强制绿色按钮样式 */
:deep(.el-button.bg-green-500\!important) {
  background-color: #10b981 !important;
  border-color: #10b981 !important;
  color: white !important;
}

:deep(.el-button.bg-green-500\!important:hover) {
  background-color: #059669 !important;
  border-color: #059669 !important;
}

/* 快捷按钮悬停效果 */
:deep(.el-button:hover) {
  transform: translateY(-1px);
  transition: all 0.2s ease;
}

/* 输入框聚焦效果 - 强力修复 */
:deep(.el-textarea__inner:focus) {
  border-color: #5a9367 !important;
  box-shadow: 0 0 0 2px rgba(90, 147, 103, 0.1) !important;
}

/* 多重选择器确保效果生效 */
:deep(.el-textarea .el-textarea__inner:focus),
:deep(.el-textarea.is-focus .el-textarea__inner),
:deep(.el-textarea__wrapper.is-focus .el-textarea__inner),
:deep(.el-textarea__inner:focus-visible) {
  border-color: #5a9367 !important;
  outline: none !important;
  box-shadow: 0 0 0 2px rgba(90, 147, 103, 0.1) !important;
}

/* 强制覆盖Element UI默认样式 */
:deep(.el-textarea__inner) {
  border: 1px solid #dcdfe6 !important;
}

:deep(.el-textarea__inner:focus) {
  border: 1px solid #5a9367 !important;
}

/* 使用更具体的选择器 */
:deep(.el-textarea) .el-textarea__inner:focus {
  border-color: #5a9367 !important;
  box-shadow: 0 0 0 2px rgba(90, 147, 103, 0.1) !important;
}

/* 全局覆盖Element UI输入框聚焦样式 */
:deep(.el-textarea__wrapper) {
  border: 1px solid #dcdfe6 !important;
}

:deep(.el-textarea__wrapper.is-focus) {
  border-color: #5a9367 !important !important;
  box-shadow: 0 0 0 2px rgba(90, 147, 103, 0.1) !important;
}

/* 强制覆盖所有可能的聚焦状态 */
:deep(.el-textarea__inner:focus),
:deep(.el-textarea__wrapper:focus),
:deep(.el-textarea.is-focus .el-textarea__wrapper),
:deep(.el-textarea__wrapper.is-focus) {
  border-color: #5a9367 !important !important;
  outline: none !important;
}

/* 使用CSS变量覆盖 */
:deep(.el-textarea) {
  --el-input-focus-border-color: #5a9367 !important;
  --el-input-border-color: #dcdfe6 !important;
}

/* 全局覆盖Element UI输入框聚焦样式 */
:deep(.el-textarea__wrapper) {
  border: 1px solid #dcdfe6 !important;
}

:deep(.el-textarea__wrapper.is-focus) {
  border-color: #5a9367 !important !important;
  box-shadow: 0 0 0 2px rgba(90, 147, 103, 0.1) !important;
}

/* 强制覆盖所有可能的聚焦状态 */
:deep(.el-textarea__inner:focus),
:deep(.el-textarea__wrapper:focus),
:deep(.el-textarea.is-focus .el-textarea__wrapper),
:deep(.el-textarea__wrapper.is-focus) {
  border-color: #5a9367 !important !important;
  outline: none !important;
}

/* 使用CSS变量覆盖 */
:deep(.el-textarea) {
  --el-input-focus-border-color: #5a9367 !important;
  --el-input-border-color: #dcdfe6 !important;
}

/* 加载动画 */
@keyframes bounce {
  0%, 80%, 100% {
    transform: scale(0);
  }
  40% {
    transform: scale(1);
  }
}

.bounce-dot {
  animation: bounce 1.4s infinite ease-in-out both;
}

.bounce-dot:nth-child(1) {
  animation-delay: -0.32s;
}

/* 服务按钮 hover 效果 */
.service-button:hover {
  opacity: 0.9;
  transform: translateY(-1px);
  background-color: var(--service-button-hover) !important;
  border-color: var(--service-button-hover) !important;
}

/* 强制文字颜色显示 */
:deep(.text-white) {
  color: white !important;
}

:deep(.text-\[\#1f2937\]) {
  color: #0a0c0e !important;
}

/* 强制用户消息背景色显示 */
:deep(.user-message-bg) {
  background-color: #5a9367 !important;
}

/* 强制助手消息背景色显示 */
:deep(.assistant-message-bg) {
  background: linear-gradient(to bottom right, #f0f0f0, #ecebeb) !important;
  border: 1px solid #cbd5e1 !important;
}

/* 强制助手消息背景色显示
:deep(.assistant-message-bg) {
  background: linear-gradient(to bottom right, #e5e7eb, #d1d5db) !important;
  border: 1px solid #cbd5e1 !important;
} */

.bounce-dot:nth-child(2) {
  animation-delay: -0.16s;
}
</style>