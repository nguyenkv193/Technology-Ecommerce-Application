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
import com.project.techstore.cart.entity.Cart;
import com.project.techstore.cart.entity.CartItem;
import com.project.techstore.cart.repository.CartRepository;
import com.project.techstore.common.config.PasswordEncoderConfig;
import com.project.techstore.common.config.SecurityConfig;
import com.project.techstore.notification.service.NotificationService;
import com.project.techstore.order.controller.OrderController;
import com.project.techstore.order.controller.PaymentGatewayController;
import com.project.techstore.order.controller.PaymentWebhookController;
import com.project.techstore.order.entity.*;
import com.project.techstore.order.repository.OrderRepository;
import com.project.techstore.order.repository.PaymentTransactionRepository;
import com.project.techstore.order.service.OrderService;
import com.project.techstore.order.service.PaymentGatewayService;
import com.project.techstore.order.service.SepayWebhookService;
import com.project.techstore.product.entity.Product;
import com.project.techstore.product.entity.ProductStatus;
import com.project.techstore.product.entity.ProductVariant;
import com.project.techstore.product.repository.ProductVariantRepository;
import com.project.techstore.user.controller.UserController;
import com.project.techstore.user.entity.*;
import com.project.techstore.user.repository.PointTransactionRepository;
import com.project.techstore.user.repository.UserRepository;
import com.project.techstore.user.service.AddressService;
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
        controllers = {AuthController.class, OrderController.class, PaymentGatewayController.class,
                PaymentWebhookController.class, UserController.class},
        properties = {
                "jwt.secret=404E635266556A586E3272357538782F413F4428472B4B6250645367566B5970",
                "payment.sepay.webhook-api-key=test-sepay-secret"
        }
)
@Import({SecurityConfig.class, PasswordEncoderConfig.class, JwtAuthenticationFilter.class,
        OrderService.class, PaymentGatewayService.class, SepayWebhookService.class,
        UserService.class, UserDetailsServiceImpl.class, JwtService.class,
        AuthService.class, OAuthLoginCodeService.class})
class PointFlowTest {
    @Autowired MockMvc mvc;
    @Autowired ObjectMapper json;
    @Autowired PasswordEncoder encoder;
    @Autowired JwtService jwtService;

    @MockitoBean OrderRepository orders;
    @MockitoBean CartRepository carts;
    @MockitoBean ProductVariantRepository variants;
    @MockitoBean UserRepository users;
    @MockitoBean PointTransactionRepository pointTxs;
    @MockitoBean PaymentTransactionRepository txRepo;
    @MockitoBean AddressService addressService;
    @MockitoBean NotificationService notifications;
    @MockitoBean OAuth2LoginSuccessHandler successHandler;
    @MockitoBean OAuth2LoginFailureHandler failureHandler;

    private final Map<Long, User> userStore = new HashMap<>();
    private final Map<Long, Order> orderStore = new HashMap<>();
    private final Map<Long, Cart> cartStore = new HashMap<>();
    private final Map<Long, ProductVariant> variantStore = new HashMap<>();
    private final List<PointTransaction> pointTxStore = new ArrayList<>();
    private final List<PaymentTransaction> txStore = new ArrayList<>();
    private final AtomicLong userSeq = new AtomicLong(1);
    private final AtomicLong orderSeq = new AtomicLong(1);

    private User userA;
    private User adminM;
    private String tokenA;
    private String tokenM;
    private ProductVariant v1;

    @BeforeEach
    void setup() {
        userStore.clear();
        orderStore.clear();
        cartStore.clear();
        variantStore.clear();
        pointTxStore.clear();
        txStore.clear();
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
        when(users.decrementRewardPointsIfAvailable(anyLong(), anyInt())).thenAnswer(i -> {
            Long id = i.getArgument(0);
            int pts = i.getArgument(1);
            User u = userStore.get(id);
            if (u != null && u.getRewardPoints() != null && u.getRewardPoints() >= pts) {
                u.setRewardPoints(u.getRewardPoints() - pts);
                return 1;
            }
            return 0;
        });

        when(carts.findWithDetailsByUserId(any())).thenAnswer(i -> Optional.ofNullable(cartStore.get(i.getArgument(0))));
        when(carts.save(any(Cart.class))).thenAnswer(i -> {
            Cart c = i.getArgument(0);
            cartStore.put(c.getUser().getId(), c);
            return c;
        });

        when(variants.decrementStockIfAvailable(anyLong(), anyInt())).thenAnswer(i -> {
            Long id = i.getArgument(0);
            int qty = i.getArgument(1);
            ProductVariant v = variantStore.get(id);
            if (v != null && v.getStock() >= qty) {
                v.setStock(v.getStock() - qty);
                return 1;
            }
            return 0;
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

        when(orders.findWithDetailsById(any())).thenAnswer(i -> Optional.ofNullable(orderStore.get(i.getArgument(0))));
        when(orders.findWithDetailsByNormalizedOrderCode(any())).thenAnswer(i -> {
            String code = i.getArgument(0);
            String norm = code == null ? "" : code.replace("-", "").toUpperCase(Locale.ROOT);
            return orderStore.values().stream()
                    .filter(o -> o.getOrderCode().replace("-", "").toUpperCase(Locale.ROOT).equals(norm))
                    .findFirst();
        });
        when(orders.save(any(Order.class))).thenAnswer(i -> {
            Order o = i.getArgument(0);
            if (o.getId() == null) o.setId(orderSeq.getAndIncrement());
            orderStore.put(o.getId(), o);
            return o;
        });

        when(txRepo.existsByGatewayTransactionId(any())).thenAnswer(i -> {
            String gtx = i.getArgument(0);
            return txStore.stream().anyMatch(t -> gtx.equals(t.getGatewayTransactionId()));
        });
        when(txRepo.save(any(PaymentTransaction.class))).thenAnswer(i -> {
            PaymentTransaction tx = i.getArgument(0);
            txStore.add(tx);
            return tx;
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
        when(pointTxs.findTop50ByUserIdOrderByCreatedAtDesc(any())).thenAnswer(i -> {
            Long uid = i.getArgument(0);
            return pointTxStore.stream().filter(t -> t.getUser() != null && uid.equals(t.getUser().getId())).toList();
        });

        userA = users.save(User.builder().email("pta@example.com").fullName("Point A")
                .password(encoder.encode("Pass123")).rewardPoints(2000)
                .role(Role.USER).status(UserStatus.ACTIVE).authProvider(AuthProvider.LOCAL).build());
        adminM = users.save(User.builder().email("ptm@example.com").fullName("Admin M")
                .password(encoder.encode("Pass123")).rewardPoints(0)
                .role(Role.ADMIN).status(UserStatus.ACTIVE).authProvider(AuthProvider.LOCAL).build());
        tokenA = jwtService.generateAccessToken(userA);
        tokenM = jwtService.generateAccessToken(adminM);

        Product p = Product.builder().name("Mouse").slug("mouse").status(ProductStatus.ACTIVE).build();
        p.setId(100L);
        v1 = ProductVariant.builder().product(p).sku("MS-1").name("Wireless")
                .price(new BigDecimal("100000")).stock(10).rewardPoints(150L).status("ACTIVE").build();
        v1.setId(10L);
        variantStore.put(v1.getId(), v1);
    }

    private void setCart(User user, int qty) {
        Cart c = Cart.builder().user(user).items(new ArrayList<>()).build();
        c.setId(user.getId());
        CartItem item = CartItem.builder().cart(c).variant(v1).quantity(qty).build();
        item.setId(1L);
        c.addItem(item);
        cartStore.put(user.getId(), c);
    }

    private Map<String, Object> checkoutBody(int pointsToUse) {
        return Map.of(
                "recipientName", "Point A",
                "phoneNumber", "0912345678",
                "shippingAddress", "123 Le Loi",
                "paymentMethod", "COD",
                "pointsToUse", pointsToUse
        );
    }

    @Test
    void pt01_pt02_redeemBoundsAndExactCap() throws Exception {
        // Total = 100,000 VND -> max cap = 1000 points (user has 2000)
        setCart(userA, 1);

        mvc.perform(post("/api/v1/orders/checkout").header("Authorization", "Bearer " + tokenA)
                        .contentType("application/json").content(json.writeValueAsBytes(checkoutBody(-1))))
                .andExpect(status().isBadRequest());
        mvc.perform(post("/api/v1/orders/checkout").header("Authorization", "Bearer " + tokenA)
                        .contentType("application/json").content(json.writeValueAsBytes(checkoutBody(1001))))
                .andExpect(status().isBadRequest());
        mvc.perform(post("/api/v1/orders/checkout").header("Authorization", "Bearer " + tokenA)
                        .contentType("application/json").content(json.writeValueAsBytes(checkoutBody(2500))))
                .andExpect(status().isBadRequest());

        // Exact cap succeeds (1000 pts = 100,000 VND -> finalAmount = 0)
        mvc.perform(post("/api/v1/orders/checkout").header("Authorization", "Bearer " + tokenA)
                        .contentType("application/json").content(json.writeValueAsBytes(checkoutBody(1000))))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.discountAmount").value(100000))
                .andExpect(jsonPath("$.data.finalAmount").value(0));
        assertEquals(1000, userA.getRewardPoints());
        assertEquals(1, pointTxStore.size());
        assertEquals(PointTransactionType.REDEEM, pointTxStore.get(0).getType());
    }

    @Test
    void pt04_pt05_refundPointsOnceOnCancel() throws Exception {
        setCart(userA, 1);
        var res = mvc.perform(post("/api/v1/orders/checkout").header("Authorization", "Bearer " + tokenA)
                        .contentType("application/json").content(json.writeValueAsBytes(checkoutBody(500))))
                .andExpect(status().isCreated()).andReturn();
        long orderId = json.readTree(res.getResponse().getContentAsByteArray()).at("/data/id").asLong();
        assertEquals(1500, userA.getRewardPoints());

        mvc.perform(put("/api/v1/orders/" + orderId + "/cancel").header("Authorization", "Bearer " + tokenA))
                .andExpect(status().isOk());
        assertEquals(2000, userA.getRewardPoints());
        assertEquals(1, pointTxStore.stream().filter(t -> t.getType() == PointTransactionType.REFUND).count());

        mvc.perform(put("/api/v1/orders/" + orderId + "/cancel").header("Authorization", "Bearer " + tokenA))
                .andExpect(status().isBadRequest());
        assertEquals(2000, userA.getRewardPoints());
    }

    @Test
    void pt06_pt07_earnPointsOnlyWhenDeliveredAndPaid() throws Exception {
        Order o = orders.save(Order.builder().orderCode("ORDPT1").user(userA)
                .recipientName("A").phoneNumber("0912345678").shippingAddress("Addr")
                .totalAmount(new BigDecimal("100000")).shippingFee(BigDecimal.ZERO)
                .discountAmount(BigDecimal.ZERO).finalAmount(new BigDecimal("100000"))
                .pointsUsed(0).pointsEarned(150)
                .orderStatus(OrderStatus.CONFIRMED).paymentMethod(PaymentMethod.COD)
                .paymentStatus(PaymentStatus.PENDING).items(new ArrayList<>()).build());

        // Paid while CONFIRMED -> no points yet
        mvc.perform(put("/api/v1/orders/" + o.getId() + "/status").header("Authorization", "Bearer " + tokenM)
                        .contentType("application/json")
                        .content(json.writeValueAsBytes(Map.of("orderStatus", "CONFIRMED", "paymentStatus", "PAID"))))
                .andExpect(status().isOk());
        assertEquals(2000, userA.getRewardPoints());

        // Delivered + Paid -> earn once
        mvc.perform(put("/api/v1/orders/" + o.getId() + "/status").header("Authorization", "Bearer " + tokenM)
                        .contentType("application/json")
                        .content(json.writeValueAsBytes(Map.of("orderStatus", "DELIVERED", "paymentStatus", "PAID"))))
                .andExpect(status().isOk());
        assertEquals(2150, userA.getRewardPoints());
    }

    @Test
    void pt08_pt1_onlinePaymentOnDeliveredOrderAwardsPoints() throws Exception {
        Order o = orders.save(Order.builder().orderCode("ORDPTQR1").user(userA)
                .recipientName("A").phoneNumber("0912345678").shippingAddress("Addr")
                .totalAmount(new BigDecimal("100000")).shippingFee(BigDecimal.ZERO)
                .discountAmount(BigDecimal.ZERO).finalAmount(new BigDecimal("100000"))
                .pointsUsed(0).pointsEarned(150)
                .orderStatus(OrderStatus.DELIVERED).paymentMethod(PaymentMethod.BANK_TRANSFER)
                .paymentStatus(PaymentStatus.PENDING).items(new ArrayList<>()).build());

        String body = json.writeValueAsString(Map.of(
                "id", "SPPT1", "gateway", "MBBank", "transferType", "in",
                "transferAmount", 100000, "content", "ORDPTQR1"));

        mvc.perform(post("/api/v1/payments/vietqr/webhook")
                        .header("Authorization", "Apikey test-sepay-secret")
                        .contentType("application/json").content(body))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("MATCHED"));

        assertEquals(PaymentStatus.PAID, o.getPaymentStatus());
        assertEquals(2150, userA.getRewardPoints(), "Expected points to be awarded when online payment completes on a DELIVERED order");
        assertEquals(1, pointTxStore.stream().filter(t -> t.getType() == PointTransactionType.EARN).count());
    }

    @Test
    void pt09_pointsHistoryRequiresAuthAndReturnsOwnHistory() throws Exception {
        mvc.perform(get("/api/v1/users/me/points-history")).andExpect(status().isUnauthorized());

        pointTxStore.add(PointTransaction.builder().user(userA).orderId(1L).pointsDelta(100)
                .type(PointTransactionType.EARN).description("Order 1").build());

        mvc.perform(get("/api/v1/users/me/points-history").header("Authorization", "Bearer " + tokenA))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.length()").value(1))
                .andExpect(jsonPath("$.data[0].pointsDelta").value(100));
    }
}
