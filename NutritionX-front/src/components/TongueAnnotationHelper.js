// 舌诊标注辅助类，提供舌象区域的标注点和预设信息

export class TongueAnnotationHelper {
  constructor() {
    this.tongueRegions = {
      '舌尖': { x: 0.5, y: 0.85, description: '反映心肺功能，舌尖红赤多为心火上炎' },
      '舌中': { x: 0.5, y: 0.5, description: '反映脾胃功能，舌中部厚腻多为脾胃湿热' },
      '舌根': { x: 0.5, y: 0.15, description: '反映肾的功能，舌根苔厚多为肾虚' },
      '舌左': { x: 0.3, y: 0.5, description: '反映肝胆功能' },
      '舌右': { x: 0.7, y: 0.5, description: '反映肝胆功能' }
    }
    
    this.tongueColors = {
      '淡红舌': { color: '#ff9999', description: '正常舌色，气血调和' },
      '红舌': { color: '#ff5555', description: '舌色红于正常，主热证' },
      '绛舌': { color: '#cc0000', description: '舌色深红，主热盛' },
      '紫舌': { color: '#660033', description: '舌色紫暗，主血瘀' },
      '淡白舌': { color: '#ffcccc', description: '舌色淡白，主气血两虚' }
    }
    
    this.coatingTypes = {
      '薄白苔': { description: '正常舌苔，胃气调和' },
      '白厚苔': { description: '主寒证、湿证' },
      '黄苔': { description: '主热证' },
      '黄腻苔': { description: '主湿热' },
      '灰黑苔': { description: '主寒湿或热极' },
      '剥苔': { description: '胃阴不足' },
      '无苔': { description: '胃气阴两伤' }
    }
  }

  // 根据舌诊结果生成标注点
  generateAnnotations(analysisResult, imageWidth, imageHeight) {
    const annotations = []
    
    // 添加舌象区域标注
    Object.entries(this.tongueRegions).forEach(([name, region]) => {
      annotations.push({
        id: `region-${name}`,
        x: region.x * imageWidth,
        y: region.y * imageHeight,
        title: name,
        description: region.description,
        type: 'region',
        color: '#3498db'
      })
    })
    
    // 根据舌诊结果添加舌色标注
    if (analysisResult.tongueColor && this.tongueColors[analysisResult.tongueColor]) {
      annotations.push({
        id: 'color-center',
        x: 0.5 * imageWidth,
        y: 0.5 * imageHeight,
        title: `舌色: ${analysisResult.tongueColor}`,
        description: this.tongueColors[analysisResult.tongueColor].description,
        type: 'color',
        color: this.tongueColors[analysisResult.tongueColor].color
      })
    }
    
    // 添加舌苔标注
    if (analysisResult.coating && this.coatingTypes[analysisResult.coating]) {
      annotations.push({
        id: 'coating-center',
        x: 0.5 * imageWidth,
        y: 0.65 * imageHeight,
        title: `舌苔: ${analysisResult.coating}`,
        description: this.coatingTypes[analysisResult.coating].description,
        type: 'coating',
        color: '#f39c12'
      })
    }
    
    // 添加舌形标注
    if (analysisResult.shape) {
      annotations.push({
        id: 'shape-left',
        x: 0.35 * imageWidth,
        y: 0.4 * imageHeight,
        title: `舌形: ${analysisResult.shape}`,
        description: `舌形${analysisResult.shape}，${this.getShapeDescription(analysisResult.shape)}`,
        type: 'shape',
        color: '#2ecc71'
      })
      
      annotations.push({
        id: 'shape-right',
        x: 0.65 * imageWidth,
        y: 0.4 * imageHeight,
        title: '',
        description: '',
        type: 'shape',
        color: '#2ecc71'
      })
    }
    
    // 添加舌质标注
    if (analysisResult.texture) {
      annotations.push({
        id: 'texture-top',
        x: 0.5 * imageWidth,
        y: 0.3 * imageHeight,
        title: `舌质: ${analysisResult.texture}`,
        description: `舌质${analysisResult.texture}，${this.getTextureDescription(analysisResult.texture)}`,
        type: 'texture',
        color: '#9b59b6'
      })
    }
    
    return annotations
  }

  // 获取舌形描述
  getShapeDescription(shape) {
    const shapeDescriptions = {
      '适中': '舌体大小适中，形态自然',
      '胖大': '舌体比正常大，多因水湿内停',
      '瘦薄': '舌体比正常小而薄，多因气血两虚',
      '齿痕': '舌边有牙齿印痕，多因脾虚湿盛',
      '裂纹': '舌面有裂纹，多因阴液亏虚',
      '芒刺': '舌面有红点突起，多因热毒炽盛'
    }
    return shapeDescriptions[shape] || ''
  }

  // 获取舌质描述
  getTextureDescription(texture) {
    const textureDescriptions = {
      '润泽': '舌面润泽有津，为正常状态',
      '干燥': '舌面干燥少津，多因津液不足',
      '滑腻': '舌面滑腻，多因痰湿内阻',
      '瘀点': '舌面有瘀点，多因血瘀',
      '紫暗': '舌质紫暗，多因血瘀或寒凝'
    }
    return textureDescriptions[texture] || ''
  }

  // 模拟舌诊API响应中的标注数据
  simulateTongueDiagnosisAnnotations() {
    return {
      annotations: [
        {
          id: 'color-center',
          x: 0.5,
          y: 0.5,
          title: '舌色: 淡红舌',
          description: '正常舌色，气血调和',
          type: 'color',
          color: '#ff9999'
        },
        {
          id: 'coating-center',
          x: 0.5,
          y: 0.65,
          title: '舌苔: 薄白苔',
          description: '正常舌苔，胃气调和',
          type: 'coating',
          color: '#f39c12'
        },
        {
          id: 'region-tip',
          x: 0.5,
          y: 0.85,
          title: '舌尖',
          description: '反映心肺功能，舌尖红赤多为心火上炎',
          type: 'region',
          color: '#3498db'
        },
        {
          id: 'region-center',
          x: 0.5,
          y: 0.5,
          title: '舌中',
          description: '反映脾胃功能，舌中部厚腻多为脾胃湿热',
          type: 'region',
          color: '#3498db'
        },
        {
          id: 'region-root',
          x: 0.5,
          y: 0.15,
          title: '舌根',
          description: '反映肾的功能，舌根苔厚多为肾虚',
          type: 'region',
          color: '#3498db'
        }
      ],
      bodyType: '平和质',
      confidence: 92,
      tongueColor: '淡红',
      coating: '薄白苔',
      shape: '适中',
      texture: '润泽'
    }
  }
}

// 导出单例
export const tongueAnnotationHelper = new TongueAnnotationHelper()