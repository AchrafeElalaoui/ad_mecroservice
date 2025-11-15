package org.sdia.chatbotservice.config;

import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.embedding.EmbeddingModel;
import org.springframework.ai.ollama.OllamaChatModel;
import org.springframework.ai.ollama.OllamaEmbeddingModel;
import org.springframework.ai.openai.OpenAiChatModel;
import org.springframework.ai.openai.OpenAiEmbeddingModel;
import org.springframework.ai.vectorstore.SimpleVectorStore;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.ai.vertexai.embedding.text.VertexAiTextEmbeddingModel;
import org.springframework.ai.vertexai.gemini.VertexAiGeminiChatModel;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;

import java.util.Locale;

@Configuration
public class AiConfiguration {

    @Bean
    @Primary
    public EmbeddingModel embeddingModel(ObjectProvider<OpenAiEmbeddingModel> openAiProvider,
                                         ObjectProvider<OllamaEmbeddingModel> ollamaProvider,
                                         ObjectProvider<VertexAiTextEmbeddingModel> vertexAiProvider,
                                         @Value("${chatbot.embedding-provider:openai}") String providerPreference) {
        EmbeddingModel openAi = openAiProvider.getIfAvailable();
        EmbeddingModel ollama = ollamaProvider.getIfAvailable();
        EmbeddingModel vertex = vertexAiProvider.getIfAvailable();
        String normalized = providerPreference.toLowerCase(Locale.ROOT);
        if (isGemini(normalized) && vertex != null) {
            return vertex;
        }
        if ("ollama".equals(normalized) && ollama != null) {
            return ollama;
        }
        if ("openai".equals(normalized) && openAi != null) {
            return openAi;
        }
        if (vertex != null) {
            return vertex;
        }
        if (openAi != null) {
            return openAi;
        }
        if (ollama != null) {
            return ollama;
        }
        throw new IllegalStateException("No embedding model provider is configured.");
    }

    @Bean
    @Primary
    public ChatModel chatModel(ObjectProvider<OpenAiChatModel> openAiProvider,
                               ObjectProvider<OllamaChatModel> ollamaProvider,
                               ObjectProvider<VertexAiGeminiChatModel> vertexAiProvider,
                               @Value("${chatbot.chat-provider:openai}") String providerPreference) {
        ChatModel openAi = openAiProvider.getIfAvailable();
        ChatModel ollama = ollamaProvider.getIfAvailable();
        ChatModel vertex = vertexAiProvider.getIfAvailable();
        String normalized = providerPreference.toLowerCase(Locale.ROOT);
        if (isGemini(normalized) && vertex != null) {
            return vertex;
        }
        if ("ollama".equals(normalized) && ollama != null) {
            return ollama;
        }
        if ("openai".equals(normalized) && openAi != null) {
            return openAi;
        }
        if (vertex != null) {
            return vertex;
        }
        if (openAi != null) {
            return openAi;
        }
        if (ollama != null) {
            return ollama;
        }
        throw new IllegalStateException("No chat model provider is configured.");
    }

    @Bean
    public VectorStore vectorStore(EmbeddingModel embeddingModel) {
        return SimpleVectorStore.builder(embeddingModel).build();
    }

    private boolean isGemini(String normalizedProvider) {
        return "gemini".equals(normalizedProvider) || "google".equals(normalizedProvider) || "vertex".equals(normalizedProvider);
    }
}
