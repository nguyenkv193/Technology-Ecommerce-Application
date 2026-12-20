package com.project.techstore.chatbot.controller;

import com.project.techstore.chatbot.dto.ChatReindexResponse;
import com.project.techstore.chatbot.dto.ChatRequest;
import com.project.techstore.chatbot.dto.ChatResponse;
import com.project.techstore.chatbot.service.ChatbotRagService;
import com.project.techstore.chatbot.service.ChatbotRateLimiter;
import com.project.techstore.common.response.ApiResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/chat")
@RequiredArgsConstructor
@Tag(name = "Chatbot RAG", description = "API tư vấn sản phẩm, giá bán và tồn kho bằng RAG")
public class ChatController {

    private final ChatbotRagService chatbotRagService;
    private final ChatbotRateLimiter rateLimiter;

    @PostMapping
    @Operation(summary = "Gửi câu hỏi tới chatbot tư vấn sản phẩm")
    public ResponseEntity<ApiResponse<ChatResponse>> chat(
            @Valid @RequestBody ChatRequest request,
            Authentication authentication,
            HttpServletRequest httpRequest
    ) {
        String rateKey = resolveRateLimitKey(authentication, httpRequest);
        rateLimiter.checkAllowed(rateKey);
        return ResponseEntity.ok(ApiResponse.success(chatbotRagService.chat(request)));
    }

    @PostMapping("/reindex")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Đồng bộ lại vector embedding sản phẩm (chỉ Admin)")
    public ResponseEntity<ApiResponse<ChatReindexResponse>> reindex() {
        return ResponseEntity.ok(ApiResponse.success("Đã cập nhật vector embedding sản phẩm", chatbotRagService.reindexAllProducts()));
    }

    private String resolveRateLimitKey(Authentication authentication, HttpServletRequest request) {
        if (authentication != null && authentication.isAuthenticated() && !"anonymousUser".equals(authentication.getName())) {
            return "user:" + authentication.getName();
        }
        String forwarded = request.getHeader("X-Forwarded-For");
        String ip = (forwarded != null && !forwarded.isBlank())
                ? forwarded.split(",")[0].trim()
                : request.getRemoteAddr();
        return "ip:" + ip;
    }
}
