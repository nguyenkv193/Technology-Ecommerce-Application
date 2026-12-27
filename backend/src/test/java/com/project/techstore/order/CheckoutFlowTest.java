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
import com.project.techstore.order.entity.Order;
import com.project.techstore.order.repository.OrderRepository;
import com.project.techstore.product.entity.Product;
import com.project.techstore.product.entity.ProductStatus;
import com.project.techstore.product.entity.ProductVariant;
import com.project.techstore.product.repository.ProductVariantRepository;
import com.project.techstore.user.entity.AuthProvider;
import com.project.techstore.user.entity.PointTransaction;
import com.project.techstore.user.entity.Role;
import com.project.techstore.user.entity.User;
import com.project.techstore.user.entity.UserStatus;
import com.project.techstore.user.repository.PointTransactionRepository;
import com.project.techstore.user.repository.UserRepository;
import com.project.techstore.user.service.UserService;
import com.project.techstore.order.service.OrderService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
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
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(controllers = {AuthController.class, OrderController.class},
        properties = "jwt.secret=404E635266556A586E3272357538782F413F4428472B4B6250645367566B5970")
@Import({SecurityConfig.class, PasswordEncoderConfig.class, JwtAuthenticationFilter.class,
        OrderService.class, UserService.class, UserDetailsServiceImpl.class, JwtService.class,
        AuthService.class, OAuthLoginCodeService.class})
class CheckoutFlowTest {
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
    private final Map<Long, Cart> cartStore = new HashMap<>();
    private final Map<Long, ProductVariant> variantStore = new HashMap<>();
    private final List<Order> orderStore = new ArrayList<>();
    private final List<PointTransaction> pointTxStore = new ArrayList<>();
    private final AtomicLong userSeq = new AtomicLong(1);
    private final AtomicLong orderSeq = new AtomicLong(1);

    private User userA;
    private User userB;
    private String tokenA;
    private String tokenB;
    private ProductVariant v1;
    private ProductVariant v2;
    private ProductVariant vInactive;
    private ProductVariant vInactiveProduct;

    @BeforeEach
    void setup() {
        userStore.clear();
        cartStore.clear();
        variantStore.clear();
        orderStore.clear();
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

        when(orders.save(any(Order.class))).thenAnswer(i -> {
            Order o = i.getArgument(0);
            if (o.getId() == null) o.setId(orderSeq.getAndIncrement());
            orderStore.add(o);
            return o;
        });
        when(pointTxs.save(any(PointTransaction.class))).thenAnswer(i -> {
            PointTransaction tx = i.getArgument(0);
            pointTxStore.add(tx);
            return tx;
        });

        userA = users.save(User.builder().email("chka@example.com").fullName("User A")
                .password(encoder.encode("Pass123")).rewardPoints(5000)
                .role(Role.USER).status(UserStatus.ACTIVE).authProvider(AuthProvider.LOCAL).build());
        userB = users.save(User.builder().email("chkb@example.com").fullName("User B")
                .password(encoder.encode("Pass123")).rewardPoints(0)
                .role(Role.USER).status(UserStatus.ACTIVE).authProvider(AuthProvider.LOCAL).build());
        tokenA = jwtService.generateAccessToken(userA);
        tokenB = jwtService.generateAccessToken(userB);

        Product activeProduct = Product.builder().name("Laptop Pro").slug("laptop-pro").status(ProductStatus.ACTIVE).build();
        activeProduct.setId(100L);
        Product inactiveProduct = Product.builder().name("Legacy Laptop").slug("legacy-laptop").status(ProductStatus.INACTIVE).build();
        inactiveProduct.setId(101L);

        v1 = ProductVariant.builder().product(activeProduct).sku("LP-16").name("16GB")
                .price(new BigDecimal("10000000")).stock(5).rewardPoints(100L).status("ACTIVE").build();
        v1.setId(10L);
        v2 = ProductVariant.builder().product(activeProduct).sku("LP-32").name("32GB")
                .price(new BigDecimal("5000000")).stock(1).rewardPoints(50L).status("ACTIVE").build();
        v2.setId(11L);
        vInactive = ProductVariant.builder().product(activeProduct).sku("LP-OFF").name("Disabled")
                .price(new BigDecimal("9000000")).stock(5).status("INACTIVE").build();
        vInactive.setId(12L);
        vInactiveProduct = ProductVariant.builder().product(inactiveProduct).sku("OLD-16").name("16GB")
                .price(new BigDecimal("8000000")).stock(5).status("ACTIVE").build();
        vInactiveProduct.setId(13L);

        variantStore.put(v1.getId(), v1);
        variantStore.put(v2.getId(), v2);
        variantStore.put(vInactive.getId(), vInactive);
        variantStore.put(vInactiveProduct.getId(), vInactiveProduct);
    }

    private void setCart(User user, ProductVariant variant, int quantity) {
        Cart cart = Cart.builder().user(user).items(new ArrayList<>()).build();
        cart.setId(user.getId());
        CartItem item = CartItem.builder().cart(cart).variant(variant).quantity(quantity).build();
        item.setId(user.getId() * 100);
        cart.addItem(item);
        cartStore.put(user.getId(), cart);
    }

    private Map<String, Object> validCheckout() {
        Map<String, Object> m = new HashMap<>();
        m.put("recipientName", "Nguyen An");
        m.put("phoneNumber", "0912345678");
        m.put("shippingAddress", "123 Le Loi, Q1, HCM");
        m.put("paymentMethod", "COD");
        m.put("pointsToUse", 0);
        return m;
    }

    @Test
    void chk01_unauthenticatedCheckoutReturns401() throws Exception {
        mvc.perform(post("/api/v1/orders/checkout").contentType("application/json")
                        .content(json.writeValueAsBytes(validCheckout())))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void chk02_emptyCartRejected() throws Exception {
        cartStore.put(userA.getId(), Cart.builder().user(userA).items(new ArrayList<>()).build());
        mvc.perform(post("/api/v1/orders/checkout").header("Authorization", "Bearer " + tokenA)
                        .contentType("application/json").content(json.writeValueAsBytes(validCheckout())))
                .andExpect(status().isBadRequest());
        assertTrue(orderStore.isEmpty());
    }

    @ParameterizedTest
    @ValueSource(strings = {"recipientName", "phoneNumber", "shippingAddress"})
    void chk03_missingRequiredFieldsRejected(String field) throws Exception {
        setCart(userA, v1, 1);
        var body = validCheckout();
        body.put(field, "   ");
        mvc.perform(post("/api/v1/orders/checkout").header("Authorization", "Bearer " + tokenA)
                        .contentType("application/json").content(json.writeValueAsBytes(body)))
                .andExpect(status().isBadRequest());
        assertTrue(orderStore.isEmpty());
    }

    @ParameterizedTest
    @ValueSource(strings = {"123", "0212345678", "0|12345678"})
    void chk04_k2_rejectInvalidPhoneFormat(String phone) throws Exception {
        setCart(userA, v1, 1);
        var body = validCheckout();
        body.put("phoneNumber", phone);
        mvc.perform(post("/api/v1/orders/checkout").header("Authorization", "Bearer " + tokenA)
                        .contentType("application/json").content(json.writeValueAsBytes(body)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void chk04_k4_nullPaymentMethodDefaultsToCod() throws Exception {
        setCart(userA, v1, 1);
        var body = validCheckout();
        body.put("paymentMethod", null);
        mvc.perform(post("/api/v1/orders/checkout").header("Authorization", "Bearer " + tokenA)
                        .contentType("application/json").content(json.writeValueAsBytes(body)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.paymentMethod").value("COD"));
    }

    @Test
    void chk05_outOfStockKeepsCartAndDoesNotCreateOrder() throws Exception {
        setCart(userA, v2, 2);
        mvc.perform(post("/api/v1/orders/checkout").header("Authorization", "Bearer " + tokenA)
                        .contentType("application/json").content(json.writeValueAsBytes(validCheckout())))
                .andExpect(status().isBadRequest());
        assertTrue(orderStore.isEmpty());
        assertEquals(1, cartStore.get(userA.getId()).getItems().size());
        assertEquals(1, v2.getStock());
    }

    @Test
    void chk06_twoUsersCompetingForLastItem() throws Exception {
        setCart(userA, v2, 1);
        setCart(userB, v2, 1);

        mvc.perform(post("/api/v1/orders/checkout").header("Authorization", "Bearer " + tokenA)
                        .contentType("application/json").content(json.writeValueAsBytes(validCheckout())))
                .andExpect(status().isCreated());
        assertEquals(0, v2.getStock());

        mvc.perform(post("/api/v1/orders/checkout").header("Authorization", "Bearer " + tokenB)
                        .contentType("application/json").content(json.writeValueAsBytes(validCheckout())))
                .andExpect(status().isBadRequest());
        assertEquals(1, orderStore.size());
        assertEquals(1, cartStore.get(userB.getId()).getItems().size());
    }

    @Test
    void chk07_k1_inactiveVariantOrProductRejectedAtCheckout() throws Exception {
        setCart(userA, vInactive, 1);
        mvc.perform(post("/api/v1/orders/checkout").header("Authorization", "Bearer " + tokenA)
                        .contentType("application/json").content(json.writeValueAsBytes(validCheckout())))
                .andExpect(status().isBadRequest());
        assertEquals(5, vInactive.getStock());

        setCart(userA, vInactiveProduct, 1);
        mvc.perform(post("/api/v1/orders/checkout").header("Authorization", "Bearer " + tokenA)
                        .contentType("application/json").content(json.writeValueAsBytes(validCheckout())))
                .andExpect(status().isBadRequest());
        assertEquals(5, vInactiveProduct.getStock());
    }

    @Test
    void chk08_chk09_chk10_validCheckoutPointsAndBounds() throws Exception {
        // CHK-10 exceeding balance
        setCart(userA, v1, 1);
        var tooManyPoints = validCheckout();
        tooManyPoints.put("pointsToUse", 6000);
        mvc.perform(post("/api/v1/orders/checkout").header("Authorization", "Bearer " + tokenA)
                        .contentType("application/json").content(json.writeValueAsBytes(tooManyPoints)))
                .andExpect(status().isBadRequest());
        assertTrue(orderStore.isEmpty());
        assertEquals(5000, userA.getRewardPoints());

        // CHK-08 + CHK-09 valid COD checkout with 1000 points
        v1.setStock(5);
        setCart(userA, v1, 2);
        var body = validCheckout();
        body.put("pointsToUse", 1000);
        mvc.perform(post("/api/v1/orders/checkout").header("Authorization", "Bearer " + tokenA)
                        .contentType("application/json").content(json.writeValueAsBytes(body)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.totalAmount").value(20000000))
                .andExpect(jsonPath("$.data.discountAmount").value(100000))
                .andExpect(jsonPath("$.data.finalAmount").value(19900000))
                .andExpect(jsonPath("$.data.pointsUsed").value(1000))
                .andExpect(jsonPath("$.data.pointsEarned").value(200));

        assertEquals(3, v1.getStock());
        assertEquals(4000, userA.getRewardPoints());
        assertEquals(0, cartStore.get(userA.getId()).getItems().size());
        assertEquals(1, pointTxStore.size());
        assertEquals(-1000, pointTxStore.get(0).getPointsDelta());
    }
}
