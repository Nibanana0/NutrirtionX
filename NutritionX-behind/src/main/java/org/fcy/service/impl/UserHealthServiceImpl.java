package org.fcy.service.impl;

import lombok.extern.slf4j.Slf4j;
import org.fcy.domain.po.Result;
import org.fcy.domain.po.UserHealthInfo;
import org.fcy.domain.vo.HealthInfoVO;
import org.fcy.mapper.UserHealthMapper;
import org.fcy.service.IUserHealthService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.fcy.utils.UserContext;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * <p>
 * 用户健康信息表 服务实现类
 * </p>
 *
 * @author fcy
 * @since 2025-11-04
 */
@Service
@Slf4j
public class UserHealthServiceImpl extends ServiceImpl<UserHealthMapper, UserHealthInfo> implements IUserHealthService {

    @Autowired
    private StringRedisTemplate stringRedisTemplate;

    /**
     * 构建要写入 Redis 的健康信息 JSON 字符串
     * 结构示例：
     * {
     *   "健康信息": {"性别": "男", "年龄": 21, "身高": "172.0", "体重": "55.0", "症状": "失眠", "慢性病": "高血压", "用药情况": "阿莫西林", "过敏食材": "西瓜"},
     *   "诊断记录": [...],
     *   "对话记录": [...]
     * }
     */
    private Map<String, Object> buildHealthInfoMap(UserHealthInfo info) {
        Map<String, Object> health = new HashMap<>();
        if (info.getGender() != null) {
            health.put("性别", info.getGender());
        }
        if (info.getAge() != null) {
            health.put("年龄", info.getAge());
        }
        if (info.getHeight() != null) {
            health.put("身高", info.getHeight().toString());
        }
        if (info.getWeight() != null) {
            health.put("体重", info.getWeight().toString());
        }
        if (info.getSymptoms() != null) {
            health.put("症状", info.getSymptoms());
        }
        if (info.getChronicDiseases() != null) {
            health.put("慢性病", info.getChronicDiseases());
        }
        if (info.getMedications() != null) {
            health.put("用药情况", info.getMedications());
        }
        if (info.getAllergies() != null) {
            health.put("过敏食材", info.getAllergies());
        }
        return health;
    }

    /**
     * 将健康信息写入 Redis（只更新"健康信息"部分，保留"诊断记录"和"对话记录"）
     */
    private void syncHealthInfoToRedis(Long userId, UserHealthInfo info) {
        if (userId == null || info == null) {
            return;
        }
        // key 设计：user_profile:{userId}，与现有 Redis 数据保持一致
        String key = "user_profile:" + userId;
        
        try {
            ObjectMapper mapper = new ObjectMapper();
            Map<String, Object> root = new HashMap<>();
            
            // 先尝试读取旧数据，保留"诊断记录"和"对话记录"
            String oldJson = stringRedisTemplate.opsForValue().get(key);
            if (oldJson != null && !oldJson.isEmpty()) {
                try {
                    JsonNode oldRoot = mapper.readTree(oldJson);
                    // 保留诊断记录
                    if (oldRoot.has("诊断记录") && oldRoot.get("诊断记录").isArray()) {
                        List<Object> diagnosisRecords = new ArrayList<>();
                        for (JsonNode node : oldRoot.get("诊断记录")) {
                            diagnosisRecords.add(mapper.treeToValue(node, Object.class));
                        }
                        root.put("诊断记录", diagnosisRecords);
                    } else {
                        root.put("诊断记录", new ArrayList<>());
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
                    log.warn("读取旧 Redis 数据失败，将使用空数组，key={}", key, e);
                    root.put("诊断记录", new ArrayList<>());
                    root.put("对话记录", new ArrayList<>());
                }
            } else {
                // 如果没有旧数据，初始化空数组
                root.put("诊断记录", new ArrayList<>());
                root.put("对话记录", new ArrayList<>());
            }
            
            // 更新健康信息部分
            root.put("健康信息", buildHealthInfoMap(info));
            
            // 写入 Redis
            String json = mapper.writeValueAsString(root);
            stringRedisTemplate.opsForValue().set(key, json);
            log.info("同步用户健康信息到 Redis，key={}", key);
        } catch (Exception e) {
            log.error("同步健康信息到 Redis 失败，key={}", key, e);
        }
    }

    /**
     * 创建用户健康信息
     * @param userHealthInfo 用户健康信息
     * @return
     */
    @Override
    public Result<String> createHealthInfo(UserHealthInfo userHealthInfo) {
        //保存用户健康信息
        //1.获取当前登录用户id
        Long userId = UserContext.getUserId();
        log.info("当前用户id:{}",userId);
        //2.填充信息
        UserHealthInfo userHealthInfo1 = new UserHealthInfo();
        BeanUtils.copyProperties(userHealthInfo,userHealthInfo1);
        userHealthInfo1.setUserId(userId);
        log.info("用户健康信息:{}",userHealthInfo1);
        //判断用户是否已经创建过健康信息
        UserHealthInfo one = lambdaQuery()
                .eq(UserHealthInfo::getUserId, userId)
                .one();
        if(one!=null){
            //已经创建过，则进行修改
            userHealthInfo1.setId(one.getId());
            updateById(userHealthInfo1);
            log.info("修改用户健康信息:{}",userHealthInfo1);
            // 同步更新 Redis
            syncHealthInfoToRedis(userId, userHealthInfo1);
            return Result.success("修改成功");
        }
        this.save(userHealthInfo1);
        // 新建时也同步写入 Redis
        syncHealthInfoToRedis(userId, userHealthInfo1);
        return Result.success("创建成功");
    }
    /**
     * 获取用户健康信息
     * @return
     */
    @Override
    public Result<HealthInfoVO> getHealth() {
        Long userId = UserContext.getUserId();
        UserHealthInfo healthInfo = lambdaQuery()
                .eq(UserHealthInfo::getUserId, userId)
                .one();
        HealthInfoVO healthInfoVO = new HealthInfoVO();
        if(healthInfo != null){
            BeanUtils.copyProperties(healthInfo,healthInfoVO);
        }

        if (healthInfo == null){
            return null;
        }
        return Result.success(healthInfoVO);

    }

    @Override
    public Result<HealthInfoVO> getHealthByUserId(Long userId) {
        if (userId == null) {
            return Result.error("USER_ID_REQUIRED");
        }
        UserHealthInfo healthInfo = lambdaQuery()
                .eq(UserHealthInfo::getUserId, userId)
                .one();
        if (healthInfo == null) {
            return Result.success(null);
        }
        HealthInfoVO vo = new HealthInfoVO();
        BeanUtils.copyProperties(healthInfo, vo);
        return Result.success(vo);
    }
}
