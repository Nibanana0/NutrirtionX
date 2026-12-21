package org.fcy.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.fcy.domain.po.Result;
import org.fcy.domain.po.TongueDiagnosis;
import org.fcy.domain.po.TongueAnnotation;
import org.fcy.domain.po.TongueFeatures;
import org.fcy.domain.po.TongueReport;
import org.fcy.mapper.TongueDiagnosisMapper;
import org.fcy.mapper.TongueAnnotationMapper;
import org.fcy.mapper.TongueFeaturesMapper;
import org.fcy.mapper.TongueReportMapper;
import org.fcy.service.ITongueDiagnosisService;
import org.fcy.utils.AliOssUtil;
import org.fcy.utils.TongueDiagnosisAIUtil;
import org.fcy.utils.UserContext;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;
import java.util.concurrent.TimeUnit;

/**
 * <p>
 * 舌诊服务实现类
 * </p>
 *
 * @author fcy
 * @since 2025-11-25
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class TongueDiagnosisServiceImpl implements ITongueDiagnosisService {

    private final TongueDiagnosisMapper tongueDiagnosisMapper;
    private final TongueAnnotationMapper tongueAnnotationMapper;
    private final TongueFeaturesMapper tongueFeaturesMapper;
    private final TongueReportMapper tongueReportMapper;
    private final TongueDiagnosisAIUtil tongueDiagnosisAIUtil;
    private final StringRedisTemplate stringRedisTemplate;

    /**
     * 分析舌诊图片
     *
     * @param image 舌诊图片
     * @param age 年龄
     * @param gender 性别
     * @param symptoms 症状
     * @return 分析结果
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Result<Map<String, Object>> analyzeTongue(MultipartFile image, Integer age, String gender, String symptoms) {
        try {
            // 获取当前用户ID
            Long userId = UserContext.getUserId();
            
            // 1. 上传图片到OSS
            String originalFilename = image.getOriginalFilename();
            String fileName = "tongue/" + userId + "/" + System.currentTimeMillis() + 
                              "." + originalFilename.substring(originalFilename.lastIndexOf(".") + 1);
            String imageUrl = AliOssUtil.uploadFile(fileName, image.getInputStream());
            
            // 2. 创建舌诊记录
            TongueDiagnosis diagnosis = new TongueDiagnosis()
                .setUserId(userId)
                .setImageUrl(imageUrl)
                .setCreatedAt(LocalDateTime.now());
            
            // 3. 调用AI分析
            Map<String, Object> analysisResult = tongueDiagnosisAIUtil.analyzeTongueImage(image, age, gender, symptoms);
            
            // 设置诊断结果
            diagnosis.setDiagnosisResult((String) analysisResult.get("diagnosisResult"))
                    .setTcmConclusion((String) analysisResult.get("tcmConclusion"))
                    .setBodyType((String) analysisResult.get("bodyType"))
                    .setAdvice((String) analysisResult.get("advice"));
            
            // 4. 保存舌诊记录
            tongueDiagnosisMapper.insert(diagnosis);
            Long diagnosisId = diagnosis.getId();
            
            // 5. 保存舌诊特征
            TongueFeatures features = new TongueFeatures()
                .setDiagnosisId(diagnosisId)
                .setTongueColor((String) analysisResult.get("tongueColor"))
                .setTongueShape((String) analysisResult.get("tongueShape"))
                .setCoatingColor((String) analysisResult.get("coatingColor"))
                .setCoatingThickness((String) analysisResult.get("coatingThickness"))
                .setTongueMoisture((String) analysisResult.get("tongueMoisture"));
            
            tongueFeaturesMapper.insert(features);
            
            // 6. 生成标注点
            @SuppressWarnings("unchecked")
            List<Map<String, Object>> annotationsData = (List<Map<String, Object>>) analysisResult.get("annotations");
            for (Map<String, Object> annoData : annotationsData) {
                TongueAnnotation annotation = new TongueAnnotation()
                    .setDiagnosisId(diagnosisId)
                    .setPositionX(new BigDecimal((Double) annoData.get("x")))
                    .setPositionY(new BigDecimal((Double) annoData.get("y")))
                    .setRegion((String) annoData.get("region"))
                    .setDescription((String) annoData.get("description"));
                
                tongueAnnotationMapper.insert(annotation);
            }
            
            // 7. 生成报告
            TongueReport report = new TongueReport()
                .setDiagnosisId(diagnosisId)
                .setSummary((String) analysisResult.get("summary"))
                .setSymptoms(symptoms != null ? symptoms : "")
                .setRecommendations((String) analysisResult.get("recommendations"))
                .setCreatedAt(LocalDateTime.now());
            
            tongueReportMapper.insert(report);
            
            // 8. 构建返回结果
            Map<String, Object> result = new HashMap<>();
            result.put("diagnosisId", diagnosisId);
            result.putAll(analysisResult);
            
            // 9. 保存到 MySQL 后，同步诊断记录到 Redis
            syncDiagnosisRecordToRedis(userId, diagnosisId);
            
            return Result.success(result);
        } catch (Exception e) {
            log.error("舌诊分析失败: {}", e.getMessage(), e);
            return Result.error("舌诊分析失败");
        }
    }
    
    /**
     * 将诊断记录同步到 Redis 的 user_profile:{userId} 的"诊断记录"数组中
     * 只保留最新的一条诊断记录（替换旧记录）
     */
    private void syncDiagnosisRecordToRedis(Long userId, Long diagnosisId) {
        if (userId == null || diagnosisId == null) {
            return;
        }
        
        String key = "user_profile:" + userId;
        
        try {
            // 1. 从 MySQL 读取诊断记录
            TongueDiagnosis diagnosis = tongueDiagnosisMapper.selectById(diagnosisId);
            if (diagnosis == null) {
                log.warn("未找到诊断记录，diagnosisId={}", diagnosisId);
                return;
            }
            
            // 提取需要的数据
            String tcmConclusion = diagnosis.getTcmConclusion(); // 中医诊断
            String bodyType = diagnosis.getBodyType(); // 体质类型
            
            if (tcmConclusion == null || bodyType == null) {
                log.warn("诊断记录数据不完整，diagnosisId={}", diagnosisId);
                return;
            }
            
            // 2. 构建新的诊断记录对象（只保留最新的一条）
            Map<String, Object> newDiagnosisRecord = new HashMap<>();
            newDiagnosisRecord.put("中医诊断", tcmConclusion);
            newDiagnosisRecord.put("体质 类型", bodyType);
            List<Map<String, Object>> diagnosisRecords = new ArrayList<>();
            diagnosisRecords.add(newDiagnosisRecord);
            
            // 3. 读取 Redis 中的旧数据（保留健康信息和对话记录）
            ObjectMapper mapper = new ObjectMapper();
            Map<String, Object> root = new HashMap<>();
            
            String oldJson = stringRedisTemplate.opsForValue().get(key);
            if (oldJson != null && !oldJson.isEmpty()) {
                try {
                    JsonNode oldRoot = mapper.readTree(oldJson);
                    
                    // 保留健康信息
                    if (oldRoot.has("健康信息") && oldRoot.get("健康信息").isObject()) {
                        Map<String, Object> healthInfo = new HashMap<>();
                        JsonNode healthNode = oldRoot.get("健康信息");
                        if (healthNode.has("性别")) healthInfo.put("性别", healthNode.get("性别").asText());
                        if (healthNode.has("年龄")) healthInfo.put("年龄", healthNode.get("年龄").asInt());
                        if (healthNode.has("身高")) healthInfo.put("身高", healthNode.get("身高").asText());
                        if (healthNode.has("体重")) healthInfo.put("体重", healthNode.get("体重").asText());
                        if (healthNode.has("症状")) healthInfo.put("症状", healthNode.get("症状").asText());
                        if (healthNode.has("慢性病")) healthInfo.put("慢性病", healthNode.get("慢性病").asText());
                        if (healthNode.has("用药情况")) healthInfo.put("用药情况", healthNode.get("用药情况").asText());
                        if (healthNode.has("过敏食材")) healthInfo.put("过敏食材", healthNode.get("过敏食材").asText());
                        root.put("健康信息", healthInfo);
                    }
                    
                    // 保留对话记录
                    if (oldRoot.has("对话记录") && oldRoot.get("对话记录").isArray()) {
                        List<String> chatRecords = new ArrayList<>();
                        for (JsonNode node : oldRoot.get("对话记录")) {
                            if (node.isTextual()) {
                                chatRecords.add(node.asText());
                            }
                        }
                        root.put("对话记录", chatRecords);
                    } else {
                        root.put("对话记录", new ArrayList<>());
                    }
                } catch (Exception e) {
                    log.warn("读取旧 Redis 数据失败，将使用空数据，key={}", key, e);
                    root.put("健康信息", new HashMap<>());
                    root.put("对话记录", new ArrayList<>());
                }
            } else {
                // 如果没有旧数据，初始化
                root.put("健康信息", new HashMap<>());
                root.put("对话记录", new ArrayList<>());
            }
            
            // 4. 替换诊断记录（只保留最新的一条）
            root.put("诊断记录", diagnosisRecords);
            
            // 5. 写入 Redis
            String json = mapper.writeValueAsString(root);
            stringRedisTemplate.opsForValue().set(key, json);
            log.info("同步诊断记录到 Redis（只保留最新一条），userId={}, diagnosisId={}, 中医诊断={}, 体质类型={}", 
                    userId, diagnosisId, tcmConclusion, bodyType);
            
        } catch (Exception e) {
            log.error("同步诊断记录到 Redis 失败，userId={}, diagnosisId={}", userId, diagnosisId, e);
        }
    }

    /**
     * 获取舌诊标注数据
     *
     * @param diagnosisId 舌诊记录ID
     * @return 标注数据
     */
    @Override
    public Result<Map<String, Object>> getTongueAnnotations(Long diagnosisId) {
        try {
            // 查询标注数据
            List<TongueAnnotation> annotations = tongueAnnotationMapper.selectList(
                new LambdaQueryWrapper<TongueAnnotation>()
                    .eq(TongueAnnotation::getDiagnosisId, diagnosisId)
            );
            
            // 查询舌诊记录和特征
            TongueDiagnosis diagnosis = tongueDiagnosisMapper.selectById(diagnosisId);
            TongueFeatures features = tongueFeaturesMapper.selectOne(
                new LambdaQueryWrapper<TongueFeatures>()
                    .eq(TongueFeatures::getDiagnosisId, diagnosisId)
            );
            
            // 构建返回数据
            Map<String, Object> result = new HashMap<>();
            List<Map<String, Object>> annotationList = new ArrayList<>();
            
            for (TongueAnnotation annotation : annotations) {
                Map<String, Object> annoMap = new HashMap<>();
                annoMap.put("id", "annotation-" + annotation.getId());
                annoMap.put("x", annotation.getPositionX());
                annoMap.put("y", annotation.getPositionY());
                annoMap.put("title", annotation.getRegion());
                annoMap.put("description", annotation.getDescription());
                annotationList.add(annoMap);
            }
            
            result.put("annotations", annotationList);
            result.put("imageUrl", diagnosis.getImageUrl());
            result.put("bodyType", diagnosis.getBodyType());
            result.put("tongueColor", features.getTongueColor());
            result.put("tongueShape", features.getTongueShape());
            result.put("coatingColor", features.getCoatingColor());
            result.put("coatingThickness", features.getCoatingThickness());
            result.put("tongueMoisture", features.getTongueMoisture());
            
            return Result.success(result);
        } catch (Exception e) {
            log.error("获取舌诊标注失败: {}", e.getMessage(), e);
            return Result.error("获取舌诊标注失败");
        }
    }

    /**
     * 获取用户舌诊历史记录
     *
     * @param userId 用户ID
     * @return 舌诊历史记录
     */
    @Override
    public Result<List<TongueDiagnosis>> getTongueDiagnosisHistory(Long userId) {
        try {
            List<TongueDiagnosis> history = tongueDiagnosisMapper.selectList(
                new LambdaQueryWrapper<TongueDiagnosis>()
                    .eq(TongueDiagnosis::getUserId, userId)
                    .orderByDesc(TongueDiagnosis::getCreatedAt)
            );
            
            return Result.success(history);
        } catch (Exception e) {
            log.error("获取舌诊历史记录失败: {}", e.getMessage(), e);
            return Result.error("获取舌诊历史记录失败");
        }
    }

    /**
     * 保存舌诊结果
     *
     * @param result 舌诊结果
     * @return 保存结果
     */
    @Override
    public Result<String> saveTongueDiagnosisResult(Map<String, Object> result) {
        try {
            // 这里可以实现保存到历史记录或导出报告的功能
            // 由于分析时已经保存到数据库，这里可以返回成功信息
            return Result.success("舌诊结果已保存");
        } catch (Exception e) {
            log.error("保存舌诊结果失败: {}", e.getMessage(), e);
            return Result.error("保存舌诊结果失败");
        }
    }

    /**
     * 获取舌诊知识库
     *
     * @return 舌诊知识
     */
    @Override
    public Result<Map<String, Object>> getTongueDiagnosisKnowledge() {
        try {
            Map<String, Object> knowledge = new HashMap<>();
            
            // 中医舌诊原理
            knowledge.put("principle", "舌诊是中医望诊的重要组成部分，通过观察舌质和舌苔的变化，可以了解人体脏腑气血的盛衰和病邪的性质。");
            
            // 常见舌象
            Map<String, String> commonTongueAppearances = new HashMap<>();
            commonTongueAppearances.put("淡红舌薄白苔", "正常健康状态");
            commonTongueAppearances.put("舌红少苔", "阴虚内热");
            commonTongueAppearances.put("舌淡苔白", "气血两虚");
            commonTongueAppearances.put("舌红苔黄", "湿热内蕴");
            knowledge.put("commonAppearances", commonTongueAppearances);
            
            // 舌诊最佳时间
            knowledge.put("bestTime", "早晨起床后未进食、未刷牙时是观察舌象的最佳时间，此时舌象最为真实。");
            
            return Result.success(knowledge);
        } catch (Exception e) {
            log.error("获取舌诊知识库失败: {}", e.getMessage(), e);
            return Result.error("获取舌诊知识库失败");
        }
    }

    /**
     * 获取舌诊报告详情
     *
     * @param reportId 报告ID
     * @return 报告详情
     */
    @Override
    public Result<Map<String, Object>> getTongueDiagnosisReport(Long reportId) {
        try {
            // 查询报告
            TongueReport report = tongueReportMapper.selectById(reportId);
            if (report == null) {
                return Result.error("报告不存在");
            }
            
            // 查询舌诊记录
            TongueDiagnosis diagnosis = tongueDiagnosisMapper.selectById(report.getDiagnosisId());
            
            // 查询特征
            TongueFeatures features = tongueFeaturesMapper.selectOne(
                new LambdaQueryWrapper<TongueFeatures>()
                    .eq(TongueFeatures::getDiagnosisId, report.getDiagnosisId())
            );
            
            // 构建返回数据
            Map<String, Object> result = new HashMap<>();
            result.put("reportId", reportId);
            result.put("summary", report.getSummary());
            result.put("symptoms", report.getSymptoms());
            result.put("recommendations", report.getRecommendations());
            result.put("createdAt", report.getCreatedAt());
            
            if (diagnosis != null) {
                result.put("diagnosisResult", diagnosis.getDiagnosisResult());
                result.put("tcmConclusion", diagnosis.getTcmConclusion());
                result.put("bodyType", diagnosis.getBodyType());
                result.put("advice", diagnosis.getAdvice());
            }
            
            if (features != null) {
                Map<String, String> featuresMap = new HashMap<>();
                featuresMap.put("tongueColor", features.getTongueColor());
                featuresMap.put("tongueShape", features.getTongueShape());
                featuresMap.put("coatingColor", features.getCoatingColor());
                featuresMap.put("coatingThickness", features.getCoatingThickness());
                featuresMap.put("tongueMoisture", features.getTongueMoisture());
                result.put("features", featuresMap);
            }
            
            return Result.success(result);
        } catch (Exception e) {
            log.error("获取舌诊报告详情失败: {}", e.getMessage(), e);
            return Result.error("获取舌诊报告详情失败");
        }
    }

    /**
     * 模拟AI分析舌诊图片
     * 在实际应用中，这里应该调用真正的AI服务
     */
    private Map<String, Object> analyzeByAI(MultipartFile image, Integer age, String gender, String symptoms) {
        // 这里是模拟的AI分析结果
        // 实际应用中应该调用真正的AI服务
        
        Map<String, Object> result = new HashMap<>();
        
        // 模拟随机生成体质类型
        String[] bodyTypes = {"平和质", "气虚质", "阳虚质", "阴虚质", "痰湿质", "湿热质", "血瘀质", "气郁质"};
        Random random = new Random();
        String bodyType = bodyTypes[random.nextInt(bodyTypes.length)];
        
        // 根据体质类型生成对应的舌象特征
        Map<String, String> tongueFeaturesByBodyType = getTongueFeaturesByBodyType(bodyType);
        
        result.put("bodyType", bodyType);
        result.put("tongueColor", tongueFeaturesByBodyType.get("tongueColor"));
        result.put("tongueShape", tongueFeaturesByBodyType.get("tongueShape"));
        result.put("coatingColor", tongueFeaturesByBodyType.get("coatingColor"));
        result.put("coatingThickness", tongueFeaturesByBodyType.get("coatingThickness"));
        result.put("tongueMoisture", tongueFeaturesByBodyType.get("tongueMoisture"));
        
        result.put("confidence", 85 + random.nextInt(15)); // 85-99%的置信度
        result.put("diagnosisResult", generateDiagnosisResult(bodyType, symptoms));
        result.put("tcmConclusion", generateTCMConclusion(bodyType));
        result.put("advice", generateAdvice(bodyType));
        result.put("summary", generateSummary(bodyType, symptoms));
        result.put("recommendations", generateRecommendations(bodyType));
        
        // 生成标注点
        result.put("annotations", generateAnnotations(bodyType));
        
        return result;
    }
    
    /**
     * 根据体质类型获取舌象特征
     */
    private Map<String, String> getTongueFeaturesByBodyType(String bodyType) {
        Map<String, String> features = new HashMap<>();
        
        switch (bodyType) {
            case "平和质":
                features.put("tongueColor", "淡红");
                features.put("tongueShape", "适中");
                features.put("coatingColor", "薄白");
                features.put("coatingThickness", "薄");
                features.put("tongueMoisture", "润泽");
                break;
            case "气虚质":
                features.put("tongueColor", "淡白");
                features.put("tongueShape", "胖大");
                features.put("coatingColor", "白");
                features.put("coatingThickness", "薄");
                features.put("tongueMoisture", "湿润");
                break;
            case "阳虚质":
                features.put("tongueColor", "淡白");
                features.put("tongueShape", "胖大有齿痕");
                features.put("coatingColor", "白");
                features.put("coatingThickness", "滑");
                features.put("tongueMoisture", "湿润多津");
                break;
            case "阴虚质":
                features.put("tongueColor", "红");
                features.put("tongueShape", "瘦薄");
                features.put("coatingColor", "少苔");
                features.put("coatingThickness", "薄");
                features.put("tongueMoisture", "干燥");
                break;
            case "痰湿质":
                features.put("tongueColor", "淡红");
                features.put("tongueShape", "胖大");
                features.put("coatingColor", "白腻");
                features.put("coatingThickness", "厚腻");
                features.put("tongueMoisture", "滑腻");
                break;
            case "湿热质":
                features.put("tongueColor", "红");
                features.put("tongueShape", "红绛");
                features.put("coatingColor", "黄腻");
                features.put("coatingThickness", "厚腻");
                features.put("tongueMoisture", "油腻");
                break;
            case "血瘀质":
                features.put("tongueColor", "紫暗");
                features.put("tongueShape", "有瘀点");
                features.put("coatingColor", "薄白");
                features.put("coatingThickness", "薄");
                features.put("tongueMoisture", "干燥");
                break;
            case "气郁质":
                features.put("tongueColor", "淡红");
                features.put("tongueShape", "尖红");
                features.put("coatingColor", "薄白");
                features.put("coatingThickness", "薄");
                features.put("tongueMoisture", "略干");
                break;
            default:
                features.put("tongueColor", "淡红");
                features.put("tongueShape", "适中");
                features.put("coatingColor", "薄白");
                features.put("coatingThickness", "薄");
                features.put("tongueMoisture", "润泽");
        }
        
        return features;
    }
    
    /**
     * 生成诊断结果
     */
    private String generateDiagnosisResult(String bodyType, String symptoms) {
        String baseDiagnosis = "根据舌象分析，您属于" + bodyType + "体质。";
        
        if (symptoms != null && !symptoms.isEmpty()) {
            return baseDiagnosis + "结合您提到的症状" + symptoms + "，需要相应调理。";
        }
        
        return baseDiagnosis;
    }
    
    /**
     * 生成中医结论
     */
    private String generateTCMConclusion(String bodyType) {
        switch (bodyType) {
            case "平和质":
                return "气血调和，脏腑功能协调，身体健康状态良好";
            case "气虚质":
                return "元气不足，气化功能减弱，易出现疲劳乏力等症状";
            case "阳虚质":
                return "阳气不足，温煦功能减弱，易出现畏寒肢冷等症状";
            case "阴虚质":
                return "阴液亏虚，滋润功能不足，易出现口干舌燥等症状";
            case "痰湿质":
                return "水湿内停，痰浊凝聚，易出现身体沉重等症状";
            case "湿热质":
                return "湿邪热邪内蕴，易出现口苦口黏等症状";
            case "血瘀质":
                return "血行不畅，瘀血内阻，易出现疼痛固定等症状";
            case "气郁质":
                return "气机郁滞，情志不畅，易出现情绪抑郁等症状";
            default:
                return "体质偏颇，需要调理恢复平衡";
        }
    }
    
    /**
     * 根据体质类型获取建议
     */
    private String generateAdvice(String bodyType) {
        switch (bodyType) {
            case "平和质":
                return "保持现有生活习惯，适量运动，均衡饮食";
            case "气虚质":
                return "宜补气养气，多吃山药、红枣、黄芪等补气食物，避免过度劳累";
            case "阳虚质":
                return "宜温补阳气，多吃生姜、羊肉、桂圆等温热食物，注意保暖";
            case "阴虚质":
                return "宜滋阴润燥，多吃银耳、百合、梨等滋阴食物，避免熬夜";
            case "痰湿质":
                return "宜健脾祛湿，多吃薏米、赤小豆、冬瓜等祛湿食物，避免油腻";
            case "湿热质":
                return "宜清热利湿，多吃绿豆、苦瓜、黄瓜等清热食物，避免辛辣";
            case "血瘀质":
                return "宜活血化瘀，多吃山楂、玫瑰花、红糖等活血食物，适量运动";
            case "气郁质":
                return "宜疏肝解郁，多吃柑橘、芹菜、菠菜等疏肝食物，保持心情舒畅";
            default:
                return "根据体质特点，采取相应调理措施";
        }
    }
    
    /**
     * 生成总结
     */
    private String generateSummary(String bodyType, String symptoms) {
        String summary = "舌象显示您为" + bodyType + "体质，";
        
        switch (bodyType) {
            case "平和质":
                summary += "整体健康状况良好，各脏腑功能协调。";
                break;
            case "气虚质":
                summary += "主要表现为元气不足，易疲劳，抵抗力较差。";
                break;
            case "阳虚质":
                summary += "主要表现为阳气不足，怕冷，消化功能较弱。";
                break;
            case "阴虚质":
                summary += "主要表现为阴液不足，内热偏盛，口干舌燥。";
                break;
            case "痰湿质":
                summary += "主要表现为水湿内停，体型偏胖，易疲劳。";
                break;
            case "湿热质":
                summary += "主要表现为湿邪热邪内蕴，易长痘，口苦。";
                break;
            case "血瘀质":
                summary += "主要表现为血液循环不畅，易出现疼痛，面色暗沉。";
                break;
            case "气郁质":
                summary += "主要表现为气机郁滞，情绪不稳定，易烦躁。";
                break;
        }
        
        if (symptoms != null && !symptoms.isEmpty()) {
            summary += "结合您提到的症状，建议进行针对性调理。";
        }
        
        return summary;
    }
    
    /**
     * 生成调理建议
     */
    private String generateRecommendations(String bodyType) {
        StringBuilder recommendations = new StringBuilder();
        
        switch (bodyType) {
            case "平和质":
                recommendations.append("1. 保持规律作息，不熬夜不贪睡\n");
                recommendations.append("2. 坚持适度运动，如散步、太极拳等\n");
                recommendations.append("3. 饮食均衡，不偏食不暴饮暴食\n");
                recommendations.append("4. 保持良好心态，避免情绪波动过大");
                break;
            case "气虚质":
                recommendations.append("1. 规律作息，避免过度劳累\n");
                recommendations.append("2. 适当进行有氧运动，如慢跑、瑜伽\n");
                recommendations.append("3. 多吃补气食物，如山药、红枣、黄芪等\n");
                recommendations.append("4. 避免大汗淋漓的剧烈运动");
                break;
            case "阳虚质":
                recommendations.append("1. 注意保暖，尤其是腰腹和脚部\n");
                recommendations.append("2. 适当进行温和运动，促进气血运行\n");
                recommendations.append("3. 多吃温热食物，如生姜、羊肉、桂圆等\n");
                recommendations.append("4. 避免生冷食物和冷饮");
                break;
            case "阴虚质":
                recommendations.append("1. 避免熬夜，保证充足睡眠\n");
                recommendations.append("2. 适当进行舒缓运动，如太极拳、瑜伽\n");
                recommendations.append("3. 多吃滋阴食物，如银耳、百合、梨等\n");
                recommendations.append("4. 避免辛辣刺激性食物");
                break;
            case "痰湿质":
                recommendations.append("1. 坚持规律运动，促进水湿代谢\n");
                recommendations.append("2. 饮食清淡，避免油腻甜食\n");
                recommendations.append("3. 多吃祛湿食物，如薏米、赤小豆、冬瓜等\n");
                recommendations.append("4. 保持居住环境干燥通风");
                break;
            case "湿热质":
                recommendations.append("1. 加强体育锻炼，促进排汗排毒\n");
                recommendations.append("2. 饮食清淡，多吃清热利湿食物\n");
                recommendations.append("3. 多吃绿豆、苦瓜、黄瓜等清热食物\n");
                recommendations.append("4. 避免辛辣油腻食物和酒精");
                break;
            case "血瘀质":
                recommendations.append("1. 坚持有氧运动，促进血液循环\n");
                recommendations.append("2. 适当进行活血化瘀的食物调理\n");
                recommendations.append("3. 多吃山楂、玫瑰花、红糖等活血食物\n");
                recommendations.append("4. 避免久坐不动，定期活动身体");
                break;
            case "气郁质":
                recommendations.append("1. 保持心情舒畅，学会情绪管理\n");
                recommendations.append("2. 多参加户外活动，接触大自然\n");
                recommendations.append("3. 多吃疏肝解郁食物，如柑橘、芹菜、菠菜等\n");
                recommendations.append("4. 培养兴趣爱好，释放压力");
                break;
        }
        
        return recommendations.toString();
    }
    
    /**
     * 生成标注点
     */
    private List<Map<String, Object>> generateAnnotations(String bodyType) {
        List<Map<String, Object>> annotations = new ArrayList<>();
        
        // 根据体质类型生成不同的标注点
        Map<String, String> tongueFeatures = getTongueFeaturesByBodyType(bodyType);
        
        // 舌色标注
        Map<String, Object> colorAnnotation = new HashMap<>();
        colorAnnotation.put("x", 0.5);
        colorAnnotation.put("y", 0.5);
        colorAnnotation.put("region", "舌色");
        colorAnnotation.put("description", getTongueColorDescription(tongueFeatures.get("tongueColor")));
        annotations.add(colorAnnotation);
        
        // 舌苔标注
        Map<String, Object> coatingAnnotation = new HashMap<>();
        coatingAnnotation.put("x", 0.5);
        coatingAnnotation.put("y", 0.65);
        coatingAnnotation.put("region", "舌苔");
        coatingAnnotation.put("description", getCoatingDescription(tongueFeatures.get("coatingColor"), tongueFeatures.get("coatingThickness")));
        annotations.add(coatingAnnotation);
        
        // 舌形标注
        Map<String, Object> shapeAnnotation = new HashMap<>();
        shapeAnnotation.put("x", 0.35);
        shapeAnnotation.put("y", 0.4);
        shapeAnnotation.put("region", "舌形");
        shapeAnnotation.put("description", getTongueShapeDescription(tongueFeatures.get("tongueShape")));
        annotations.add(shapeAnnotation);
        
        // 舌质标注
        Map<String, Object> textureAnnotation = new HashMap<>();
        textureAnnotation.put("x", 0.5);
        textureAnnotation.put("y", 0.3);
        textureAnnotation.put("region", "舌质");
        textureAnnotation.put("description", getTongueTextureDescription(tongueFeatures.get("tongueMoisture")));
        annotations.add(textureAnnotation);
        
        // 舌尖标注
        Map<String, Object> tipAnnotation = new HashMap<>();
        tipAnnotation.put("x", 0.5);
        tipAnnotation.put("y", 0.85);
        tipAnnotation.put("region", "舌尖");
        tipAnnotation.put("description", "反映心肺功能，舌尖异常多与心火、肺热有关");
        annotations.add(tipAnnotation);
        
        // 舌中标注
        Map<String, Object> centerAnnotation = new HashMap<>();
        centerAnnotation.put("x", 0.5);
        centerAnnotation.put("y", 0.5);
        centerAnnotation.put("region", "舌中");
        centerAnnotation.put("description", "反映脾胃功能，舌中异常多与脾胃失调有关");
        annotations.add(centerAnnotation);
        
        // 舌根标注
        Map<String, Object> rootAnnotation = new HashMap<>();
        rootAnnotation.put("x", 0.5);
        rootAnnotation.put("y", 0.15);
        rootAnnotation.put("region", "舌根");
        rootAnnotation.put("description", "反映肾的功能，舌根异常多与肾虚有关");
        annotations.add(rootAnnotation);
        
        return annotations;
    }
    
    /**
     * 获取舌色描述
     */
    private String getTongueColorDescription(String tongueColor) {
        switch (tongueColor) {
            case "淡红":
                return "淡红色为正常舌色，表示气血调和，身体健康";
            case "淡白":
                return "舌色淡白表示气血两虚，多见于气虚体质或贫血";
            case "红":
                return "舌色红表示有热证，多见于阴虚或实热体质";
            case "绛红":
                return "舌色绛红表示热盛，多见于热极伤阴";
            case "紫暗":
                return "舌色紫暗表示血瘀，多见于血液循环不畅";
            default:
                return "舌色异常，需结合其他症状综合判断";
        }
    }
    
    /**
     * 获取舌苔描述
     */
    private String getCoatingDescription(String coatingColor, String coatingThickness) {
        String description = "";
        
        if ("薄白".equals(coatingColor)) {
            description = "薄白苔为正常舌苔，表示胃气调和";
        } else if ("白".equals(coatingColor)) {
            if ("薄".equals(coatingThickness)) {
                description = "薄白苔为正常舌苔，表示胃气调和";
            } else {
                description = "白厚苔表示寒湿或痰湿内盛";
            }
        } else if ("黄".equals(coatingColor)) {
            description = "黄苔表示有热证，多见于内热体质";
        } else if ("白腻".equals(coatingColor)) {
            description = "白腻苔表示湿浊内停，多见于痰湿体质";
        } else if ("黄腻".equals(coatingColor)) {
            description = "黄腻苔表示湿热内蕴，多见于湿热体质";
        } else if ("少苔".equals(coatingColor)) {
            description = "少苔或无苔表示阴液不足，多见于阴虚体质";
        }
        
        return description;
    }
    
    /**
     * 获取舌形描述
     */
    private String getTongueShapeDescription(String tongueShape) {
        switch (tongueShape) {
            case "适中":
                return "舌体大小适中，形态自然，为正常舌形";
            case "胖大":
                return "舌体胖大多见于气虚或阳虚体质，表示水湿内停";
            case "胖大有齿痕":
                return "舌体胖大有齿痕多见于脾虚湿盛体质";
            case "瘦薄":
                return "舌体瘦薄多见于气血两虚或阴虚体质";
            case "尖红":
                return "舌尖红多见于心火旺盛或气郁体质";
            case "有瘀点":
                return "舌面有瘀点多见于血瘀体质，表示血液循环不畅";
            default:
                return "舌形异常，需结合其他症状综合判断";
        }
    }
    
    /**
     * 获取舌质描述
     */
    private String getTongueTextureDescription(String tongueMoisture) {
        switch (tongueMoisture) {
            case "润泽":
                return "舌质润泽为正常状态，表示津液充足";
            case "湿润":
                return "舌质湿润多见于水湿内盛体质";
            case "湿润多津":
                return "舌质湿润多津多见于阳虚水湿体质";
            case "干燥":
                return "舌质干燥多见于阴虚体质或津液不足";
            case "滑腻":
                return "舌质滑腻多见于痰湿体质";
            case "油腻":
                return "舌质油腻多见于湿热体质";
            case "略干":
                return "舌质略干多见于气郁体质或轻度阴虚";
            default:
                return "舌质异常，需结合其他症状综合判断";
        }
    }

    /**
     * 生成分享码
     *
     * @param diagnosisId 诊断ID
     * @return 分享码信息
     */
    @Override
    public Result<Map<String, Object>> generateShareCode(Long diagnosisId) {
        try {
            // 验证诊断记录是否存在
            TongueDiagnosis diagnosis = tongueDiagnosisMapper.selectById(diagnosisId);
            if (diagnosis == null) {
                return Result.error("诊断记录不存在");
            }

            // 生成分享码（使用 UUID）
            String shareCode = UUID.randomUUID().toString().replace("-", "").substring(0, 16);

            // 将诊断ID存储到Redis，有效期7天
            String shareKey = "tongue_share:" + shareCode;
            stringRedisTemplate.opsForValue().set(shareKey, diagnosisId.toString(), 7, TimeUnit.DAYS);

            // 构建返回数据
            Map<String, Object> result = new HashMap<>();
            result.put("shareCode", shareCode);
            result.put("expireDays", 7);
            result.put("expireAt", LocalDateTime.now().plusDays(7).toString());

            log.info("生成分享码成功，diagnosisId={}, shareCode={}", diagnosisId, shareCode);
            return Result.success(result);
        } catch (Exception e) {
            log.error("生成分享码失败: {}", e.getMessage(), e);
            return Result.error("生成分享码失败");
        }
    }

    /**
     * 获取分享结果
     *
     * @param shareCode 分享码
     * @return 分享结果
     */
    @Override
    public Result<Map<String, Object>> getShareResult(String shareCode) {
        try {
            // 从Redis获取诊断ID
            String shareKey = "tongue_share:" + shareCode;
            String diagnosisIdStr = stringRedisTemplate.opsForValue().get(shareKey);

            if (diagnosisIdStr == null || diagnosisIdStr.isEmpty()) {
                return Result.error("分享链接已过期或不存在");
            }

            Long diagnosisId = Long.parseLong(diagnosisIdStr);

            // 查询诊断记录
            TongueDiagnosis diagnosis = tongueDiagnosisMapper.selectById(diagnosisId);
            if (diagnosis == null) {
                return Result.error("诊断记录不存在");
            }

            // 查询特征
            TongueFeatures features = tongueFeaturesMapper.selectOne(
                new LambdaQueryWrapper<TongueFeatures>()
                    .eq(TongueFeatures::getDiagnosisId, diagnosisId)
            );

            // 查询标注
            List<TongueAnnotation> annotations = tongueAnnotationMapper.selectList(
                new LambdaQueryWrapper<TongueAnnotation>()
                    .eq(TongueAnnotation::getDiagnosisId, diagnosisId)
            );

            // 查询报告
            TongueReport report = tongueReportMapper.selectOne(
                new LambdaQueryWrapper<TongueReport>()
                    .eq(TongueReport::getDiagnosisId, diagnosisId)
            );

            // 构建返回数据（不包含敏感信息）
            Map<String, Object> result = new HashMap<>();
            result.put("diagnosisId", diagnosisId);
            result.put("imageUrl", diagnosis.getImageUrl());
            result.put("bodyType", diagnosis.getBodyType());
            result.put("diagnosisResult", diagnosis.getDiagnosisResult());
            result.put("tcmConclusion", diagnosis.getTcmConclusion());
            result.put("advice", diagnosis.getAdvice());
            result.put("createdAt", diagnosis.getCreatedAt());

            if (features != null) {
                Map<String, String> featuresMap = new HashMap<>();
                featuresMap.put("tongueColor", features.getTongueColor());
                featuresMap.put("tongueShape", features.getTongueShape());
                featuresMap.put("coatingColor", features.getCoatingColor());
                featuresMap.put("coatingThickness", features.getCoatingThickness());
                featuresMap.put("tongueMoisture", features.getTongueMoisture());
                result.put("features", featuresMap);
            }

            if (report != null) {
                result.put("summary", report.getSummary());
                result.put("recommendations", report.getRecommendations());
            }

            // 构建标注列表
            List<Map<String, Object>> annotationList = new ArrayList<>();
            for (TongueAnnotation annotation : annotations) {
                Map<String, Object> annoMap = new HashMap<>();
                annoMap.put("x", annotation.getPositionX().doubleValue());
                annoMap.put("y", annotation.getPositionY().doubleValue());
                annoMap.put("region", annotation.getRegion());
                annoMap.put("description", annotation.getDescription());
                annotationList.add(annoMap);
            }
            result.put("annotations", annotationList);

            log.info("获取分享结果成功，shareCode={}, diagnosisId={}", shareCode, diagnosisId);
            return Result.success(result);
        } catch (Exception e) {
            log.error("获取分享结果失败: {}", e.getMessage(), e);
            return Result.error("获取分享结果失败");
        }
    }
}