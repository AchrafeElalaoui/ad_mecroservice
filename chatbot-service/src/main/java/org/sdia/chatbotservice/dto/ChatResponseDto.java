package org.sdia.chatbotservice.dto;

import java.util.List;

public class ChatResponseDto {
    private String answer;
    private List<SourceDocumentDto> sources;

    public ChatResponseDto(String answer, List<SourceDocumentDto> sources) {
        this.answer = answer;
        this.sources = sources;
    }

    public String getAnswer() {
        return answer;
    }

    public void setAnswer(String answer) {
        this.answer = answer;
    }

    public List<SourceDocumentDto> getSources() {
        return sources;
    }

    public void setSources(List<SourceDocumentDto> sources) {
        this.sources = sources;
    }
}
