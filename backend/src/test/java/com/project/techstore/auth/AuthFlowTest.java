package com.project.techstore.auth;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.project.techstore.auth.controller.AuthController;
import com.project.techstore.auth.dto.RegisterRequest;
import com.project.techstore.auth.oauth2.*;
import com.project.techstore.auth.security.*;
import com.project.techstore.auth.service.AuthService;
import com.project.techstore.common.config.PasswordEncoderConfig;
import com.project.techstore.common.config.SecurityConfig;
import com.project.techstore.common.exception.AppException;
import com.project.techstore.common.exception.ErrorCode;
import com.project.techstore.user.controller.UserController;
import com.project.techstore.user.dto.AddressRequest;
import com.project.techstore.user.dto.UserProfileUpdateRequest;
import com.project.techstore.user.entity.*;
import com.project.techstore.user.repository.*;
import com.project.techstore.user.service.*;
import org.junit.jupiter.api.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.context.annotation.Import;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;

import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(controllers = {AuthController.class, UserController.class},
        properties = "jwt.secret=404E635266556A586E3272357538782F413F4428472B4B6250645367566B5970")
@Import({SecurityConfig.class, PasswordEncoderConfig.class, JwtAuthenticationFilter.class,
        UserService.class, UserDetailsServiceImpl.class, JwtService.class, AuthService.class, OAuthLoginCodeService.class})
class AuthFlowTest {
    @Autowired MockMvc mvc;
    @Autowired jakarta.validation.Validator validator;
    @Autowired ObjectMapper json;
    @Autowired PasswordEncoder encoder;
    @Autowired AuthService service;
    @Autowired OAuthLoginCodeService codes;
    @MockitoBean UserRepository users;

    @MockitoBean AddressService addresses;
    @MockitoBean PointTransactionRepository points;
    @MockitoBean OAuth2LoginSuccessHandler successHandler;
    @MockitoBean OAuth2LoginFailureHandler failureHandler;

    private static final String EMAIL = "qa@example.com";
    private static final String PASSWORD = "fixture-only";
    private final Map<String, User> records = new HashMap<>();

    @BeforeEach
    void setup() {
        when(users.findByEmail(any())).thenAnswer(i -> Optional.ofNullable(records.get(i.getArgument(0))));
        when(users.existsByEmail(any())).thenAnswer(i -> records.containsKey(i.getArgument(0)));
        when(users.findById(any())).thenAnswer(i -> records.values().stream()
                .filter(u -> u.getId().equals(i.getArgument(0))).findFirst());
        when(users.save(any(User.class))).thenAnswer(i -> {
            User u = i.getArgument(0);
            if (u.getId() == null) u.setId(100L + records.size());
            records.put(u.getEmail(), u);
            return u;
        });
    }

    private JsonNode send(String endpoint, Object body, int expected) throws Exception {
        var result = mvc.perform(post("/api/v1/auth/" + endpoint).contentType("application/json")
                        .content(json.writeValueAsBytes(body)))
                .andExpect(status().is(expected)).andReturn();
        var response = json.readTree(result.getResponse().getContentAsByteArray());
        if (expected >= 400) {
            assertFalse(response.path("success").asBoolean());
            assertFalse(response.path("data").hasNonNull("accessToken"));
            if ("VALIDATION_ERROR".equals(response.path("code").asText())) {
                // For blank input, data.refreshToken is the field error message.
                if (endpoint.equals("refresh")) {
                    assertTrue(response.at("/data/refreshToken").asText().contains("trống"));
                }
            } else {
                assertFalse(response.path("data").hasNonNull("refreshToken"));
            }
        }
        return response.path("data");
    }

    private Map<String, String> form() {
        return new HashMap<>(Map.of("fullName", "  An Nguyen ", "email", "QA@example.com", "password", PASSWORD));
    }

    private User fixture() {
        return users.save(User.builder().email(EMAIL).role(Role.USER).fullName("An Nguyen")
                .password(encoder.encode(PASSWORD)).status(UserStatus.ACTIVE).build());
    }

    private JsonNode login() throws Exception {
        return send("login", Map.of("email", "QA@example.com", "password", PASSWORD), 200);
    }

    private void me(JsonNode session) throws Exception {
        mvc.perform(get("/api/v1/auth/me").header("Authorization", "Bearer " + session.get("accessToken").asText()))
                .andExpect(status().isOk()).andExpect(jsonPath("$.data.id").value(100))
                .andExpect(jsonPath("$.data.email").value(EMAIL)).andExpect(jsonPath("$.data.password").doesNotExist());
    }

    @Test void registrationAndDuplicate() throws Exception {
        var data = send("register", form(), 201);
        assertEquals("USER", data.at("/user/role").asText());
        assertEquals("An Nguyen", records.get(EMAIL).getFullName());
        me(data);
        var duplicate = form();
        send("register", duplicate, 400);
        duplicate.put("email", EMAIL);
        send("register", duplicate, 400);
        verify(users, times(1)).save(any(User.class));
    }

    @ParameterizedTest @ValueSource(strings = {"fullName", "email", "password"})
    void requiredFields(String field) throws Exception {
        var input = form();
        input.remove(field);
        send("register", input, 400);
        assertTrue(records.isEmpty());
    }

    @ParameterizedTest @ValueSource(strings = {"email:bad", "fullName:  ", "phone:0212345678",
            "phone:031234567", "phone:03123456789", "phone:03a2345678"})
    void invalidFields(String pair) throws Exception {
        var input = form();
        input.put(pair.split(":")[0], pair.split(":")[1]);
        send("register", input, 400);
    }

    @ParameterizedTest @ValueSource(ints = {1, 2, 50, 51, 100, 101})
    void nameLength(int length) throws Exception {
        var input = form();
        input.put("fullName", "A".repeat(length));
        send("register", input, length >= 2 && length <= 100 ? 201 : 400);
    }

    @ParameterizedTest @ValueSource(ints = {5, 6, 32, 33})
    void passwordLength(int length) throws Exception {
        var input = form();
        input.put("password", "a".repeat(length));
        send("register", input, length >= 6 && length <= 32 ? 201 : 400);
    }

    @ParameterizedTest @ValueSource(strings = {"0312345678", "+84512345678", "0712345678", "0812345678", "0912345678"})
    void phoneRoundTrip(String phone) throws Exception {
        var input = form();
        input.put("phone", phone);
        send("register", input, 201);
        assertEquals(phone, records.get(EMAIL).getPhone());
    }

    @Test void rejectPipeInPhone() throws Exception {
        var input = form();
        input.put("phone", "0|12345678");
        send("register", input, 400);
    }

    @ParameterizedTest
    @ValueSource(classes = {RegisterRequest.class, UserProfileUpdateRequest.class, AddressRequest.class})
    void phonePrefixesAreConsistent(Class<?> requestType) {
        for (String prefix : List.of("0", "+84")) {
            for (String digit : List.of("3", "5", "7", "8", "9")) {
                assertTrue(validator.validateValue(requestType, "phone", prefix + digit + "12345678").isEmpty());
            }
            assertFalse(validator.validateValue(requestType, "phone", prefix + "|12345678").isEmpty());
        }
    }

    @Test void rejectShortNameAfterTrim() throws Exception {
        var input = form();
        input.put("fullName", " A ");
        send("register", input, 400);
    }

    @Test void trimBeforeValidatingRegistrationAndProfile() throws Exception {
        var input = form();
        var name = "A".repeat(100);
        input.put("fullName", "\u00a0 " + name + "\t");
        var session = send("register", input, 201);
        assertEquals(name, session.at("/user/fullName").asText());
        var bearer = "Bearer " + session.get("accessToken").asText();
        for (String invalid : List.of(" A ", "\u00a0A\u00a0", "A".repeat(101))) {
            mvc.perform(put("/api/v1/users/profile").header("Authorization", bearer)
                            .contentType("application/json").content(json.writeValueAsBytes(Map.of("fullName", invalid))))
                    .andExpect(status().isBadRequest());
        }
        mvc.perform(put("/api/v1/users/profile").header("Authorization", bearer)
                        .contentType("application/json").content(json.writeValueAsBytes(Map.of("fullName", "  An  Nguyen  "))))
                .andExpect(status().isOk()).andExpect(jsonPath("$.data.fullName").value("An  Nguyen"));
    }

    @Test void credentialsAndBlock() throws Exception {
        var input = Map.of("email", EMAIL, "password", PASSWORD);
        send("login", input, 401);
        var user = fixture();
        send("login", Map.of("email", EMAIL, "password", "other-test"), 401);
        user.setStatus(UserStatus.BLOCKED);
        send("login", input, 403);
        user.setStatus(UserStatus.ACTIVE);
        me(login());
        user.setPassword(null);
        send("login", input, 401);
    }

    @Test void refreshAndProfile() throws Exception {
        mvc.perform(get("/api/v1/auth/me")).andExpect(status().isUnauthorized());
        fixture();
        var session = login();
        me(session);
        var next = send("refresh", Map.of("refreshToken", session.get("refreshToken")), 200);
        assertFalse(next.path("refreshToken").asText().isBlank());
        me(next);
        send("refresh", Map.of("refreshToken", ""), 400);
    }

    @Test void blockedSession() throws Exception {
        var user = fixture();
        var session = login();
        user.setStatus(UserStatus.BLOCKED);
        mvc.perform(get("/api/v1/auth/me").header("Authorization", "Bearer " + session.get("accessToken").asText()))
                .andExpect(status().isUnauthorized());
        send("refresh", Map.of("refreshToken", session.get("refreshToken")), 403);
    }

    @Test void adminUnlockRestoresCustomerRole() throws Exception {
        var customer = fixture();
        customer.setStatus(UserStatus.BLOCKED);
        var manager = users.save(User.builder().email("manager@example.com").role(Role.ADMIN)
                .password(encoder.encode(PASSWORD)).status(UserStatus.ACTIVE).build());
        var session = send("login", Map.of("email", manager.getEmail(), "password", PASSWORD), 200);
        mvc.perform(patch("/api/v1/users/admin/{id}", customer.getId())
                        .header("Authorization", "Bearer " + session.get("accessToken").asText())
                        .contentType("application/json").content(json.writeValueAsBytes(Map.of("status", "ACTIVE"))))
                .andExpect(status().isOk()).andExpect(jsonPath("$.data.status").value("ACTIVE"));
        var restored = login();
        assertEquals("USER", restored.at("/user/role").asText());
        me(restored);
    }

    @ParameterizedTest @ValueSource(strings = {"phone", "phoneNumber"})
    void storefrontPhoneRoundTrip(String field) throws Exception {
        var input = form();
        input.put(field, "0312345678");
        var session = send("register", input, 201);
        mvc.perform(get("/api/v1/auth/me").header("Authorization", "Bearer " + session.get("accessToken").asText()))
                .andExpect(status().isOk()).andExpect(jsonPath("$.data.phone").value(input.get(field)));
    }

    @Test void adminOnly() throws Exception {
        var user = fixture();
        var path = "/api/v1/users/admin";
        mvc.perform(get(path)).andExpect(status().isUnauthorized());
        mvc.perform(get(path).header("Authorization", "Bearer " + login().get("accessToken").asText()))
                .andExpect(status().isForbidden());
        user.setRole(Role.ADMIN);
        when(users.findAll(org.mockito.ArgumentMatchers.<org.springframework.data.jpa.domain.Specification<User>>any(),
                any(org.springframework.data.domain.Pageable.class))).thenReturn(org.springframework.data.domain.Page.empty());
        mvc.perform(get(path).header("Authorization", "Bearer " + login().get("accessToken").asText()))
                .andExpect(status().isOk());
    }

    @Test void expiredOAuthCode() {
        String code = codes.issue(100L);
        var later = java.time.Instant.now().plusSeconds(121);
        try (var clock = mockStatic(java.time.Instant.class, CALLS_REAL_METHODS)) {
            clock.when(java.time.Instant::now).thenReturn(later);
            assertThrows(AppException.class, () -> codes.consume(code));
        }
    }

    @Test void expiredRefresh() throws Exception {
        var expired = new JwtService();
        org.springframework.test.util.ReflectionTestUtils.setField(expired, "secretKey",
                "404E635266556A586E3272357538782F413F4428472B4B6250645367566B5970");
        org.springframework.test.util.ReflectionTestUtils.setField(expired, "refreshTokenExpiration", -60000L);
        send("refresh", Map.of("refreshToken", expired.generateRefreshToken(fixture())), 400);
    }

    @Test void googleLifecycle() throws Exception {
        var google = service.loginWithOAuth2("google", "fixture", EMAIL, null, true);
        assertEquals("qa", google.getFullName());
        assertNull(google.getPassword());
        when(users.findByAuthProviderAndProviderSubject(AuthProvider.GOOGLE, "fixture")).thenReturn(Optional.of(google));
        assertSame(google, service.loginWithOAuth2("google", "fixture", EMAIL, "An", true));
        verify(users, times(1)).save(any(User.class));
        var code = Map.of("code", codes.issue(google.getId()));
        me(send("oauth2/exchange", code, 200));
        send("oauth2/exchange", code, 400);
        send("oauth2/exchange", Map.of("code", ""), 400);
        var pending = Map.of("code", codes.issue(google.getId()));
        google.setStatus(UserStatus.BLOCKED);
        send("oauth2/exchange", pending, 403);
        assertEquals(ErrorCode.ACCESS_DENIED, assertThrows(AppException.class,
                () -> service.loginWithOAuth2("google", "fixture", EMAIL, "An", true)).getErrorCode());
    }

    @Test void googleRejectsMissingOrDuplicateIdentity() {
        fixture();
        assertEquals(ErrorCode.EMAIL_ALREADY_EXISTS, assertThrows(AppException.class,
                () -> service.loginWithOAuth2("google", "new", EMAIL, "An", true)).getErrorCode());
        for (String missing : List.of("email", "subject")) {
            assertEquals(ErrorCode.INVALID_REQUEST, assertThrows(AppException.class,
                    () -> service.loginWithOAuth2("google", missing.equals("subject") ? "" : "new",
                            missing.equals("email") ? "" : EMAIL, "An", true)).getErrorCode());
        }
        verify(users, times(1)).save(any(User.class));
    }
}
