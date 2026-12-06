package com.project.techstore.chatbot.service;

import com.project.techstore.chatbot.config.ChatbotProperties;
import com.project.techstore.common.exception.AppException;
import com.project.techstore.common.exception.ErrorCode;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Giới hạn tần suất gọi API chatbot theo IP/User để bảo vệ quota API LLM bên ngoài.
 */
@Component
@RequiredArgsConstructor
public class ChatbotRateLimiter {

    private static final long WINDOW_MS = 60_000L;

    private final ChatbotProperties properties;
    private final ConcurrentHashMap<String, Deque<Long>> requestBuckets = new ConcurrentHashMap<>();

    public void checkAllowed(String key) {
        int limit = Math.max(1, properties.getRateLimitPerMinute());
        long now = System.currentTimeMillis();
        Deque<Long> timestamps = requestBuckets.computeIfAbsent(key, ignored -> new ArrayDeque<>());

        synchronized (timestamps) {
            while (!timestamps.isEmpty() && now - timestamps.peekFirst() > WINDOW_MS) {
                timestamps.pollFirst();
            }
            if (timestamps.size() >= limit) {
                throw new AppException(ErrorCode.INVALID_REQUEST,
                        "Bạn đang gửi tin nhắn quá nhanh, vui lòng thử lại sau ít phút.");
            }
            timestamps.addLast(now);
        }
    }
}
