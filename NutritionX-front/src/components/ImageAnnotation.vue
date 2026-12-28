<template>
  <div class="image-annotation-container">
    <canvas 
      ref="canvasRef"
      :class="{ 'annotation-cursor': isAnnotationMode }"
      @pointerdown="startDrawing"
      @pointermove="draw"
      @pointerup="stopDrawing"
      @pointercancel="stopDrawing"
      @pointerleave="stopDrawing"
      @click="handleClick"
    ></canvas>
    
    <!-- 标注信息弹出框 -->
    <div 
      v-if="showAnnotationInfo && selectedAnnotation"
      class="annotation-popup"
      :style="{ left: `${popupPosition.x}px`, top: `${popupPosition.y}px` }"
    >
      <div class="popup-header">
        <span class="popup-title">{{ selectedAnnotation.title }}</span>
        <button class="close-btn" @click="closePopup">×</button>
      </div>
      <div class="popup-content">
        <p>{{ selectedAnnotation.description }}</p>
      </div>
    </div>
    
    <!-- 控制面板 -->
    <div class="control-panel" v-if="showControls">
      <div class="control-group">
        <button 
          @click="toggleAnnotationMode"
          :class="['control-btn', isAnnotationMode ? 'active' : '']"
        >
          {{ isAnnotationMode ? '退出标注模式' : '进入标注模式' }}
        </button>
        <button @click="clearAnnotations" class="control-btn">清除所有标注</button>
        <button @click="saveAnnotation" class="control-btn">保存标注</button>
      </div>
    </div>
  </div>
</template>

<script>
import { ref, onMounted, nextTick, watch } from 'vue'

export default {
  name: 'ImageAnnotation',
  props: {
    imageUrl: {
      type: String,
      required: true
    },
    annotations: {
      type: Array,
      default: () => []
    },
    editable: {
      type: Boolean,
      default: false
    },
    showControls: {
      type: Boolean,
      default: false
    }
  },
  emits: ['annotation-added', 'annotation-updated', 'annotation-removed'],
  setup(props, { emit }) {
    const canvasRef = ref(null)
    const image = new Image()
    const ctx = ref(null)
    const isDrawing = ref(false)
    const dragMoved = ref(false)
    const isAnnotationMode = ref(false)
    const annotationPoints = ref([])
    const currentAnnotations = ref([])
    const showAnnotationInfo = ref(false)
    const selectedAnnotation = ref(null)
    const popupPosition = ref({ x: 0, y: 0 })
    
    // 初始化画布
    const initCanvas = () => {
      const canvas = canvasRef.value
      if (!canvas) return
      
      ctx.value = canvas.getContext('2d')
      
      image.onload = () => {
        canvas.width = image.width
        canvas.height = image.height
        drawImage()
        
        // 如果有预设的标注点，加载它们
        if (props.annotations.length > 0) {
          initializeAnnotations()
        }
      }
      
      image.src = props.imageUrl
    }
    
    // 绘制图片
    const drawImage = () => {
      if (!ctx.value || !image) return
      ctx.value.clearRect(0, 0, canvasRef.value.width, canvasRef.value.height)
      ctx.value.drawImage(image, 0, 0)
    }
    
    // 绘制所有标注
    const drawAnnotations = () => {
      if (!ctx.value) return
      
      drawImage() // 先绘制图片
      
      currentAnnotations.value.forEach(annotation => {
        drawPoint(annotation.x, annotation.y, annotation.color || '#ff4d4f')
        if (annotation.title) {
          drawLabel(annotation.x, annotation.y, annotation.title)
        }
      })
    }
    
    // 绘制单个标注点
    const drawPoint = (x, y, color = '#ff4d4f') => {
      if (!ctx.value) return
      
      // 外圆 - 增大半径
      ctx.value.beginPath()
      ctx.value.arc(x, y, 12, 0, 2 * Math.PI)
      ctx.value.fillStyle = color
      ctx.value.fill()
      
      // 内圆 - 增大半径
      ctx.value.beginPath()
      ctx.value.arc(x, y, 6, 0, 2 * Math.PI)
      ctx.value.fillStyle = '#ffffff'
      ctx.value.fill()
    }
    
    // 绘制标签
    const drawLabel = (x, y, text) => {
      if (!ctx.value) return
      
      // 增大字体大小
      ctx.value.font = '16px Arial bold'
      ctx.value.fillStyle = '#333'
      
      // 获取文本宽度
      const textWidth = ctx.value.measureText(text).width
      
      // 绘制背景矩形 - 增大尺寸
      ctx.value.fillStyle = 'rgba(255, 255, 255, 0.9)'
      ctx.value.fillRect(x + 14, y - 12, textWidth + 12, 28)
      
      // 绘制文本 - 调整位置
      ctx.value.fillStyle = '#333'
      ctx.value.fillText(text, x + 18, y + 8)
    }
    
    // 添加标注点
    const addAnnotationPoint = (event) => {
      if (!isAnnotationMode.value) return
      
      const canvas = canvasRef.value
      const rect = canvas.getBoundingClientRect()
      
      // 计算相对于画布的坐标
      const x = (event.clientX - rect.left) * (canvas.width / rect.width)
      const y = (event.clientY - rect.top) * (canvas.height / rect.height)
      
      // 创建新标注
      const newAnnotation = {
        id: Date.now(),
        x,
        y,
        title: `关键点${currentAnnotations.value.length + 1}`,
        description: '舌象特征点',
        color: '#ff4d4f'
      }
      
      currentAnnotations.value.push(newAnnotation)
      drawAnnotations()
      
      emit('annotation-added', newAnnotation)
    }
    
    // 获取图片尺寸并初始化标注点
    const initializeAnnotations = () => {
      if (!image || !props.annotations) {
        console.log('初始化标注点失败: image或annotations为空', image, props.annotations)
        return
      }
      
      // 获取图片尺寸
      const imageWidth = image.width || 400
      const imageHeight = image.height || 300
      
      console.log('初始化标注点，原始数据:', props.annotations)
      
      // 如果标注是相对坐标（0-1范围），转换为绝对坐标
      currentAnnotations.value = props.annotations.map(annotation => {
        // 如果x和y小于1，假设是相对坐标
        if (typeof annotation.x === 'number' && annotation.x < 1 && 
            typeof annotation.y === 'number' && annotation.y < 1) {
          const result = {
            ...annotation,
            x: annotation.x * imageWidth,
            y: annotation.y * imageHeight
          }
          console.log('转换相对坐标到绝对坐标:', annotation, '->', result)
          return result
        }
        return annotation
      })
      
      console.log('最终标注点数据:', currentAnnotations.value)
      drawAnnotations()
    }
    
    // 处理鼠标点击事件，用于显示标注详情
    const handleCanvasClick = (event) => {
      if (isAnnotationMode.value) return
      
      const canvas = canvasRef.value
      const rect = canvas.getBoundingClientRect()
      
      // 计算相对于画布的坐标
      const x = (event.clientX - rect.left) * (canvas.width / rect.width)
      const y = (event.clientY - rect.top) * (canvas.height / rect.height)
      
      // 检查是否点击了某个标注点 - 增大点击区域
      const clickedAnnotation = currentAnnotations.value.find(annotation => {
        const distance = Math.sqrt(Math.pow(annotation.x - x, 2) + Math.pow(annotation.y - y, 2))
        return distance < 15 // 增大点击区域到15像素
      })
      
      if (clickedAnnotation) {
        selectedAnnotation.value = clickedAnnotation
        // 弹窗宽约 300px、高约 160px，按视口收边，避免手机上点右侧/底部时弹窗被裁掉
        const popupWidth = Math.min(300, window.innerWidth - 24)
        const popupHeight = 160
        popupPosition.value = {
          x: Math.max(8, Math.min(event.clientX, window.innerWidth - popupWidth - 8)),
          y: Math.max(8, Math.min(event.clientY, window.innerHeight - popupHeight - 8))
        }
        showAnnotationInfo.value = true
      }
    }

    // 点击统一入口：标注模式下加点，普通模式下查看标注详情
    // 拖动绘制结束时浏览器也可能补发 click，用位移判断避免误加点
    const handleClick = (event) => {
      if (isAnnotationMode.value) {
        if (dragMoved.value) {
          dragMoved.value = false
          return
        }
        addAnnotationPoint(event)
        return
      }
      handleCanvasClick(event)
    }
    
    // 关闭弹出框
    const closePopup = () => {
      showAnnotationInfo.value = false
      selectedAnnotation.value = null
    }
    
    // 开始绘制（拖拽功能）
    const startDrawing = (event) => {
      if (!isAnnotationMode.value) return
      
      isDrawing.value = true
      dragMoved.value = false
      const canvas = canvasRef.value
      // 捕获指针：手指/鼠标移出画布后仍能继续收到 move 和 up 事件
      if (canvas.setPointerCapture && event.pointerId !== undefined) {
        try { canvas.setPointerCapture(event.pointerId) } catch (e) {}
      }
      const rect = canvas.getBoundingClientRect()
      
      annotationPoints.value = [{
        x: (event.clientX - rect.left) * (canvas.width / rect.width),
        y: (event.clientY - rect.top) * (canvas.height / rect.height)
      }]
    }
    
    // 绘制中
    const draw = (event) => {
      if (!isDrawing.value || !isAnnotationMode.value) return
      
      const canvas = canvasRef.value
      const rect = canvas.getBoundingClientRect()
      
      const currentPoint = {
        x: (event.clientX - rect.left) * (canvas.width / rect.width),
        y: (event.clientY - rect.top) * (canvas.height / rect.height)
      }
      
      if (annotationPoints.value.length > 0) {
        const first = annotationPoints.value[0]
        if (Math.hypot(currentPoint.x - first.x, currentPoint.y - first.y) > 6) {
          dragMoved.value = true
        }
      }
      annotationPoints.value.push(currentPoint)
      
      // 实时绘制线条
      drawImage()
      drawAnnotations()
      
      ctx.value.beginPath()
      ctx.value.moveTo(annotationPoints.value[0].x, annotationPoints.value[0].y)
      
      for (let i = 1; i < annotationPoints.value.length; i++) {
        ctx.value.lineTo(annotationPoints.value[i].x, annotationPoints.value[i].y)
      }
      
      ctx.value.strokeStyle = '#ff4d4f'
      ctx.value.lineWidth = 2
      ctx.value.stroke()
    }
    
    // 停止绘制
    const stopDrawing = (event) => {
      const canvas = canvasRef.value
      if (canvas && canvas.releasePointerCapture && event && event.pointerId !== undefined) {
        try {
          if (canvas.hasPointerCapture && canvas.hasPointerCapture(event.pointerId)) {
            canvas.releasePointerCapture(event.pointerId)
          }
        } catch (e) {}
      }
      isDrawing.value = false
      annotationPoints.value = []
    }
    
    // 切换标注模式
    const toggleAnnotationMode = () => {
      isAnnotationMode.value = !isAnnotationMode.value
      canvasRef.value.style.cursor = isAnnotationMode.value ? 'crosshair' : 'default'
    }
    
    // 清除所有标注
    const clearAnnotations = () => {
      currentAnnotations.value = []
      drawImage()
      emit('annotation-removed', 'all')
    }
    
    // 保存标注
    const saveAnnotation = () => {
      emit('annotation-updated', currentAnnotations.value)
    }
    
    // 更新标注点
    const updateAnnotations = (newAnnotations) => {
      currentAnnotations.value = [...newAnnotations]
      drawAnnotations()
    }
    
    onMounted(() => {
      nextTick(() => {
        initCanvas()
      })
    })
    
    // 监听图片URL变化
    watch(() => props.imageUrl, (newVal) => {
      if (newVal) {
        image.src = newVal
      }
    })
    
    // 监听标注数据变化
    watch(() => props.annotations, (newVal) => {
      if (newVal && newVal.length > 0) {
        initializeAnnotations()
      }
    })
    
    return {
      canvasRef,
      isAnnotationMode,
      showAnnotationInfo,
      selectedAnnotation,
      popupPosition,
      initializeAnnotations,
      startDrawing,
      draw,
      stopDrawing,
      handleClick,
      toggleAnnotationMode,
      clearAnnotations,
      saveAnnotation,
      closePopup
    }
  }
}
</script>

<style scoped>
.image-annotation-container {
  position: relative;
  display: inline-block;
}

canvas {
  max-width: 100%;
  display: block;
  border: 1px solid #ddd;
  border-radius: 4px;
}

.annotation-cursor {
  cursor: crosshair;
  /* 标注模式下禁止浏览器接管触摸手势，否则手指拖动会变成滚动页面 */
  touch-action: none;
}

.annotation-popup {
  position: fixed;
  background: white;
  border: 1px solid #ddd;
  border-radius: 6px;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.15);
  padding: 0;
  z-index: 1000;
  max-width: min(300px, calc(100vw - 24px));
}

.popup-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 10px 12px;
  border-bottom: 1px solid #eee;
  background: #f8f9fa;
  border-radius: 6px 6px 0 0;
}

.popup-title {
  font-weight: 600;
  color: #333;
}

.close-btn {
  background: none;
  border: none;
  font-size: 18px;
  color: #666;
  cursor: pointer;
  padding: 0;
  width: 20px;
  height: 20px;
  display: flex;
  align-items: center;
  justify-content: center;
}

.close-btn:hover {
  color: #333;
}

.popup-content {
  padding: 10px 12px;
}

.control-panel {
  margin-top: 10px;
  padding: 10px;
  background: #f8f9fa;
  border-radius: 4px;
  border: 1px solid #e9ecef;
}

.control-group {
  display: flex;
  gap: 10px;
  flex-wrap: wrap;
}

.control-btn {
  padding: 6px 12px;
  background: white;
  border: 1px solid #ddd;
  border-radius: 4px;
  cursor: pointer;
  font-size: 14px;
  transition: all 0.2s;
}

.control-btn:hover {
  background: #f8f9fa;
  border-color: #5a9367;
  color: #5a9367;
}

.control-btn.active {
  background: #5a9367;
  color: white;
  border-color: #5a9367;
}
</style>