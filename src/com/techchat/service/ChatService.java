package com.techchat.service;

import com.techchat.config.LangChain4jConfig;
import com.techchat.model.*;

import dev.langchain4j.memory.ChatMemory;
import dev.langchain4j.model.chat.ChatLanguageModel;
import dev.langchain4j.service.AiServices;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * Chat service using LangChain4j for RAG and agentic capabilities.
 * This replaces manual RAG pipeline with framework-based implementation.
 */
public class ChatService {

    private static KnowledgeBase sharedKnowledgeBase;
    private RAGConfig ragConfig;
    private ChatSession currentSession;
    private ChatMemory chatMemory;
    private Assistant assistant;
    private AgenticTools agenticTools;

    /**
     * AI Assistant interface for LangChain4j AiServices
     * SystemMessage provides persistent instructions across all messages
     */
    interface Assistant {
        @dev.langchain4j.service.SystemMessage("""
                You are TechAssist, a helpful AI assistant with access to a knowledge base.
                When context is provided, use it to answer accurately.
                When no context is available, answer from your general knowledge.
                Always provide complete, helpful answers.
                Never ask if the user wants you to search for related topics - just answer directly.
                """)
        String chat(String userMessage);
    }

    public ChatService() {
        if (sharedKnowledgeBase == null) {
            sharedKnowledgeBase = new KnowledgeBase("kb_1", "Technical Knowledge Base",
                    "A knowledge base for technical questions");
            seedSampleArticles();
            initializeEmbeddings();
        }
        this.ragConfig = new RAGConfig();
        this.agenticTools = new AgenticTools(sharedKnowledgeBase);
        initializeLangChain4jAssistant();
    }

    /**
     * Initialize LangChain4j AI Assistant with tools and RAG
     */
    private void initializeLangChain4jAssistant() {
        // Create chat memory for conversation context
        this.chatMemory = LangChain4jConfig.getInstance().createChatMemory(10);

        // Get chat model
        ChatLanguageModel chatModel = LangChain4jConfig.getInstance().getChatModel();

        // Build AI Services with agentic tools
        this.assistant = AiServices.builder(Assistant.class)
                .chatLanguageModel(chatModel)
                .chatMemory(chatMemory)
                .tools(agenticTools) // Enable agentic tools
                .build();

        System.out.println("✓ LangChain4j Assistant initialized with agentic tools");
    }

    /**
     * Initialize the embedding system for RAG
     */
    private void initializeEmbeddings() {
        try {
            System.out.println("Initializing RAG system...");
            sharedKnowledgeBase.loadEmbeddings("embeddings_store.json");
            int chunks = sharedKnowledgeBase.getEmbeddingCount();
            System.out.println("Loaded existing embeddings: " + chunks + " chunks");

            if (chunks == 0) {
                System.out.println("Embedding file is empty. Reindexing...");
                sharedKnowledgeBase.reindexAll();
                sharedKnowledgeBase.saveEmbeddings("embeddings_store.json");
                System.out.println("Reindexing complete: " + sharedKnowledgeBase.getEmbeddingCount() + " chunks");
            }
        } catch (Exception e) {
            System.out.println("No existing embeddings found. Indexing articles...");
            try {
                sharedKnowledgeBase.reindexAll();
                sharedKnowledgeBase.saveEmbeddings("embeddings_store.json");
                System.out.println("Initial indexing complete: " + sharedKnowledgeBase.getEmbeddingCount() + " chunks");
            } catch (Exception ex) {
                System.err.println("Failed to index articles: " + ex.getMessage());
                System.err.println("Will fall back to keyword search");
            }
        }
    }

    /**
     * Get shared knowledge base (accessible from anywhere)
     */
    public static KnowledgeBase getSharedKnowledgeBase() {
        if (sharedKnowledgeBase == null) {
            sharedKnowledgeBase = new KnowledgeBase("kb_1", "Technical Knowledge Base",
                    "A knowledge base for technical questions");
        }
        return sharedKnowledgeBase;
    }

    private void seedSampleArticles() {
        List<String> tags1 = new ArrayList<>();
        tags1.add("java");
        tags1.add("oop");

        List<String> tags2 = new ArrayList<>();
        tags2.add("javafx");
        tags2.add("ui");

        List<String> tags3 = new ArrayList<>();
        tags3.add("fruit");
        tags3.add("food");

        sharedKnowledgeBase.addArticle(new Article(
                "art_1",
                "What is JavaFX?",
                "JavaFX is a framework for building Java desktop UIs.",
                tags2));

        sharedKnowledgeBase.addArticle(new Article(
                "art_2",
                "What is OOP?",
                "Object-Oriented Programming is a paradigm based on objects and classes.",
                tags1));

        sharedKnowledgeBase.addArticle(new Article(
                "art_3",
                "Blue_Banana_Article",
                "A banana is typically yellow when ripe. Bananas are a popular fruit known for their curved shape and sweet taste. They grow in tropical climates and are rich in potassium.",
                tags3));
    }

    public void startNewSession(EndUser user) {
        String sessionId = "sess_" + UUID.randomUUID();
        this.currentSession = new ChatSession(sessionId, user, sharedKnowledgeBase);
        currentSession.start();

        // Reset chat memory for new session
        this.chatMemory = LangChain4jConfig.getInstance().createChatMemory(10);

        // Recreate assistant with fresh memory
        initializeLangChain4jAssistant();
    }

    public ChatSession getCurrentSession() {
        return currentSession;
    }

    /**
     * Save the current session to history (only if it has messages)
     */
    public void saveCurrentSession() {
        if (currentSession != null) {
            ConversationManager.getInstance().registerSession(currentSession);
        }
    }

    /**
     * Main method using LangChain4j RAG + Agentic Tools
     */
    public String handleUserMessage(String userInput) {
        if (currentSession == null) {
            throw new IllegalStateException("No active chat session.");
        }

        long startTime = System.currentTimeMillis();

        Message userMsg = new Message(userInput, true);
        currentSession.addMessage(userMsg);

        // Track query in analytics
        AnalyticsService.getInstance().logQuery(
                userInput,
                currentSession.getUser() != null ? currentSession.getUser().getUserId() : "unknown",
                currentSession.getSessionId(),
                0);

        // Search knowledge base for context
        List<Article> related;
        try {
            related = sharedKnowledgeBase.semanticSearch(userInput, ragConfig.getTopK());
            System.out.println("=== SEMANTIC SEARCH DEBUG ===");
            System.out.println("Query: " + userInput);
            System.out.println("Found articles: " + related.size());
            for (Article a : related) {
                System.out.println("  - " + a.getTitle());
            }
        } catch (Exception e) {
            System.err.println("Semantic search failed, using keyword search: " + e.getMessage());
            related = sharedKnowledgeBase.searchArticles(userInput);
            System.out.println("=== KEYWORD SEARCH FALLBACK ===");
            System.out.println("Found articles: " + related.size());
        }

        // Build user message with optional RAG context
        // System instructions are in @SystemMessage - don't resend them!
        String userMessage;

        if (!related.isEmpty()) {
            // Prepend knowledge base context to user's question
            StringBuilder msg = new StringBuilder();
            msg.append("[Context from knowledge base]\n");
            for (Article a : related) {
                msg.append("Article: ").append(a.getTitle()).append("\n");
                msg.append(a.getContent()).append("\n\n");
            }
            msg.append("Question: ").append(userInput);
            userMessage = msg.toString();
        } else {
            // No context - send user's question directly
            userMessage = userInput;
        }

        // Get AI response using LangChain4j (with agentic tools)
        String botText;
        Message botMsg;
        boolean aiCallSuccessful = true;
        String errorMessage = null;

        try {
            // Send only user message - ChatMemory preserves conversation automatically
            String rawResponse = assistant.chat(userMessage);

            // Add citations
            if (!related.isEmpty()) {
                botText = addCitations(rawResponse, related);
            } else {
                botText = rawResponse +
                        "\n\n💡 Note: I couldn't find any relevant articles in the knowledge base for this query. " +
                        "My response is based on general knowledge and may not reflect your specific documentation.";
            }

            botMsg = new Message(botText, false);
            for (Article article : related) {
                botMsg.addCitedSource(article.getTitle());
            }

        } catch (Exception e) {
            aiCallSuccessful = false;
            errorMessage = e.getMessage();

            botText = "Sorry, I encountered an error: " + e.getMessage() +
                    "\n\nFalling back to knowledge base search...\n\n";

            if (!related.isEmpty()) {
                botText += "Here are some related articles:\n";
                for (int i = 0; i < related.size(); i++) {
                    Article a = related.get(i);
                    botText += "[" + (i + 1) + "] " + a.getTitle() + "\n";
                }
            } else {
                botText += "I couldn't find any related articles.";
            }

            botMsg = new Message(botText, false);
            for (Article article : related) {
                botMsg.addCitedSource(article.getTitle());
            }
        }

        // Log analytics
        long responseTime = System.currentTimeMillis() - startTime;
        AnalyticsService.getInstance().logAICall(
                currentSession.getUser() != null ? currentSession.getUser().getUserId() : "unknown",
                currentSession.getSessionId(),
                aiCallSuccessful,
                responseTime,
                errorMessage);

        currentSession.addMessage(botMsg);
        return botText;
    }

    /**
     * Add citation markers [1], [2], etc. to response and append source list
     */
    private String addCitations(String response, List<Article> sources) {
        if (sources.isEmpty()) {
            return response;
        }

        StringBuilder result = new StringBuilder(response);
        result.append("\n\n");
        result.append("📚 References: ");

        java.text.SimpleDateFormat yearFormat = new java.text.SimpleDateFormat("yyyy");

        for (int i = 0; i < sources.size(); i++) {
            Article article = sources.get(i);
            String author = article.getAuthor() != null ? article.getAuthor() : "Unknown Author";
            String year = article.getCreatedAt() != null ? yearFormat.format(article.getCreatedAt()) : "n.d.";
            String title = article.getTitle();

            if (i > 0) {
                result.append(" | ");
            }
            result.append("[").append(i + 1).append("] ");
            result.append(author).append(" (").append(year).append("). ");
            result.append(title).append(".");
        }

        return result.toString();
    }
}
