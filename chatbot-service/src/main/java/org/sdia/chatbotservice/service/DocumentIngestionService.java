package org.sdia.chatbotservice.service;

import org.apache.pdfbox.Loader;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;
import org.springframework.ai.document.Document;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.io.InputStream;
import java.time.Instant;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Service
public class DocumentIngestionService {

    private final VectorStore vectorStore;
    private final int maxChunkChars;
    private final int overlapChars;

    public DocumentIngestionService(VectorStore vectorStore,
                                    @Value("${chatbot.text-splitter.max-tokens}") int maxChunkChars,
                                    @Value("${chatbot.text-splitter.overlap-tokens}") int overlapChars) {
        this.vectorStore = vectorStore;
        if (overlapChars >= maxChunkChars) {
            throw new IllegalArgumentException("L'overlap doit être inférieur à la taille d'un segment.");
        }
        this.maxChunkChars = maxChunkChars;
        this.overlapChars = overlapChars;
    }

    public IngestionResult ingest(String filename, InputStream pdfStream) throws IOException {
        String fullText = extractText(pdfStream);
        if (fullText == null || fullText.isBlank()) {
            throw new IllegalArgumentException("Le document fourni est vide ou illisible.");
        }

        String documentId = UUID.randomUUID().toString();
        Map<String, Object> metadata = new HashMap<>();
        metadata.put("documentId", documentId);
        metadata.put("source", filename);
        metadata.put("ingestedAt", Instant.now().toString());

        Document document = new Document(fullText, metadata);
        List<Document> chunks = splitIntoChunks(document);
        vectorStore.add(chunks);

        return new IngestionResult(documentId, chunks.size());
    }

    private String extractText(InputStream pdfStream) throws IOException {
        byte[] content = pdfStream.readAllBytes();
        try (PDDocument document = Loader.loadPDF(content)) {
            PDFTextStripper stripper = new PDFTextStripper();
            return stripper.getText(document);
        }
    }

    private List<Document> splitIntoChunks(Document document) {
        List<Document> chunks = new ArrayList<>();
        String text = document.getText();
        int start = 0;
        int chunkIndex = 0;

        while (start < text.length()) {
            int end = Math.min(text.length(), start + maxChunkChars);
            String chunkText = text.substring(start, end);
            Map<String, Object> metadata = new HashMap<>(document.getMetadata());
            metadata.put("chunkIndex", chunkIndex++);
            chunks.add(new Document(chunkText, metadata));
            if (end >= text.length()) {
                break;
            }
            start = Math.max(0, end - overlapChars);
        }
        return chunks;
    }

    public record IngestionResult(String documentId, int chunkCount) {
    }
}
