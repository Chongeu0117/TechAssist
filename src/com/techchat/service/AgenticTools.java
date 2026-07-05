package com.techchat.service;

import com.techchat.model.Article;
import com.techchat.model.KnowledgeBase;
import dev.langchain4j.agent.tool.Tool;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Agentic tools that the AI can autonomously use.
 * These tools enable Component #10: Agentic Control.
 * 
 * LangChain4j will automatically decide when to call these methods
 * based on the user's query and the tool descriptions.
 */
public class AgenticTools {

    private final KnowledgeBase knowledgeBase;

    public AgenticTools(KnowledgeBase knowledgeBase) {
        this.knowledgeBase = knowledgeBase;
    }

    /**
     * Search the knowledge base for relevant articles
     * 
     * @param query The search query
     * @return List of matching article titles and summaries
     */
    @Tool("Search the knowledge base for articles matching the given query. " +
            "Use this when the user asks about specific topics or needs information from the documentation.")
    public String searchKnowledgeBase(String query) {
        try {
            System.out.println("🔧 Tool called: searchKnowledgeBase(\"" + query + "\")");

            List<Article> results = knowledgeBase.semanticSearch(query, 5);

            if (results.isEmpty()) {
                return "No articles found matching the query: " + query;
            }

            StringBuilder response = new StringBuilder();
            response.append("Found ").append(results.size()).append(" relevant articles:\n\n");

            for (int i = 0; i < results.size(); i++) {
                Article article = results.get(i);
                response.append((i + 1)).append(". ")
                        .append(article.getTitle()).append("\n")
                        .append("   Summary: ")
                        .append(article.getContent().substring(
                                0, Math.min(150, article.getContent().length())))
                        .append("...\n\n");
            }

            return response.toString();

        } catch (Exception e) {
            return "Error searching knowledge base: " + e.getMessage();
        }
    }

    /**
     * Get detailed metadata about a specific document
     * 
     * @param title The article title
     * @return Document metadata and full content
     */
    @Tool("Get detailed information about a specific document by its title. " +
            "Use this when the user asks for details about a particular article or document.")
    public String getDocumentMetadata(String title) {
        System.out.println("🔧 Tool called: getDocumentMetadata(\"" + title + "\")");

        Article article = knowledgeBase.findArticleByTitle(title);

        if (article == null) {
            // Try searching for similar titles
            List<Article> allArticles = knowledgeBase.getAllArticles();
            List<String> similarTitles = allArticles.stream()
                    .filter(a -> a.getTitle().toLowerCase().contains(title.toLowerCase()))
                    .map(Article::getTitle)
                    .limit(5)
                    .collect(Collectors.toList());

            if (!similarTitles.isEmpty()) {
                return "Article not found. Did you mean one of these?\n" +
                        String.join("\n", similarTitles);
            }

            return "Article not found: " + title;
        }

        StringBuilder metadata = new StringBuilder();
        metadata.append("Title: ").append(article.getTitle()).append("\n");
        metadata.append("Author: ").append(article.getAuthor() != null ? article.getAuthor() : "Unknown").append("\n");
        metadata.append("Created: ").append(article.getCreatedAt()).append("\n");
        metadata.append("Tags: ").append(String.join(", ", article.getTags())).append("\n\n");
        metadata.append("Content:\n").append(article.getContent());

        return metadata.toString();
    }

    /**
     * List all available documents in the knowledge base
     * 
     * @return List of all document titles
     */
    @Tool("List all documents currently in the knowledge base. " +
            "Use this when the user wants to know what documentation is available.")
    public String listAllDocuments() {
        System.out.println("🔧 Tool called: listAllDocuments()");

        List<Article> articles = knowledgeBase.getAllArticles();

        if (articles.isEmpty()) {
            return "The knowledge base is currently empty.";
        }

        StringBuilder list = new StringBuilder();
        list.append("Knowledge Base contains ").append(articles.size()).append(" documents:\n\n");

        for (int i = 0; i < articles.size(); i++) {
            Article article = articles.get(i);
            list.append((i + 1)).append(". ")
                    .append(article.getTitle())
                    .append(" [").append(String.join(", ", article.getTags())).append("]\n");
        }

        return list.toString();
    }

    /**
     * Get statistics about the knowledge base
     * 
     * @return Knowledge base statistics
     */
    @Tool("Get statistics about the knowledge base including document count and available tags. " +
            "Use this when the user asks about the size or organization of the knowledge base.")
    public String getKnowledgeBaseStats() {
        System.out.println("🔧 Tool called: getKnowledgeBaseStats()");

        List<Article> articles = knowledgeBase.getAllArticles();
        int embeddingCount = knowledgeBase.getEmbeddingCount();

        // Collect all unique tags
        List<String> allTags = articles.stream()
                .flatMap(a -> a.getTags().stream())
                .distinct()
                .sorted()
                .collect(Collectors.toList());

        StringBuilder stats = new StringBuilder();
        stats.append("Knowledge Base Statistics:\n\n");
        stats.append("Total Documents: ").append(articles.size()).append("\n");
        stats.append("Total Chunks (indexed): ").append(embeddingCount).append("\n");
        stats.append("Available Tags: ").append(String.join(", ", allTags)).append("\n");

        return stats.toString();
    }
}
