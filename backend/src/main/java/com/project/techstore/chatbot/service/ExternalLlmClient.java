package com.project.techstore.chatbot.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.project.techstore.chatbot.config.ChatbotProperties;
import com.project.techstore.chatbot.dto.ChatMessageDto;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import java.time.Duration;
import java.util.*;

/**
 * Client gọi API LLM & Embedding bên ngoài (hỗ trợ Gemini API và OpenAI-compatible API).
 */
@Slf4j
@Service
public class ExternalLlmClient {

    private final ChatbotProperties properties;
    private final ObjectMapper objectMapper;
    private final RestClient restClient;

    public ExternalLlmClient(ChatbotProperties properties, ObjectMapper objectMapper) {
        this.properties = properties;
        this.objectMapper = objectMapper;
        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(Duration.ofMillis(Math.min(properties.getTimeoutMs(), 10000)));
        factory.setReadTimeout(Duration.ofMillis(properties.getTimeoutMs()));
        this.restClient = RestClient.builder()
                .requestFactory(factory)
                .build();
    }

    public boolean isAvailable() {
        return properties.isEnabled() && properties.isApiKeyConfigured();
    }

    public double[] embed(String text) {
        if (!isAvailable()) {
            throw new IllegalStateException("Chatbot API key chưa được cấu hình");
        }
        if ("openai".equalsIgnoreCase(properties.getProvider())) {
            return embedOpenAi(text);
        }
        return embedGemini(text);
    }

    public List<double[]> embedBatch(List<String> texts) {
        if (!isAvailable()) {
            throw new IllegalStateException("Chatbot API key chưa được cấu hình");
        }
        if (texts == null || texts.isEmpty()) {
            return List.of();
        }
        if ("openai".equalsIgnoreCase(properties.getProvider())) {
            return embedOpenAiBatch(texts);
        }
        return embedGeminiBatch(texts);
    }

    public String generateReply(String systemPrompt, List<ChatMessageDto> history, String userPrompt) {
        if (!isAvailable()) {
            throw new IllegalStateException("Chatbot API key chưa được cấu hình");
        }
        if ("openai".equalsIgnoreCase(properties.getProvider())) {
            return generateOpenAi(systemPrompt, history, userPrompt);
        }
        return generateGemini(systemPrompt, history, userPrompt);
    }

    private double[] embedGemini(String text) {
        String url = String.format("%s/models/%s:embedContent?key=%s",
                properties.resolvedBaseUrl(), properties.getEmbeddingModel(), properties.getApiKey());

        Map<String, Object> body = Map.of(
                "content", Map.of(
                        "parts", List.of(Map.of("text", text))
                )
        );

        String response = restClient.post()
                .uri(url)
                .contentType(MediaType.APPLICATION_JSON)
                .body(body)
                .retrieve()
                .body(String.class);

        try {
            JsonNode root = objectMapper.readTree(response);
            JsonNode values = root.path("embedding").path("values");
            return toDoubleArray(values);
        } catch (Exception e) {
            throw new IllegalStateException("Không đọc được embedding từ Gemini API: " + e.getMessage(), e);
        }
    }

    private List<double[]> embedGeminiBatch(List<String> texts) {
        String modelPath = "models/" + properties.getEmbeddingModel();
        String url = String.format("%s/%s:batchEmbedContents?key=%s",
                properties.resolvedBaseUrl(), modelPath, properties.getApiKey());

        List<Map<String, Object>> requests = new ArrayList<>(texts.size());
        for (String text : texts) {
            requests.add(Map.of(
                    "model", modelPath,
                    "content", Map.of("parts", List.of(Map.of("text", text)))
            ));
        }

        String response = restClient.post()
                .uri(url)
                .contentType(MediaType.APPLICATION_JSON)
                .body(Map.of("requests", requests))
                .retrieve()
                .body(String.class);

        try {
            JsonNode root = objectMapper.readTree(response);
            JsonNode embeddingsNode = root.path("embeddings");
            if (!embeddingsNode.isArray() || embeddingsNode.size() != texts.size()) {
                throw new IllegalStateException("Số lượng embedding trả về không khớp batch");
            }
            List<double[]> result = new ArrayList<>(texts.size());
            for (JsonNode item : embeddingsNode) {
                result.add(toDoubleArray(item.path("values")));
            }
            return result;
        } catch (Exception e) {
            throw new IllegalStateException("Không đọc được batch embedding từ Gemini API: " + e.getMessage(), e);
        }
    }

    private String generateGemini(String systemPrompt, List<ChatMessageDto> history, String userPrompt) {
        String url = String.format("%s/models/%s:generateContent?key=%s",
                properties.resolvedBaseUrl(), properties.getChatModel(), properties.getApiKey());

        List<Map<String, Object>> contents = new ArrayList<>();
        if (history != null) {
            for (ChatMessageDto msg : history) {
                if (msg.getContent() == null || msg.getContent().isBlank()) continue;
                String role = "assistant".equalsIgnoreCase(msg.getRole()) ? "model" : "user";
                contents.add(Map.of(
                        "role", role,
                        "parts", List.of(Map.of("text", msg.getContent()))
                ));
            }
        }
        contents.add(Map.of(
                "role", "user",
                "parts", List.of(Map.of("text", userPrompt))
        ));

        Map<String, Object> body = new LinkedHashMap<>();
        body.put("systemInstruction", Map.of("parts", List.of(Map.of("text", systemPrompt))));
        body.put("contents", contents);
        body.put("generationConfig", Map.of(
                "temperature", 0.3,
                "maxOutputTokens", 1024
        ));

        String response = restClient.post()
                .uri(url)
                .contentType(MediaType.APPLICATION_JSON)
                .body(body)
                .retrieve()
                .body(String.class);

        try {
            JsonNode root = objectMapper.readTree(response);
            JsonNode textNode = root.path("candidates").path(0)
                    .path("content").path("parts").path(0).path("text");
            if (textNode.isMissingNode() || textNode.asText().isBlank()) {
                throw new IllegalStateException("Gemini API trả về nội dung rỗng");
            }
            return textNode.asText().trim();
        } catch (Exception e) {
            throw new IllegalStateException("Không đọc được phản hồi từ Gemini API: " + e.getMessage(), e);
        }
    }

    private double[] embedOpenAi(String text) {
        String url = properties.resolvedBaseUrl() + "/embeddings";
        Map<String, Object> body = Map.of(
                "model", properties.getEmbeddingModel(),
                "input", text
        );

        String response = restClient.post()
                .uri(url)
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + properties.getApiKey())
                .contentType(MediaType.APPLICATION_JSON)
                .body(body)
                .retrieve()
                .body(String.class);

        try {
            JsonNode root = objectMapper.readTree(response);
            JsonNode values = root.path("data").path(0).path("embedding");
            return toDoubleArray(values);
        } catch (Exception e) {
            throw new IllegalStateException("Không đọc được embedding từ OpenAI API: " + e.getMessage(), e);
        }
    }

    private List<double[]> embedOpenAiBatch(List<String> texts) {
        String url = properties.resolvedBaseUrl() + "/embeddings";
        Map<String, Object> body = Map.of(
                "model", properties.getEmbeddingModel(),
                "input", texts
        );

        String response = restClient.post()
                .uri(url)
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + properties.getApiKey())
                .contentType(MediaType.APPLICATION_JSON)
                .body(body)
                .retrieve()
                .body(String.class);

        try {
            JsonNode root = objectMapper.readTree(response);
            JsonNode data = root.path("data");
            if (!data.isArray() || data.size() != texts.size()) {
                throw new IllegalStateException("Số lượng embedding trả về không khớp batch");
            }
            List<double[]> result = new ArrayList<>(texts.size());
            for (JsonNode item : data) {
                result.add(toDoubleArray(item.path("embedding")));
            }
            return result;
        } catch (Exception e) {
            throw new IllegalStateException("Không đọc được batch embedding từ OpenAI API: " + e.getMessage(), e);
        }
    }

    private String generateOpenAi(String systemPrompt, List<ChatMessageDto> history, String userPrompt) {
        String url = properties.resolvedBaseUrl() + "/chat/completions";
        List<Map<String, String>> messages = new ArrayList<>();
        messages.add(Map.of("role", "system", "content", systemPrompt));
        if (history != null) {
            for (ChatMessageDto msg : history) {
                if (msg.getContent() == null || msg.getContent().isBlank()) continue;
                String role = "assistant".equalsIgnoreCase(msg.getRole()) ? "assistant" : "user";
                messages.add(Map.of("role", role, "content", msg.getContent()));
            }
        }
        messages.add(Map.of("role", "user", "content", userPrompt));

        Map<String, Object> body = new LinkedHashMap<>();
        body.put("model", properties.getChatModel());
        body.put("messages", messages);
        body.put("temperature", 0.3);
        body.put("max_tokens", 1024);

        String response = restClient.post()
                .uri(url)
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + properties.getApiKey())
                .contentType(MediaType.APPLICATION_JSON)
                .body(body)
                .retrieve()
                .body(String.class);

        try {
            JsonNode root = objectMapper.readTree(response);
            JsonNode content = root.path("choices").path(0).path("message").path("content");
            if (content.isMissingNode() || content.asText().isBlank()) {
                throw new IllegalStateException("OpenAI API trả về nội dung rỗng");
            }
            return content.asText().trim();
        } catch (Exception e) {
            throw new IllegalStateException("Không đọc được phản hồi từ OpenAI API: " + e.getMessage(), e);
        }
    }

    private double[] toDoubleArray(JsonNode arrayNode) {
        if (!arrayNode.isArray() || arrayNode.isEmpty()) {
            throw new IllegalStateException("Vector embedding rỗng");
        }
        double[] vector = new double[arrayNode.size()];
        for (int i = 0; i < arrayNode.size(); i++) {
            vector[i] = arrayNode.get(i).asDouble();
        }
        return vector;
    }
}
