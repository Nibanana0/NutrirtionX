package org.fcy.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.fcy.domain.po.ChatConversation;
import org.fcy.mapper.ChatConversationMapper;
import org.fcy.service.IChatConversationService;
import org.fcy.utils.UserContext;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
@Slf4j
public class ChatConversationServiceImpl implements IChatConversationService {

    private final ChatConversationMapper mapper;
    private final StringRedisTemplate stringRedisTemplate;

    @Override
    public List<ChatConversation> listByCurrentUser() {
        Long userId = requireUserId();
        return mapper.selectList(new LambdaQueryWrapper<ChatConversation>()
                .eq(ChatConversation::getUserId, userId)
                .orderByDesc(ChatConversation::getLastUpdated));
    }

    @Override
    public ChatConversation getByIdForCurrentUser(Long id) {
        Long userId = requireUserId();
        ChatConversation c = mapper.selectById(id);
        if (c == null || !userId.equals(c.getUserId())) return null;
        return c;
    }

    @Override
    public void saveOrUpdateByMemoryId(String memoryId, String title, String messagesJson) {
        Long userId = requireUserId();
        ChatConversation exist = mapper.selectOne(new LambdaQueryWrapper<ChatConversation>()
                .eq(ChatConversation::getUserId, userId)
                .eq(ChatConversation::getMemoryId, memoryId));
        LocalDateTime now = LocalDateTime.now();
        if (exist == null) {
            ChatConversation c = new ChatConversation();
            c.setUserId(userId);
            c.setMemoryId(memoryId);
            c.setTitle(title);
            c.setMessages(messagesJson);
            c.setLastUpdated(now);
            c.setCreatedAt(now);
            c.setUpdatedAt(now);
            mapper.insert(c);
        } else {
            mapper.update(null, new LambdaUpdateWrapper<ChatConversation>()
                    .eq(ChatConversation::getId, exist.getId())
                    .set(title != null, ChatConversation::getTitle, title)
                    .set(messagesJson != null, ChatConversation::getMessages, messagesJson)
                    .set(ChatConversation::getLastUpdated, now)
                    .set(ChatConversation::getUpdatedAt, now));
        }
        
        // 保存到 MySQL 后，追加对话记录到 Redis
        if (messagesJson != null && !messagesJson.isEmpty()) {
            appendChatRecordsToRedis(userId, messagesJson);
        }
    }
    
    /**
     * 将对话记录追加到 Redis 的 user_profile:{userId} 的"对话记录"数组中
     * 只保留最新的10条记录（5对问答）
     */
    private void appendChatRecordsToRedis(Long userId, String messagesJson) {
        if (userId == null || messagesJson == null || messagesJson.isEmpty()) {
            return;
        }
        
        String key = "user_profile:" + userId;
        
        try {
            // 1. 解析 messagesJson，提取用户问题和AI回答
            // messagesJson 格式: {"messages":[{"id":"...","role":"user/assistant","content":"..."},...]}
            ObjectMapper mapper = new ObjectMapper();
            JsonNode rootNode = mapper.readTree(messagesJson);
            JsonNode messagesArray = rootNode.get("messages");
            
            if (messagesArray == null || !messagesArray.isArray()) {
                log.warn("messagesJson 格式不正确，未找到 messages 数组，userId={}", userId);
                return;
            }
            
            // 提取最新的用户问题和AI回答（只提取最后一条问答对）
            // 从后往前遍历，先找到最后一个 assistant，然后往前找对应的 user
            String lastUserQuestion = null;
            String lastAiAnswer = null;
            
            // 第一步：从后往前找到最后一个 assistant 消息
            int lastAssistantIndex = -1;
            for (int i = messagesArray.size() - 1; i >= 0; i--) {
                JsonNode msgNode = messagesArray.get(i);
                String role = msgNode.has("role") ? msgNode.get("role").asText() : "";
                String content = msgNode.has("content") ? msgNode.get("content").asText() : "";
                
                if ("assistant".equals(role) && !content.isEmpty()) {
                    lastAiAnswer = content;
                    lastAssistantIndex = i;
                    break;
                }
            }
            
            // 第二步：如果找到了 assistant，往前找对应的 user（在 assistant 之前的最后一个 user）
            if (lastAiAnswer != null && lastAssistantIndex >= 0) {
                for (int i = lastAssistantIndex - 1; i >= 0; i--) {
                    JsonNode msgNode = messagesArray.get(i);
                    String role = msgNode.has("role") ? msgNode.get("role").asText() : "";
                    String content = msgNode.has("content") ? msgNode.get("content").asText() : "";
                    
                    if ("user".equals(role) && !content.isEmpty()) {
                        lastUserQuestion = content;
                        break;
                    }
                }
            }
            
            // 如果从后往前没找到完整的一对，尝试从前往后找最后一对（兜底逻辑）
            if (lastUserQuestion == null || lastAiAnswer == null) {
                lastUserQuestion = null;
                lastAiAnswer = null;
                for (JsonNode msgNode : messagesArray) {
                    String role = msgNode.has("role") ? msgNode.get("role").asText() : "";
                    String content = msgNode.has("content") ? msgNode.get("content").asText() : "";
                    
                    if ("user".equals(role) && !content.isEmpty()) {
                        lastUserQuestion = content;
                    } else if ("assistant".equals(role) && !content.isEmpty() && lastUserQuestion != null) {
                        lastAiAnswer = content;
                    }
                }
            }
            
            if (lastUserQuestion == null || lastAiAnswer == null) {
                log.debug("未找到完整的问答对，userId={}", userId);
                return;
            }
            
            // 只添加最后一对问答（2条记录）
            List<String> newRecords = new ArrayList<>();
            newRecords.add(lastUserQuestion);
            newRecords.add(lastAiAnswer);
            
            // 2. 读取 Redis 中的旧数据
            Map<String, Object> root = new HashMap<>();
            List<String> existingRecords = new ArrayList<>();
            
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
                    
                    // 读取旧的对话记录
                    if (oldRoot.has("对话记录") && oldRoot.get("对话记录").isArray()) {
                        for (JsonNode node : oldRoot.get("对话记录")) {
                            if (node.isTextual()) {
                                existingRecords.add(node.asText());
                            }
                        }
                    }
                } catch (Exception e) {
                    log.warn("读取旧 Redis 数据失败，将使用空数据，key={}", key, e);
                    root.put("健康信息", new HashMap<>());
                    root.put("诊断记录", new ArrayList<>());
                }
            } else {
                // 如果没有旧数据，初始化
                root.put("健康信息", new HashMap<>());
                root.put("诊断记录", new ArrayList<>());
            }
            
            // 3. 合并新旧对话记录，保留最新的10条
            existingRecords.addAll(newRecords);
            // 只保留最后10条（创建新的 ArrayList，避免 subList 的视图问题）
            if (existingRecords.size() > 10) {
                int startIndex = existingRecords.size() - 10;
                existingRecords = new ArrayList<>(existingRecords.subList(startIndex, existingRecords.size()));
            }
            root.put("对话记录", existingRecords);
            
            // 4. 写入 Redis
            String json = mapper.writeValueAsString(root);
            stringRedisTemplate.opsForValue().set(key, json);
            log.info("追加对话记录到 Redis，userId={}, 新增{}条，总计{}条", userId, newRecords.size(), existingRecords.size());
            
        } catch (Exception e) {
            log.error("追加对话记录到 Redis 失败，userId={}", userId, e);
        }
    }

    @Override
    public void deleteByIdForCurrentUser(Long id) {
        Long userId = requireUserId();
        mapper.delete(new LambdaQueryWrapper<ChatConversation>()
                .eq(ChatConversation::getId, id)
                .eq(ChatConversation::getUserId, userId));
    }

    @Override
    public void clearForCurrentUser() {
        Long userId = requireUserId();
        mapper.delete(new LambdaQueryWrapper<ChatConversation>()
                .eq(ChatConversation::getUserId, userId));
    }

    private Long requireUserId() {
        Long userId = UserContext.getUserId();
        if (userId == null) throw new RuntimeException("Unauthorized");
        return userId;
    }
}







