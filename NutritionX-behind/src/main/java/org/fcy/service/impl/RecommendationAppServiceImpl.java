package org.fcy.service.impl;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.fcy.domain.po.Food;
import org.fcy.domain.po.RecommendationEntry;
import org.fcy.domain.po.Result;
import org.fcy.domain.po.UserHealthInfo;
import org.fcy.domain.vo.RecommendationResultVO;
import org.fcy.mapper.FoodMapper;
import org.fcy.mapper.RecommendationEntryMapper;
import org.fcy.service.ChatService;
import org.fcy.service.IRecommendationAppService;
import org.fcy.utils.UserContext;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class RecommendationAppServiceImpl implements IRecommendationAppService {

    private final ChatService chatService;
    private final RecommendationEntryMapper recommendationEntryMapper;
    private final FoodMapper foodMapper;
    private final StringRedisTemplate stringRedisTemplate;

    @Override
    public Result<List<String>> generate(UserHealthInfo healthInfo) {
        // 优先从上下文获取当前登录用户ID，确保使用正确的用户ID
        Long userId = UserContext.getUserId();
        if (userId == null) {
            // 如果上下文没有，再尝试从传入对象获取（兼容性处理）
            userId = healthInfo != null ? healthInfo.getUserId() : null;
            if (userId == null) {
                return Result.error("USER_ID_REQUIRED");
            }
        }
        
        log.info("生成食材推荐，用户ID: {}", userId);
        
        Map<String, Object> redisData = loadUserProfileFromRedis(userId);
        if (redisData == null || !redisData.containsKey("健康信息")) {
            log.warn("Redis 中未找到用户档案数据，userId={}, key=user_profile:{}", userId, userId);
            return Result.error("REDIS_DATA_NOT_FOUND");
        }
        
        // 构建 memoryId（基于 Redis 中的健康信息）
        String memoryId = buildMemoryIdFromRedis(redisData, userId);
        // 构建 prompt（整合健康信息、诊断记录、对话记录）
        String prompt = buildPromptFromRedis(redisData);
        
        String content = chatService.chat(memoryId, prompt)
                .collectList().blockOptional().orElse(Collections.emptyList())
                .stream().collect(Collectors.joining());
        try {
            ObjectMapper mapper = new ObjectMapper();
            JsonNode root = mapper.readTree(content);
            JsonNode foods = root.get("foods");
            if (foods == null || !foods.isArray()) {
                return Result.error("MODEL_OUTPUT_NOT_JSON_ARRAY");
            }
            List<String> names = new ArrayList<>();
            for (JsonNode n : foods) {
                if (n.isTextual()) names.add(n.asText());
            }
            if (names.isEmpty()) {
                return Result.error("EMPTY_FOODS");
            }

            List<String> avoids = new ArrayList<>();
            JsonNode avoidFoods = root.get("avoidFoods");
            if (avoidFoods != null && avoidFoods.isArray()) {
                for (JsonNode n : avoidFoods) {
                    if (n.isTextual()) avoids.add(n.asText());
                }
            }

            // 1) 白名单：仅允许出现在食材库（foods表）的名称
            java.util.Set<String> whitelist = loadFoodNameWhitelist();
            names = names.stream().filter(n -> whitelist.contains(n)).distinct().collect(Collectors.toList());
            avoids = avoids.stream().filter(n -> whitelist.contains(n)).distinct().collect(Collectors.toList());

            // 2) 去重：推荐与避免不得交叉
            java.util.Set<String> avoidSet = new java.util.HashSet<>(avoids);
            names = names.stream().filter(n -> !avoidSet.contains(n)).collect(Collectors.toList());

            // 3) 兜底补齐：不足3个时，从库中补齐（避免与对方列表冲突）
            names = backfillNames(names, 3, new java.util.HashSet<>(names), avoidSet);
            avoids = backfillNames(avoids, 3, new java.util.HashSet<>(avoids), new java.util.HashSet<>(names));
            // 4) 落库（映射 foodId）
            LocalDate today = LocalDate.now();
            // 从 Redis 数据中提取健康信息用于构建 reason
            @SuppressWarnings("unchecked")
            Map<String, Object> healthInfoMap = (Map<String, Object>) redisData.get("健康信息");
            
            for (int i = 0; i < Math.min(3, names.size()); i++) {
                String fname = names.get(i);
                Food f = foodMapper.selectOne(new com.baomidou.mybatisplus.core.conditions.query.QueryWrapper<Food>().eq("name", fname).last("limit 1"));
                RecommendationEntry e = new RecommendationEntry();
                e.setUserId(userId);
                e.setFoodName(fname);
                e.setItemType("recommend");
                e.setReason(buildReasonFromRedis(f, fname, "recommend", healthInfoMap));
                e.setFoodId(f != null ? f.getId() : null);
                e.setRecommendationDate(today);
                recommendationEntryMapper.insert(e);
            }

            for (int i = 0; i < Math.min(3, avoids.size()); i++) {
                String fname = avoids.get(i);
                Food f = foodMapper.selectOne(new com.baomidou.mybatisplus.core.conditions.query.QueryWrapper<Food>().eq("name", fname).last("limit 1"));
                RecommendationEntry e = new RecommendationEntry();
                e.setUserId(userId);
                e.setFoodName(fname);
                e.setItemType("avoid");
                e.setReason(buildReasonFromRedis(f, fname, "avoid", healthInfoMap));
                e.setFoodId(f != null ? f.getId() : null);
                e.setRecommendationDate(today);
                recommendationEntryMapper.insert(e);
            }

            return Result.success(names);
        } catch (Exception e) {
            return Result.error("MODEL_OUTPUT_PARSE_ERROR");
        }
    }

    @Override
    public Result<RecommendationResultVO> latest(Long userId, String dateStr) {
        if (userId == null) return Result.error("USER_ID_REQUIRED");
        LocalDate date = (dateStr == null || dateStr.isEmpty()) ? LocalDate.now() : LocalDate.parse(dateStr);

        List<RecommendationEntry> all = recommendationEntryMapper.selectList(
                new com.baomidou.mybatisplus.core.conditions.query.QueryWrapper<RecommendationEntry>()
                        .eq("user_id", userId)
                        .eq("recommendation_date", date)
        );
        if (all.isEmpty()) {
            RecommendationEntry latestOne = recommendationEntryMapper.selectOne(
                    new com.baomidou.mybatisplus.core.conditions.query.QueryWrapper<RecommendationEntry>()
                            .eq("user_id", userId)
                            .orderByDesc("recommendation_date")
                            .orderByDesc("id")
                            .last("limit 1")
            );
            if (latestOne == null) {
                return Result.success(new RecommendationResultVO());
            }
            LocalDate latestDate = latestOne.getRecommendationDate();
            all = recommendationEntryMapper.selectList(
                    new com.baomidou.mybatisplus.core.conditions.query.QueryWrapper<RecommendationEntry>()
                            .eq("user_id", userId)
                            .eq("recommendation_date", latestDate)
            );
        }

        java.util.Comparator<RecommendationEntry> descById = java.util.Comparator.comparing(RecommendationEntry::getId, java.util.Comparator.nullsLast(Long::compareTo)).reversed();
        List<RecommendationEntry> recommends = all.stream()
                .filter(e -> "recommend".equals(e.getItemType()))
                .sorted(descById)
                .limit(3)
                .collect(Collectors.toList());
        List<RecommendationEntry> avoids = all.stream()
                .filter(e -> "avoid".equals(e.getItemType()))
                .sorted(descById)
                .limit(3)
                .collect(Collectors.toList());

        java.util.function.Function<RecommendationEntry, Food> resolver = (e) -> {
            if (e.getFoodId() != null) {
                return foodMapper.selectById(e.getFoodId());
            }
            return foodMapper.selectOne(new com.baomidou.mybatisplus.core.conditions.query.QueryWrapper<Food>()
                    .eq("name", e.getFoodName()).last("limit 1"));
        };

        RecommendationResultVO vo = new RecommendationResultVO();
        vo.setRecommends(recommends.stream().map(e -> toItem(e, resolver.apply(e))).collect(Collectors.toList()));
        vo.setAvoids(avoids.stream().map(e -> toItem(e, resolver.apply(e))).collect(Collectors.toList()));
        return Result.success(vo);
    }

    private RecommendationResultVO.Item toItem(RecommendationEntry e, Food f) {
        RecommendationResultVO.Item i = new RecommendationResultVO.Item();
        i.setFoodId(f != null ? f.getId() : e.getFoodId());
        i.setName(f != null ? f.getName() : e.getFoodName());
        i.setImage(f != null ? f.getImage() : null);
        i.setCalories(f != null ? f.getCalories() : null);
        i.setBenefits(f != null ? f.getBenefits() : null);
        i.setTcmNature(f != null ? f.getTcmNature() : null);
        i.setTcmFlavor(f != null ? f.getTcmFlavor() : null);
        i.setTcmEffect(f != null ? f.getTcmEffect() : null);
        i.setTcmSuitable(f != null ? f.getTcmSuitable() : null);
        i.setTcmAvoid(f != null ? f.getTcmAvoid() : null);
        i.setWuxing(f != null ? f.getWuxing() : null);
        i.setReason(e.getReason());
        i.setItemType(e.getItemType());
        i.setRecommendationDate(e.getRecommendationDate());
        return i;
    }

    /**
     * 从 Redis 读取用户档案数据
     */
    private Map<String, Object> loadUserProfileFromRedis(Long userId) {
        String key = "user_profile:" + userId;
        String json = stringRedisTemplate.opsForValue().get(key);
        if (json == null || json.isEmpty()) {
            log.warn("Redis 中未找到用户档案数据，key={}", key);
            return null;
        }
        try {
            ObjectMapper mapper = new ObjectMapper();
            JsonNode root = mapper.readTree(json);
            Map<String, Object> result = new HashMap<>();
            
            // 解析健康信息
            if (root.has("健康信息") && root.get("健康信息").isObject()) {
                Map<String, Object> healthInfo = new HashMap<>();
                JsonNode healthNode = root.get("健康信息");
                if (healthNode.has("性别")) healthInfo.put("性别", healthNode.get("性别").asText());
                if (healthNode.has("年龄")) healthInfo.put("年龄", healthNode.get("年龄").asInt());
                if (healthNode.has("身高")) healthInfo.put("身高", healthNode.get("身高").asText());
                if (healthNode.has("体重")) healthInfo.put("体重", healthNode.get("体重").asText());
                if (healthNode.has("症状")) healthInfo.put("症状", healthNode.get("症状").asText());
                if (healthNode.has("慢性病")) healthInfo.put("慢性病", healthNode.get("慢性病").asText());
                if (healthNode.has("用药情况")) healthInfo.put("用药情况", healthNode.get("用药情况").asText());
                if (healthNode.has("过敏食材")) healthInfo.put("过敏食材", healthNode.get("过敏食材").asText());
                result.put("健康信息", healthInfo);
            }
            
            // 解析诊断记录
            if (root.has("诊断记录") && root.get("诊断记录").isArray()) {
                List<Map<String, Object>> diagnosisRecords = new ArrayList<>();
                for (JsonNode node : root.get("诊断记录")) {
                    Map<String, Object> record = new HashMap<>();
                    if (node.has("中医诊断")) record.put("中医诊断", node.get("中医诊断").asText());
                    if (node.has("体质 类型")) record.put("体质 类型", node.get("体质 类型").asText());
                    diagnosisRecords.add(record);
                }
                result.put("诊断记录", diagnosisRecords);
            }
            
            // 解析对话记录
            if (root.has("对话记录") && root.get("对话记录").isArray()) {
                List<String> chatRecords = new ArrayList<>();
                for (JsonNode node : root.get("对话记录")) {
                    if (node.isTextual()) {
                        chatRecords.add(node.asText());
                    }
                }
                result.put("对话记录", chatRecords);
            }
            
            return result;
        } catch (Exception e) {
            log.error("解析 Redis 用户档案数据失败，key={}", key, e);
            return null;
        }
    }

    /**
     * 基于 Redis 数据构建 memoryId
     */
    private String buildMemoryIdFromRedis(Map<String, Object> redisData, Long userId) {
        @SuppressWarnings("unchecked")
        Map<String, Object> healthInfo = (Map<String, Object>) redisData.get("健康信息");
        if (healthInfo == null) {
            healthInfo = new HashMap<>();
        }
        String raw = String.join("|",
                String.valueOf(userId),
                Objects.toString(healthInfo.get("性别"), ""),
                Objects.toString(healthInfo.get("年龄"), ""),
                Objects.toString(healthInfo.get("身高"), ""),
                Objects.toString(healthInfo.get("体重"), ""),
                Objects.toString(healthInfo.get("症状"), ""),
                Objects.toString(healthInfo.get("慢性病"), ""),
                Objects.toString(healthInfo.get("用药情况"), ""),
                Objects.toString(healthInfo.get("过敏食材"), "")
        );
        return "rec-" + Integer.toHexString(raw.hashCode());
    }

    /**
     * 基于 Redis 数据构建 prompt（整合健康信息、诊断记录、对话记录）
     */
    private String buildPromptFromRedis(Map<String, Object> redisData) {
        StringBuilder sb = new StringBuilder();
        sb.append("根据以下健康信息尤其是禁忌食物和用药进行食材推荐。\n");
        sb.append("仅可从知识库（RAG）中出现的食材名称中选择，严禁输出知识库以外的名称；\n");
        sb.append("严格仅返回 JSON：{\"foods\":[\"名称1\",\"名称2\",\"名称3\"], \"avoidFoods\":[\"名称1\",\"名称2\",\"名称3\"]}，不得包含任何多余字符或解释。\n");
        sb.append("注意：这是食材推荐任务，不是对话任务，只需返回 JSON 格式的食材名称列表。\n");
        
        // 健康信息
        @SuppressWarnings("unchecked")
        Map<String, Object> healthInfo = (Map<String, Object>) redisData.get("健康信息");
        if (healthInfo != null) {
            sb.append("【健康信息】\n");
            if (healthInfo.containsKey("性别")) sb.append("性别:").append(healthInfo.get("性别")).append('\n');
            if (healthInfo.containsKey("年龄")) sb.append("年龄:").append(healthInfo.get("年龄")).append('\n');
            if (healthInfo.containsKey("身高")) sb.append("身高:").append(healthInfo.get("身高")).append("cm\n");
            if (healthInfo.containsKey("体重")) sb.append("体重:").append(healthInfo.get("体重")).append("kg\n");
            if (healthInfo.containsKey("症状")) sb.append("症状:").append(healthInfo.get("症状")).append('\n');
            if (healthInfo.containsKey("慢性病")) sb.append("慢性病:").append(healthInfo.get("慢性病")).append('\n');
            if (healthInfo.containsKey("用药情况")) sb.append("用药:").append(healthInfo.get("用药情况")).append('\n');
            if (healthInfo.containsKey("过敏食材")) sb.append("食物禁忌/过敏:").append(healthInfo.get("过敏食材")).append('\n');
        }
        
        // 诊断记录
        @SuppressWarnings("unchecked")
        List<Map<String, Object>> diagnosisRecords = (List<Map<String, Object>>) redisData.get("诊断记录");
        if (diagnosisRecords != null && !diagnosisRecords.isEmpty()) {
            sb.append("【诊断记录】\n");
            for (Map<String, Object> record : diagnosisRecords) {
                if (record.containsKey("中医诊断")) {
                    sb.append("中医诊断:").append(record.get("中医诊断")).append('\n');
                }
                if (record.containsKey("体质 类型")) {
                    sb.append("体质类型:").append(record.get("体质 类型")).append('\n');
                }
            }
        }
        
        // 对话记录（只取最近3对问答，避免 prompt 过长）
        @SuppressWarnings("unchecked")
        List<String> chatRecords = (List<String>) redisData.get("对话记录");
        if (chatRecords != null && !chatRecords.isEmpty()) {
            sb.append("【最近对话记录（仅作参考）】\n");
            // 只取最后6条（3对问答），避免 prompt 过长
            int startIndex = Math.max(0, chatRecords.size() - 6);
            List<String> recentChats = chatRecords.subList(startIndex, chatRecords.size());
            for (int i = 0; i < recentChats.size(); i += 2) {
                if (i + 1 < recentChats.size()) {
                    sb.append("Q: ").append(recentChats.get(i)).append("\n");
                    sb.append("A: ").append(recentChats.get(i + 1).length() > 100 
                            ? recentChats.get(i + 1).substring(0, 100) + "..." 
                            : recentChats.get(i + 1)).append("\n");
                }
            }
        }
        
        sb.append("【输出要求】foods 与 avoidFoods 必须各返回 3 个中文食材名一共是六个，如果实在不足三个，可以降低健康条件，确保各三个(一定不允许出现重复食材),要求foods和avoidFoods各输出一种水果，一种肉类，一种蔬菜。；所有名称必须存在于知识库；不得出现 JSON 之外的任何字符。\n");
        return sb.toString();
    }

    /**
     * 基于 Redis 数据构建推荐理由
     */
    private String buildReasonFromRedis(Food food, String fallbackName, String itemType, Map<String, Object> healthInfoMap) {
        String name = food != null ? food.getName() : fallbackName;
        String season = currentSeason();
        String solar = currentSolarTermName();
        String symptoms = healthInfoMap != null && healthInfoMap.containsKey("症状") 
                ? Objects.toString(healthInfoMap.get("症状"), "").trim() : "";
        String chronic = healthInfoMap != null && healthInfoMap.containsKey("慢性病") 
                ? Objects.toString(healthInfoMap.get("慢性病"), "").trim() : "";
        String meds = healthInfoMap != null && healthInfoMap.containsKey("用药情况") 
                ? Objects.toString(healthInfoMap.get("用药情况"), "").trim() : "";
        String allergies = healthInfoMap != null && healthInfoMap.containsKey("过敏食材") 
                ? Objects.toString(healthInfoMap.get("过敏食材"), "").trim() : "";

        java.util.List<String> parts = new java.util.ArrayList<>();

        if ("avoid".equals(itemType)) {
            if (!allergies.isEmpty()) {
                parts.add("对“" + takeFirst(allergies) + "”有过敏史，暂避" + name);
            } else if (!meds.isEmpty()) {
                parts.add("正在服用“" + takeFirst(meds) + "”，为避免药食相冲，暂不食用" + name);
            } else if (food != null && food.getTcmNature() != null && "夏".equals(season) && ("温".equals(food.getTcmNature()) || "热".equals(food.getTcmNature()))) {
                parts.add("夏季燥热期少食性" + food.getTcmNature() + "的" + name);
            } else if (!chronic.isEmpty()) {
                parts.add("目前处于“" + trimText(chronic, 12) + "”调养期，暂缓食用" + name);
            }
            if (food != null && food.getTcmEffect() != null) {
                parts.add("该食材“" + trimText(food.getTcmEffect(), 18) + "”，与当前调理方向不符");
            }
            if (parts.isEmpty()) {
                parts.add("结合当前健康信息，谨慎食用" + name);
            }
        } else {
            if (season != null && !season.isEmpty()) {
                String suffix = solar != null && !solar.isEmpty() ? solar : "时节";
                parts.add(season + suffix + "可选" + name);
            }
            if (food != null && food.getTcmNature() != null) {
                String flavor = food.getTcmFlavor() != null ? "味" + food.getTcmFlavor() : "";
                parts.add("性" + food.getTcmNature() + flavor + "，调和身体" + (season != null ? "气候" : ""));
            }
            if (food != null && food.getTcmEffect() != null) {
                parts.add("有助于" + trimText(food.getTcmEffect(), 20));
            }
            if (!symptoms.isEmpty()) {
                parts.add("针对你提到的“" + trimText(symptoms, 12) + "”进行调理");
            } else if (!chronic.isEmpty()) {
                parts.add("适合“" + trimText(chronic, 12) + "”人群日常养护");
            }
            if (parts.isEmpty()) {
                parts.add(name + "营养均衡，可补充日常膳食");
            }
        }

        return String.join("；", parts) + "。";
    }

    private java.util.Set<String> loadFoodNameWhitelist() {
        List<Food> all = foodMapper.selectList(new com.baomidou.mybatisplus.core.conditions.query.QueryWrapper<Food>().select("id","name"));
        return all.stream().map(Food::getName).filter(Objects::nonNull).collect(Collectors.toSet());
    }

    /*private List<String> backfillNames(List<String> base, int targetSize, java.util.Set<String> selfUsed, java.util.Set<String> otherUsed) {
        if (base == null) base = new ArrayList<>();
        if (base.size() >= targetSize) return base.subList(0, targetSize);
        // 从库中按名称升序补齐，排除已用与冲突
        List<Food> extras = foodMapper.selectList(new com.baomidou.mybatisplus.core.conditions.query.QueryWrapper<Food>().select("name").orderByAsc("name"));
        for (Food f : extras) {
            String n = f.getName();
            if (n == null) continue;
            if (selfUsed.contains(n) || (otherUsed != null && otherUsed.contains(n))) continue;
            base.add(n);
            selfUsed.add(n);
            if (base.size() >= targetSize) break;
        }
        return base;
    }*/

    private List<String> backfillNames(List<String> base, int targetSize,
                                       java.util.Set<String> selfUsed,
                                       java.util.Set<String> otherUsed) {
        if (base == null) base = new ArrayList<>();
        if (base.size() >= targetSize) return base.subList(0, targetSize);

        // 从库中按RAND()随机排序补齐
        List<Food> extras = foodMapper.selectList(
                new com.baomidou.mybatisplus.core.conditions.query.QueryWrapper<Food>()
                        .select("name")
                        .orderByAsc("RAND()") // 随机排序
        );

        for (Food f : extras) {
            String n = f.getName();
            if (n == null) continue;
            if (selfUsed.contains(n) ||
                    (otherUsed != null && otherUsed.contains(n))) continue;

            base.add(n);
            selfUsed.add(n);
            if (base.size() >= targetSize) break;
        }
        return base;
    }


    private String trimText(String text, int maxLen) {
        if (text == null) return "";
        String t = text.trim();
        if (t.length() <= maxLen) return t;
        return t.substring(0, Math.max(0, maxLen - 1)) + "…";
    }

    private String takeFirst(String text) {
        if (text == null) return "";
        String[] parts = text.split("[、,;；]\s*");
        return parts.length > 0 ? parts[0] : text;
    }

    private String currentSeason() {
        int month = java.time.LocalDate.now().getMonthValue();
        if (month >= 3 && month <= 5) return "春";
        if (month >= 6 && month <= 8) return "夏";
        if (month >= 9 && month <= 11) return "秋";
        return "冬";
    }

    private String currentSolarTermName() {
        java.time.LocalDate now = java.time.LocalDate.now();
        int month = now.getMonthValue();
        int day = now.getDayOfMonth();
        String[][] table = {
                {"小寒", "大寒"},
                {"立春", "雨水"},
                {"惊蛰", "春分"},
                {"清明", "谷雨"},
                {"立夏", "小满"},
                {"芒种", "夏至"},
                {"小暑", "大暑"},
                {"立秋", "处暑"},
                {"白露", "秋分"},
                {"寒露", "霜降"},
                {"立冬", "小雪"},
                {"大雪", "冬至"}
        };
        int[][] days = {
                {6, 20}, {4, 19}, {6, 21}, {5, 20}, {6, 21}, {6, 21},
                {7, 22}, {7, 23}, {7, 23}, {8, 23}, {7, 22}, {7, 22}
        };
        int idx = month - 1;
        if (idx < 0 || idx >= table.length) return "";
        if (day < days[idx][0]) {
            return table[(idx + 11) % 12][1];
        } else if (day < days[idx][1]) {
            return table[idx][0];
        } else {
            return table[idx][1];
        }
    }
}


