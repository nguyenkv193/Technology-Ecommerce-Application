package com.project.techstore.banner;

import com.project.techstore.auth.oauth2.OAuth2LoginFailureHandler;
import com.project.techstore.auth.oauth2.OAuth2LoginSuccessHandler;
import com.project.techstore.auth.security.JwtAuthenticationFilter;
import com.project.techstore.auth.security.JwtService;
import com.project.techstore.auth.security.UserDetailsServiceImpl;
import com.project.techstore.banner.controller.BannerController;
import com.project.techstore.banner.entity.Banner;
import com.project.techstore.banner.repository.BannerRepository;
import com.project.techstore.banner.service.BannerService;
import com.project.techstore.behavior.controller.BehaviorController;
import com.project.techstore.behavior.dto.BehaviorAnalyticsResponse;
import com.project.techstore.behavior.dto.RecommendationTrainingDataPage;
import com.project.techstore.behavior.dto.UserBehaviorResponse;
import com.project.techstore.behavior.service.AiServiceKeyValidator;
import com.project.techstore.behavior.service.BehaviorService;
import com.project.techstore.chatbot.controller.ChatController;
import com.project.techstore.chatbot.dto.ChatReindexResponse;
import com.project.techstore.chatbot.dto.ChatResponse;
import com.project.techstore.chatbot.service.ChatbotRagService;
import com.project.techstore.chatbot.service.ChatbotRateLimiter;
import com.project.techstore.common.config.PasswordEncoderConfig;
import com.project.techstore.common.config.SecurityConfig;
import com.project.techstore.news.controller.TechNewsController;
import com.project.techstore.news.dto.TechNewsCrawlSummary;
import com.project.techstore.news.entity.TechNews;
import com.project.techstore.news.repository.TechNewsRepository;
import com.project.techstore.news.service.TechNewsCrawlerService;
import com.project.techstore.news.service.TechNewsService;
import com.project.techstore.recommendation.controller.RecommendationController;
import com.project.techstore.recommendation.dto.RecommendationResponse;
import com.project.techstore.recommendation.service.RecommendationService;
import com.project.techstore.user.entity.Role;
import com.project.techstore.user.entity.User;
import com.project.techstore.user.entity.UserStatus;
import com.project.techstore.user.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(
        controllers = {
                BannerController.class,
                TechNewsController.class,
                BehaviorController.class,
                RecommendationController.class,
                ChatController.class
        },
        properties = "jwt.secret=404E635266556A586E3272357538782F413F4428472B4B6250645367566B5970"
)
@Import({
        SecurityConfig.class,
        PasswordEncoderConfig.class,
        JwtAuthenticationFilter.class,
        UserDetailsServiceImpl.class,
        JwtService.class,
        BannerService.class,
        TechNewsService.class
})
class ContentAiChatFlowTest {

    @Autowired MockMvc mvc;
    @Autowired JwtService jwtService;

    @MockitoBean BannerRepository banners;
    @MockitoBean TechNewsRepository newsRepo;
    @MockitoBean TechNewsCrawlerService crawler;
    @MockitoBean BehaviorService behaviors;
    @MockitoBean AiServiceKeyValidator aiKeyValidator;
    @MockitoBean RecommendationService recommendations;
    @MockitoBean ChatbotRagService chatbot;
    @MockitoBean ChatbotRateLimiter rateLimiter;
    @MockitoBean UserRepository users;
    @MockitoBean OAuth2LoginSuccessHandler successHandler;
    @MockitoBean OAuth2LoginFailureHandler failureHandler;

    private String adminToken;
    private String userToken;

    @BeforeEach
    void setup() {
        User admin = User.builder().email("admin@example.com").fullName("Admin").role(Role.ADMIN).status(UserStatus.ACTIVE).build();
        admin.setId(1L);
        User user = User.builder().email("user@example.com").fullName("User").role(Role.USER).status(UserStatus.ACTIVE).build();
        user.setId(2L);

        when(users.findByEmail("admin@example.com")).thenReturn(Optional.of(admin));
        when(users.findByEmail("user@example.com")).thenReturn(Optional.of(user));

        adminToken = jwtService.generateAccessToken(admin);
        userToken = jwtService.generateAccessToken(user);

        Banner banner = Banner.builder().title("Hero").imageUrl("https://example.com/b.png").status("ACTIVE").position("HERO_SLIDER").clickCount(0L).build();
        banner.setId(1L);
        when(banners.findActiveBannersByPosition(anyString(), any(Instant.class))).thenReturn(List.of(banner));
        when(banners.findById(1L)).thenReturn(Optional.of(banner));
        when(banners.save(any(Banner.class))).thenAnswer(i -> {
            Banner b = i.getArgument(0);
            if (b.getId() == null) b.setId(2L);
            return b;
        });

        TechNews article = TechNews.builder().title("Tin 1").slug("tin-1").categoryTag("AI").isPublished(true).viewCount(0L).build();
        article.setId(1L);
        when(newsRepo.searchPublished(any(), any(), any(Pageable.class))).thenAnswer(i -> new PageImpl<>(List.of(article), i.getArgument(2), 1));
        when(newsRepo.findTop5ByIsPublishedTrueOrderByPublishedAtDescIdDesc()).thenReturn(List.of(article));
        when(newsRepo.findDistinctPublishedCategoryTags()).thenReturn(List.of("AI"));
        when(newsRepo.findBySlugAndIsPublishedTrue("tin-1")).thenReturn(Optional.of(article));
        when(newsRepo.findBySlugAndIsPublishedTrue("hidden")).thenReturn(Optional.empty());
        when(newsRepo.findTop5ByIsPublishedTrueAndCategoryTagAndIdNotOrderByPublishedAtDescIdDesc(any(), any())).thenReturn(List.of());
        when(newsRepo.findTop5ByIsPublishedTrueAndIdNotOrderByPublishedAtDescIdDesc(any())).thenReturn(List.of());
        when(newsRepo.findById(1L)).thenReturn(Optional.of(article));
        when(newsRepo.save(any(TechNews.class))).thenAnswer(i -> i.getArgument(0));
        when(newsRepo.searchAllForAdmin(any(), any(), any(Pageable.class))).thenAnswer(i -> new PageImpl<>(List.of(article), i.getArgument(2), 1));
        when(crawler.crawlAllSources()).thenReturn(TechNewsCrawlSummary.builder().build());

        when(behaviors.track(any(), any())).thenReturn(UserBehaviorResponse.builder().id(1L).build());
        when(behaviors.getTrendingKeywords(anyInt(), anyInt())).thenReturn(List.of());
        when(behaviors.getUserRecentBehaviors(anyLong())).thenReturn(List.of());
        when(behaviors.getAdminAnalytics(anyInt(), anyInt(), any(), any())).thenReturn(BehaviorAnalyticsResponse.builder().build());
        when(aiKeyValidator.matches("valid-key")).thenReturn(true);
        when(aiKeyValidator.matches(argThat(k -> !"valid-key".equals(k)))).thenReturn(false);
        when(behaviors.getTrainingInteractions(anyInt(), anyInt(), any())).thenReturn(new RecommendationTrainingDataPage(List.of(), 0, 10, true, Instant.now()));

        when(recommendations.forUser(any(), anyInt())).thenReturn(new RecommendationResponse("popular", "fallback", List.of()));
        when(recommendations.similar(anyLong(), anyInt())).thenReturn(new RecommendationResponse("content_based", "ai", List.of()));

        when(chatbot.chat(any())).thenReturn(ChatResponse.builder().reply("OK").products(List.of()).mode("fallback").build());
        when(chatbot.reindexAllProducts()).thenReturn(ChatReindexResponse.builder().build());
    }

    @Test
    void content01_bannerPublicClickToggleRbacAndDateValidation() throws Exception {
        mvc.perform(get("/api/v1/banners")).andExpect(status().isOk());
        mvc.perform(post("/api/v1/banners/1/click")).andExpect(status().isOk());

        String validBody = "{\"title\":\"Promo\",\"imageUrl\":\"https://example.com/p.png\",\"linkUrl\":\"/products\"}";
        mvc.perform(get("/api/v1/banners/admin").header("Authorization", "Bearer " + userToken))
                .andExpect(status().isForbidden());
        mvc.perform(post("/api/v1/banners").header("Authorization", "Bearer " + userToken)
                        .contentType(MediaType.APPLICATION_JSON).content(validBody))
                .andExpect(status().isForbidden());
        mvc.perform(patch("/api/v1/banners/1/status").header("Authorization", "Bearer " + userToken))
                .andExpect(status().isForbidden());
        mvc.perform(delete("/api/v1/banners/1").header("Authorization", "Bearer " + userToken))
                .andExpect(status().isForbidden());

        mvc.perform(post("/api/v1/banners").header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON).content(validBody))
                .andExpect(status().isCreated());
        mvc.perform(patch("/api/v1/banners/1/status").header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk());

        // CT1: startDate > endDate must return 400
        String badDates = "{\"title\":\"Bad\",\"imageUrl\":\"https://example.com/p.png\",\"linkUrl\":\"/products\","
                + "\"startDate\":\"2026-12-30T00:00:00Z\",\"endDate\":\"2026-12-01T00:00:00Z\"}";
        mvc.perform(post("/api/v1/banners").header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON).content(badDates))
                .andExpect(status().isBadRequest());
    }

    @Test
    void content02_techNewsPublishedSlugUnpublished404AndAdminRbac() throws Exception {
        mvc.perform(get("/api/v1/news")).andExpect(status().isOk());
        mvc.perform(get("/api/v1/news/featured")).andExpect(status().isOk());
        mvc.perform(get("/api/v1/news/categories")).andExpect(status().isOk());
        mvc.perform(get("/api/v1/news/tin-1")).andExpect(status().isOk());
        mvc.perform(get("/api/v1/news/hidden")).andExpect(status().isNotFound());

        mvc.perform(get("/api/v1/admin/news").header("Authorization", "Bearer " + userToken))
                .andExpect(status().isForbidden());
        mvc.perform(post("/api/v1/admin/news/crawl").header("Authorization", "Bearer " + userToken))
                .andExpect(status().isForbidden());
        mvc.perform(patch("/api/v1/admin/news/1/toggle-publish").header("Authorization", "Bearer " + userToken))
                .andExpect(status().isForbidden());

        mvc.perform(post("/api/v1/admin/news/crawl").header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk());
        mvc.perform(patch("/api/v1/admin/news/1/toggle-publish").header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk());
    }

    @Test
    void ai01_behaviorAndRecommendationContractsAndLimits() throws Exception {
        mvc.perform(post("/api/v1/behaviors/track")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"productId\":1,\"actionType\":\"VIEW\"}"))
                .andExpect(status().isOk());
        mvc.perform(get("/api/v1/behaviors/trending-keywords")).andExpect(status().isOk());

        mvc.perform(get("/api/v1/behaviors/my")).andExpect(status().isUnauthorized());
        mvc.perform(get("/api/v1/behaviors/my").header("Authorization", "Bearer " + userToken))
                .andExpect(status().isOk());

        mvc.perform(get("/api/v1/behaviors/admin/analytics").header("Authorization", "Bearer " + userToken))
                .andExpect(status().isForbidden());
        mvc.perform(get("/api/v1/behaviors/admin/analytics").header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk());

        String asOf = "2026-12-27T00:00:00Z";
        mvc.perform(get("/api/v1/behaviors/recommendation-training-data")
                        .param("page", "0").param("size", "10").param("asOf", asOf))
                .andExpect(status().isUnauthorized());
        mvc.perform(get("/api/v1/behaviors/recommendation-training-data")
                        .header("X-AI-Service-Key", "valid-key")
                        .param("page", "0").param("size", "10").param("asOf", asOf))
                .andExpect(status().isOk());

        mvc.perform(get("/api/v1/recommendations/similar/1").param("limit", "0")).andExpect(status().isBadRequest());
        mvc.perform(get("/api/v1/recommendations/similar/1").param("limit", "51")).andExpect(status().isBadRequest());
        mvc.perform(get("/api/v1/recommendations/similar/1").param("limit", "1")).andExpect(status().isOk());
        mvc.perform(get("/api/v1/recommendations/similar/1").param("limit", "50")).andExpect(status().isOk());
        mvc.perform(get("/api/v1/recommendations/me").param("limit", "0")).andExpect(status().isBadRequest());
        mvc.perform(get("/api/v1/recommendations/me").param("limit", "51")).andExpect(status().isBadRequest());
    }

    @Test
    void chat01_chatPublicAndReindexAdminOnly() throws Exception {
        mvc.perform(post("/api/v1/chat")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"message\":\"Tư vấn laptop dưới 20 triệu\"}"))
                .andExpect(status().isOk());
        mvc.perform(post("/api/v1/chat")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"message\":\"   \"}"))
                .andExpect(status().isBadRequest());

        mvc.perform(post("/api/v1/chat/reindex")).andExpect(status().isUnauthorized());
        mvc.perform(post("/api/v1/chat/reindex").header("Authorization", "Bearer " + userToken))
                .andExpect(status().isForbidden());
        mvc.perform(post("/api/v1/chat/reindex").header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk());
    }
}
