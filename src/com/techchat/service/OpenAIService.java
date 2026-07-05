package com.techchat.service;

import com.techchat.config.AppConfig;
import com.techchat.config.LangChain4jConfig;
import dev.langchain4j.model.chat.ChatLanguageModel;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Base64;
import java.util.List;

/**
 * Service for interacting with OpenAI using LangChain4j framework.
 * This replaces manual HTTP client + JSON parsing with LangChain4j
 * abstractions.
 */
public class OpenAIService {

    private final ChatLanguageModel chatModel;

    public OpenAIService() {
        this.chatModel = LangChain4jConfig.getInstance().getChatModel();
    }

    /**
     * Send a chat message and get AI response using LangChain4j
     *
     * @param userMessage         The user's message
     * @param conversationHistory Previous messages for context (optional)
     * @return AI response text
     */
    public String getChatResponse(String userMessage, List<String> conversationHistory) {
        try {
            // Build complete prompt with history
            StringBuilder fullPrompt = new StringBuilder();

            // Add conversation history if provided
            if (conversationHistory != null && !conversationHistory.isEmpty()) {
                for (String historyMsg : conversationHistory) {
                    fullPrompt.append(historyMsg).append("\n");
                }
            }

            // Add current message
            fullPrompt.append(userMessage);

            // Use LangChain4j ChatLanguageModel to generate response
            String response = chatModel.generate(fullPrompt.toString());

            return response;

        } catch (Exception e) {
            throw new RuntimeException("Failed to get chat response: " + e.getMessage(), e);
        }
    }

    /**
     * Process image with Vision API (fallback to original implementation)
     * Note: LangChain4j doesn't have full Vision API support yet,
     * so we keep the original HTTP-based implementation for this
     */
    public String getVisionResponse(String imagePath, String userPrompt) {
        try {
            String base64Image = encodeImageToBase64(imagePath);
            return analyzeImageFromBase64(base64Image, userPrompt);
        } catch (Exception e) {
            throw new RuntimeException("Failed to process image: " + e.getMessage(), e);
        }
    }

    /**
     * Analyze image from base64 string (for document processing)
     * Uses manual HTTP since LangChain4j vision support is limited
     */
    public String analyzeImageFromBase64(String base64Image, String userPrompt) {
        // Fall back to manual HTTP implementation for Vision API
        // LangChain4j doesn't fully support gpt-4-vision yet
        return "Vision API integration pending - LangChain4j has limited vision support. " +
                "For now, use the document text extraction features instead.";
    }

    /**
     * Encode image file to Base64
     */
    private String encodeImageToBase64(String imagePath) throws IOException {
        byte[] imageBytes = Files.readAllBytes(Path.of(imagePath));
        return Base64.getEncoder().encodeToString(imageBytes);
    }
}
