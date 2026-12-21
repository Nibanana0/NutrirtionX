package org.fcy.service;

import dev.langchain4j.service.spring.AiService;
import dev.langchain4j.service.spring.AiServiceWiringMode;
import dev.langchain4j.service.UserMessage;

/**
 * 舌诊AI服务接口
 * 
 * @author fcy
 * @since 2025-11-25
 */
@AiService(
    wiringMode = AiServiceWiringMode.EXPLICIT,
    chatModel = "qwenChatModel"
)
public interface TongueAiService {
    
    /**
     * 分析舌诊（仅文本）
     * @param prompt 分析提示词
     * @return 分析结果
     */
    String analyzeTongue(@UserMessage String prompt);
    
    /**
     * 分析舌诊（多模态）
     * @param prompt 分析提示词
     * @param imageBase64 图片的Base64编码
     * @return 分析结果
     */
    String analyzeTongueWithImage(@UserMessage String prompt, @UserMessage String imageBase64);
}