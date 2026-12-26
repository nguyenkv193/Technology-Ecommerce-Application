package com.project.techstore.user;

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
import com.project.techstore.common.config.PasswordEncoderConfig;
import com.project.techstore.common.config.SecurityConfig;
import com.project.techstore.user.controller.UserController;
import com.project.techstore.user.entity.Address;
import com.project.techstore.user.entity.AuthProvider;
import com.project.techstore.user.entity.Role;
import com.project.techstore.user.entity.User;
import com.project.techstore.user.entity.UserStatus;
import com.project.techstore.user.repository.AddressRepository;
import com.project.techstore.user.repository.PointTransactionRepository;
import com.project.techstore.user.repository.UserRepository;
import com.project.techstore.user.service.AddressService;
import com.project.techstore.user.service.UserService;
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

import java.time.Instant;
import java.util.*;
import java.util.concurrent.atomic.AtomicLong;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(controllers = {AuthController.class, UserController.class},
        properties = "jwt.secret=404E635266556A586E3272357538782F413F4428472B4B6250645367566B5970")
@Import({SecurityConfig.class, PasswordEncoderConfig.class, JwtAuthenticationFilter.class,
        UserService.class, AddressService.class, UserDetailsServiceImpl.class, JwtService.class,
        AuthService.class, OAuthLoginCodeService.class})
class UserFlowTest {
    @Autowired MockMvc mvc;
    @Autowired ObjectMapper json;
    @Autowired PasswordEncoder encoder;
    @MockitoBean UserRepository users;
    @MockitoBean AddressRepository addresses;
    @MockitoBean PointTransactionRepository points;
    @MockitoBean OAuth2LoginSuccessHandler successHandler;
    @MockitoBean OAuth2LoginFailureHandler failureHandler;

    private final Map<Long, User> userStore = new HashMap<>();
    private final Map<Long, Address> addressStore = new HashMap<>();
    private final AtomicLong userSeq = new AtomicLong(1);
    private final AtomicLong addrSeq = new AtomicLong(1);
    private long tick = 0;

    private User userA;
    private User userB;
    private User googleUser;
    private String tokenA;
    private String tokenB;
    private String tokenG;

    @BeforeEach
    void setup() throws Exception {
        userStore.clear();
        addressStore.clear();
        userSeq.set(1);
        addrSeq.set(1);
        tick = 0;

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

        when(addresses.findByUserIdOrderByIsDefaultDescCreatedAtDesc(any())).thenAnswer(i -> {
            Long uid = i.getArgument(0);
            return addressStore.values().stream()
                    .filter(a -> a.getUser() != null && uid.equals(a.getUser().getId()))
                    .sorted(Comparator
                            .comparing((Address a) -> Boolean.TRUE.equals(a.getIsDefault())).reversed()
                            .thenComparing(Address::getCreatedAt, Comparator.nullsLast(Comparator.reverseOrder())))
                    .toList();
        });
        when(addresses.findByIdAndUserId(any(), any())).thenAnswer(i -> {
            Long id = i.getArgument(0);
            Long uid = i.getArgument(1);
            Address a = addressStore.get(id);
            if (a != null && a.getUser() != null && uid.equals(a.getUser().getId())) {
                return Optional.of(a);
            }
            return Optional.empty();
        });
        when(addresses.save(any(Address.class))).thenAnswer(i -> {
            Address a = i.getArgument(0);
            if (a.getId() == null) a.setId(addrSeq.getAndIncrement());
            if (a.getCreatedAt() == null) a.setCreatedAt(Instant.ofEpochSecond(1_700_000_000L + (++tick)));
            addressStore.put(a.getId(), a);
            return a;
        });
        doAnswer(i -> {
            Address a = i.getArgument(0);
            addressStore.remove(a.getId());
            return null;
        }).when(addresses).delete(any(Address.class));
        doAnswer(i -> {
            Long uid = i.getArgument(0);
            addressStore.values().stream()
                    .filter(a -> a.getUser() != null && uid.equals(a.getUser().getId()))
                    .forEach(a -> a.setIsDefault(false));
            return null;
        }).when(addresses).resetDefaultAddressForUser(any());
        when(points.findTop50ByUserIdOrderByCreatedAtDesc(any())).thenReturn(List.of());

        userA = users.save(User.builder().email("usera@example.com").fullName("Nguyen An")
                .phone("0912345678").password(encoder.encode("OldPass123"))
                .role(Role.USER).status(UserStatus.ACTIVE).authProvider(AuthProvider.LOCAL).build());
        userB = users.save(User.builder().email("userb@example.com").fullName("Tran Binh")
                .phone("0987654321").password(encoder.encode("OldPass123"))
                .role(Role.USER).status(UserStatus.ACTIVE).authProvider(AuthProvider.LOCAL).build());
        googleUser = users.save(User.builder().email("google@example.com").fullName("Google User")
                .password(null).role(Role.USER).status(UserStatus.ACTIVE).authProvider(AuthProvider.GOOGLE).build());

        tokenA = loginAndGetToken("usera@example.com", "OldPass123");
        tokenB = loginAndGetToken("userb@example.com", "OldPass123");
        tokenG = jwtFor(googleUser);
    }

    @Autowired JwtService jwtService;

    private String jwtFor(User u) {
        return jwtService.generateAccessToken(u);
    }

    private String loginAndGetToken(String email, String password) throws Exception {
        var res = mvc.perform(post("/api/v1/auth/login")
                        .contentType("application/json")
                        .content(json.writeValueAsBytes(Map.of("email", email, "password", password))))
                .andExpect(status().isOk()).andReturn();
        return json.readTree(res.getResponse().getContentAsByteArray()).at("/data/accessToken").asText();
    }

    private Map<String, Object> validAddress(String name, boolean isDefault) {
        Map<String, Object> m = new HashMap<>();
        m.put("recipientName", name);
        m.put("phone", "0912345678");
        m.put("province", "Hồ Chí Minh");
        m.put("district", "Quận 1");
        m.put("ward", "Bến Nghé");
        m.put("addressDetail", "123 Lê Lợi");
        m.put("isDefault", isDefault);
        return m;
    }

    @Test
    void usr01_unauthenticatedRequestsReturn401() throws Exception {
        mvc.perform(get("/api/v1/users/profile")).andExpect(status().isUnauthorized());
        mvc.perform(put("/api/v1/users/profile").contentType("application/json").content("{}")).andExpect(status().isUnauthorized());
        mvc.perform(post("/api/v1/users/change-password").contentType("application/json").content("{}")).andExpect(status().isUnauthorized());
        mvc.perform(get("/api/v1/users/me/points-history")).andExpect(status().isUnauthorized());
        mvc.perform(get("/api/v1/users/addresses")).andExpect(status().isUnauthorized());
        mvc.perform(post("/api/v1/users/addresses").contentType("application/json").content("{}")).andExpect(status().isUnauthorized());
        mvc.perform(put("/api/v1/users/addresses/1").contentType("application/json").content("{}")).andExpect(status().isUnauthorized());
        mvc.perform(delete("/api/v1/users/addresses/1")).andExpect(status().isUnauthorized());
        mvc.perform(patch("/api/v1/users/addresses/1/default")).andExpect(status().isUnauthorized());
    }

    @Test
    void usr02_usr03_getAndUpdateProfileTrimsAndHidesPassword() throws Exception {
        mvc.perform(get("/api/v1/users/profile").header("Authorization", "Bearer " + tokenA))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.email").value("usera@example.com"))
                .andExpect(jsonPath("$.data.password").doesNotExist());

        mvc.perform(put("/api/v1/users/profile")
                        .header("Authorization", "Bearer " + tokenA)
                        .contentType("application/json")
                        .content(json.writeValueAsBytes(Map.of("fullName", "  Nguyen Van Moi  ", "phone", "+84912345678"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.fullName").value("Nguyen Van Moi"))
                .andExpect(jsonPath("$.data.phone").value("+84912345678"));
    }

    @ParameterizedTest
    @ValueSource(strings = {"", "   ", " A "})
    void usr04_rejectInvalidFullNames(String name) throws Exception {
        mvc.perform(put("/api/v1/users/profile")
                        .header("Authorization", "Bearer " + tokenA)
                        .contentType("application/json")
                        .content(json.writeValueAsBytes(Map.of("fullName", name))))
                .andExpect(status().isBadRequest());
    }

    @Test
    void usr04_rejectTooLongFullName() throws Exception {
        mvc.perform(put("/api/v1/users/profile")
                        .header("Authorization", "Bearer " + tokenA)
                        .contentType("application/json")
                        .content(json.writeValueAsBytes(Map.of("fullName", "A".repeat(101)))))
                .andExpect(status().isBadRequest());
    }

    @ParameterizedTest
    @ValueSource(strings = {"123", "0212345678", "031234567", "03a2345678", "0|12345678"})
    void usr05_rejectInvalidPhone(String phone) throws Exception {
        mvc.perform(put("/api/v1/users/profile")
                        .header("Authorization", "Bearer " + tokenA)
                        .contentType("application/json")
                        .content(json.writeValueAsBytes(Map.of("fullName", "Nguyen An", "phone", phone))))
                .andExpect(status().isBadRequest());
    }

    @Test
    void usr06_u2_clearingPhoneWithEmptyStringSetsNull() throws Exception {
        mvc.perform(put("/api/v1/users/profile")
                        .header("Authorization", "Bearer " + tokenA)
                        .contentType("application/json")
                        .content(json.writeValueAsBytes(Map.of("fullName", "Nguyen An", "phone", ""))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.phone").doesNotExist());
        assertNull(userStore.get(userA.getId()).getPhone());
    }

    @Test
    void usr07_setAndClearAvatarUrl() throws Exception {
        mvc.perform(put("/api/v1/users/profile")
                        .header("Authorization", "Bearer " + tokenA)
                        .contentType("application/json")
                        .content(json.writeValueAsBytes(Map.of("fullName", "Nguyen An", "avatarUrl", "https://example.com/a.png"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.avatarUrl").value("https://example.com/a.png"));

        mvc.perform(put("/api/v1/users/profile")
                        .header("Authorization", "Bearer " + tokenA)
                        .contentType("application/json")
                        .content(json.writeValueAsBytes(Map.of("fullName", "Nguyen An", "avatarUrl", ""))))
                .andExpect(status().isOk());
        assertNull(userStore.get(userA.getId()).getAvatarUrl());
    }

    @Test
    void usr08_usr10_usr11_usr12_changePasswordLifecycle() throws Exception {
        // USR-10 invalid lengths
        mvc.perform(post("/api/v1/users/change-password")
                        .header("Authorization", "Bearer " + tokenA)
                        .contentType("application/json")
                        .content(json.writeValueAsBytes(Map.of("currentPassword", "OldPass123", "newPassword", "12345"))))
                .andExpect(status().isBadRequest());
        mvc.perform(post("/api/v1/users/change-password")
                        .header("Authorization", "Bearer " + tokenA)
                        .contentType("application/json")
                        .content(json.writeValueAsBytes(Map.of("currentPassword", "OldPass123", "newPassword", "a".repeat(33)))))
                .andExpect(status().isBadRequest());

        // USR-11 same password
        mvc.perform(post("/api/v1/users/change-password")
                        .header("Authorization", "Bearer " + tokenA)
                        .contentType("application/json")
                        .content(json.writeValueAsBytes(Map.of("currentPassword", "OldPass123", "newPassword", "OldPass123"))))
                .andExpect(status().isBadRequest());

        // USR-12 Google-only user rejected without 500
        mvc.perform(post("/api/v1/users/change-password")
                        .header("Authorization", "Bearer " + tokenG)
                        .contentType("application/json")
                        .content(json.writeValueAsBytes(Map.of("currentPassword", "OldPass123", "newPassword", "NewPass456"))))
                .andExpect(status().is4xxClientError());

        // USR-08 valid password change
        mvc.perform(post("/api/v1/users/change-password")
                        .header("Authorization", "Bearer " + tokenA)
                        .contentType("application/json")
                        .content(json.writeValueAsBytes(Map.of("currentPassword", "OldPass123", "newPassword", "NewPass456"))))
                .andExpect(status().isOk());

        mvc.perform(post("/api/v1/auth/login")
                        .contentType("application/json")
                        .content(json.writeValueAsBytes(Map.of("email", "usera@example.com", "password", "OldPass123"))))
                .andExpect(status().isUnauthorized());
        loginAndGetToken("usera@example.com", "NewPass456");
    }

    @Test
    void usr13_to_usr17_addressCrudAndSingleDefault() throws Exception {
        // USR-13 first address auto-default
        var firstRes = mvc.perform(post("/api/v1/users/addresses")
                        .header("Authorization", "Bearer " + tokenA)
                        .contentType("application/json")
                        .content(json.writeValueAsBytes(validAddress("  First  ", false))))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.isDefault").value(true))
                .andExpect(jsonPath("$.data.recipientName").value("First"))
                .andReturn();
        long firstId = json.readTree(firstRes.getResponse().getContentAsByteArray()).at("/data/id").asLong();

        // USR-14 second address explicit default resets first
        var secondRes = mvc.perform(post("/api/v1/users/addresses")
                        .header("Authorization", "Bearer " + tokenA)
                        .contentType("application/json")
                        .content(json.writeValueAsBytes(validAddress("Second", true))))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.isDefault").value(true))
                .andReturn();
        long secondId = json.readTree(secondRes.getResponse().getContentAsByteArray()).at("/data/id").asLong();

        assertFalse(addressStore.get(firstId).getIsDefault());
        assertTrue(addressStore.get(secondId).getIsDefault());

        // USR-15 switch default back
        mvc.perform(patch("/api/v1/users/addresses/" + firstId + "/default")
                        .header("Authorization", "Bearer " + tokenA))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.isDefault").value(true));
        assertTrue(addressStore.get(firstId).getIsDefault());
        assertFalse(addressStore.get(secondId).getIsDefault());

        // USR-16 update trims
        var upd = validAddress("  First Updated  ", false);
        mvc.perform(put("/api/v1/users/addresses/" + firstId)
                        .header("Authorization", "Bearer " + tokenA)
                        .contentType("application/json")
                        .content(json.writeValueAsBytes(upd)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.recipientName").value("First Updated"));

        // USR-17 invalid phone
        var bad = validAddress("Bad", false);
        bad.put("phone", "0|12345678");
        mvc.perform(post("/api/v1/users/addresses")
                        .header("Authorization", "Bearer " + tokenA)
                        .contentType("application/json")
                        .content(json.writeValueAsBytes(bad)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void usr18_u3_deletingDefaultAddressPromotesRemainingAddress() throws Exception {
        var r1 = mvc.perform(post("/api/v1/users/addresses")
                        .header("Authorization", "Bearer " + tokenA)
                        .contentType("application/json")
                        .content(json.writeValueAsBytes(validAddress("Default One", true))))
                .andExpect(status().isCreated()).andReturn();
        long firstId = json.readTree(r1.getResponse().getContentAsByteArray()).at("/data/id").asLong();

        var r2 = mvc.perform(post("/api/v1/users/addresses")
                        .header("Authorization", "Bearer " + tokenA)
                        .contentType("application/json")
                        .content(json.writeValueAsBytes(validAddress("Second One", false))))
                .andExpect(status().isCreated()).andReturn();
        long secondId = json.readTree(r2.getResponse().getContentAsByteArray()).at("/data/id").asLong();

        mvc.perform(delete("/api/v1/users/addresses/" + firstId)
                        .header("Authorization", "Bearer " + tokenA))
                .andExpect(status().isOk());

        assertTrue(addressStore.containsKey(secondId));
        assertTrue(Boolean.TRUE.equals(addressStore.get(secondId).getIsDefault()),
                "Expected a remaining address to be promoted to default after deleting the default address");
    }

    @Test
    void usr19_crossUserAddressIsolation() throws Exception {
        var r1 = mvc.perform(post("/api/v1/users/addresses")
                        .header("Authorization", "Bearer " + tokenA)
                        .contentType("application/json")
                        .content(json.writeValueAsBytes(validAddress("User A Addr", true))))
                .andExpect(status().isCreated()).andReturn();
        long addrAId = json.readTree(r1.getResponse().getContentAsByteArray()).at("/data/id").asLong();

        var listB = mvc.perform(get("/api/v1/users/addresses")
                        .header("Authorization", "Bearer " + tokenB))
                .andExpect(status().isOk()).andReturn();
        JsonNode bData = json.readTree(listB.getResponse().getContentAsByteArray()).at("/data");
        assertEquals(0, bData.size());

        mvc.perform(put("/api/v1/users/addresses/" + addrAId)
                        .header("Authorization", "Bearer " + tokenB)
                        .contentType("application/json")
                        .content(json.writeValueAsBytes(validAddress("Hack", true))))
                .andExpect(status().isNotFound());
        mvc.perform(patch("/api/v1/users/addresses/" + addrAId + "/default")
                        .header("Authorization", "Bearer " + tokenB))
                .andExpect(status().isNotFound());
        mvc.perform(delete("/api/v1/users/addresses/" + addrAId)
                        .header("Authorization", "Bearer " + tokenB))
                .andExpect(status().isNotFound());

        assertTrue(addressStore.containsKey(addrAId));
        assertEquals("User A Addr", addressStore.get(addrAId).getRecipientName());
    }
}
