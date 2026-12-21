# NutritionX · AI 食疗顾问系统

一个基于 **Java 后端 + 大模型应用（LangChain4j）** 的 AI 食疗健康顾问系统。面向有饮食调理、体质分析、健康咨询需求的用户，提供智能问答、个性化食材/食谱推荐、以及基于舌诊图像的体质辅助识别能力。

## 项目定位

- **后端**：Spring Boot 3 + MyBatis-Plus + MySQL + Redis，标准 Java 企业级技术栈
- **AI 能力**：LangChain4j 全链路落地 —— AI 服务、流式输出、会话记忆、RAG 知识库检索、多模态图像识别
- **差异化**：Java 后端 + AI 应用工程化复合定位，把大模型能力嵌入传统业务系统

## 核心技术栈

| 分类 | 技术 |
|---|---|
| 后端框架 | Spring Boot 3、Spring WebFlux（流式响应）、MyBatis-Plus |
| 数据库 | MySQL |
| 缓存 / 向量存储 | Redis（含 Redisearch 向量检索）、自定义 ChatMemoryStore |
| AI 框架 | LangChain4j（AI Service、RAG、Reactor 流式、多模态） |
| 大模型 | 阿里云百炼（通义千问 qwen-plus / qwen-vl-plus 视觉模型、text-embedding-v3） |
| 鉴权 | JWT + 登录拦截器 |
| 对象存储 | 阿里云 OSS |
| 接口文档 | Springdoc OpenAPI (Swagger) |

## 核心功能

1. **智能饮食问答**：基于 RAG（检索增强生成）的食疗知识库问答，流式输出（SSE）。
2. **个性化推荐**：结合用户画像（Redis 缓存）生成食材 / 食谱推荐，含白名单校验 + 去重 + 兜底，防止大模型幻觉输出知识库外内容。
3. **舌诊图像识别**：调用通义千问视觉模型（qwen-vl-plus）对舌诊图片做多模态分析，JSON 结构化输出。
4. **会话记忆**：自定义 ChatMemoryStore 将会话历史持久化到 Redis，防止服务重启丢失上下文。

## 目录结构

```
NutrirtionX
├── NutritionX-behind   # 后端（Spring Boot + LangChain4j）
└── NutritionX-front    # 前端
```

## 快速启动

> 依赖 JDK 17+、Maven、MySQL、Redis。

1. 配置环境变量（参考 `.env.example`）：

```bash
DASHSCOPE_API_KEY=你的阿里云百炼APIKey
MYSQL_PASSWORD=你的数据库密码
REDIS_PASSWORD=你的Redis密码
OSS_ACCESS_KEY_ID=你的OSS_AccessKeyId
OSS_ACCESS_KEY_SECRET=你的OSS_AccessKeySecret
```

2. 初始化数据库，启动后端：

```bash
cd NutritionX-behind
mvn spring-boot:run
```

3. 启动前端，访问系统。

## 安全说明

项目内所有密钥（API Key、数据库密码、Redis 密码、OSS AccessKey）均已改为环境变量注入，不在代码中明文硬编码。运行时请通过环境变量或配置中心注入真实值。
