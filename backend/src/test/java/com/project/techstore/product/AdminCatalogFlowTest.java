package com.project.techstore.product;

import com.project.techstore.auth.oauth2.OAuth2LoginFailureHandler;
import com.project.techstore.auth.oauth2.OAuth2LoginSuccessHandler;
import com.project.techstore.auth.security.JwtAuthenticationFilter;
import com.project.techstore.auth.security.JwtService;
import com.project.techstore.auth.security.UserDetailsServiceImpl;
import com.project.techstore.brand.controller.BrandController;
import com.project.techstore.brand.dto.BrandResponse;
import com.project.techstore.brand.service.BrandService;
import com.project.techstore.category.controller.CategoryController;
import com.project.techstore.category.dto.CategoryResponse;
import com.project.techstore.category.service.CategoryService;
import com.project.techstore.common.config.PasswordEncoderConfig;
import com.project.techstore.common.config.SecurityConfig;
import com.project.techstore.product.controller.ProductController;
import com.project.techstore.product.controller.ProductStorefrontContentController;
import com.project.techstore.product.dto.ProductDetailResponse;
import com.project.techstore.product.dto.ProductStorefrontContentDto;
import com.project.techstore.product.service.ProductService;
import com.project.techstore.product.service.ProductStorefrontContentService;
import com.project.techstore.recommendation.service.RecommendationService;
import com.project.techstore.upload.controller.UploadController;
import com.project.techstore.upload.service.CloudinaryUploadService;
import com.project.techstore.user.entity.Role;
import com.project.techstore.user.entity.User;
import com.project.techstore.user.entity.UserStatus;
import com.project.techstore.user.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Map;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(
        controllers = {
                CategoryController.class,
                BrandController.class,
                ProductController.class,
                ProductStorefrontContentController.class,
                UploadController.class
        },
        properties = "jwt.secret=404E635266556A586E3272357538782F413F4428472B4B6250645367566B5970"
)
@Import({
        SecurityConfig.class,
        PasswordEncoderConfig.class,
        JwtAuthenticationFilter.class,
        UserDetailsServiceImpl.class,
        JwtService.class
})
class AdminCatalogFlowTest {

    @Autowired MockMvc mvc;
    @Autowired JwtService jwtService;

    @MockitoBean CategoryService categories;
    @MockitoBean BrandService brands;
    @MockitoBean ProductService products;
    @MockitoBean ProductStorefrontContentService storefrontContent;
    @MockitoBean RecommendationService recommendations;
    @MockitoBean CloudinaryUploadService uploads;
    @MockitoBean UserRepository users;
    @MockitoBean OAuth2LoginSuccessHandler successHandler;
    @MockitoBean OAuth2LoginFailureHandler failureHandler;

    private String adminToken;
    private String staffToken;
    private String userToken;

    @BeforeEach
    void setup() {
        User admin = User.builder().email("admin@example.com").fullName("Admin").role(Role.ADMIN).status(UserStatus.ACTIVE).build();
        admin.setId(1L);
        User staff = User.builder().email("staff@example.com").fullName("Staff").role(Role.STAFF).status(UserStatus.ACTIVE).build();
        staff.setId(2L);
        User customer = User.builder().email("user@example.com").fullName("User").role(Role.USER).status(UserStatus.ACTIVE).build();
        customer.setId(3L);

        when(users.findByEmail("admin@example.com")).thenReturn(Optional.of(admin));
        when(users.findByEmail("staff@example.com")).thenReturn(Optional.of(staff));
        when(users.findByEmail("user@example.com")).thenReturn(Optional.of(customer));

        adminToken = jwtService.generateAccessToken(admin);
        staffToken = jwtService.generateAccessToken(staff);
        userToken = jwtService.generateAccessToken(customer);

        when(categories.create(any())).thenReturn(CategoryResponse.builder().id(1L).name("Laptop").slug("laptop").build());
        when(categories.update(eq(1L), any())).thenReturn(CategoryResponse.builder().id(1L).name("Laptop 2").slug("laptop-2").build());
        when(brands.create(any())).thenReturn(BrandResponse.builder().id(1L).name("Apple").slug("apple").build());
        when(products.create(any())).thenReturn(ProductDetailResponse.builder().id(1L).name("MacBook").slug("macbook").build());
        when(storefrontContent.update(eq(1L), any())).thenReturn(new ProductStorefrontContentDto());
        when(uploads.uploadImage(any(), anyString())).thenReturn(Map.of("url", "https://example.com/a.png", "publicId", "a"));
    }

    @Test
    void admCat01_categoryWriteEndpointsRequireAdmin() throws Exception {
        String body = "{\"name\":\"Laptop\"}";

        // Guest -> 401
        mvc.perform(post("/api/v1/categories").contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isUnauthorized());

        // USER -> 403
        mvc.perform(post("/api/v1/categories")
                        .header("Authorization", "Bearer " + userToken)
                        .contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isForbidden());
        mvc.perform(put("/api/v1/categories/1")
                        .header("Authorization", "Bearer " + userToken)
                        .contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isForbidden());
        mvc.perform(delete("/api/v1/categories/1")
                        .header("Authorization", "Bearer " + userToken))
                .andExpect(status().isForbidden());

        // STAFF -> 403
        mvc.perform(post("/api/v1/categories")
                        .header("Authorization", "Bearer " + staffToken)
                        .contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isForbidden());

        // ADMIN -> 201 / 200
        mvc.perform(post("/api/v1/categories")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isCreated());
        mvc.perform(put("/api/v1/categories/1")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isOk());
        mvc.perform(delete("/api/v1/categories/1")
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk());
    }

    @Test
    void admCat02_brandProductStorefrontWriteEndpointsRequireAdmin() throws Exception {
        String brandBody = "{\"name\":\"Apple\"}";
        String productBody = "{\"name\":\"MacBook\",\"categoryId\":1,\"brandId\":1,\"variants\":[{\"name\":\"16GB\",\"price\":20000000,\"stock\":5}]}";
        String storefrontBody = "{}";

        mvc.perform(post("/api/v1/brands")
                        .header("Authorization", "Bearer " + userToken)
                        .contentType(MediaType.APPLICATION_JSON).content(brandBody))
                .andExpect(status().isForbidden());
        mvc.perform(post("/api/v1/products")
                        .header("Authorization", "Bearer " + userToken)
                        .contentType(MediaType.APPLICATION_JSON).content(productBody))
                .andExpect(status().isForbidden());
        mvc.perform(put("/api/v1/products/1/storefront")
                        .header("Authorization", "Bearer " + userToken)
                        .contentType(MediaType.APPLICATION_JSON).content(storefrontBody))
                .andExpect(status().isForbidden());

        mvc.perform(post("/api/v1/brands")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON).content(brandBody))
                .andExpect(status().isCreated());
        mvc.perform(post("/api/v1/products")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON).content(productBody))
                .andExpect(status().isCreated());
        mvc.perform(put("/api/v1/products/1/storefront")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON).content(storefrontBody))
                .andExpect(status().isOk());
    }

    @Test
    void admCat03_uploadFolderRbacAndAuth() throws Exception {
        MockMultipartFile file = new MockMultipartFile("file", "test.png", "image/png", new byte[]{1, 2, 3});

        // Guest -> 401
        mvc.perform(multipart("/api/v1/uploads/image").file(file).param("folder", "avatars"))
                .andExpect(status().isUnauthorized());

        // USER can upload avatar
        mvc.perform(multipart("/api/v1/uploads/image").file(file).param("folder", "avatars")
                        .header("Authorization", "Bearer " + userToken))
                .andExpect(status().isOk());

        // USER cannot upload into admin folders
        for (String folder : new String[]{"products", "banners", "brands"}) {
            mvc.perform(multipart("/api/v1/uploads/image").file(file).param("folder", folder)
                            .header("Authorization", "Bearer " + userToken))
                    .andExpect(status().isForbidden());
        }

        // ADMIN can upload into products
        mvc.perform(multipart("/api/v1/uploads/image").file(file).param("folder", "products")
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk());
    }
}
