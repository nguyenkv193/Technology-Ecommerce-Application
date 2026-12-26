package com.project.techstore.recommendation.service;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.project.techstore.behavior.dto.UserInteractionExportDto;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import java.net.http.HttpClient;
import java.time.Duration;
import java.util.List;
import java.util.concurrent.CancellationException;

@Component
public class AiRecommendationClient {
    private final RestClient client;

    public AiRecommendationClient(RestClient.Builder builder,
                                  @Value("${ai.service-url:http://localhost:8001/api/v1}") String serviceUrl,
                                  @Value("${ai.timeout-ms:1500}") int timeoutMs) {
        var timeout = Duration.ofMillis(timeoutMs);
        var httpClient = HttpClient.newBuilder().connectTimeout(timeout).build();
        var factory = new JdkClientHttpRequestFactory(httpClient);
        // Bound the whole asynchronous request, including DNS resolution.
        factory.setReadTimeout(timeout);
        client = builder.baseUrl(serviceUrl).requestFactory(factory).build();
    }

    public List<AiItem> forUser(List<UserInteractionExportDto> interactions, int limit) {
        var body = new UserRequest(interactions.stream()
                .map(i -> new Interaction(i.getProductId(), i.getScore())).toList(), limit);
        return fetch(client.post().uri("/recommend/user?strategy=content_based").body(body));
    }

    public List<AiItem> similar(Long productId, int limit) {
        return fetch(client.get().uri("/recommend/similar/{id}?limit={limit}", productId, limit));
    }

    private List<AiItem> fetch(RestClient.RequestHeadersSpec<?> request) {
        try {
            return requireItems(request.retrieve().body(AiResult.class));
        } catch (CancellationException ex) {
            // The JDK request future can be cancelled before Spring wraps a read timeout.
            throw new RestClientException("AI recommendation request was cancelled", ex);
        }
    }

    private List<AiItem> requireItems(AiResult result) {
        if (result == null || result.recommendations() == null) {
            throw new IllegalStateException("AI returned an invalid recommendation response");
        }
        return result.recommendations().stream().map(item -> new AiItem(
                item.productId(), item.score(), item.reason(),
                item.source() != null ? item.source() : result.source()
        )).toList();
    }

    private record Interaction(@JsonProperty("product_id") Long productId, double score) {}
    private record UserRequest(List<Interaction> interactions, int limit) {}
    @JsonIgnoreProperties(ignoreUnknown = true)
    public record AiItem(@JsonProperty("product_id") Long productId, Double score, String reason, String source) {
        public AiItem(Long productId, Double score, String reason) {
            this(productId, score, reason, null);
        }
    }
    @JsonIgnoreProperties(ignoreUnknown = true)
    public record AiResult(String source, List<AiItem> recommendations) {}
}
