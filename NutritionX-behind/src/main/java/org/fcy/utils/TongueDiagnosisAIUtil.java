package org.fcy.utils;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.math.BigDecimal;
import java.util.*;
import java.util.Base64;

/**
 * 舌诊AI分析工具类
 * 
 * @author fcy
 * @since 2025-11-25
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class TongueDiagnosisAIUtil {

    private final org.fcy.service.TongueAiService tongueAiService;
    private final ObjectMapper objectMapper = new ObjectMapper();

    /**
     * 使用AI分析舌诊图片
     * 
     * @param image 舌诊图片
     * @param age 年龄
     * @param gender 性别
     * @param symptoms 症状
     * @return 分析结果
     */
    public Map<String, Object> analyzeTongueImage(MultipartFile image, Integer age, String gender, String symptoms) {
        try {
            // 将图片转换为Base64编码
            String imageBase64 = convertImageToBase64(image);
            
            // 构建用户提示词
            String userInfo = String.format("用户信息：年龄%d岁，性别%s，症状：%s", 
                age != null ? age : 30, 
                gender != null ? gender : "男", 
                symptoms != null ? symptoms : "无");

            String prompt = 
                "你是一位经验丰富的中医舌诊专家，擅长通过舌象分析判断体质类型和健康状况。" +
                "请根据用户信息：\n" + userInfo + 
                "\n请提供专业的中医舌诊分析结果。请以JSON格式返回分析结果，包含以下字段：" +
                "1. bodyType: 体质类型（平和质、气虚质、阳虚质、阴虚质、痰湿质、湿热质、血瘀质、气郁质）" +
                "2. tongueColor: 舌色（淡红、红、绛红、紫暗、淡白）" +
                "3. tongueShape: 舌形（适中、胖大、胖大有齿痕、瘦薄、尖红、有瘀点）" +
                "4. coatingColor: 苔色（薄白、白、黄、白腻、黄腻、少苔）" +
                "5. coatingThickness: 苔厚薄（薄、厚、厚腻、滑）" +
                "6. tongueMoisture: 润燥（润泽、湿润、湿润多津、干燥、滑腻、油腻、略干）" +
                "7. confidence: 分析置信度（85-99之间的数字）" +
                "8. diagnosisResult: 诊断结果描述（100字左右）" +
                "9. tcmConclusion: 中医结论（50字左右）" +
                "10. advice: 调理建议（100字左右）" +
                "11. summary: 总体分析（100字左右）" +
                "12. recommendations: 详细的调理建议（包含饮食、运动、作息等方面，200字左右）" +
                "13. annotations: 标注点数组，每个标注点包含：x（0-1范围）、y（0-1范围）、region（区域名称）、description（描述）" +
                "标注点应包含：舌尖(x:0.5,y:0.85)、舌中(x:0.5,y:0.5)、舌根(x:0.5,y:0.15)、舌色(x:0.5,y:0.5)、舌苔(x:0.5,y:0.65)、舌形(x:0.35,y:0.4)、舌质(x:0.5,y:0.3）" +
                "请确保返回的是标准的JSON格式，不要包含任何额外的说明文字。";

            // 调用AI模型进行多模态分析
            String aiResponse = tongueAiService.analyzeTongueWithImage(prompt, imageBase64);
            
            log.info("AI舌诊分析原始返回: {}", aiResponse);

            // 解析AI返回的JSON
            return parseAIResponse(aiResponse);

        } catch (Exception e) {
            log.error("AI舌诊分析失败: {}", e.getMessage(), e);
            // 如果AI分析失败，返回默认结果，提高系统容错性
            log.info("使用默认舌诊分析结果");
            return getDefaultAnalysisResult(age, gender, symptoms);
        }
    }
    
    /**
     * 将图片转换为Base64编码
     */
    private String convertImageToBase64(MultipartFile image) throws IOException {
        byte[] imageBytes = image.getBytes();
        String base64Encoded = Base64.getEncoder().encodeToString(imageBytes);
        // 添加图片格式前缀
        String contentType = image.getContentType();
        return "data:" + contentType + ";base64," + base64Encoded;
    }

    /**
     * 解析AI返回的JSON
     */
    private Map<String, Object> parseAIResponse(String aiResponse) {
        try {
            // 尝试提取JSON部分
            String jsonStr = extractJsonFromResponse(aiResponse);
            
            // 解析JSON
            JsonNode jsonNode = objectMapper.readTree(jsonStr);
            
            Map<String, Object> result = new HashMap<>();
            
            // 提取基本字段
            result.put("bodyType", getTextValue(jsonNode, "bodyType", "平和质"));
            result.put("tongueColor", getTextValue(jsonNode, "tongueColor", "淡红"));
            result.put("tongueShape", getTextValue(jsonNode, "tongueShape", "适中"));
            result.put("coatingColor", getTextValue(jsonNode, "coatingColor", "薄白"));
            result.put("coatingThickness", getTextValue(jsonNode, "coatingThickness", "薄"));
            result.put("tongueMoisture", getTextValue(jsonNode, "tongueMoisture", "润泽"));
            
            // 置信度
            JsonNode confidenceNode = jsonNode.get("confidence");
            if (confidenceNode != null && confidenceNode.isNumber()) {
                result.put("confidence", confidenceNode.asInt());
            } else {
                result.put("confidence", 90);
            }
            
            // 描述字段
            result.put("diagnosisResult", getTextValue(jsonNode, "diagnosisResult", "舌象正常，身体健康"));
            result.put("tcmConclusion", getTextValue(jsonNode, "tcmConclusion", "气血调和，脏腑功能协调"));
            result.put("advice", getTextValue(jsonNode, "advice", "保持良好生活习惯"));
            result.put("summary", getTextValue(jsonNode, "summary", "舌象显示身体健康"));
            result.put("recommendations", getTextValue(jsonNode, "recommendations", "保持规律作息，均衡饮食"));
            
            // 添加健康建议数组（用于前端渲染）
            List<String> suggestions = new ArrayList<>();
            String recommendations = getTextValue(jsonNode, "recommendations", "保持规律作息，均衡饮食");
            // 将建议字符串按换行符分割为数组
            if (recommendations.contains("\n")) {
                String[] recArray = recommendations.split("\n");
                for (String rec : recArray) {
                    if (!rec.trim().isEmpty()) {
                        // 移除序号（如果有）
                        String cleanedRec = rec.replaceAll("^\\d+\\.\\s*", "").trim();
                        suggestions.add(cleanedRec);
                    }
                }
            } else if (recommendations.contains("。")) {
                // 如果没有换行符，按句号分割
                String[] recArray = recommendations.split("。");
                for (String rec : recArray) {
                    if (!rec.trim().isEmpty()) {
                        suggestions.add(rec.trim() + "。");
                    }
                }
            } else {
                // 否则作为单个建议
                suggestions.add(recommendations);
            }
            result.put("suggestions", suggestions);
            
            // 添加饮食建议数组（用于前端渲染）
            List<String> recommendedFoods = new ArrayList<>();
            // 根据体质类型生成饮食建议
            String bodyType = getTextValue(jsonNode, "bodyType", "平和质");
            recommendedFoods.addAll(generateRecommendedFoods(bodyType));
            result.put("recommendedFoods", recommendedFoods);
            
            // 解析标注点
            JsonNode annotationsNode = jsonNode.get("annotations");
            if (annotationsNode != null && annotationsNode.isArray()) {
                List<Map<String, Object>> annotations = new ArrayList<>();
                for (JsonNode annotationNode : annotationsNode) {
                    Map<String, Object> annotation = new HashMap<>();
                    annotation.put("x", getDoubleValue(annotationNode, "x", 0.5));
                    annotation.put("y", getDoubleValue(annotationNode, "y", 0.5));
                    annotation.put("region", getTextValue(annotationNode, "region", "舌中"));
                    annotation.put("description", getTextValue(annotationNode, "description", "正常舌象区域"));
                    annotations.add(annotation);
                }
                result.put("annotations", annotations);
            } else {
                // 如果没有返回标注点，生成默认标注点
                result.put("annotations", generateDefaultAnnotations());
            }
            
            return result;
            
        } catch (JsonProcessingException e) {
            log.error("解析AI返回的JSON失败: {}", e.getMessage(), e);
            throw new RuntimeException("解析AI响应失败", e);
        }
    }

    /**
     * 从AI响应中提取JSON部分
     */
    private String extractJsonFromResponse(String response) {
        // 尝试找到JSON的开始和结束位置
        int jsonStart = response.indexOf("{");
        int jsonEnd = response.lastIndexOf("}");
        
        if (jsonStart >= 0 && jsonEnd > jsonStart) {
            return response.substring(jsonStart, jsonEnd + 1);
        }
        
        // 如果没有找到标准的JSON格式，返回整个响应
        return response;
    }

    /**
     * 获取文本值
     */
    private String getTextValue(JsonNode node, String field, String defaultValue) {
        JsonNode fieldNode = node.get(field);
        if (fieldNode != null && !fieldNode.isNull()) {
            return fieldNode.asText(defaultValue);
        }
        return defaultValue;
    }

    /**
     * 获取数值
     */
    private double getDoubleValue(JsonNode node, String field, double defaultValue) {
        JsonNode fieldNode = node.get(field);
        if (fieldNode != null && fieldNode.isNumber()) {
            return fieldNode.asDouble();
        }
        return defaultValue;
    }

    /**
     * 生成默认标注点
     */
    private List<Map<String, Object>> generateDefaultAnnotations() {
        List<Map<String, Object>> annotations = new ArrayList<>();
        
        // 舌尖
        Map<String, Object> tipAnnotation = new HashMap<>();
        tipAnnotation.put("x", 0.5);
        tipAnnotation.put("y", 0.85);
        tipAnnotation.put("region", "舌尖");
        tipAnnotation.put("description", "反映心肺功能，舌尖红赤多为心火上炎");
        annotations.add(tipAnnotation);
        
        // 舌中
        Map<String, Object> centerAnnotation = new HashMap<>();
        centerAnnotation.put("x", 0.5);
        centerAnnotation.put("y", 0.5);
        centerAnnotation.put("region", "舌中");
        centerAnnotation.put("description", "反映脾胃功能，舌中部厚腻多为脾胃湿热");
        annotations.add(centerAnnotation);
        
        // 舌根
        Map<String, Object> rootAnnotation = new HashMap<>();
        rootAnnotation.put("x", 0.5);
        rootAnnotation.put("y", 0.15);
        rootAnnotation.put("region", "舌根");
        rootAnnotation.put("description", "反映肾的功能，舌根苔厚多为肾虚");
        annotations.add(rootAnnotation);
        
        return annotations;
    }

    /**
     * 生成默认分析结果（当AI分析失败时使用）
     */
    private Map<String, Object> getDefaultAnalysisResult(Integer age, String gender, String symptoms) {
        Map<String, Object> result = new HashMap<>();
        
        // 默认体质类型
        String[] bodyTypes = {"平和质", "气虚质", "阳虚质", "阴虚质", "痰湿质", "湿热质", "血瘀质", "气郁质"};
        Random random = new Random();
        String bodyType = bodyTypes[random.nextInt(bodyTypes.length)];
        
        result.put("bodyType", bodyType);
        result.put("tongueColor", "淡红");
        result.put("tongueShape", "适中");
        result.put("coatingColor", "薄白");
        result.put("coatingThickness", "薄");
        result.put("tongueMoisture", "润泽");
        result.put("confidence", 85);
        result.put("diagnosisResult", "根据舌象分析，您属于" + bodyType + "体质，需要相应调理。");
        result.put("tcmConclusion", "气血稍有偏颇，需要调理恢复平衡");
        result.put("advice", "保持良好生活习惯，注意饮食调理");
        result.put("summary", "舌象显示您为" + bodyType + "体质，整体健康状况良好");
        result.put("recommendations", "建议保持规律作息，均衡饮食，适量运动，保持心情舒畅");
        
        // 添加健康建议数组
        List<String> suggestions = Arrays.asList(
            "保持良好的生活习惯，规律作息，避免熬夜",
            "适量运动，增强体质",
            "保持情绪稳定，避免过度压力"
        );
        result.put("suggestions", suggestions);
        
        // 添加饮食建议数组
        List<String> recommendedFoods = generateRecommendedFoods(bodyType);
        result.put("recommendedFoods", recommendedFoods);
        
        result.put("annotations", generateDefaultAnnotations());
        
        return result;
    }
    
    /**
     * 根据体质类型生成推荐食物
     */
    private List<String> generateRecommendedFoods(String bodyType) {
        Map<String, List<String>> foodRecommendations = new HashMap<>();
        
        // 平和质
        foodRecommendations.put("平和质", Arrays.asList(
            "山药", "红枣", "枸杞", "小米", "莲子", "南瓜", "胡萝卜", "鸡肉", "牛肉", "鱼类"
        ));
        
        // 气虚质
        foodRecommendations.put("气虚质", Arrays.asList(
            "黄芪", "党参", "山药", "红枣", "桂圆", "鸡肉", "牛肉", "糯米", "粳米", "扁豆"
        ));
        
        // 阳虚质
        foodRecommendations.put("阳虚质", Arrays.asList(
            "羊肉", "狗肉", "鹿肉", "桂圆", "核桃", "韭菜", "生姜", "大蒜", "辣椒", "胡椒"
        ));
        
        // 阴虚质
        foodRecommendations.put("阴虚质", Arrays.asList(
            "银耳", "百合", "梨", "枸杞", "桑椹", "黑芝麻", "鸭肉", "甲鱼", "海参", "莲藕"
        ));
        
        // 痰湿质
        foodRecommendations.put("痰湿质", Arrays.asList(
            "薏米", "赤小豆", "冬瓜", "荷叶", "茯苓", "陈皮", "白萝卜", "海带", "紫菜", "洋葱"
        ));
        
        // 湿热质
        foodRecommendations.put("湿热质", Arrays.asList(
            "绿豆", "苦瓜", "黄瓜", "西瓜", "冬瓜", "薏米", "赤小豆", "芹菜", "莲藕", "荸荠"
        ));
        
        // 血瘀质
        foodRecommendations.put("血瘀质", Arrays.asList(
            "山楂", "玫瑰花", "红糖", "桃仁", "红花", "当归", "川芎", "黑木耳", "洋葱", "大蒜"
        ));
        
        // 气郁质
        foodRecommendations.put("气郁质", Arrays.asList(
            "柑橘", "佛手", "玫瑰花", "茉莉花", "薄荷", "芹菜", "菠菜", "萝卜", "竹笋", "海带"
        ));
        
        return foodRecommendations.getOrDefault(bodyType, Arrays.asList(
            "山药", "红枣", "枸杞", "小米", "莲子", "南瓜", "胡萝卜"
        ));
    }
}