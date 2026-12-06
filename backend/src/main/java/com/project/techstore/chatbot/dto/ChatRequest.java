package com.project.techstore.chatbot.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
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
public class ChatRequest {

    @NotBlank(message = "Nội dung câu hỏi không được để trống")
    @Size(max = 1000, message = "Câu hỏi tối đa 1000 ký tự")
    private String message;

    @Valid
    @Size(max = 10, message = "Lịch sử hội thoại tối đa 10 tin nhắn gần nhất")
    @Builder.Default
    private List<ChatMessageDto> history = new ArrayList<>();
}
