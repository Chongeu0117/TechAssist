package com.techchat.config;

import dev.langchain4j.memory.ChatMemory;
import dev.langchain4j.memory.chat.MessageWindowChatMemory;
import dev.langchain4j.model.chat.ChatLanguageModel;
import dev.langchain4j.model.embedding.EmbeddingModel;
import dev.langchain4j.model.openai.OpenAiChatModel;
import dev.langchain4j.model.openai.OpenAiEmbeddingModel;

import java.time.Duration;

/**
 * Configuration class for LangChain4j models and components.
 * Provides singleton access to chat models, embedding models, and memory.
 */
public class LangChain4jConfig {

    private static LangChain4jConfig instance;

    private final ChatLanguageModel chatModel;
    private final EmbeddingModel embeddingModel;
    private final AppConfig appConfig;

    private LangChain4jConfig() {
        this.appConfig = AppConfig.getInstance();

        // Initialize OpenAI Chat Model
        this.chatModel = OpenAiChatModel.builder()
                .apiKey(appConfig.getOpenAIKey())
                .modelName(appConfig.getModel()) // Fixed: use getModel() not getModelName()
                .temperature(appConfig.getTemperature())
                .maxTokens(appConfig.getMaxTokens())
                .timeout(Duration.ofSeconds(60))
                .logRequests(true)
                .logResponses(true)
                .build();

        // Initialize OpenAI Embedding Model
        this.embeddingModel = OpenAiEmbeddingModel.builder()
                .apiKey(appConfig.getOpenAIKey())
                .modelName("text-embedding-3-small")
                .timeout(Duration.ofSeconds(30))
                .logRequests(false)
                .build();

        System.out.println("✓ LangChain4j models initialized successfully");
    }

    public static LangChain4jConfig getInstance() {
        if (instance == null) {
            synchronized (LangChain4jConfig.class) {
                if (instance == null) {
                    instance = new LangChain4jConfig();
                }
            }
        }
        return instance;
    }

    /**
     * Get the ChatLanguageModel for AI conversations
     */
    public ChatLanguageModel getChatModel() {
        return chatModel;
    }

    /**
     * Get the EmbeddingModel for generating text embeddings
     */
    public EmbeddingModel getEmbeddingModel() {
        return embeddingModel;
    }

    /**
     * Create a new ChatMemory instance for managing conversation history
     *
     * @param maxMessages Maximum number of messages to retain
     * @return New ChatMemory instance
     */
    public ChatMemory createChatMemory(int maxMessages) {
        return MessageWindowChatMemory.withMaxMessages(maxMessages);
    }

    /**
     * Create a new ChatMemory with default size (10 messages)
     */
    public ChatMemory createChatMemory() {
        return createChatMemory(10);
    }
}
