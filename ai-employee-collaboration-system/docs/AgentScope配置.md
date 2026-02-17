# AgentScope配置 (AgentScope Configuration)

本文档说明项目中 AgentScope Java 的接入方式、模型配置和工具集成方式。

## 1. AgentScope Java Setup

后端依赖（`backend/pom.xml`）：

- `io.agentscope:agentscope-spring-boot-starter`
- `io.agentscope:agentscope-chat-completions-web-starter`

核心代码位置：

- Agent 定义：`backend/src/main/java/com/aicollaboration/agent`
- Agent 配置：`backend/src/main/java/com/aicollaboration/config/AgentConfig.java`
- Agent 工厂与编排：
  - `AgentFactory.java`
  - `AgentPipeline.java`
  - `AgentToolRegistry.java`

## 2. Model Configuration

## 2.1 Provider 与 Key

`AgentConfig` 支持 3 类模型 provider：

- OpenAI (ChatGPT)
- GLM
- Qwen

环境变量优先读取：

- `OPENAI_API_KEY`
- `GLM_API_KEY`
- `QWEN_API_KEY`

## 2.2 推荐模型映射

当前项目建议的 agent-model 对应：

- Intel Agent: ChatGPT 5.2 / Qwen3（按可用性选择）
- Doc Agent: ChatGPT 5.2
- CRM Agent: GLM-5
- Knowledge Agent: Qwen3

`AgentFactory` 会基于可用 provider 与默认值进行模型选择和 fallback。

## 2.3 常用可调参数

在 `AgentConfig` 中可配置：

- `model`
- `maxTokens`
- `temperature`
- `apiUrl`

同时支持 AgentScope runtime 参数：

- `agent.scope.max.agents`
- `agent.scope.timeout`
- `agent.scope.retry.count`

## 3. Tool Integration

## 3.1 @Tool 注解方式

每个 Agent 内部通过 `@Tool` 暴露工具方法，例如：

- Intel: `analyzeBidDocument`, `analyzePolicy`, `assessProject`
- Doc: `generateSolution`, `generateBidSection`
- CRM: `summarizeInteraction`, `suggestFollowUp`, `analyzeCustomerHealth`
- Knowledge: `semanticSearch`, `recommendKnowledge`

## 3.2 注册与调用

- `AgentToolRegistry` 负责工具扫描、注册、元数据管理与反射调用。
- `AgentPipeline` 用于跨 agent 工作流编排（顺序/并行/条件/迭代）。

## 4. Agent Lifecycle

- 所有 Agent 由 Spring 托管（`@Component`）
- 统一通过 `AgentFactory` 获取实例
- Pipeline 层避免直接硬编码依赖具体 Agent 类型，便于扩展新角色

## 5. 验证与排障建议

1. 确认 API key 已设置（为空时 provider 不会注入到可用配置）
2. 启动后检查日志中 `AgentScope Configuration initialized`
3. 如果工具调用失败，优先检查：
   - 方法参数类型
   - DTO 序列化格式
   - 依赖服务是否注入成功

## 6. 扩展新 Agent 的最小步骤

1. 新建 `XxxAgent` 并继承 `ReActAgent`
2. 添加 `@Agent` 元信息
3. 用 `@Tool` 标注公开能力
4. 在 `AgentFactory` 注册映射
5. 在 `AgentPipeline` 增加编排路径（可选）
