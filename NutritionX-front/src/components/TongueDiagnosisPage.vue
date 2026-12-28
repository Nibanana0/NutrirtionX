<template>
  <div class="min-h-screen bg-[#f5f3ed]">
    <Navigation 
      :current-page="'tongue-diagnosis'" 
      :username="userStore.user?.username || ''"
      @navigate="$emit('navigate', $event)"
      @logout="handleLogout"
    />
    
    <div class="container mx-auto px-4 md:px-6 py-6 md:py-8">
      <div class="text-center mb-8">
        <h2 class="text-3xl md:text-4xl text-[#5a9367] mb-4 font-bold tracking-tight font-serif">中医智能舌诊</h2>
        <p class="text-lg md:text-xl text-[#6b8e6f] max-w-2xl mx-auto leading-relaxed font-sans font-medium">
          通过舌象分析，了解您的体质状况，获取个性化的健康建议
        </p>
      </div>

      <div class="grid md:grid-cols-2 gap-8">
        <!-- 左侧：舌诊上传区域 -->
        <div class="space-y-6">
          <el-card shadow="hover" class="border-[#5a9367]/30">
            <template #header>
              <div class="flex items-center gap-2">
                <Camera class="h-5 w-5 text-[#5a9367]" />
                <span class="text-lg font-medium text-[#5a9367]">舌象采集</span>
              </div>
            </template>
            
            <div class="space-y-4">
              <!-- 舌象图片上传区域 -->
              <div class="flex justify-center">
                <el-upload
                  class="tongue-uploader"
                  action="#"
                  :show-file-list="false"
                  :before-upload="beforeUpload"
                  :on-success="handleUploadSuccess"
                  :on-error="handleUploadError"
                >
                  <div v-if="!tongueImage" class="upload-area">
                    <div class="flex flex-col items-center justify-center h-64 w-full border-2 border-dashed border-[#5a9367]/40 rounded-lg bg-[#f8f9f7] hover:bg-[#f0f1ee] transition-colors">
                      <Upload class="w-12 h-12 text-[#5a9367] mb-3" />
                      <div class="text-center">
                        <p class="text-[#5a9367] font-medium">点击上传舌象照片</p>
                        <p class="text-sm text-[#6b8e6f] mt-1">支持 JPG、PNG 格式，不超过 5MB</p>
                      </div>
                    </div>
                  </div>
                  <div v-else class="image-preview">
                    <img :src="tongueImage" alt="舌象照片" class="h-64 w-full object-cover rounded-lg" />
                    <div class="mt-2 text-center">
                      <el-button type="primary" size="small" @click.stop="removeImage">重新上传</el-button>
                    </div>
                  </div>
                </el-upload>
              </div>

              <!-- 拍照指导 -->
              <el-collapse v-model="activeCollapse" class="border-[#5a9367]/20">
                <el-collapse-item title="舌象拍摄指南" name="guide">
                  <div class="space-y-2 text-sm text-[#6b8e6f]">
                    <div class="flex items-start gap-2">
                      <div class="w-5 h-5 bg-[#5a9367]/20 rounded-full flex items-center justify-center flex-shrink-0 mt-0.5">
                        <span class="text-xs text-[#5a9367] font-medium">1</span>
                      </div>
                      <p>请在自然光线下拍摄，避免强光直射</p>
                    </div>
                    <div class="flex items-start gap-2">
                      <div class="w-5 h-5 bg-[#5a9367]/20 rounded-full flex items-center justify-center flex-shrink-0 mt-0.5">
                        <span class="text-xs text-[#5a9367] font-medium">2</span>
                      </div>
                      <p>拍摄前请勿食用染色食物（如咖啡、酱油等）</p>
                    </div>
                    <div class="flex items-start gap-2">
                      <div class="w-5 h-5 bg-[#5a9367]/20 rounded-full flex items-center justify-center flex-shrink-0 mt-0.5">
                        <span class="text-xs text-[#5a9367] font-medium">3</span>
                      </div>
                      <p>舌头自然伸出，不要用力，确保舌体完全可见</p>
                    </div>
                    <div class="flex items-start gap-2">
                      <div class="w-5 h-5 bg-[#5a9367]/20 rounded-full flex items-center justify-center flex-shrink-0 mt-0.5">
                        <span class="text-xs text-[#5a9367] font-medium">4</span>
                      </div>
                      <p>确保照片清晰，对焦准确，无模糊</p>
                    </div>
                  </div>
                </el-collapse-item>
              </el-collapse>

              <!-- 基本信息 -->
              <div class="bg-[#f8f9f7] p-4 rounded-lg">
                <h3 class="text-[#5a9367] font-medium mb-3">基本信息</h3>
                <div class="grid grid-cols-2 gap-4">
                  <div>
                    <label class="text-sm text-[#6b8e6f]">年龄</label>
                    <el-input-number v-model="userInfo.age" :min="1" :max="120" class="w-full mt-1" />
                  </div>
                  <div>
                    <label class="text-sm text-[#6b8e6f]">性别</label>
                    <el-select v-model="userInfo.gender" placeholder="请选择" class="w-full mt-1">
                      <el-option label="男" value="male" />
                      <el-option label="女" value="female" />
                    </el-select>
                  </div>
                </div>
                
                <div class="mt-4">
                  <label class="text-sm text-[#6b8e6f]">近期身体不适（可选）</label>
                  <el-input
                    type="textarea"
                    v-model="userInfo.symptoms"
                    :rows="2"
                    placeholder="如：口干、乏力、失眠等"
                    class="mt-1"
                  />
                </div>
              </div>

              <!-- 分析按钮 -->
              <div class="flex justify-center">
                <el-button
                  type="primary"
                  size="large"
                  :loading="isAnalyzing"
                  :disabled="!tongueImage"
                  @click="analyzeTongue"
                  class="bg-[#5a9367] hover:bg-[#6ba87f] border-[#5a9367] hover:border-[#6ba87f]"
                >
                  <template v-if="isAnalyzing">
                    分析中...
                  </template>
                  <template v-else>
                    <Activity class="w-5 h-5 mr-2" />
                    开始舌诊分析
                  </template>
                </el-button>
              </div>
            </div>
          </el-card>
          
          <!-- 舌诊知识科普 -->
          <el-card shadow="hover" class="border-[#5a9367]/30">
            <template #header>
              <div class="flex items-center gap-2">
                <BookOpen class="h-5 w-5 text-[#5a9367]" />
                <span class="text-lg font-medium text-[#5a9367]">舌诊小知识</span>
              </div>
            </template>
            
            <div class="space-y-3">
              <div class="bg-[#f8f9f7] p-3 rounded-lg">
                <h4 class="text-sm font-medium text-[#5a9367] mb-1">中医舌诊原理</h4>
                <p class="text-xs text-[#6b8e6f]">舌诊是中医望诊的重要组成部分，通过观察舌质和舌苔的变化，可以了解人体脏腑气血的盛衰和病邪的性质。</p>
              </div>
              
              <div class="bg-[#f8f9f7] p-3 rounded-lg">
                <h4 class="text-sm font-medium text-[#5a9367] mb-1">常见舌象</h4>
                <div class="space-y-1 text-xs text-[#6b8e6f]">
                  <p>• 淡红舌、薄白苔：正常健康状态</p>
                  <p>• 舌红少苔：阴虚内热</p>
                  <p>• 舌淡苔白：气血两虚</p>
                  <p>• 舌红苔黄：湿热内蕴</p>
                </div>
              </div>
              
              <div class="bg-[#f8f9f7] p-3 rounded-lg">
                <h4 class="text-sm font-medium text-[#5a9367] mb-1">舌诊最佳时间</h4>
                <p class="text-xs text-[#6b8e6f]">早晨起床后未进食、未刷牙时是观察舌象的最佳时间，此时舌象最为真实。</p>
              </div>
            </div>
          </el-card>
        </div>

        <!-- 右侧：分析结果 -->
        <div class="space-y-6">
          <el-card shadow="hover" class="border-[#5a9367]/30">
            <template #header>
              <div class="flex items-center gap-2">
                <FileText class="h-5 w-5 text-[#5a9367]" />
                <span class="text-lg font-medium text-[#5a9367]">舌诊结果</span>
              </div>
            </template>

            <!-- 未分析状态 -->
            <div v-if="!analysisResult" class="text-center py-12">
              <div class="flex flex-col items-center justify-center">
                <div class="w-16 h-16 bg-[#5a9367]/10 rounded-full flex items-center justify-center mb-4">
                  <Activity class="w-8 h-8 text-[#5a9367]" />
                </div>
                <p class="text-[#6b8e6f]">上传舌象照片后，点击"开始舌诊分析"查看结果</p>
              </div>
            </div>

            <!-- 分析结果展示 -->
            <div v-else class="space-y-4 tongue-result-card">
              <!-- 标注后的舌象图片 -->
              <div class="bg-[#f8f9f7] p-4 rounded-lg">
                <h3 class="text-[#5a9367] font-medium mb-3">舌象分析</h3>
                <div class="flex justify-center mb-4">
                  <ImageAnnotation 
                    :image-url="tongueImage" 
                    :annotations="analysisAnnotations"
                    :editable="false"
                  />
                </div>
                <p class="text-sm text-[#6b8e6f] text-center">
                  点击舌象上的标注点，查看详细的中医解读
                </p>
              </div>
              <!-- 体质类型 -->
              <div class="bg-[#f8f9f7] p-4 rounded-lg">
                <h3 class="text-[#5a9367] font-medium mb-2">体质辨识</h3>
                <div class="flex items-center gap-2 mb-2">
                  <el-tag type="success" size="large">{{ analysisResult.bodyType }}</el-tag>
                  <span class="text-sm text-[#6b8e6f]">（置信度：{{ analysisResult.confidence }}%）</span>
                </div>
                <p class="text-sm text-[#6b8e6f]">{{ analysisResult.bodyTypeDesc }}</p>
              </div>

              <!-- 舌象特征 -->
              <div class="bg-[#f8f9f7] p-4 rounded-lg">
                <h3 class="text-[#5a9367] font-medium mb-3">舌象特征</h3>
                <div class="space-y-2">
                  <div class="flex justify-between">
                    <span class="text-sm text-[#6b8e6f]">舌色：</span>
                    <span class="text-sm font-medium text-[#2d4a35]">{{ analysisResult.tongueColor }}</span>
                  </div>
                  <div class="flex justify-between">
                    <span class="text-sm text-[#6b8e6f]">舌苔：</span>
                    <span class="text-sm font-medium text-[#2d4a35]">{{ analysisResult.coating }}</span>
                  </div>
                  <div class="flex justify-between">
                    <span class="text-sm text-[#6b8e6f]">舌形：</span>
                    <span class="text-sm font-medium text-[#2d4a35]">{{ analysisResult.shape }}</span>
                  </div>
                  <div class="flex justify-between">
                    <span class="text-sm text-[#6b8e6f]">舌质：</span>
                    <span class="text-sm font-medium text-[#2d4a35]">{{ analysisResult.texture }}</span>
                  </div>
                </div>
              </div>

              <!-- 健康建议 -->
              <div class="bg-[#f8f9f7] p-4 rounded-lg">
                <h3 class="text-[#5a9367] font-medium mb-3">健康建议</h3>
                <div class="space-y-2">
                  <div v-for="(suggestion, index) in analysisResult.suggestions" :key="index" class="flex items-start gap-2">
                    <div class="w-5 h-5 bg-[#5a9367]/20 rounded-full flex items-center justify-center flex-shrink-0 mt-0.5">
                      <span class="text-xs text-[#5a9367] font-medium">{{ index + 1 }}</span>
                    </div>
                    <p class="text-sm text-[#6b8e6f]">{{ suggestion }}</p>
                  </div>
                </div>
              </div>

              <!-- 饮食建议 -->
              <div class="bg-[#f8f9f7] p-4 rounded-lg">
                <h3 class="text-[#5a9367] font-medium mb-3">饮食建议</h3>
                <div class="flex flex-wrap gap-2">
                  <el-tag v-for="food in analysisResult.recommendedFoods" :key="food" type="success" size="small">
                    {{ food }}
                  </el-tag>
                </div>
              </div>

              <!-- 保存和分享 -->
              <div class="flex justify-center gap-4 pt-2">
                <el-button size="small" @click="saveResult">
                  <Save class="w-4 h-4 mr-1" />
                  保存报告
                </el-button>
                <el-button 
                  size="small" 
                  @click="shareResult"
                  :loading="isGeneratingShare"
                >
                  <Share2 class="w-4 h-4 mr-1" />
                  分享结果
                </el-button>
              </div>
            </div>
          </el-card>
        </div>
      </div>
      
      <!-- 分享对话框 -->
      <el-dialog
        v-model="shareDialogVisible"
        title="分享舌诊结果"
        width="min(500px, 92vw)"
        :close-on-click-modal="false"
      >
        <div class="space-y-4">
          <div>
            <p class="text-sm text-[#6b8e6f] mb-2">分享链接已生成，您可以复制链接分享给他人：</p>
            <div class="flex gap-2">
              <el-input
                v-model="shareUrl"
                readonly
                class="flex-1"
              />
              <el-button 
                type="primary" 
                @click="copyShareUrl"
              >
                复制
              </el-button>
            </div>
          </div>
          <div class="bg-[#f8f9f7] p-3 rounded-lg">
            <p class="text-xs text-[#6b8e6f]">
              <strong>提示：</strong>分享链接有效期为 7 天，过期后将无法访问。
            </p>
          </div>
        </div>
        <template #footer>
          <el-button @click="shareDialogVisible = false">关闭</el-button>
        </template>
      </el-dialog>
    </div>
  </div>
</template>

<script>
import { ref, reactive, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { 
  Camera, Upload, Activity, FileText, Save, Share2, BookOpen
} from 'lucide-vue-next'
import { 
  ElUpload, ElCard, ElButton, ElCollapse, ElCollapseItem, 
  ElInputNumber, ElSelect, ElOption, ElInput, ElTag, ElMessage, ElDialog
} from 'element-plus'
import { useUserStore } from '../stores/user'
import Navigation from './Navigation.vue'
import ImageAnnotation from './ImageAnnotation.vue'
import { tongueAnnotationHelper } from './TongueAnnotationHelper.js'
import { analyzeTongueService, getTongueAnnotationsService, generateShareCodeService } from '../api/tongueDiagnosis.js'
import jsPDF from 'jspdf'
import html2canvas from 'html2canvas'

export default {
  name: 'TongueDiagnosisPage',
  components: {
    Camera,
    Upload,
    Activity,
    FileText,
    Save,
    Share2,
    BookOpen,
    ElUpload,
    ElCard,
    ElButton,
    ElCollapse,
    ElCollapseItem,
    ElInputNumber,
    ElSelect,
    ElOption,
    ElInput,
    ElTag,
    Navigation,
    ImageAnnotation
  },
  emits: ['navigate', 'logout'],
  setup(props, { emit }) {
    const router = useRouter()
    const userStore = useUserStore()
    
    // 数据状态
    const tongueImage = ref('')
    const activeCollapse = ref([])
    const isAnalyzing = ref(false)
    const analysisResult = ref(null)
    const analysisAnnotations = ref([])
    
    // 用户信息
    const userInfo = reactive({
      age: 30,
      gender: 'male',
      symptoms: ''
    })
    
    // 上传前验证
    const beforeUpload = (file) => {
      const isJPGOrPNG = file.type === 'image/jpeg' || file.type === 'image/png'
      const isLt5M = file.size / 1024 / 1024 < 5
      
      if (!isJPGOrPNG) {
        ElMessage.error('只能上传 JPG/PNG 格式的图片!')
        return false
      }
      if (!isLt5M) {
        ElMessage.error('图片大小不能超过 5MB!')
        return false
      }
      
      // 预览图片
      const reader = new FileReader()
      reader.onload = (e) => {
        tongueImage.value = e.target.result
      }
      reader.readAsDataURL(file)
      
      return false // 阻止默认上传行为
    }
    
    // 上传成功
    const handleUploadSuccess = (response, file) => {
      ElMessage.success('图片上传成功!')
    }
    
    // 上传失败
    const handleUploadError = () => {
      ElMessage.error('图片上传失败，请重试!')
    }
    
    // 移除图片
    const removeImage = () => {
      tongueImage.value = ''
      analysisResult.value = null
      analysisAnnotations.value = []
    }
    
    // 分析舌象
    const analyzeTongue = async () => {
      if (!tongueImage.value) {
        ElMessage.warning('请先上传舌象照片!')
        return
      }
      
      isAnalyzing.value = true
      
      try {
        // 准备上传数据
        const formData = new FormData()
        formData.append('image', dataURLtoFile(tongueImage.value, 'tongue.jpg'))
        formData.append('age', userInfo.age)
        formData.append('gender', userInfo.gender)
        formData.append('symptoms', userInfo.symptoms)
        
        // 调用舌诊分析API
        const response = await analyzeTongueService(formData)
        
        // 设置分析结果
        analysisResult.value = response.data
        
        // 处理字段名映射
        analysisResult.value.coating = response.data.coatingColor
        analysisResult.value.shape = response.data.tongueShape
        analysisResult.value.texture = response.data.tongueMoisture
        
        // 获取标注数据
        const annotationsResponse = await getTongueAnnotationsService(response.data.diagnosisId)
        // 确保标注数据格式正确
        analysisAnnotations.value = annotationsResponse.data.annotations || []
        
        ElMessage.success('舌诊分析完成!')
      } catch (error) {
        console.error('舌诊分析失败:', error)
        
        // 显示友好的错误信息
        ElMessage.error({
          message: '舌诊分析遇到问题，请稍后重试或检查网络连接',
          duration: 3000
        })
        
        // 如果API失败，使用模拟数据作为后备方案，并给用户提示
        ElMessage.info({
          message: '正在使用智能模拟数据进行分析',
          duration: 2000
        })
        
        try {
          // 模拟API请求延迟
          await new Promise(resolve => setTimeout(resolve, 1500))
          
          // 根据用户症状智能生成模拟体质类型
          const symptoms = userInfo.symptoms || ''
          let bodyType = '平和质'
          let bodyTypeDesc = '舌象表现为淡红色，舌苔薄白，舌体大小适中，形态自然，属于正常健康状态。'
          
          // 根据症状智能判断体质类型
          if (symptoms.includes('乏力') || symptoms.includes('疲劳')) {
            bodyType = '气虚质'
            bodyTypeDesc = '舌象表现为舌色淡白，舌体胖大，舌苔薄白，属于气虚体质，常见于容易疲劳、气短乏力的人群。'
          } else if (symptoms.includes('怕冷') || symptoms.includes('手脚冰凉')) {
            bodyType = '阳虚质'
            bodyTypeDesc = '舌象表现为舌色淡白，舌体胖大有齿痕，舌苔白滑，属于阳虚体质，常见于怕冷、手脚冰凉的人群。'
          } else if (symptoms.includes('口干') || symptoms.includes('失眠')) {
            bodyType = '阴虚质'
            bodyTypeDesc = '舌象表现为舌色红，舌体瘦薄，舌苔少，属于阴虚体质，常见于口干舌燥、失眠多梦的人群。'
          } else if (symptoms.includes('肥胖') || symptoms.includes('痰多')) {
            bodyType = '痰湿质'
            bodyTypeDesc = '舌象表现为舌色淡红，舌体胖大，舌苔白腻，属于痰湿体质，常见于体型偏胖、容易痰多的人群。'
          }
          
          // 模拟分析结果
          analysisResult.value = {
            diagnosisId: `mock-${Date.now()}`,
            bodyType: bodyType,
            bodyTypeDesc: bodyTypeDesc,
            confidence: 85 + Math.floor(Math.random() * 15), // 85-99%的置信度
            tongueColor: bodyType === '阴虚质' ? '红' : bodyType === '阳虚质' ? '淡白' : '淡红',
            coatingColor: bodyType === '痰湿质' ? '白腻' : bodyType === '阴虚质' ? '少苔' : '薄白苔',
            tongueShape: bodyType === '气虚质' || bodyType === '痰湿质' ? '胖大' : bodyType === '阳虚质' ? '胖大有齿痕' : bodyType === '阴虚质' ? '瘦薄' : '适中',
            tongueMoisture: bodyType === '阴虚质' ? '干燥' : bodyType === '阳虚质' ? '湿润多津' : '润泽',
            coating: bodyType === '痰湿质' ? '白腻' : bodyType === '阴虚质' ? '少苔' : '薄白苔', // 添加前端显示需要的字段
            shape: bodyType === '气虚质' || bodyType === '痰湿质' ? '胖大' : bodyType === '阳虚质' ? '胖大有齿痕' : bodyType === '阴虚质' ? '瘦薄' : '适中',    // 添加前端显示需要的字段
            texture: bodyType === '阴虚质' ? '干燥' : bodyType === '阳虚质' ? '湿润多津' : '润泽',  // 添加前端显示需要的字段
            suggestions: [
              '保持良好的生活习惯，规律作息，避免熬夜',
              '适量运动，增强体质',
              '保持情绪稳定，避免过度压力',
              '根据体质特点，调整饮食结构'
            ],
            recommendedFoods: bodyType === '气虚质' ? ['黄芪', '党参', '山药', '红枣', '桂圆'] : 
                              bodyType === '阳虚质' ? ['生姜', '羊肉', '桂圆', '核桃', '韭菜'] : 
                              bodyType === '阴虚质' ? ['银耳', '百合', '梨', '枸杞', '桑椹'] : 
                              bodyType === '痰湿质' ? ['薏米', '赤小豆', '冬瓜', '荷叶', '茯苓'] : 
                              ['山药', '红枣', '枸杞', '小米', '莲子']
          }
          
          // 生成标注点（使用相对坐标，0-1范围）
          analysisAnnotations.value = tongueAnnotationHelper.generateAnnotations(
            analysisResult.value,
            1, // 使用相对坐标系统，width=1
            1  // 使用相对坐标系统，height=1
          )
          
          ElMessage.success({
            message: '模拟分析完成，结果仅供参考',
            duration: 3000
          })
        } catch (fallbackError) {
          console.error('模拟舌诊分析也失败:', fallbackError)
          ElMessage.error('分析失败，请稍后重试!')
          // 重置状态
          analysisResult.value = null
          analysisAnnotations.value = []
        }
      } finally {
        isAnalyzing.value = false
      }
    }
    
    // 将dataURL转换为File对象
    const dataURLtoFile = (dataurl, filename) => {
      const arr = dataurl.split(',')
      const mime = arr[0].match(/:(.*?);/)[1]
      const bstr = atob(arr[1])
      let n = bstr.length
      const u8arr = new Uint8Array(n)
      
      while (n--) {
        u8arr[n] = bstr.charCodeAt(n)
      }
      
      return new File([u8arr], filename, { type: mime })
    }
    
    // 分享对话框状态
    const shareDialogVisible = ref(false)
    const shareUrl = ref('')
    const isGeneratingShare = ref(false)
    
    // 生成 PDF 报告
    const generatePDFReport = async () => {
      try {
        ElMessage.info('正在生成 PDF 报告，请稍候...')
        
        if (!analysisResult.value) {
          ElMessage.error('请先完成舌诊分析')
          return
        }
        
        // 等待DOM渲染完成
        await new Promise(resolve => setTimeout(resolve, 300))
        
        // 获取要导出的元素
        const resultCard = document.querySelector('.tongue-result-card')
        if (!resultCard) {
          ElMessage.error('未找到报告内容')
          return
        }
        
        // 使用 html2canvas 将元素转换为 canvas
        // 使用 onclone 回调来处理颜色问题
        const canvas = await html2canvas(resultCard, {
          scale: 2,
          useCORS: true,
          backgroundColor: '#ffffff',
          logging: false,
          allowTaint: false,
          onclone: (clonedDoc, element) => {
            // 在克隆文档中移除按钮
            const buttons = clonedDoc.querySelectorAll('button, .el-button')
            buttons.forEach(btn => btn.remove())
            
            // 移除对话框
            const dialogs = clonedDoc.querySelectorAll('.el-dialog, .el-overlay')
            dialogs.forEach(dialog => dialog.remove())
            
            // 使用克隆文档的window对象
            const clonedWindow = clonedDoc.defaultView || clonedDoc.parentWindow || window
            
            // 遍历所有元素，处理颜色
            const allElements = clonedDoc.querySelectorAll('*')
            allElements.forEach(el => {
              try {
                const computedStyle = clonedWindow.getComputedStyle(el)
                
                // 处理文字颜色 - 如果包含不支持的颜色格式，转换为RGB
                if (computedStyle.color) {
                  const colorValue = computedStyle.color
                  // 检查是否是RGB格式，如果不是则转换
                  if (!colorValue.startsWith('rgb') && !colorValue.startsWith('#')) {
                    const tempEl = clonedDoc.createElement('span')
                    tempEl.style.color = colorValue
                    tempEl.style.position = 'absolute'
                    tempEl.style.visibility = 'hidden'
                    tempEl.style.opacity = '0'
                    clonedDoc.body.appendChild(tempEl)
                    const rgbColor = clonedWindow.getComputedStyle(tempEl).color
                    clonedDoc.body.removeChild(tempEl)
                    if (rgbColor && rgbColor.startsWith('rgb')) {
                      el.style.setProperty('color', rgbColor, 'important')
                    }
                  }
                }
                
                // 处理背景色
                const bgColor = computedStyle.backgroundColor
                if (bgColor && bgColor !== 'rgba(0, 0, 0, 0)' && bgColor !== 'transparent') {
                  if (!bgColor.startsWith('rgb') && !bgColor.startsWith('#')) {
                    const tempEl = clonedDoc.createElement('span')
                    tempEl.style.backgroundColor = bgColor
                    tempEl.style.position = 'absolute'
                    tempEl.style.visibility = 'hidden'
                    tempEl.style.opacity = '0'
                    clonedDoc.body.appendChild(tempEl)
                    const rgbBg = clonedWindow.getComputedStyle(tempEl).backgroundColor
                    clonedDoc.body.removeChild(tempEl)
                    if (rgbBg && rgbBg.startsWith('rgb')) {
                      el.style.setProperty('background-color', rgbBg, 'important')
                    }
                  }
                }
              } catch (e) {
                // 忽略错误，继续处理下一个元素
                console.warn('处理元素颜色时出错:', e)
              }
            })
          }
        })
        
        const imgData = canvas.toDataURL('image/png')
        
        // 创建 PDF
        const pdf = new jsPDF('p', 'mm', 'a4')
        const pdfWidth = pdf.internal.pageSize.getWidth()
        const pdfHeight = pdf.internal.pageSize.getHeight()
        
        // 计算图片尺寸
        const imgWidth = canvas.width
        const imgHeight = canvas.height
        const ratio = Math.min((pdfWidth - 20) / imgWidth, (pdfHeight - 30) / imgHeight)
        const imgScaledWidth = imgWidth * ratio
        const imgScaledHeight = imgHeight * ratio
        const xOffset = (pdfWidth - imgScaledWidth) / 2
        
        // 添加标题
        pdf.setFontSize(20)
        pdf.setTextColor(90, 147, 103)
        pdf.text('Tongue Diagnosis Report', pdfWidth / 2, 15, { align: 'center' })
        
        // 添加报告信息
        pdf.setFontSize(10)
        pdf.setTextColor(107, 142, 111)
        const reportDate = new Date().toLocaleString('en-US', {
          year: 'numeric',
          month: '2-digit',
          day: '2-digit',
          hour: '2-digit',
          minute: '2-digit'
        })
        pdf.text(`Generated at: ${reportDate}`, pdfWidth / 2, 22, { align: 'center' })
        
        // 添加图片
        pdf.addImage(imgData, 'PNG', xOffset, 28, imgScaledWidth, imgScaledHeight)
        
        // 如果内容超过一页，添加分页
        const remainingHeight = imgScaledHeight - (pdfHeight - 28)
        if (remainingHeight > 0) {
          const totalPages = Math.ceil(imgScaledHeight / (pdfHeight - 28))
          let sourceY = 0
          
          for (let i = 1; i < totalPages; i++) {
            pdf.addPage()
            const pageHeight = pdfHeight - 10
            const sourceHeight = (pageHeight / ratio)
            
            // 创建临时canvas裁剪图片
            const pageCanvas = document.createElement('canvas')
            pageCanvas.width = imgWidth
            pageCanvas.height = Math.min(sourceHeight, imgHeight - sourceY)
            const ctx = pageCanvas.getContext('2d')
            ctx.drawImage(canvas, 0, sourceY, imgWidth, pageCanvas.height, 0, 0, imgWidth, pageCanvas.height)
            
            const pageImgData = pageCanvas.toDataURL('image/png')
            const pageImgHeight = pageCanvas.height * ratio
            pdf.addImage(pageImgData, 'PNG', xOffset, 10, imgScaledWidth, pageImgHeight)
            
            sourceY += pageCanvas.height
          }
        }
        
        // 生成文件名
        const fileName = `Tongue_Diagnosis_Report_${new Date().toISOString().split('T')[0]}.pdf`
        
        // 下载 PDF
        pdf.save(fileName)
        
        ElMessage.success('PDF 报告已生成并下载！')
      } catch (error) {
        console.error('生成 PDF 失败:', error)
        ElMessage.error('生成 PDF 失败：' + (error.message || '未知错误'))
      }
    }
    
    // 保存结果 - 生成 PDF
    const saveResult = async () => {
      if (!analysisResult.value) {
        ElMessage.warning('请先完成舌诊分析')
        return
      }
      await generatePDFReport()
    }
    
    // 生成分享链接
    const generateShareLink = async () => {
      if (!analysisResult.value || !analysisResult.value.diagnosisId) {
        ElMessage.warning('请先完成舌诊分析')
        return
      }
      
      try {
        isGeneratingShare.value = true
        
        // 调用后端接口生成分享码
        const response = await generateShareCodeService(analysisResult.value.diagnosisId)
        
        if (response.code === 0 && response.data) {
          const shareCode = response.data.shareCode || response.data
          // 构建分享链接
          const baseUrl = window.location.origin
          shareUrl.value = `${baseUrl}/tongue-share/${shareCode}`
          shareDialogVisible.value = true
        } else {
          ElMessage.error(response.message || '生成分享链接失败')
        }
      } catch (error) {
        console.error('生成分享链接失败:', error)
        ElMessage.error('生成分享链接失败，请稍后重试')
      } finally {
        isGeneratingShare.value = false
      }
    }
    
    // 复制分享链接
    const copyShareUrl = async () => {
      try {
        await navigator.clipboard.writeText(shareUrl.value)
        ElMessage.success('分享链接已复制到剪贴板！')
      } catch (error) {
        console.error('复制失败:', error)
        // 降级方案：使用传统方法
        const textArea = document.createElement('textarea')
        textArea.value = shareUrl.value
        textArea.style.position = 'fixed'
        textArea.style.opacity = '0'
        document.body.appendChild(textArea)
        textArea.select()
        try {
          document.execCommand('copy')
          ElMessage.success('分享链接已复制到剪贴板！')
        } catch (err) {
          ElMessage.error('复制失败，请手动复制链接')
        }
        document.body.removeChild(textArea)
      }
    }
    
    // 分享结果
    const shareResult = async () => {
      await generateShareLink()
    }
    
    // 退出登录
    const handleLogout = () => {
      userStore.logout()
      router.push('/login')
    }
    
    // 组件挂载时恢复用户状态
    onMounted(() => {
      if (!userStore.user) userStore.restoreUser && userStore.restoreUser()
    })
    
    return {
      tongueImage,
      activeCollapse,
      isAnalyzing,
      analysisResult,
      analysisAnnotations,
      userInfo,
      userStore,
      beforeUpload,
      handleUploadSuccess,
      handleUploadError,
      removeImage,
      analyzeTongue,
      saveResult,
      shareResult,
      handleLogout,
      dataURLtoFile,
      shareDialogVisible,
      shareUrl,
      copyShareUrl,
      isGeneratingShare
    }
  }
}
</script>

<style scoped>
.tongue-uploader .el-upload {
  border: 1px dashed var(--el-border-color);
  border-radius: 6px;
  cursor: pointer;
  position: relative;
  overflow: hidden;
  transition: var(--el-transition-duration-fast);
}

.tongue-uploader .el-upload:hover {
  border-color: var(--el-color-primary);
}

.el-icon--upload {
  font-size: 28px;
  color: #8c939d;
  width: 178px;
  height: 178px;
  text-align: center;
}
</style>