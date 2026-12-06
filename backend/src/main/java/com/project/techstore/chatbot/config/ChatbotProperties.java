package com.project.techstore.chatbot.config;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Getter
@Setter
@Configuration
@ConfigurationProperties(prefix = "chatbot")
public class ChatbotProperties {

    private boolean enabled;
    private String provider;
    private String apiKey;
    private String baseUrl;
    private String chatModel;
    private String embeddingModel;
    private int timeoutMs;
    private int topK;
    private int rateLimitPerMinute;

    public boolean isApiKeyConfigured() {
        return apiKey != null && !apiKey.isBlank();
    }

    public String resolvedBaseUrl() {
        if (baseUrl != null && !baseUrl.isBlank()) {
            return baseUrl.replaceAll("/+$", "");
        }
        return "openai".equalsIgnoreCase(provider)
                ? "https://api.openai.com/v1"
                : "https://generativelanguage.googleapis.com/v1beta";
    }
}
