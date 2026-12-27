package com.project.techstore.review;

import com.project.techstore.auth.oauth2.OAuth2LoginFailureHandler;
import com.project.techstore.auth.oauth2.OAuth2LoginSuccessHandler;
import com.project.techstore.auth.security.JwtAuthenticationFilter;
import com.project.techstore.auth.security.JwtService;
import com.project.techstore.auth.security.UserDetailsServiceImpl;
import com.project.techstore.common.config.PasswordEncoderConfig;
import com.project.techstore.common.config.SecurityConfig;
import com.project.techstore.notification.controller.NotificationController;
import com.project.techstore.notification.entity.Notification;
import com.project.techstore.notification.repository.NotificationRepository;
import com.project.techstore.notification.service.NotificationService;
import com.project.techstore.order.repository.OrderItemRepository;
import com.project.techstore.product.entity.Product;
import com.project.techstore.product.entity.ProductStatus;
import com.project.techstore.product.service.ProductService;
import com.project.techstore.review.controller.ReviewController;
import com.project.techstore.review.entity.ProductReview;
import com.project.techstore.review.repository.ProductReviewRepository;
import com.project.techstore.review.service.ReviewService;
import com.project.techstore.user.entity.Role;
import com.project.techstore.user.entity.User;
import com.project.techstore.user.entity.UserStatus;
import com.project.techstore.user.repository.UserRepository;
import com.project.techstore.wishlist.controller.WishlistController;
import com.project.techstore.wishlist.entity.Wishlist;
import com.project.techstore.wishlist.repository.WishlistRepository;
import com.project.techstore.wishlist.service.WishlistService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.*;
import java.util.concurrent.atomic.AtomicLong;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(
        controllers = {ReviewController.class, WishlistController.class, NotificationController.class},
        properties = "jwt.secret=404E635266556A586E3272357538782F413F4428472B4B6250645367566B5970"
)
@Import({
        SecurityConfig.class,
        PasswordEncoderConfig.class,
        JwtAuthenticationFilter.class,
        UserDetailsServiceImpl.class,
        JwtService.class,
        ReviewService.class,
        WishlistService.class,
        NotificationService.class
})
class ReviewWishlistNotifyFlowTest {

    @Autowired MockMvc mvc;
    @Autowired JwtService jwtService;

    @MockitoBean ProductReviewRepository reviews;
    @MockitoBean OrderItemRepository orderItems;
    @MockitoBean ProductService products;
    @MockitoBean UserRepository users;
    @MockitoBean WishlistRepository wishlists;
    @MockitoBean NotificationRepository notifications;
    @MockitoBean OAuth2LoginSuccessHandler successHandler;
    @MockitoBean OAuth2LoginFailureHandler failureHandler;

    private final List<ProductReview> reviewStore = new ArrayList<>();
    private final List<Wishlist> wishlistStore = new ArrayList<>();
    private final List<Notification> notifyStore = new ArrayList<>();
    private final AtomicLong seq = new AtomicLong(1);

    private User userA;
    private User userB;
    private Product product;
    private String tokenA;
    private String tokenB;

    @BeforeEach
    void setup() {
        reviewStore.clear();
        wishlistStore.clear();
        notifyStore.clear();
        seq.set(1);

        userA = User.builder().email("a@example.com").fullName("User A").role(Role.USER).status(UserStatus.ACTIVE).build();
        userA.setId(1L);
        userB = User.builder().email("b@example.com").fullName("User B").role(Role.USER).status(UserStatus.ACTIVE).build();
        userB.setId(2L);
        product = Product.builder().name("Laptop Test").slug("laptop-test").status(ProductStatus.ACTIVE)
                .variants(new ArrayList<>()).images(new ArrayList<>()).attributes(new ArrayList<>()).build();
        product.setId(10L);

        when(users.findByEmail("a@example.com")).thenReturn(Optional.of(userA));
        when(users.findByEmail("b@example.com")).thenReturn(Optional.of(userB));
        when(users.findById(1L)).thenReturn(Optional.of(userA));
        when(users.findById(2L)).thenReturn(Optional.of(userB));
        when(products.getProductEntity(10L)).thenReturn(product);

        tokenA = jwtService.generateAccessToken(userA);
        tokenB = jwtService.generateAccessToken(userB);

        // Reviews mock store
        when(reviews.findByUserIdAndProductId(anyLong(), anyLong())).thenAnswer(i -> {
            Long uid = i.getArgument(0);
            Long pid = i.getArgument(1);
            return reviewStore.stream().filter(r -> r.getUser().getId().equals(uid) && r.getProduct().getId().equals(pid)).findFirst();
        });
        when(reviews.save(any(ProductReview.class))).thenAnswer(i -> {
            ProductReview r = i.getArgument(0);
            if (r.getId() == null) {
                r.setId(seq.getAndIncrement());
                reviewStore.add(r);
            }
            return r;
        });
        when(reviews.findByProductIdOrderByCreatedAtDesc(anyLong(), any(Pageable.class))).thenAnswer(i -> {
            Long pid = i.getArgument(0);
            Pageable p = i.getArgument(1);
            List<ProductReview> list = reviewStore.stream().filter(r -> r.getProduct().getId().equals(pid)).toList();
            return new PageImpl<>(list, p, list.size());
        });
        when(reviews.countByProductId(anyLong())).thenAnswer(i -> {
            Long pid = i.getArgument(0);
            return reviewStore.stream().filter(r -> r.getProduct().getId().equals(pid)).count();
        });
        when(reviews.getAverageRatingByProductId(anyLong())).thenAnswer(i -> {
            Long pid = i.getArgument(0);
            return reviewStore.stream().filter(r -> r.getProduct().getId().equals(pid))
                    .mapToInt(ProductReview::getRating).average().orElse(0.0);
        });
        when(reviews.countRatingsByProductId(anyLong())).thenReturn(List.of());

        // Wishlist mock store
        when(wishlists.findWithDetailsByUserIdOrderByCreatedAtDesc(anyLong())).thenAnswer(i -> {
            Long uid = i.getArgument(0);
            return wishlistStore.stream().filter(w -> w.getUser().getId().equals(uid)).toList();
        });
        when(wishlists.existsByUserIdAndProductId(anyLong(), anyLong())).thenAnswer(i -> {
            Long uid = i.getArgument(0);
            Long pid = i.getArgument(1);
            return wishlistStore.stream().anyMatch(w -> w.getUser().getId().equals(uid) && w.getProduct().getId().equals(pid));
        });
        when(wishlists.findByUserIdAndProductId(anyLong(), anyLong())).thenAnswer(i -> {
            Long uid = i.getArgument(0);
            Long pid = i.getArgument(1);
            return wishlistStore.stream().filter(w -> w.getUser().getId().equals(uid) && w.getProduct().getId().equals(pid)).findFirst();
        });
        when(wishlists.save(any(Wishlist.class))).thenAnswer(i -> {
            Wishlist w = i.getArgument(0);
            if (w.getId() == null) w.setId(seq.getAndIncrement());
            wishlistStore.add(w);
            return w;
        });
        doAnswer(i -> {
            Long uid = i.getArgument(0);
            Long pid = i.getArgument(1);
            wishlistStore.removeIf(w -> w.getUser().getId().equals(uid) && w.getProduct().getId().equals(pid));
            return null;
        }).when(wishlists).deleteByUserIdAndProductId(anyLong(), anyLong());

        // Notification mock store
        Notification n1 = Notification.builder().user(userA).title("Đơn #1").message("Đã xác nhận").type("ORDER_STATUS").isRead(false).build();
        n1.setId(101L);
        Notification n2 = Notification.builder().user(userA).title("Đơn #2").message("Đang giao").type("ORDER_STATUS").isRead(false).build();
        n2.setId(102L);
        notifyStore.addAll(List.of(n1, n2));

        when(notifications.findByUserIdOrderByCreatedAtDescIdDesc(anyLong(), any(Pageable.class))).thenAnswer(i -> {
            Long uid = i.getArgument(0);
            Pageable p = i.getArgument(1);
            List<Notification> list = notifyStore.stream().filter(n -> n.getUser().getId().equals(uid)).toList();
            return new PageImpl<>(list, p, list.size());
        });
        when(notifications.countByUserIdAndIsReadFalse(anyLong())).thenAnswer(i -> {
            Long uid = i.getArgument(0);
            return notifyStore.stream().filter(n -> n.getUser().getId().equals(uid) && !Boolean.TRUE.equals(n.getIsRead())).count();
        });
        when(notifications.findByIdAndUserId(anyLong(), anyLong())).thenAnswer(i -> {
            Long nid = i.getArgument(0);
            Long uid = i.getArgument(1);
            return notifyStore.stream().filter(n -> n.getId().equals(nid) && n.getUser().getId().equals(uid)).findFirst();
        });
        when(notifications.save(any(Notification.class))).thenAnswer(i -> i.getArgument(0));
        when(notifications.markAllAsReadByUserId(anyLong())).thenAnswer(i -> {
            Long uid = i.getArgument(0);
            int updated = 0;
            for (Notification n : notifyStore) {
                if (n.getUser().getId().equals(uid) && !Boolean.TRUE.equals(n.getIsRead())) {
                    n.setIsRead(true);
                    updated++;
                }
            }
            return updated;
        });
    }

    @Test
    void rev01_guestReadOnlyAndUnpurchasedRejected() throws Exception {
        when(orderItems.hasCompletedPurchase(1L, 10L)).thenReturn(false);

        mvc.perform(get("/api/v1/reviews/product/10")).andExpect(status().isOk());
        mvc.perform(get("/api/v1/reviews/product/10/summary")).andExpect(status().isOk());

        mvc.perform(post("/api/v1/reviews")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"productId\":10,\"rating\":5,\"comment\":\"Great\"}"))
                .andExpect(status().isUnauthorized());

        mvc.perform(get("/api/v1/reviews/product/10/eligibility")
                        .header("Authorization", "Bearer " + tokenA))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.eligible").value(false));

        mvc.perform(post("/api/v1/reviews")
                        .header("Authorization", "Bearer " + tokenA)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"productId\":10,\"rating\":5,\"comment\":\"Great\"}"))
                .andExpect(status().isForbidden());
    }

    @Test
    void rev02_purchasedUserCreatesEditsSingleReviewAndRatingValidation() throws Exception {
        when(orderItems.hasCompletedPurchase(1L, 10L)).thenReturn(true);

        // Invalid ratings -> 400
        for (int bad : new int[]{0, 6}) {
            mvc.perform(post("/api/v1/reviews")
                            .header("Authorization", "Bearer " + tokenA)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("{\"productId\":10,\"rating\":" + bad + ",\"comment\":\"Bad\"}"))
                    .andExpect(status().isBadRequest());
        }

        // Create 5 stars
        mvc.perform(post("/api/v1/reviews")
                        .header("Authorization", "Bearer " + tokenA)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"productId\":10,\"rating\":5,\"comment\":\"Tot\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.rating").value(5));

        // Update same user/product to 4 stars -> still 1 record
        mvc.perform(post("/api/v1/reviews")
                        .header("Authorization", "Bearer " + tokenA)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"productId\":10,\"rating\":4,\"comment\":\"Khá tốt\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.rating").value(4));

        assertEquals(1, reviewStore.size());

        mvc.perform(get("/api/v1/reviews/product/10/summary").param("size", "500"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.totalReviews").value(1))
                .andExpect(jsonPath("$.data.averageRating").value(4.0));

        // RV1: max page size must clamp <= 100
        ArgumentCaptor<Pageable> cap = ArgumentCaptor.forClass(Pageable.class);
        verify(reviews).findByProductIdOrderByCreatedAtDesc(eq(10L), cap.capture());
        assertTrue(cap.getValue().getPageSize() <= 100, "Page size must be clamped to <= 100");
    }

    @Test
    void wish01_wishlistAddIdempotentRemoveReAddAndIsolation() throws Exception {
        mvc.perform(get("/api/v1/wishlist")).andExpect(status().isUnauthorized());

        // User A adds twice (idempotent)
        mvc.perform(post("/api/v1/wishlist/10").header("Authorization", "Bearer " + tokenA))
                .andExpect(status().isOk());
        mvc.perform(post("/api/v1/wishlist/10").header("Authorization", "Bearer " + tokenA))
                .andExpect(status().isOk());
        assertEquals(1, wishlistStore.size());

        mvc.perform(get("/api/v1/wishlist/check/10").header("Authorization", "Bearer " + tokenA))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.isWishlisted").value(true));

        // User B does not see A's wishlist
        mvc.perform(get("/api/v1/wishlist").header("Authorization", "Bearer " + tokenB))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.length()").value(0));

        // Remove and re-add
        mvc.perform(delete("/api/v1/wishlist/10").header("Authorization", "Bearer " + tokenA))
                .andExpect(status().isOk());
        assertEquals(0, wishlistStore.size());
        mvc.perform(post("/api/v1/wishlist/10").header("Authorization", "Bearer " + tokenA))
                .andExpect(status().isOk());
        assertEquals(1, wishlistStore.size());
    }

    @Test
    void notify01_notificationListUnreadMarkOneIdempotentMarkAllAndIsolation() throws Exception {
        mvc.perform(get("/api/v1/notifications")).andExpect(status().isUnauthorized());

        mvc.perform(get("/api/v1/notifications/unread-count").header("Authorization", "Bearer " + tokenA))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.unreadCount").value(2));

        // Mark 101 as read twice (idempotent)
        mvc.perform(patch("/api/v1/notifications/101/read").header("Authorization", "Bearer " + tokenA))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.isRead").value(true));
        mvc.perform(patch("/api/v1/notifications/101/read").header("Authorization", "Bearer " + tokenA))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.isRead").value(true));

        mvc.perform(get("/api/v1/notifications/unread-count").header("Authorization", "Bearer " + tokenA))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.unreadCount").value(1));

        // User B cannot mark A's notification
        mvc.perform(patch("/api/v1/notifications/102/read").header("Authorization", "Bearer " + tokenB))
                .andExpect(status().isNotFound());

        // Mark all as read
        mvc.perform(patch("/api/v1/notifications/read-all").header("Authorization", "Bearer " + tokenA))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.updated").value(1));
        mvc.perform(get("/api/v1/notifications/unread-count").header("Authorization", "Bearer " + tokenA))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.unreadCount").value(0));
    }
}
