package org.sdia.chatbotservice.dto;

public class DocumentIngestionResponse {

    private String documentId;
    private int chunkCount;
    private String message;

    public DocumentIngestionResponse(String documentId, int chunkCount, String message) {
        this.documentId = documentId;
        this.chunkCount = chunkCount;
        this.message = message;
    }

    public String getDocumentId() {
        return documentId;
    }

    public void setDocumentId(String documentId) {
        this.documentId = documentId;
    }

    public int getChunkCount() {
        return chunkCount;
    }

    public void setChunkCount(int chunkCount) {
        this.chunkCount = chunkCount;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }
}
