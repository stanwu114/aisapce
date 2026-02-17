package com.aicollaboration.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import jakarta.annotation.PostConstruct;
import java.util.HashMap;
import java.util.Map;

@Configuration
public class AgentConfig {

    private static final Logger logger = LoggerFactory.getLogger(AgentConfig.class);

    @Value("${llm.openai.api.key:${OPENAI_API_KEY:}}")
    private String openaiApiKey;

    @Value("${llm.openai.api.url:https://api.openai.com/v1}")
    private String openaiApiUrl;

    @Value("${llm.openai.model:gpt-4-turbo}")
    private String openaiModel;

    @Value("${llm.openai.max.tokens:4096}")
    private int openaiMaxTokens;

    @Value("${llm.openai.temperature:0.7}")
    private double openaiTemperature;

    @Value("${llm.glm.api.key:${GLM_API_KEY:}}")
    private String glmApiKey;

    @Value("${llm.glm.api.url:https://open.bigmodel.cn/api/paas/v4}")
    private String glmApiUrl;

    @Value("${llm.glm.model:glm-5-plus}")
    private String glmModel;

    @Value("${llm.glm.max.tokens:4096}")
    private int glmMaxTokens;

    @Value("${llm.glm.temperature:0.7}")
    private double glmTemperature;

    @Value("${llm.qwen.api.key:${QWEN_API_KEY:}}")
    private String qwenApiKey;

    @Value("${llm.qwen.api.url:https://dashscope.aliyuncs.com/api/v1}")
    private String qwenApiUrl;

    @Value("${llm.qwen.model:qwen-max}")
    private String qwenModel;

    @Value("${llm.qwen.max.tokens:4096}")
    private int qwenMaxTokens;

    @Value("${llm.qwen.temperature:0.7}")
    private double qwenTemperature;

    @Value("${agent.scope.max.agents:10}")
    private int maxAgents;

    @Value("${agent.scope.timeout:60000}")
    private long agentTimeout;

    @Value("${agent.scope.retry.count:3}")
    private int retryCount;

    @PostConstruct
    public void init() {
        logger.info("AgentScope Configuration initialized");
        logger.info("Max Agents: {}", maxAgents);
        logger.info("Agent Timeout: {}ms", agentTimeout);
        logger.info("Retry Count: {}", retryCount);
        
        if (openaiApiKey != null && !openaiApiKey.isEmpty()) {
            logger.info("OpenAI Model: {} configured", openaiModel);
        }
        if (glmApiKey != null && !glmApiKey.isEmpty()) {
            logger.info("GLM Model: {} configured", glmModel);
        }
        if (qwenApiKey != null && !qwenApiKey.isEmpty()) {
            logger.info("Qwen Model: {} configured", qwenModel);
        }
    }

    @Bean
    public Map<String, LlmConfig> llmConfigurations() {
        Map<String, LlmConfig> configs = new HashMap<>();

        if (openaiApiKey != null && !openaiApiKey.isEmpty()) {
            configs.put("openai", new LlmConfig(
                "openai",
                openaiApiKey,
                openaiApiUrl,
                openaiModel,
                openaiMaxTokens,
                openaiTemperature
            ));
        }

        if (glmApiKey != null && !glmApiKey.isEmpty()) {
            configs.put("glm", new LlmConfig(
                "glm",
                glmApiKey,
                glmApiUrl,
                glmModel,
                glmMaxTokens,
                glmTemperature
            ));
        }

        if (qwenApiKey != null && !qwenApiKey.isEmpty()) {
            configs.put("qwen", new LlmConfig(
                "qwen",
                qwenApiKey,
                qwenApiUrl,
                qwenModel,
                qwenMaxTokens,
                qwenTemperature
            ));
        }

        return configs;
    }

    @Bean
    public AgentScopeProperties agentScopeProperties() {
        return new AgentScopeProperties(maxAgents, agentTimeout, retryCount);
    }

    public static class LlmConfig {
        private final String provider;
        private final String apiKey;
        private final String apiUrl;
        private final String model;
        private final int maxTokens;
        private final double temperature;

        public LlmConfig(String provider, String apiKey, String apiUrl, String model, 
                        int maxTokens, double temperature) {
            this.provider = provider;
            this.apiKey = apiKey;
            this.apiUrl = apiUrl;
            this.model = model;
            this.maxTokens = maxTokens;
            this.temperature = temperature;
        }

        public String getProvider() {
            return provider;
        }

        public String getApiKey() {
            return apiKey;
        }

        public String getApiUrl() {
            return apiUrl;
        }

        public String getModel() {
            return model;
        }

        public int getMaxTokens() {
            return maxTokens;
        }

        public double getTemperature() {
            return temperature;
        }
    }

    public static class AgentScopeProperties {
        private final int maxAgents;
        private final long agentTimeout;
        private final int retryCount;

        public AgentScopeProperties(int maxAgents, long agentTimeout, int retryCount) {
            this.maxAgents = maxAgents;
            this.agentTimeout = agentTimeout;
            this.retryCount = retryCount;
        }

        public int getMaxAgents() {
            return maxAgents;
        }

        public long getAgentTimeout() {
            return agentTimeout;
        }

        public int getRetryCount() {
            return retryCount;
        }
    }
}
