package org.sdia.chatbotservice.controller;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;
import org.sdia.chatbotservice.dto.ChatRequest;
import org.sdia.chatbotservice.dto.ChatResponseDto;
import org.sdia.chatbotservice.dto.DocumentIngestionResponse;
import org.sdia.chatbotservice.service.DocumentIngestionService;
import org.sdia.chatbotservice.service.rag.RagChatService;

import java.io.IOException;
import java.io.InputStream;

@RestController
@RequestMapping("/api/chatbot")
public class ChatController {

    private final RagChatService ragChatService;
    private final DocumentIngestionService ingestionService;

    public ChatController(RagChatService ragChatService, DocumentIngestionService ingestionService) {
        this.ragChatService = ragChatService;
        this.ingestionService = ingestionService;
    }

    @PostMapping("/ask")
    public ChatResponseDto ask(@Valid @RequestBody ChatRequest request) {
        return ragChatService.ask(request);
    }

    @PostMapping(value = "/documents", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public DocumentIngestionResponse ingest(@RequestParam("file") MultipartFile file) {
        if (file.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Le fichier PDF est requis.");
        }

        try (InputStream inputStream = file.getInputStream()) {
            DocumentIngestionService.IngestionResult result = ingestionService.ingest(file.getOriginalFilename(),
                    inputStream);
            return new DocumentIngestionResponse(
                    result.documentId(),
                    result.chunkCount(),
                    "Document indexé avec succès.");
        } catch (IOException ex) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Erreur lors de la lecture du PDF", ex);
        }
    }
}
