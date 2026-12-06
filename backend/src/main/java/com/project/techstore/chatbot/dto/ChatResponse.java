package com.project.techstore.chatbot.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ChatResponse {

    private String reply;

    @Builder.Default
    private List<ChatProductCardDto> products = new ArrayList<>();

    /**
     * "rag" khi có LLM + RAG, "fallback" khi chỉ dùng tìm kiếm DB (chưa cấu hình API key hoặc API ngoài lỗi).
     */
    private String mode;
}
