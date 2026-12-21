package org.fcy.config;

import dev.langchain4j.community.store.embedding.redis.RedisEmbeddingStore;
import dev.langchain4j.data.document.Document;
import dev.langchain4j.data.document.DocumentSplitter;
import dev.langchain4j.data.document.loader.ClassPathDocumentLoader;
import dev.langchain4j.data.document.splitter.DocumentSplitters;
import dev.langchain4j.memory.ChatMemory;
import dev.langchain4j.memory.chat.ChatMemoryProvider;
import dev.langchain4j.memory.chat.MessageWindowChatMemory;

import dev.langchain4j.model.embedding.EmbeddingModel;
import dev.langchain4j.model.openai.OpenAiChatModel;
import dev.langchain4j.model.openai.OpenAiStreamingChatModel;
import dev.langchain4j.model.openai.OpenAiEmbeddingModel;
import dev.langchain4j.rag.content.retriever.ContentRetriever;
import dev.langchain4j.rag.content.retriever.EmbeddingStoreContentRetriever;
import dev.langchain4j.service.AiServices;
import dev.langchain4j.service.spring.AiService;
import dev.langchain4j.store.embedding.EmbeddingStore;
import dev.langchain4j.store.embedding.EmbeddingStoreIngestor;
import dev.langchain4j.store.embedding.inmemory.InMemoryEmbeddingStore;
import dev.langchain4j.store.memory.chat.ChatMemoryStore;
import dev.langchain4j.http.client.spring.restclient.SpringRestClientBuilder;
import lombok.RequiredArgsConstructor;
import org.fcy.service.ChatService;
import org.fcy.service.TongueAiService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;

import java.util.List;

@Configuration
@RequiredArgsConstructor
public class ChatConfig {
    private final ChatMemoryStore redischatMemoryStore;
    private final EmbeddingModel embeddingModel;
    private final RedisEmbeddingStore redisEmbeddingStore;

    // 从环境变量读取 API Key，避免硬编码泄露
    @Value("${DASHSCOPE_API_KEY:}")
    private String dashscopeApiKey;

    @Bean("qwenChatModel")
    @Primary
    public OpenAiChatModel qwenChatModel() {
        return OpenAiChatModel.builder()
                .baseUrl("https://dashscope.aliyuncs.com/compatible-mode/v1")
                .apiKey(dashscopeApiKey)
                .modelName("qwen-vl-plus") // 修改为支持多模态的模型
                .httpClientBuilder(new SpringRestClientBuilder())
                .build();
    }
    
    @Bean("qwenStreamingChatModel")
    public OpenAiStreamingChatModel qwenStreamingChatModel() {
        return OpenAiStreamingChatModel.builder()
                .baseUrl("https://dashscope.aliyuncs.com/compatible-mode/v1")
                .apiKey(dashscopeApiKey)
                .modelName("qwen-plus")
                .httpClientBuilder(new SpringRestClientBuilder())
                .build();
    }
    //配置会话记忆对象，加载到容器中
    @Bean
    public ChatMemory chatMemory() {
        return MessageWindowChatMemory.builder()
                .maxMessages(20)//最大保存的会话记录数量
                .build();
    }
    //配置会话记忆对象提供者
    @Bean
    public ChatMemoryProvider chatMemoryProvider() {
        ChatMemoryProvider chatMemoryProvider = new ChatMemoryProvider() {
            @Override
            public ChatMemory get(Object memoryId) {
                return MessageWindowChatMemory.builder()
                        .id(memoryId)//id值
                        .maxMessages(20)//最大会话记录数量
                        .chatMemoryStore(redischatMemoryStore)//配置重写的会话记忆存储对象
                        .build();
            }
        };
        return chatMemoryProvider;
    }
    //加载文档转成rag
    @Bean
    public EmbeddingStore store(){
        //加载文档进内存
        List<Document> documents = ClassPathDocumentLoader.loadDocuments("content");
        //构建文档分割器对象
        DocumentSplitter ds = DocumentSplitters.recursive(500, 100);
        //构建一个EmbeddingStoreIngestor对象,完成文本数据切割,向量化, 存储
        EmbeddingStoreIngestor ingestor = EmbeddingStoreIngestor.builder()
                .embeddingStore(redisEmbeddingStore)
                .documentSplitter(ds)
                .embeddingModel(embeddingModel)
                .build();
        ingestor.ingest(documents);
        return redisEmbeddingStore;
    }
    //检索rag
    @Bean
    public ContentRetriever contentRetriever(){
        return EmbeddingStoreContentRetriever.builder()
                .embeddingStore(redisEmbeddingStore)//设置向量数据库操作对象
                .embeddingModel(embeddingModel)
                .minScore(0.9)//提高最小分数，过滤无关片段
                .maxResults(2)//减少返回片段数量
                .build();
    }

    

}
