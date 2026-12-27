package com.project.techstore.order;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.project.techstore.auth.controller.AuthController;
import com.project.techstore.auth.oauth2.OAuth2LoginFailureHandler;
import com.project.techstore.auth.oauth2.OAuth2LoginSuccessHandler;
import com.project.techstore.auth.oauth2.OAuthLoginCodeService;
import com.project.techstore.auth.security.JwtAuthenticationFilter;
import com.project.techstore.auth.security.JwtService;
import com.project.techstore.auth.security.UserDetailsServiceImpl;
import com.project.techstore.auth.service.AuthService;
import com.project.techstore.cart.repository.CartRepository;
import com.project.techstore.common.config.PasswordEncoderConfig;
import com.project.techstore.common.config.SecurityConfig;
import com.project.techstore.notification.service.NotificationService;
import com.project.techstore.order.controller.OrderController;
import com.project.techstore.order.entity.*;
import com.project.techstore.order.repository.OrderRepository;
import com.project.techstore.order.service.OrderService;
import com.project.techstore.product.entity.ProductVariant;
import com.project.techstore.product.repository.ProductVariantRepository;
import com.project.techstore.user.entity.*;
import com.project.techstore.user.repository.PointTransactionRepository;
import com.project.techstore.user.repository.UserRepository;
import com.project.techstore.user.service.UserService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.util.*;
import java.util.concurrent.atomic.AtomicLong;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(
        controllers = {AuthController.class, OrderController.class},
        properties = "jwt.secret=404E635266556A586E3272357538782F413F4428472B4B6250645367566B5970"
)
@Import({SecurityConfig.class, PasswordEncoderConfig.class, JwtAuthenticationFilter.class,
        OrderService.class, UserService.class, UserDetailsServiceImpl.class, JwtService.class,
        AuthService.class, OAuthLoginCodeService.class})
class OrderFlowTest {
    @Autowired MockMvc mvc;
    @Autowired ObjectMapper json;
    @Autowired PasswordEncoder encoder;
    @Autowired JwtService jwtService;

    @MockitoBean OrderRepository orders;
    @MockitoBean CartRepository carts;
    @MockitoBean ProductVariantRepository variants;
    @MockitoBean UserRepository users;
    @MockitoBean PointTransactionRepository pointTxs;
    @MockitoBean NotificationService notifications;
    @MockitoBean OAuth2LoginSuccessHandler successHandler;
    @MockitoBean OAuth2LoginFailureHandler failureHandler;

    private final Map<Long, User> userStore = new HashMap<>();
    private final Map<Long, Order> orderStore = new HashMap<>();
    private final Map<Long, ProductVariant> variantStore = new HashMap<>();
    private final List<PointTransaction> pointTxStore = new ArrayList<>();
    private final AtomicLong userSeq = new AtomicLong(1);
    private final AtomicLong orderSeq = new AtomicLong(1);

    private User userA;
    private User userB;
    private User adminM;
    private String tokenA;
    private String tokenB;
    private String tokenM;
    private ProductVariant v1;

    @BeforeEach
    void setup() {
        userStore.clear();
        orderStore.clear();
        variantStore.clear();
        pointTxStore.clear();
        userSeq.set(1);
        orderSeq.set(1);

        when(users.findById(any())).thenAnswer(i -> Optional.ofNullable(userStore.get(i.getArgument(0))));
        when(users.findByEmail(any())).thenAnswer(i -> {
            String email = i.getArgument(0);
            return userStore.values().stream().filter(u -> email.equals(u.getEmail())).findFirst();
        });
        when(users.save(any(User.class))).thenAnswer(i -> {
            User u = i.getArgument(0);
            if (u.getId() == null) u.setId(userSeq.getAndIncrement());
            userStore.put(u.getId(), u);
            return u;
        });

        when(orders.findWithDetailsById(any())).thenAnswer(i -> Optional.ofNullable(orderStore.get(i.getArgument(0))));
        when(orders.save(any(Order.class))).thenAnswer(i -> {
            Order o = i.getArgument(0);
            if (o.getId() == null) o.setId(orderSeq.getAndIncrement());
            orderStore.put(o.getId(), o);
            return o;
        });

        when(variants.incrementStock(anyLong(), anyInt())).thenAnswer(i -> {
            Long id = i.getArgument(0);
            int qty = i.getArgument(1);
            ProductVariant v = variantStore.get(id);
            if (v != null) {
                v.setStock(v.getStock() + qty);
                return 1;
            }
            return 0;
        });

        when(pointTxs.existsByOrderIdAndType(any(), any())).thenAnswer(i -> {
            Long oid = i.getArgument(0);
            PointTransactionType type = i.getArgument(1);
            return pointTxStore.stream().anyMatch(t -> oid.equals(t.getOrderId()) && type == t.getType());
        });
        when(pointTxs.save(any(PointTransaction.class))).thenAnswer(i -> {
            PointTransaction tx = i.getArgument(0);
            pointTxStore.add(tx);
            return tx;
        });

        userA = users.save(User.builder().email("orda@example.com").fullName("Order A")
                .password(encoder.encode("Pass123")).rewardPoints(0)
                .role(Role.USER).status(UserStatus.ACTIVE).authProvider(AuthProvider.LOCAL).build());
        userB = users.save(User.builder().email("ordb@example.com").fullName("Order B")
                .password(encoder.encode("Pass123")).rewardPoints(0)
                .role(Role.USER).status(UserStatus.ACTIVE).authProvider(AuthProvider.LOCAL).build());
        adminM = users.save(User.builder().email("ordm@example.com").fullName("Admin M")
                .password(encoder.encode("Pass123")).rewardPoints(0)
                .role(Role.ADMIN).status(UserStatus.ACTIVE).authProvider(AuthProvider.LOCAL).build());
        tokenA = jwtService.generateAccessToken(userA);
        tokenB = jwtService.generateAccessToken(userB);
        tokenM = jwtService.generateAccessToken(adminM);

        v1 = ProductVariant.builder().sku("LP-16").name("16GB").price(new BigDecimal("10000000")).stock(5).status("ACTIVE").build();
        v1.setId(10L);
        variantStore.put(v1.getId(), v1);
    }

    private Order makeOrder(User owner, OrderStatus os, PaymentStatus ps, int qty, int pointsUsed, int pointsEarned) {
        Order o = Order.builder()
                .orderCode("ORD" + UUID.randomUUID().toString().replace("-", "").substring(0, 8).toUpperCase())
                .user(owner)
                .recipientName("Recipient")
                .phoneNumber("0912345678")
                .shippingAddress("123 Le Loi")
                .totalAmount(new BigDecimal("10000000").multiply(BigDecimal.valueOf(qty)))
                .shippingFee(BigDecimal.ZERO)
                .discountAmount(BigDecimal.ZERO)
                .finalAmount(new BigDecimal("10000000").multiply(BigDecimal.valueOf(qty)))
                .pointsUsed(pointsUsed)
                .pointsEarned(pointsEarned)
                .orderStatus(os)
                .paymentMethod(PaymentMethod.COD)
                .paymentStatus(ps)
                .items(new ArrayList<>())
                .build();
        o.addItem(OrderItem.builder().variant(v1).productName("Laptop").variantName("16GB").sku("LP-16")
                .price(new BigDecimal("10000000")).quantity(qty).totalPrice(new BigDecimal("10000000").multiply(BigDecimal.valueOf(qty))).build());
        return orders.save(o);
    }

    @Test
    void ord01_ord02_authAndAuthorization() throws Exception {
        Order o = makeOrder(userA, OrderStatus.PENDING, PaymentStatus.PENDING, 1, 0, 0);

        mvc.perform(get("/api/v1/orders")).andExpect(status().isUnauthorized());
        mvc.perform(get("/api/v1/orders/" + o.getId())).andExpect(status().isUnauthorized());
        mvc.perform(put("/api/v1/orders/" + o.getId() + "/cancel")).andExpect(status().isUnauthorized());
        mvc.perform(put("/api/v1/orders/" + o.getId() + "/status").contentType("application/json")
                        .content(json.writeValueAsBytes(Map.of("orderStatus", "CONFIRMED"))))
                .andExpect(status().isUnauthorized());
        mvc.perform(put("/api/v1/orders/" + o.getId() + "/confirm-payment")).andExpect(status().isUnauthorized());

        mvc.perform(get("/api/v1/orders/" + o.getId()).header("Authorization", "Bearer " + tokenB))
                .andExpect(status().isForbidden());
        mvc.perform(put("/api/v1/orders/" + o.getId() + "/cancel").header("Authorization", "Bearer " + tokenB))
                .andExpect(status().isForbidden());
        mvc.perform(put("/api/v1/orders/" + o.getId() + "/status").header("Authorization", "Bearer " + tokenA)
                        .contentType("application/json")
                        .content(json.writeValueAsBytes(Map.of("orderStatus", "CONFIRMED"))))
                .andExpect(status().isForbidden());
        mvc.perform(put("/api/v1/orders/" + o.getId() + "/confirm-payment").header("Authorization", "Bearer " + tokenA))
                .andExpect(status().isForbidden());
    }

    @Test
    void ord04_ord05_ord06_customerCancelAndSingleRestore() throws Exception {
        Order o = makeOrder(userA, OrderStatus.CONFIRMED, PaymentStatus.PAID, 2, 500, 100);

        mvc.perform(put("/api/v1/orders/" + o.getId() + "/cancel").header("Authorization", "Bearer " + tokenA))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.orderStatus").value("CANCELLED"))
                .andExpect(jsonPath("$.data.paymentStatus").value("REFUNDED"));
        assertEquals(7, v1.getStock());
        assertEquals(500, userA.getRewardPoints());

        // Repeat cancel rejected without extra restore
        mvc.perform(put("/api/v1/orders/" + o.getId() + "/cancel").header("Authorization", "Bearer " + tokenA))
                .andExpect(status().isBadRequest());
        assertEquals(7, v1.getStock());
        assertEquals(500, userA.getRewardPoints());

        Order shipping = makeOrder(userA, OrderStatus.SHIPPING, PaymentStatus.PENDING, 1, 0, 0);
        Order delivered = makeOrder(userA, OrderStatus.DELIVERED, PaymentStatus.PAID, 1, 0, 0);
        mvc.perform(put("/api/v1/orders/" + shipping.getId() + "/cancel").header("Authorization", "Bearer " + tokenA))
                .andExpect(status().isBadRequest());
        mvc.perform(put("/api/v1/orders/" + delivered.getId() + "/cancel").header("Authorization", "Bearer " + tokenA))
                .andExpect(status().isBadRequest());
    }

    @Test
    void ord07_ord08_o4_adminForwardLifecycleAndPaidAt() throws Exception {
        Order o = makeOrder(userA, OrderStatus.PENDING, PaymentStatus.PENDING, 1, 0, 200);

        for (String s : List.of("CONFIRMED", "SHIPPING")) {
            mvc.perform(put("/api/v1/orders/" + o.getId() + "/status").header("Authorization", "Bearer " + tokenM)
                            .contentType("application/json")
                            .content(json.writeValueAsBytes(Map.of("orderStatus", s))))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.data.orderStatus").value(s));
        }

        mvc.perform(put("/api/v1/orders/" + o.getId() + "/status").header("Authorization", "Bearer " + tokenM)
                        .contentType("application/json")
                        .content(json.writeValueAsBytes(Map.of("orderStatus", "DELIVERED", "paymentStatus", "PAID"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.orderStatus").value("DELIVERED"))
                .andExpect(jsonPath("$.data.paymentStatus").value("PAID"));
        assertNotNull(o.getPaidAt(), "Expected paidAt to be set when admin marks paymentStatus=PAID");
        assertEquals(200, userA.getRewardPoints());

        // Repeat update does not double-award points
        mvc.perform(put("/api/v1/orders/" + o.getId() + "/status").header("Authorization", "Bearer " + tokenM)
                        .contentType("application/json")
                        .content(json.writeValueAsBytes(Map.of("orderStatus", "DELIVERED", "paymentStatus", "PAID"))))
                .andExpect(status().isOk());
        assertEquals(200, userA.getRewardPoints());
    }

    @Test
    void ord09_o1_cancelledIsTerminalPreventsDoubleStockRestore() throws Exception {
        Order o = makeOrder(userA, OrderStatus.PENDING, PaymentStatus.PENDING, 2, 0, 0);

        mvc.perform(put("/api/v1/orders/" + o.getId() + "/status").header("Authorization", "Bearer " + tokenM)
                        .contentType("application/json")
                        .content(json.writeValueAsBytes(Map.of("orderStatus", "CANCELLED"))))
                .andExpect(status().isOk());
        assertEquals(7, v1.getStock());

        mvc.perform(put("/api/v1/orders/" + o.getId() + "/status").header("Authorization", "Bearer " + tokenM)
                        .contentType("application/json")
                        .content(json.writeValueAsBytes(Map.of("orderStatus", "CONFIRMED"))))
                .andExpect(status().isBadRequest());
        assertEquals(OrderStatus.CANCELLED, o.getOrderStatus());
        assertEquals(7, v1.getStock());
    }

    @Test
    void ord10_o2_deliveredCannotCancelOrRevertAndNoBackwardTransitions() throws Exception {
        Order delivered = makeOrder(userA, OrderStatus.DELIVERED, PaymentStatus.PENDING, 1, 0, 0);
        for (String target : List.of("CANCELLED", "SHIPPING", "CONFIRMED", "PENDING")) {
            mvc.perform(put("/api/v1/orders/" + delivered.getId() + "/status").header("Authorization", "Bearer " + tokenM)
                            .contentType("application/json")
                            .content(json.writeValueAsBytes(Map.of("orderStatus", target))))
                    .andExpect(status().isBadRequest());
        }
        // Staying DELIVERED to update paymentStatus is allowed
        mvc.perform(put("/api/v1/orders/" + delivered.getId() + "/status").header("Authorization", "Bearer " + tokenM)
                        .contentType("application/json")
                        .content(json.writeValueAsBytes(Map.of("orderStatus", "DELIVERED", "paymentStatus", "PAID"))))
                .andExpect(status().isOk());

        Order shipping = makeOrder(userA, OrderStatus.SHIPPING, PaymentStatus.PENDING, 1, 0, 0);
        mvc.perform(put("/api/v1/orders/" + shipping.getId() + "/status").header("Authorization", "Bearer " + tokenM)
                        .contentType("application/json")
                        .content(json.writeValueAsBytes(Map.of("orderStatus", "CONFIRMED"))))
                .andExpect(status().isBadRequest());

        Order confirmed = makeOrder(userA, OrderStatus.CONFIRMED, PaymentStatus.PENDING, 1, 0, 0);
        mvc.perform(put("/api/v1/orders/" + confirmed.getId() + "/status").header("Authorization", "Bearer " + tokenM)
                        .contentType("application/json")
                        .content(json.writeValueAsBytes(Map.of("orderStatus", "PENDING"))))
                .andExpect(status().isBadRequest());
    }

    @Test
    void ord11_o3_adminCancelPaidOrderSetsRefunded() throws Exception {
        Order paid = makeOrder(userA, OrderStatus.CONFIRMED, PaymentStatus.PAID, 1, 0, 0);
        mvc.perform(put("/api/v1/orders/" + paid.getId() + "/status").header("Authorization", "Bearer " + tokenM)
                        .contentType("application/json")
                        .content(json.writeValueAsBytes(Map.of("orderStatus", "CANCELLED"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.orderStatus").value("CANCELLED"))
                .andExpect(jsonPath("$.data.paymentStatus").value("REFUNDED"));
    }
}
