package com.project.techstore.cart;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.project.techstore.auth.controller.AuthController;
import com.project.techstore.auth.oauth2.OAuth2LoginFailureHandler;
import com.project.techstore.auth.oauth2.OAuth2LoginSuccessHandler;
import com.project.techstore.auth.oauth2.OAuthLoginCodeService;
import com.project.techstore.auth.security.JwtAuthenticationFilter;
import com.project.techstore.auth.security.JwtService;
import com.project.techstore.auth.security.UserDetailsServiceImpl;
import com.project.techstore.auth.service.AuthService;
import com.project.techstore.cart.controller.CartController;
import com.project.techstore.cart.entity.Cart;
import com.project.techstore.cart.entity.CartItem;
import com.project.techstore.cart.repository.CartItemRepository;
import com.project.techstore.cart.repository.CartRepository;
import com.project.techstore.cart.service.CartService;
import com.project.techstore.common.config.PasswordEncoderConfig;
import com.project.techstore.common.config.SecurityConfig;
import com.project.techstore.product.entity.Product;
import com.project.techstore.product.entity.ProductStatus;
import com.project.techstore.product.entity.ProductVariant;
import com.project.techstore.product.repository.ProductVariantRepository;
import com.project.techstore.user.entity.AuthProvider;
import com.project.techstore.user.entity.Role;
import com.project.techstore.user.entity.User;
import com.project.techstore.user.entity.UserStatus;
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
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(controllers = {AuthController.class, CartController.class},
        properties = "jwt.secret=404E635266556A586E3272357538782F413F4428472B4B6250645367566B5970")
@Import({SecurityConfig.class, PasswordEncoderConfig.class, JwtAuthenticationFilter.class,
        CartService.class, UserService.class, UserDetailsServiceImpl.class, JwtService.class,
        AuthService.class, OAuthLoginCodeService.class})
class CartFlowTest {
    @Autowired MockMvc mvc;
    @Autowired ObjectMapper json;
    @Autowired PasswordEncoder encoder;
    @Autowired JwtService jwtService;
    @MockitoBean CartRepository carts;
    @MockitoBean CartItemRepository cartItems;
    @MockitoBean ProductVariantRepository variants;
    @MockitoBean UserRepository users;
    @MockitoBean OAuth2LoginSuccessHandler successHandler;
    @MockitoBean OAuth2LoginFailureHandler failureHandler;

    private final Map<Long, User> userStore = new HashMap<>();
    private final Map<Long, Cart> cartStore = new HashMap<>();
    private final Map<Long, ProductVariant> variantStore = new HashMap<>();
    private final AtomicLong userSeq = new AtomicLong(1);
    private final AtomicLong cartSeq = new AtomicLong(1);
    private final AtomicLong itemSeq = new AtomicLong(1);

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
        userSeq.set(1);
        cartSeq.set(1);
        itemSeq.set(1);

        when(users.findByEmail(any())).thenAnswer(i -> {
            String email = i.getArgument(0);
            return userStore.values().stream().filter(u -> email.equals(u.getEmail())).findFirst();
        });
        when(users.findById(any())).thenAnswer(i -> Optional.ofNullable(userStore.get(i.getArgument(0))));
        when(users.save(any(User.class))).thenAnswer(i -> {
            User u = i.getArgument(0);
            if (u.getId() == null) u.setId(userSeq.getAndIncrement());
            userStore.put(u.getId(), u);
            return u;
        });

        when(carts.findByUserId(any())).thenAnswer(i -> Optional.ofNullable(cartStore.get(i.getArgument(0))));
        when(carts.findWithDetailsByUserId(any())).thenAnswer(i -> Optional.ofNullable(cartStore.get(i.getArgument(0))));
        when(carts.save(any(Cart.class))).thenAnswer(i -> {
            Cart c = i.getArgument(0);
            if (c.getId() == null) c.setId(cartSeq.getAndIncrement());
            if (c.getItems() != null) {
                for (CartItem item : c.getItems()) {
                    if (item.getId() == null) item.setId(itemSeq.getAndIncrement());
                }
            }
            cartStore.put(c.getUser().getId(), c);
            return c;
        });

        when(variants.findById(any())).thenAnswer(i -> Optional.ofNullable(variantStore.get(i.getArgument(0))));

        userA = users.save(User.builder().email("carta@example.com").fullName("Cart A")
                .password(encoder.encode("Pass123")).role(Role.USER).status(UserStatus.ACTIVE)
                .authProvider(AuthProvider.LOCAL).build());
        userB = users.save(User.builder().email("cartb@example.com").fullName("Cart B")
                .password(encoder.encode("Pass123")).role(Role.USER).status(UserStatus.ACTIVE)
                .authProvider(AuthProvider.LOCAL).build());
        tokenA = jwtService.generateAccessToken(userA);
        tokenB = jwtService.generateAccessToken(userB);

        Product activeProduct = Product.builder().name("Laptop Pro").slug("laptop-pro").status(ProductStatus.ACTIVE).build();
        activeProduct.setId(100L);
        Product inactiveProduct = Product.builder().name("Old Laptop").slug("old-laptop").status(ProductStatus.INACTIVE).build();
        inactiveProduct.setId(101L);

        v1 = ProductVariant.builder().product(activeProduct).sku("LP-16").name("16GB")
                .price(new BigDecimal("10000000")).stock(5).status("ACTIVE").build();
        v1.setId(10L);
        v2 = ProductVariant.builder().product(activeProduct).sku("LP-32").name("32GB")
                .price(new BigDecimal("15000000")).stock(2).status("ACTIVE").build();
        v2.setId(11L);
        vInactive = ProductVariant.builder().product(activeProduct).sku("LP-OLD").name("Discontinued")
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

    @Test
    void cart01_unauthenticatedRequestsReturn401() throws Exception {
        mvc.perform(get("/api/v1/cart")).andExpect(status().isUnauthorized());
        mvc.perform(post("/api/v1/cart/items").contentType("application/json").content("{}")).andExpect(status().isUnauthorized());
        mvc.perform(put("/api/v1/cart/items/1").contentType("application/json").content("{}")).andExpect(status().isUnauthorized());
        mvc.perform(delete("/api/v1/cart/items/1")).andExpect(status().isUnauthorized());
        mvc.perform(delete("/api/v1/cart")).andExpect(status().isUnauthorized());
    }

    @Test
    void cart02_crossUserCartIsolation() throws Exception {
        var added = mvc.perform(post("/api/v1/cart/items")
                        .header("Authorization", "Bearer " + tokenA)
                        .contentType("application/json")
                        .content(json.writeValueAsBytes(Map.of("variantId", 10, "quantity", 1))))
                .andExpect(status().isOk()).andReturn();
        long itemAId = json.readTree(added.getResponse().getContentAsByteArray()).at("/data/items/0/id").asLong();

        mvc.perform(get("/api/v1/cart").header("Authorization", "Bearer " + tokenB))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.totalItems").value(0));

        mvc.perform(put("/api/v1/cart/items/" + itemAId)
                        .header("Authorization", "Bearer " + tokenB)
                        .contentType("application/json")
                        .content(json.writeValueAsBytes(Map.of("quantity", 2))))
                .andExpect(status().isNotFound());

        mvc.perform(delete("/api/v1/cart/items/" + itemAId)
                        .header("Authorization", "Bearer " + tokenB))
                .andExpect(status().isNotFound());

        mvc.perform(get("/api/v1/cart").header("Authorization", "Bearer " + tokenA))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.totalItems").value(1));
    }

    @Test
    void cart03_addSameAndDifferentVariantsAccumulatesTotals() throws Exception {
        mvc.perform(post("/api/v1/cart/items").header("Authorization", "Bearer " + tokenA)
                        .contentType("application/json")
                        .content(json.writeValueAsBytes(Map.of("variantId", 10, "quantity", 2))))
                .andExpect(status().isOk());
        mvc.perform(post("/api/v1/cart/items").header("Authorization", "Bearer " + tokenA)
                        .contentType("application/json")
                        .content(json.writeValueAsBytes(Map.of("variantId", 10, "quantity", 1))))
                .andExpect(status().isOk());
        mvc.perform(post("/api/v1/cart/items").header("Authorization", "Bearer " + tokenA)
                        .contentType("application/json")
                        .content(json.writeValueAsBytes(Map.of("variantId", 11, "quantity", 1))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.items.length()").value(2))
                .andExpect(jsonPath("$.data.totalItems").value(4))
                .andExpect(jsonPath("$.data.totalPrice").value(45000000));
    }

    @Test
    void cart04_rejectInvalidQuantityAndOverStock() throws Exception {
        mvc.perform(post("/api/v1/cart/items").header("Authorization", "Bearer " + tokenA)
                        .contentType("application/json")
                        .content(json.writeValueAsBytes(Map.of("variantId", 10, "quantity", 0))))
                .andExpect(status().isBadRequest());
        mvc.perform(post("/api/v1/cart/items").header("Authorization", "Bearer " + tokenA)
                        .contentType("application/json")
                        .content(json.writeValueAsBytes(Map.of("variantId", 10, "quantity", -1))))
                .andExpect(status().isBadRequest());
        mvc.perform(post("/api/v1/cart/items").header("Authorization", "Bearer " + tokenA)
                        .contentType("application/json")
                        .content(json.writeValueAsBytes(Map.of("variantId", 9999, "quantity", 1))))
                .andExpect(status().isNotFound());
        mvc.perform(post("/api/v1/cart/items").header("Authorization", "Bearer " + tokenA)
                        .contentType("application/json")
                        .content(json.writeValueAsBytes(Map.of("variantId", 11, "quantity", 3))))
                .andExpect(status().isBadRequest());

        mvc.perform(post("/api/v1/cart/items").header("Authorization", "Bearer " + tokenA)
                        .contentType("application/json")
                        .content(json.writeValueAsBytes(Map.of("variantId", 11, "quantity", 2))))
                .andExpect(status().isOk());
        mvc.perform(post("/api/v1/cart/items").header("Authorization", "Bearer " + tokenA)
                        .contentType("application/json")
                        .content(json.writeValueAsBytes(Map.of("variantId", 11, "quantity", 1))))
                .andExpect(status().isBadRequest());
    }

    @Test
    void cart05_c3_rejectInactiveVariantOrProduct() throws Exception {
        mvc.perform(post("/api/v1/cart/items").header("Authorization", "Bearer " + tokenA)
                        .contentType("application/json")
                        .content(json.writeValueAsBytes(Map.of("variantId", 12, "quantity", 1))))
                .andExpect(status().isBadRequest());
        mvc.perform(post("/api/v1/cart/items").header("Authorization", "Bearer " + tokenA)
                        .contentType("application/json")
                        .content(json.writeValueAsBytes(Map.of("variantId", 13, "quantity", 1))))
                .andExpect(status().isBadRequest());
    }

    @Test
    void cart07_cart08_cart09_updateRemoveClear() throws Exception {
        var added = mvc.perform(post("/api/v1/cart/items").header("Authorization", "Bearer " + tokenA)
                        .contentType("application/json")
                        .content(json.writeValueAsBytes(Map.of("variantId", 11, "quantity", 1))))
                .andExpect(status().isOk()).andReturn();
        long itemId = json.readTree(added.getResponse().getContentAsByteArray()).at("/data/items/0/id").asLong();

        mvc.perform(put("/api/v1/cart/items/" + itemId).header("Authorization", "Bearer " + tokenA)
                        .contentType("application/json")
                        .content(json.writeValueAsBytes(Map.of("quantity", -1))))
                .andExpect(status().isBadRequest());
        mvc.perform(put("/api/v1/cart/items/" + itemId).header("Authorization", "Bearer " + tokenA)
                        .contentType("application/json")
                        .content(json.writeValueAsBytes(Map.of("quantity", 2))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.totalItems").value(2));
        mvc.perform(put("/api/v1/cart/items/" + itemId).header("Authorization", "Bearer " + tokenA)
                        .contentType("application/json")
                        .content(json.writeValueAsBytes(Map.of("quantity", 3))))
                .andExpect(status().isBadRequest());

        mvc.perform(delete("/api/v1/cart/items/" + itemId).header("Authorization", "Bearer " + tokenA))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.totalItems").value(0));

        mvc.perform(post("/api/v1/cart/items").header("Authorization", "Bearer " + tokenA)
                        .contentType("application/json")
                        .content(json.writeValueAsBytes(Map.of("variantId", 10, "quantity", 1))))
                .andExpect(status().isOk());
        mvc.perform(delete("/api/v1/cart").header("Authorization", "Bearer " + tokenA))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.totalItems").value(0));
    }

    @Test
    void cart11_livePriceRecalculation() throws Exception {
        mvc.perform(post("/api/v1/cart/items").header("Authorization", "Bearer " + tokenA)
                        .contentType("application/json")
                        .content(json.writeValueAsBytes(Map.of("variantId", 10, "quantity", 2))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.totalPrice").value(20000000));

        v1.setPrice(new BigDecimal("12000000"));
        var res = mvc.perform(get("/api/v1/cart").header("Authorization", "Bearer " + tokenA))
                .andExpect(status().isOk()).andReturn();
        JsonNode data = json.readTree(res.getResponse().getContentAsByteArray()).at("/data");
        assertEquals(12000000, data.at("/items/0/price").asInt());
        assertEquals(24000000, data.at("/items/0/subTotal").asInt());
        assertEquals(24000000, data.at("/totalPrice").asInt());
    }
}
