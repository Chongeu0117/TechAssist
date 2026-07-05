package com.techchat.service;

import com.techchat.config.LangChain4jConfig;
import dev.langchain4j.data.embedding.Embedding;
import dev.langchain4j.data.segment.TextSegment;
import dev.langchain4j.model.embedding.EmbeddingModel;
import dev.langchain4j.model.output.Response;

import java.util.ArrayList;
import java.util.List;

/**
 * Service for generating embeddings using LangChain4j's EmbeddingModel.
 * This replaces the manual HTTP-based OpenAI embedding integration.
 */
public class EmbeddingService {

    private final EmbeddingModel embeddingModel;
    private static final int EMBEDDING_DIMENSION = 1536;

    public EmbeddingService() {
        this.embeddingModel = LangChain4jConfig.getInstance().getEmbeddingModel();
    }

    /**
     * Generate embedding for a single text
     *
     * @param text The text to embed
     * @return Vector representation (1536 dimensions)
     * @throws Exception if embedding generation fails
     */
    public double[] generateEmbedding(String text) throws Exception {
        if (text == null || text.trim().isEmpty()) {
            throw new IllegalArgumentException("Text cannot be empty");
        }

        try {
            // Use LangChain4j to generate embedding
            Response<Embedding> response = embeddingModel.embed(text);
            Embedding embedding = response.content();

            // Convert float array to double array
            float[] floatVector = embedding.vector();
            double[] doubleVector = new double[floatVector.length];
            for (int i = 0; i < floatVector.length; i++) {
                doubleVector[i] = floatVector[i];
            }

            System.out.println("✓ Generated embedding with " + doubleVector.length + " dimensions");
            return doubleVector;

        } catch (Exception e) {
            throw new Exception("Failed to generate embedding: " + e.getMessage(), e);
        }
    }

    /**
     * Generate embeddings for multiple texts in batch
     * More efficient than calling generateEmbedding multiple times
     */
    public List<double[]> generateEmbeddingsBatch(List<String> texts) throws Exception {
        if (texts == null || texts.isEmpty()) {
            return new ArrayList<>();
        }

        List<double[]> embeddings = new ArrayList<>();

        // Convert strings to TextSegments
        List<TextSegment> segments = new ArrayList<>();
        for (String text : texts) {
            if (text != null && !text.trim().isEmpty()) {
                segments.add(TextSegment.from(text));
            }
        }

        try {
            // Use LangChain4j to embed all segments at once
            Response<List<Embedding>> response = embeddingModel.embedAll(segments);
            List<Embedding> embeddingList = response.content();

            // Convert to double arrays
            for (Embedding embedding : embeddingList) {
                float[] floatVector = embedding.vector();
                double[] doubleVector = new double[floatVector.length];
                for (int i = 0; i < floatVector.length; i++) {
                    doubleVector[i] = floatVector[i];
                }
                embeddings.add(doubleVector);
            }

            System.out.println("✓ Generated " + embeddings.size() + " embeddings in batch");
            return embeddings;

        } catch (Exception e) {
            throw new Exception("Failed to generate batch embeddings: " + e.getMessage(), e);
        }
    }

    /**
     * Get the expected embedding dimension
     */
    public static int getEmbeddingDimension() {
        return EMBEDDING_DIMENSION;
    }
}
