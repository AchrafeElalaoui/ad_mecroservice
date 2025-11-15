package org.sdia.chatbotservice.dto;

public class SourceDocumentDto {

    private String documentId;
    private String source;
    private String snippet;

    public SourceDocumentDto(String documentId, String source, String snippet) {
        this.documentId = documentId;
        this.source = source;
        this.snippet = snippet;
    }

    public String getDocumentId() {
        return documentId;
    }

    public void setDocumentId(String documentId) {
        this.documentId = documentId;
    }

    public String getSource() {
        return source;
    }

    public void setSource(String source) {
        this.source = source;
    }

    public String getSnippet() {
        return snippet;
    }

    public void setSnippet(String snippet) {
        this.snippet = snippet;
    }
}
