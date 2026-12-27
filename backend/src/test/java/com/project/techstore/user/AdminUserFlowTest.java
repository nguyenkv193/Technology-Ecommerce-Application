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
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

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
class AdminUserFlowTest {

    @Autowired MockMvc mvc;
    @Autowired ObjectMapper json;
    @Autowired PasswordEncoder encoder;
    @Autowired JwtService jwtService;
    @MockitoBean UserRepository users;
    @MockitoBean AddressRepository addresses;
    @MockitoBean PointTransactionRepository points;
    @MockitoBean OAuth2LoginSuccessHandler successHandler;
    @MockitoBean OAuth2LoginFailureHandler failureHandler;

    private final Map<Long, User> userStore = new HashMap<>();
    private final AtomicLong userSeq = new AtomicLong(1);

    private User adminUser;
    private User staffUser;
    private User customerUser;
    private User inactiveUser;
    private String adminToken;
    private String staffToken;
    private String customerToken;

    @BeforeEach
    void setup() throws Exception {
        userStore.clear();
        userSeq.set(1);

        when(users.findByEmail(any())).thenAnswer(i -> {
            String email = i.getArgument(0);
            return userStore.values().stream()
                    .filter(u -> email != null && email.equals(u.getEmail()))
                    .findFirst();
        });
        when(users.findById(any())).thenAnswer(i -> Optional.ofNullable(userStore.get(i.getArgument(0))));
        when(users.save(any(User.class))).thenAnswer(i -> {
            User u = i.getArgument(0);
            if (u.getId() == null) {
                u.setId(userSeq.getAndIncrement());
            }
            userStore.put(u.getId(), u);
            return u;
        });
        when(users.findAll(any(Specification.class), any(Pageable.class))).thenAnswer(i -> {
            Pageable p = i.getArgument(1);
            List<User> list = new ArrayList<>(userStore.values());
            return new PageImpl<>(list, p, list.size());
        });

        adminUser = seedUser("admin@example.com", "Admin User", Role.ADMIN, UserStatus.ACTIVE);
        staffUser = seedUser("staff@example.com", "Staff User", Role.STAFF, UserStatus.ACTIVE);
        customerUser = seedUser("khach@example.com", "Khach Thu Nghiem", Role.USER, UserStatus.ACTIVE);
        inactiveUser = seedUser("inactive@example.com", "Inactive User", Role.USER, UserStatus.INACTIVE);

        adminToken = login(adminUser.getEmail(), "Pass123!").get("accessToken").asText();
        staffToken = login(staffUser.getEmail(), "Pass123!").get("accessToken").asText();
        customerToken = login(customerUser.getEmail(), "Pass123!").get("accessToken").asText();
    }

    private User seedUser(String email, String fullName, Role role, UserStatus status) {
        User u = User.builder()
                .email(email)
                .password(encoder.encode("Pass123!"))
                .fullName(fullName)
                .phone("0912345678")
                .role(role)
                .status(status)
                .build();
        u.setId(userSeq.getAndIncrement());
        userStore.put(u.getId(), u);
        return u;
    }

    private JsonNode login(String email, String password) throws Exception {
        String body = mvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json.writeValueAsString(Map.of("email", email, "password", password))))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        return json.readTree(body).get("data");
    }

    @Test
    void admu01_onlyAdminCanAccessAdminUserEndpoints() throws Exception {
        // Guest -> 401
        mvc.perform(get("/api/v1/users/admin"))
                .andExpect(status().isUnauthorized());
        mvc.perform(patch("/api/v1/users/admin/{id}", customerUser.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"status\":\"BLOCKED\"}"))
                .andExpect(status().isUnauthorized());

        // USER -> 403
        mvc.perform(get("/api/v1/users/admin")
                        .header("Authorization", "Bearer " + customerToken))
                .andExpect(status().isForbidden());
        mvc.perform(patch("/api/v1/users/admin/{id}", inactiveUser.getId())
                        .header("Authorization", "Bearer " + customerToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"status\":\"BLOCKED\"}"))
                .andExpect(status().isForbidden());

        // STAFF -> 403
        mvc.perform(get("/api/v1/users/admin")
                        .header("Authorization", "Bearer " + staffToken))
                .andExpect(status().isForbidden());
        mvc.perform(patch("/api/v1/users/admin/{id}", customerUser.getId())
                        .header("Authorization", "Bearer " + staffToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"status\":\"BLOCKED\"}"))
                .andExpect(status().isForbidden());
    }

    @Test
    void admu02_adminListNormalizesPaginationAndSort() throws Exception {
        mvc.perform(get("/api/v1/users/admin")
                        .header("Authorization", "Bearer " + adminToken)
                        .param("keyword", "khach")
                        .param("role", "USER")
                        .param("status", "ACTIVE")
                        .param("page", "-1")
                        .param("size", "200"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.content").isArray());

        ArgumentCaptor<Pageable> pageableCaptor = ArgumentCaptor.forClass(Pageable.class);
        verify(users).findAll(any(Specification.class), pageableCaptor.capture());

        Pageable captured = pageableCaptor.getValue();
        assertEquals(0, captured.getPageNumber(), "Negative page must clamp to 0");
        assertEquals(100, captured.getPageSize(), "Size > 100 must clamp to 100");
        Sort.Order order = captured.getSort().getOrderFor("createdAt");
        assertNotNull(order);
        assertEquals(Sort.Direction.DESC, order.getDirection());
    }

    @Test
    void admu03_adminUpdateUserRoleStatusAndValidation() throws Exception {
        // Block
        mvc.perform(patch("/api/v1/users/admin/{id}", customerUser.getId())
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"status\":\"BLOCKED\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.status").value("BLOCKED"));
        assertEquals(UserStatus.BLOCKED, customerUser.getStatus());

        // Unblock
        mvc.perform(patch("/api/v1/users/admin/{id}", customerUser.getId())
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"status\":\"ACTIVE\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.status").value("ACTIVE"));
        assertEquals(UserStatus.ACTIVE, customerUser.getStatus());

        // Change role USER -> STAFF
        mvc.perform(patch("/api/v1/users/admin/{id}", customerUser.getId())
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"role\":\"STAFF\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.role").value("STAFF"));
        assertEquals(Role.STAFF, customerUser.getRole());

        // Empty body -> 400
        mvc.perform(patch("/api/v1/users/admin/{id}", customerUser.getId())
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isBadRequest());

        // Non-existent ID -> 404
        mvc.perform(patch("/api/v1/users/admin/{id}", 9999L)
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"status\":\"BLOCKED\"}"))
                .andExpect(status().isNotFound());
    }

    @Test
    void admu04_adminCannotBlockOrDemoteSelf() throws Exception {
        for (String payload : List.of(
                "{\"status\":\"BLOCKED\"}",
                "{\"status\":\"INACTIVE\"}",
                "{\"role\":\"USER\"}",
                "{\"role\":\"STAFF\"}"
        )) {
            mvc.perform(patch("/api/v1/users/admin/{id}", adminUser.getId())
                            .header("Authorization", "Bearer " + adminToken)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(payload))
                    .andExpect(status().isBadRequest());
        }
        assertEquals(UserStatus.ACTIVE, adminUser.getStatus());
        assertEquals(Role.ADMIN, adminUser.getRole());
    }

    @Test
    void admu05_blockedUserLosesActiveSessionRefreshAndLoginUntilUnblocked() throws Exception {
        JsonNode tokens = login(customerUser.getEmail(), "Pass123!");
        String accessToken = tokens.get("accessToken").asText();
        String refreshToken = tokens.get("refreshToken").asText();

        // Works while ACTIVE
        mvc.perform(get("/api/v1/users/profile")
                        .header("Authorization", "Bearer " + accessToken))
                .andExpect(status().isOk());

        // Admin blocks customer
        mvc.perform(patch("/api/v1/users/admin/{id}", customerUser.getId())
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"status\":\"BLOCKED\"}"))
                .andExpect(status().isOk());

        // Existing access token rejected with 401
        mvc.perform(get("/api/v1/users/profile")
                        .header("Authorization", "Bearer " + accessToken))
                .andExpect(status().isUnauthorized());

        // Existing refresh token rejected with 403
        mvc.perform(post("/api/v1/auth/refresh")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json.writeValueAsString(Map.of("refreshToken", refreshToken))))
                .andExpect(status().isForbidden());

        // New login rejected with 403
        mvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json.writeValueAsString(Map.of("email", customerUser.getEmail(), "password", "Pass123!"))))
                .andExpect(status().isForbidden());

        // Admin unblocks customer
        mvc.perform(patch("/api/v1/users/admin/{id}", customerUser.getId())
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"status\":\"ACTIVE\"}"))
                .andExpect(status().isOk());

        // Login and profile succeed again
        String newAccess = login(customerUser.getEmail(), "Pass123!").get("accessToken").asText();
        mvc.perform(get("/api/v1/users/profile")
                        .header("Authorization", "Bearer " + newAccess))
                .andExpect(status().isOk());
    }

    @Test
    void admu06_inactiveUserRejectedConsistentlyAcrossLoginRefreshAndFilter() throws Exception {
        String inactiveAccess = jwtService.generateAccessToken(inactiveUser);
        String inactiveRefresh = jwtService.generateRefreshToken(inactiveUser);

        // Filter already rejects INACTIVE because User.isEnabled() == false
        mvc.perform(get("/api/v1/users/profile")
                        .header("Authorization", "Bearer " + inactiveAccess))
                .andExpect(status().isUnauthorized());

        // Expected: login and refresh also reject INACTIVE (403) - checks AU1
        mvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json.writeValueAsString(Map.of("email", inactiveUser.getEmail(), "password", "Pass123!"))))
                .andExpect(status().isForbidden());

        mvc.perform(post("/api/v1/auth/refresh")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json.writeValueAsString(Map.of("refreshToken", inactiveRefresh))))
                .andExpect(status().isForbidden());
    }
}
