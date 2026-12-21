package org.fcy.service;

import dev.langchain4j.service.MemoryId;
import dev.langchain4j.service.SystemMessage;
import dev.langchain4j.service.UserMessage;
import dev.langchain4j.service.spring.AiService;
import dev.langchain4j.service.spring.AiServiceWiringMode;
import reactor.core.publisher.Flux;

@AiService(
        wiringMode = AiServiceWiringMode.EXPLICIT,
        chatModel = "qwenChatModel",//模型
        streamingChatModel = "qwenStreamingChatModel",//流式输出
        chatMemory="chatMemory",//会话记忆
        chatMemoryProvider="chatMemoryProvider",//会话记忆对象提供者
        contentRetriever = "contentRetriever"//检索rag
)
public interface ChatService {
    @SystemMessage(fromResource = "system.txt")
    public Flux<String> chat(@MemoryId String memoryId,@UserMessage String question);
}
