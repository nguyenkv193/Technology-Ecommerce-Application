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
import com.project.techstore.order.controller.PaymentGatewayController;
import com.project.techstore.order.controller.PaymentWebhookController;
import com.project.techstore.order.entity.*;
import com.project.techstore.order.repository.OrderRepository;
import com.project.techstore.order.repository.PaymentTransactionRepository;
import com.project.techstore.order.service.OrderService;
import com.project.techstore.order.service.PaymentGatewayService;
import com.project.techstore.order.service.SepayWebhookService;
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
import org.springframework.http.HttpHeaders;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

import java.math.BigDecimal;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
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
        controllers = {AuthController.class, OrderController.class, PaymentGatewayController.class, PaymentWebhookController.class},
        properties = {
                "jwt.secret=404E635266556A586E3272357538782F413F4428472B4B6250645367566B5970",
                "payment.sepay.webhook-api-key=test-sepay-secret"
        }
)
@Import({SecurityConfig.class, PasswordEncoderConfig.class, JwtAuthenticationFilter.class,
        OrderService.class, PaymentGatewayService.class, SepayWebhookService.class,
        UserService.class, UserDetailsServiceImpl.class, JwtService.class,
        AuthService.class, OAuthLoginCodeService.class})
class PaymentFlowTest {
    @Autowired MockMvc mvc;
    @Autowired ObjectMapper json;
    @Autowired PasswordEncoder encoder;
    @Autowired JwtService jwtService;
    @Autowired PaymentGatewayService paymentGatewayService;
    @Autowired OrderService orderService;

    @MockitoBean OrderRepository orders;
    @MockitoBean CartRepository carts;
    @MockitoBean ProductVariantRepository variants;
    @MockitoBean UserRepository users;
    @MockitoBean PointTransactionRepository pointTxs;
    @MockitoBean PaymentTransactionRepository txRepo;
    @MockitoBean NotificationService notifications;
    @MockitoBean OAuth2LoginSuccessHandler successHandler;
    @MockitoBean OAuth2LoginFailureHandler failureHandler;

    private final Map<Long, User> userStore = new HashMap<>();
    private final Map<Long, Order> orderStore = new HashMap<>();
    private final List<PaymentTransaction> txStore = new ArrayList<>();
    private final List<PointTransaction> pointTxStore = new ArrayList<>();
    private final Map<Long, ProductVariant> variantStore = new HashMap<>();
    private final AtomicLong userSeq = new AtomicLong(1);
    private final AtomicLong orderSeq = new AtomicLong(1);

    private User userA;
    private User userB;
    private String tokenA;
    private String tokenB;

    @BeforeEach
    void setup() {
        userStore.clear();
        orderStore.clear();
        txStore.clear();
        pointTxStore.clear();
        variantStore.clear();
        userSeq.set(1);
        orderSeq.set(1);

        ReflectionTestUtils.setField(paymentGatewayService, "vnpTmnCode", "");
        ReflectionTestUtils.setField(paymentGatewayService, "vnpHashSecret", "");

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
        when(orders.findByOrderStatusAndPaymentStatusAndPaymentMethodInAndPaymentExpiresAtBefore(any(), any(), any(), any()))
                .thenAnswer(i -> {
                    OrderStatus os = i.getArgument(0);
                    PaymentStatus ps = i.getArgument(1);
                    List<PaymentMethod> methods = i.getArgument(2);
                    Instant cutoff = i.getArgument(3);
                    return orderStore.values().stream()
                            .filter(o -> o.getOrderStatus() == os
                                    && o.getPaymentStatus() == ps
                                    && methods.contains(o.getPaymentMethod())
                                    && o.getPaymentExpiresAt() != null
                                    && o.getPaymentExpiresAt().isBefore(cutoff))
                            .toList();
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

        userA = users.save(User.builder().email("paya@example.com").fullName("Pay A")
                .password(encoder.encode("Pass123")).rewardPoints(0)
                .role(Role.USER).status(UserStatus.ACTIVE).authProvider(AuthProvider.LOCAL).build());
        userB = users.save(User.builder().email("payb@example.com").fullName("Pay B")
                .password(encoder.encode("Pass123")).rewardPoints(0)
                .role(Role.USER).status(UserStatus.ACTIVE).authProvider(AuthProvider.LOCAL).build());
        tokenA = jwtService.generateAccessToken(userA);
        tokenB = jwtService.generateAccessToken(userB);
    }

    private Order createOrder(User user, String code, PaymentMethod method, OrderStatus os, PaymentStatus ps, Instant expiresAt) {
        Order o = Order.builder()
                .orderCode(code)
                .user(user)
                .recipientName("Recipient")
                .phoneNumber("0912345678")
                .shippingAddress("123 Le Loi")
                .totalAmount(new BigDecimal("10000000"))
                .shippingFee(BigDecimal.ZERO)
                .discountAmount(BigDecimal.ZERO)
                .finalAmount(new BigDecimal("10000000"))
                .pointsUsed(0)
                .pointsEarned(0)
                .orderStatus(os)
                .paymentMethod(method)
                .paymentStatus(ps)
                .paymentExpiresAt(expiresAt)
                .items(new ArrayList<>())
                .build();
        return orders.save(o);
    }

    private String signVnPayQuery(Map<String, String> params, String secret) {
        Map<String, String> sorted = new TreeMap<>(params);
        StringBuilder sb = new StringBuilder();
        for (var e : sorted.entrySet()) {
            if (!sb.isEmpty()) sb.append('&');
            sb.append(URLEncoder.encode(e.getKey(), StandardCharsets.US_ASCII))
              .append('=')
              .append(URLEncoder.encode(e.getValue(), StandardCharsets.US_ASCII));
        }
        return PaymentGatewayService.hmacHex("HmacSHA512", secret, sb.toString());
    }

    private MockHttpServletRequestBuilder withParams(MockHttpServletRequestBuilder req, Map<String, String> params) {
        for (var e : params.entrySet()) req.param(e.getKey(), e.getValue());
        return req;
    }

    @Test
    void pay01_pay02_authAndOwnership() throws Exception {
        Order o = createOrder(userA, "ORDPAYAUTH", PaymentMethod.VNPAY, OrderStatus.PENDING, PaymentStatus.PENDING, Instant.now().plusSeconds(600));

        mvc.perform(post("/api/v1/payments/orders/" + o.getId() + "/create-url")).andExpect(status().isUnauthorized());
        mvc.perform(post("/api/v1/payments/sandbox/confirm").contentType("application/json")
                        .content(json.writeValueAsBytes(Map.of("orderCode", o.getOrderCode(), "status", "SUCCESS"))))
                .andExpect(status().isUnauthorized());
        mvc.perform(put("/api/v1/orders/" + o.getId() + "/payment-method").contentType("application/json")
                        .content(json.writeValueAsBytes(Map.of("paymentMethod", "COD"))))
                .andExpect(status().isUnauthorized());

        mvc.perform(post("/api/v1/payments/orders/" + o.getId() + "/create-url").header("Authorization", "Bearer " + tokenB))
                .andExpect(status().isForbidden());
        mvc.perform(post("/api/v1/payments/sandbox/confirm").header("Authorization", "Bearer " + tokenB)
                        .contentType("application/json")
                        .content(json.writeValueAsBytes(Map.of("orderCode", o.getOrderCode(), "status", "SUCCESS"))))
                .andExpect(status().isForbidden());
        mvc.perform(put("/api/v1/orders/" + o.getId() + "/payment-method").header("Authorization", "Bearer " + tokenB)
                        .contentType("application/json")
                        .content(json.writeValueAsBytes(Map.of("paymentMethod", "COD"))))
                .andExpect(status().isForbidden());
    }

    @Test
    void pay03_p3_createPaymentUrlRejectsInvalidAndExpiredOrders() throws Exception {
        Order cod = createOrder(userA, "ORDCOD", PaymentMethod.COD, OrderStatus.PENDING, PaymentStatus.PENDING, null);
        Order cancelled = createOrder(userA, "ORDCXL", PaymentMethod.VNPAY, OrderStatus.CANCELLED, PaymentStatus.FAILED, Instant.now().plusSeconds(600));
        Order paid = createOrder(userA, "ORDPAID", PaymentMethod.VNPAY, OrderStatus.CONFIRMED, PaymentStatus.PAID, Instant.now().plusSeconds(600));
        Order expired = createOrder(userA, "ORDEXP", PaymentMethod.VNPAY, OrderStatus.PENDING, PaymentStatus.PENDING, Instant.now().minus(5, ChronoUnit.MINUTES));

        for (Order o : List.of(cod, cancelled, paid, expired)) {
            mvc.perform(post("/api/v1/payments/orders/" + o.getId() + "/create-url").header("Authorization", "Bearer " + tokenA))
                    .andExpect(status().isBadRequest());
        }
    }

    @Test
    void pay04_changePaymentMethodLifecycle() throws Exception {
        Order o = createOrder(userA, "ORDCHG", PaymentMethod.VNPAY, OrderStatus.PENDING, PaymentStatus.PENDING, Instant.now().plusSeconds(600));

        mvc.perform(put("/api/v1/orders/" + o.getId() + "/payment-method").header("Authorization", "Bearer " + tokenA)
                        .contentType("application/json")
                        .content(json.writeValueAsBytes(Map.of("paymentMethod", "BANK_TRANSFER"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.paymentMethod").value("BANK_TRANSFER"));
        assertNotNull(o.getPaymentExpiresAt());

        mvc.perform(put("/api/v1/orders/" + o.getId() + "/payment-method").header("Authorization", "Bearer " + tokenA)
                        .contentType("application/json")
                        .content(json.writeValueAsBytes(Map.of("paymentMethod", "COD"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.paymentMethod").value("COD"));
        assertNull(o.getPaymentExpiresAt());

        o.setPaymentStatus(PaymentStatus.PAID);
        mvc.perform(put("/api/v1/orders/" + o.getId() + "/payment-method").header("Authorization", "Bearer " + tokenA)
                        .contentType("application/json")
                        .content(json.writeValueAsBytes(Map.of("paymentMethod", "VNPAY"))))
                .andExpect(status().isBadRequest());
    }

    @Test
    void pay05_pay06_pay07_p1_vnpayIpnAndReturn() throws Exception {
        ReflectionTestUtils.setField(paymentGatewayService, "vnpTmnCode", "TESTTMN");
        ReflectionTestUtils.setField(paymentGatewayService, "vnpHashSecret", "TESTSECRET");
        try {
            Order okOrder = createOrder(userA, "ORDVNP1", PaymentMethod.VNPAY, OrderStatus.PENDING, PaymentStatus.PENDING, Instant.now().plusSeconds(600));
            Map<String, String> params = new TreeMap<>();
            params.put("vnp_TxnRef", okOrder.getOrderCode());
            params.put("vnp_Amount", "1000000000");
            params.put("vnp_ResponseCode", "00");
            params.put("vnp_TransactionStatus", "00");
            params.put("vnp_TransactionNo", "TX001");
            params.put("vnp_SecureHash", signVnPayQuery(params, "TESTSECRET"));

            // PAY-05 valid IPN then duplicate
            mvc.perform(withParams(get("/api/v1/payments/vnpay/ipn"), params))
                    .andExpect(status().isOk()).andExpect(jsonPath("$.RspCode").value("00"));
            assertEquals(PaymentStatus.PAID, okOrder.getPaymentStatus());
            assertEquals(OrderStatus.CONFIRMED, okOrder.getOrderStatus());
            assertEquals(1, txStore.size());

            mvc.perform(withParams(get("/api/v1/payments/vnpay/ipn"), params))
                    .andExpect(status().isOk()).andExpect(jsonPath("$.RspCode").value("02"));
            assertEquals(1, txStore.size());

            // PAY-06 bad signature, bad amount, unknown order
            Map<String, String> badSig = new TreeMap<>(params);
            badSig.put("vnp_SecureHash", "deadbeef");
            mvc.perform(withParams(get("/api/v1/payments/vnpay/ipn"), badSig))
                    .andExpect(status().isOk()).andExpect(jsonPath("$.RspCode").value("97"));

            Map<String, String> badAmt = new TreeMap<>(params);
            badAmt.remove("vnp_SecureHash");
            badAmt.put("vnp_Amount", "100");
            badAmt.put("vnp_SecureHash", signVnPayQuery(badAmt, "TESTSECRET"));
            mvc.perform(withParams(get("/api/v1/payments/vnpay/ipn"), badAmt))
                    .andExpect(status().isOk()).andExpect(jsonPath("$.RspCode").value("04"));

            Map<String, String> unknown = new TreeMap<>(params);
            unknown.remove("vnp_SecureHash");
            unknown.put("vnp_TxnRef", "ORDUNKNOWN");
            unknown.put("vnp_SecureHash", signVnPayQuery(unknown, "TESTSECRET"));
            mvc.perform(withParams(get("/api/v1/payments/vnpay/ipn"), unknown))
                    .andExpect(status().isOk()).andExpect(jsonPath("$.RspCode").value("01"));

            // PAY-07 (P1): late IPN 00 on CANCELLED order must NOT mark PAID, and return URL must reflect failure
            Order cancelled = createOrder(userA, "ORDVNPCXL", PaymentMethod.VNPAY, OrderStatus.CANCELLED, PaymentStatus.FAILED, Instant.now().minusSeconds(60));
            Map<String, String> lateParams = new TreeMap<>();
            lateParams.put("vnp_TxnRef", cancelled.getOrderCode());
            lateParams.put("vnp_Amount", "1000000000");
            lateParams.put("vnp_ResponseCode", "00");
            lateParams.put("vnp_TransactionStatus", "00");
            lateParams.put("vnp_TransactionNo", "TXLATE");
            lateParams.put("vnp_SecureHash", signVnPayQuery(lateParams, "TESTSECRET"));

            mvc.perform(withParams(get("/api/v1/payments/vnpay/ipn"), lateParams))
                    .andExpect(status().isOk()).andExpect(jsonPath("$.RspCode").value("02"));
            assertNotEquals(PaymentStatus.PAID, cancelled.getPaymentStatus());

            String loc = mvc.perform(withParams(get("/api/v1/payments/vnpay/return"), lateParams))
                    .andExpect(status().isFound()).andReturn().getResponse().getHeader(HttpHeaders.LOCATION);
            assertNotNull(loc);
            assertTrue(loc.contains("status=failed"), "Expected status=failed redirect for cancelled order, got: " + loc);
        } finally {
            ReflectionTestUtils.setField(paymentGatewayService, "vnpTmnCode", "");
            ReflectionTestUtils.setField(paymentGatewayService, "vnpHashSecret", "");
        }
    }

    @Test
    void pay08_pay09_sepayWebhookAuthAndIdempotency() throws Exception {
        Order qrOrder = createOrder(userA, "ORDQR100", PaymentMethod.BANK_TRANSFER, OrderStatus.PENDING, PaymentStatus.PENDING, Instant.now().plusSeconds(600));
        Order codOrder = createOrder(userA, "ORDCOD100", PaymentMethod.COD, OrderStatus.PENDING, PaymentStatus.PENDING, null);
        Order cxlOrder = createOrder(userA, "ORDCXL100", PaymentMethod.BANK_TRANSFER, OrderStatus.CANCELLED, PaymentStatus.FAILED, Instant.now().minusSeconds(60));

        String body = json.writeValueAsString(Map.of(
                "id", "SP1", "gateway", "MBBank", "transferType", "in",
                "transferAmount", 10000000, "content", "Thanh toan ORDQR100"));

        // Invalid auth -> 401
        mvc.perform(post("/api/v1/payments/vietqr/webhook")
                        .header("Authorization", "Apikey wrong")
                        .contentType("application/json").content(body))
                .andExpect(status().isUnauthorized());

        // Valid API key -> MATCHED then DUPLICATED
        mvc.perform(post("/api/v1/payments/vietqr/webhook")
                        .header("Authorization", "Apikey test-sepay-secret")
                        .contentType("application/json").content(body))
                .andExpect(status().isOk()).andExpect(jsonPath("$.status").value("MATCHED"));
        assertEquals(PaymentStatus.PAID, qrOrder.getPaymentStatus());

        mvc.perform(post("/api/v1/payments/vietqr/webhook")
                        .header("Authorization", "Apikey test-sepay-secret")
                        .contentType("application/json").content(body))
                .andExpect(status().isOk()).andExpect(jsonPath("$.status").value("DUPLICATED"));

        // Ignored cases: COD & CANCELLED & underpaid
        String codBody = json.writeValueAsString(Map.of(
                "id", "SP2", "transferType", "in", "transferAmount", 10000000, "content", "ORDCOD100"));
        mvc.perform(post("/api/v1/payments/vietqr/webhook")
                        .header("Authorization", "Apikey test-sepay-secret")
                        .contentType("application/json").content(codBody))
                .andExpect(status().isOk()).andExpect(jsonPath("$.status").value("IGNORED_PAYMENT_METHOD"));
        assertEquals(PaymentStatus.PENDING, codOrder.getPaymentStatus());

        String cxlBody = json.writeValueAsString(Map.of(
                "id", "SP3", "transferType", "in", "transferAmount", 10000000, "content", "ORDCXL100"));
        mvc.perform(post("/api/v1/payments/vietqr/webhook")
                        .header("Authorization", "Apikey test-sepay-secret")
                        .contentType("application/json").content(cxlBody))
                .andExpect(status().isOk()).andExpect(jsonPath("$.status").value("IGNORED_ORDER_CANCELLED"));
        assertEquals(PaymentStatus.FAILED, cxlOrder.getPaymentStatus());
    }

    @Test
    void pay10_expireOverdueQrOrdersIdempotent() {
        ProductVariant v = ProductVariant.builder().sku("SKU1").name("V1").price(new BigDecimal("10000000")).stock(4).status("ACTIVE").build();
        v.setId(50L);
        variantStore.put(50L, v);

        Order exp = createOrder(userA, "ORDEXPIRE1", PaymentMethod.BANK_TRANSFER, OrderStatus.PENDING, PaymentStatus.PENDING, Instant.now().minus(2, ChronoUnit.MINUTES));
        exp.setPointsUsed(500);
        exp.addItem(OrderItem.builder().variant(v).productName("P").variantName("V1").sku("SKU1").price(new BigDecimal("10000000")).quantity(2).totalPrice(new BigDecimal("20000000")).build());

        assertEquals(1, orderService.expireOverdueQrOrders());
        assertEquals(OrderStatus.CANCELLED, exp.getOrderStatus());
        assertEquals(PaymentStatus.FAILED, exp.getPaymentStatus());
        assertEquals(6, v.getStock());
        assertEquals(500, userA.getRewardPoints());

        assertEquals(0, orderService.expireOverdueQrOrders());
        assertEquals(6, v.getStock());
        assertEquals(500, userA.getRewardPoints());
    }

    @Test
    void pay11_p2_sandboxConfirmRejectsAlreadyPaidOrder() throws Exception {
        Order o = createOrder(userA, "ORDSIM1", PaymentMethod.VNPAY, OrderStatus.CONFIRMED, PaymentStatus.PAID, Instant.now().plusSeconds(600));
        mvc.perform(post("/api/v1/payments/sandbox/confirm").header("Authorization", "Bearer " + tokenA)
                        .contentType("application/json")
                        .content(json.writeValueAsBytes(Map.of("orderCode", o.getOrderCode(), "status", "FAILED"))))
                .andExpect(status().isBadRequest());
        assertEquals(PaymentStatus.PAID, o.getPaymentStatus());
        assertEquals(0, txStore.size());
    }
}
