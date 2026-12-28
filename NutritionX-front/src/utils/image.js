// 食材图片地址统一处理
// 1) 数据库历史数据里存在 "src/public/南瓜.jpg" 这类开发期相对路径，这里统一转成可访问的绝对路径
// 2) 任何空值、非法值都回退到本地占位图，不再依赖境外占位图服务
export const FOOD_PLACEHOLDER = '/images/food-placeholder.svg'

export function resolveFoodImage(image) {
  if (image === null || image === undefined) return FOOD_PLACEHOLDER
  const value = String(image).trim()
  if (!value) return FOOD_PLACEHOLDER
  // 兼容旧数据：src/public/南瓜.jpg -> /南瓜.jpg
  if (value.startsWith('src/public/')) {
    return '/' + value.slice('src/public/'.length)
  }
  // 外链、data URL、blob URL 原样返回
  if (/^(https?:)?\/\//i.test(value) || value.startsWith('data:') || value.startsWith('blob:')) {
    return value
  }
  return value.startsWith('/') ? value : '/' + value
}

// 图片加载失败时替换为本地占位图；已替换过则不再处理，避免死循环
export function handleFoodImageError(event) {
  const el = event && event.target
  if (!el) return
  if (el.dataset.fallback === '1') return
  el.dataset.fallback = '1'
  el.src = FOOD_PLACEHOLDER
}
