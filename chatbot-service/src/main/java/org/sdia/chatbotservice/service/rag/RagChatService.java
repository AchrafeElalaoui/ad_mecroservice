package org.sdia.chatbotservice.service.rag;

import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.chat.prompt.PromptTemplate;
import org.springframework.ai.document.Document;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.sdia.chatbotservice.dto.ChatRequest;
import org.sdia.chatbotservice.dto.ChatResponseDto;
import org.sdia.chatbotservice.dto.SourceDocumentDto;

import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class RagChatService {

    private final VectorStore vectorStore;
    private final ChatModel chatModel;
    private final PromptTemplate promptTemplate;
    private final int defaultTopK;
    private final double defaultSimilarityThreshold;

    public RagChatService(VectorStore vectorStore,
                          ChatModel chatModel,
                          @Value("${chatbot.prompt-template}") String promptTemplate,
                          @Value("${chatbot.search.default-top-k}") int defaultTopK,
                          @Value("${chatbot.search.default-similarity-threshold}") double defaultSimilarityThreshold) {
        this.vectorStore = vectorStore;
        this.chatModel = chatModel;
        this.promptTemplate = new PromptTemplate(promptTemplate);
        this.defaultTopK = defaultTopK;
        this.defaultSimilarityThreshold = defaultSimilarityThreshold;
    }

    public ChatResponseDto ask(ChatRequest request) {
        int topK = request.getTopK() == null ? defaultTopK : request.getTopK();
        double similarity = request.getSimilarityThreshold() == null
                ? defaultSimilarityThreshold : request.getSimilarityThreshold();

        SearchRequest searchRequest = SearchRequest.builder()
                .query(request.getQuestion())
                .topK(topK)
                .similarityThreshold(similarity)
                .build();

        List<Document> similarDocuments = vectorStore.similaritySearch(searchRequest);

        String context = similarDocuments.isEmpty()
                ? "Aucune information pertinente n'a été trouvée dans la base documentaire."
                : similarDocuments.stream()
                .map(Document::getText)
                .collect(Collectors.joining("\n---\n"));

        Map<String, Object> variables = new HashMap<>();
        variables.put("question", request.getQuestion());
        variables.put("context", context);
        Prompt prompt = promptTemplate.create(variables);

        ChatResponse chatResponse = chatModel.call(prompt);
        String answer = chatResponse.getResult() != null
                ? chatResponse.getResult().getOutput().getText()
                : "";

        List<SourceDocumentDto> sources = similarDocuments.stream()
                .map(doc -> new SourceDocumentDto(
                        (String) doc.getMetadata().getOrDefault("documentId", "n/a"),
                        ((String) doc.getMetadata().getOrDefault("source", "document")).toLowerCase(Locale.FRENCH),
                        summarize(doc.getText())))
                .toList();

        return new ChatResponseDto(answer, sources);
    }

    private String summarize(String content) {
        final int maxLength = 280;
        String trimmed = content.replaceAll("\\s+", " ").trim();
        if (trimmed.length() <= maxLength) {
            return trimmed;
        }
        return trimmed.substring(0, maxLength) + "...";
    }
}
