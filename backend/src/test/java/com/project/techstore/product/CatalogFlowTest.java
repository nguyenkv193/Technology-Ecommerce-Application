package com.project.techstore.product;

import com.project.techstore.auth.oauth2.OAuth2LoginFailureHandler;
import com.project.techstore.auth.oauth2.OAuth2LoginSuccessHandler;
import com.project.techstore.auth.security.JwtAuthenticationFilter;
import com.project.techstore.auth.security.JwtService;
import com.project.techstore.auth.security.UserDetailsServiceImpl;
import com.project.techstore.brand.controller.BrandController;
import com.project.techstore.brand.dto.BrandResponse;
import com.project.techstore.brand.entity.Brand;
import com.project.techstore.brand.service.BrandService;
import com.project.techstore.category.controller.CategoryController;
import com.project.techstore.category.dto.CategoryResponse;
import com.project.techstore.category.entity.Category;
import com.project.techstore.category.service.CategoryService;
import com.project.techstore.common.config.PasswordEncoderConfig;
import com.project.techstore.common.config.SecurityConfig;
import com.project.techstore.order.repository.OrderItemRepository;
import com.project.techstore.product.controller.ProductController;
import com.project.techstore.product.entity.*;
import com.project.techstore.product.repository.ProductRepository;
import com.project.techstore.product.repository.ProductVariantRepository;
import com.project.techstore.product.service.ProductService;
import com.project.techstore.recommendation.service.RecommendationService;
import com.project.techstore.user.repository.UserRepository;
import jakarta.persistence.criteria.*;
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
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(controllers = {ProductController.class, CategoryController.class, BrandController.class},
        properties = "jwt.secret=404E635266556A586E3272357538782F413F4428472B4B6250645367566B5970")
@Import({SecurityConfig.class, PasswordEncoderConfig.class, JwtAuthenticationFilter.class,
        UserDetailsServiceImpl.class, JwtService.class, ProductService.class})
class CatalogFlowTest {

    @Autowired MockMvc mvc;
    @MockitoBean ProductRepository products;
    @MockitoBean ProductVariantRepository variants;
    @MockitoBean OrderItemRepository orderItems;
    @MockitoBean CategoryService categories;
    @MockitoBean BrandService brands;
    @MockitoBean RecommendationService recommendations;
    @MockitoBean UserRepository users;
    @MockitoBean OAuth2LoginSuccessHandler successHandler;
    @MockitoBean OAuth2LoginFailureHandler failureHandler;

    private Product sampleProduct;

    @BeforeEach
    void setup() {
        Category cat = Category.builder().name("Laptop").slug("laptop").status("ACTIVE").build();
        cat.setId(10L);
        Brand brand = Brand.builder().name("Apple").slug("apple").status("ACTIVE").build();
        brand.setId(20L);

        ProductVariant variant = ProductVariant.builder()
                .sku("MBP14-M3")
                .name("18GB / 512GB")
                .price(new BigDecimal("39990000"))
                .stock(5)
                .status("ACTIVE")
                .build();
        variant.setId(101L);

        ProductImage img = ProductImage.builder()
                .url("https://example.com/mbp14.png")
                .isThumbnail(true)
                .sortOrder(0)
                .build();
        img.setId(201L);

        ProductAttribute attr = ProductAttribute.builder()
                .name("CPU")
                .value("M3 Pro")
                .build();
        attr.setId(301L);

        sampleProduct = Product.builder()
                .name("MacBook Pro 14 M3")
                .slug("macbook-pro-14-m3")
                .description("Laptop Apple Silicon")
                .category(cat)
                .brand(brand)
                .status(ProductStatus.ACTIVE)
                .variants(List.of(variant))
                .images(List.of(img))
                .attributes(List.of(attr))
                .build();
        sampleProduct.setId(100L);
        variant.setProduct(sampleProduct);

        when(categories.getAllRootCategories()).thenReturn(List.of(
                CategoryResponse.builder().id(10L).name("Laptop").slug("laptop").build()
        ));
        when(brands.getAllBrands()).thenReturn(List.of(
                BrandResponse.builder().id(20L).name("Apple").slug("apple").build()
        ));
        when(products.findAll(any(Specification.class), any(Pageable.class))).thenAnswer(i -> {
            Pageable p = i.getArgument(1);
            return new PageImpl<>(List.of(sampleProduct), p, 1);
        });
        when(orderItems.sumSoldQuantityByProductIds(anyCollection()))
                .thenReturn(List.<Object[]>of(new Object[]{100L, 12L}));
    }

    @Test
    void cat01_publicCatalogEndpointsAccessibleWithoutAuth() throws Exception {
        mvc.perform(get("/api/v1/categories"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data[0].slug").value("laptop"));

        mvc.perform(get("/api/v1/brands"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data[0].slug").value("apple"));

        mvc.perform(get("/api/v1/products"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.content[0].name").value("MacBook Pro 14 M3"));
    }

    @Test
    void cat02_searchSuggestionsValidationAndResults() throws Exception {
        mvc.perform(get("/api/v1/products/suggestions")
                        .param("keyword", "Điện thoại")
                        .param("limit", "5"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data[0].name").value("MacBook Pro 14 M3"));

        mvc.perform(get("/api/v1/products/suggestions").param("keyword", "   "))
                .andExpect(status().isBadRequest());

        mvc.perform(get("/api/v1/products/suggestions").param("keyword", "mac").param("limit", "0"))
                .andExpect(status().isBadRequest());

        mvc.perform(get("/api/v1/products/suggestions").param("keyword", "mac").param("limit", "11"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void cat03_filterProductsPaginationSortAndCombination() throws Exception {
        mvc.perform(get("/api/v1/products")
                        .param("categoryId", "10")
                        .param("brandId", "20")
                        .param("sortBy", "name")
                        .param("sortDirection", "ASC")
                        .param("page", "-1")
                        .param("size", "0"))
                .andExpect(status().isOk());

        ArgumentCaptor<Pageable> pageableCaptor = ArgumentCaptor.forClass(Pageable.class);
        verify(products).findAll(any(Specification.class), pageableCaptor.capture());

        Pageable captured = pageableCaptor.getValue();
        assertEquals(0, captured.getPageNumber(), "Negative page must clamp to 0");
        assertEquals(1, captured.getPageSize(), "Non-positive size must clamp to 1");
        Sort.Order order = captured.getSort().getOrderFor("name");
        assertNotNull(order);
        assertEquals(Sort.Direction.ASC, order.getDirection());
    }

    @Test
    @SuppressWarnings({"unchecked", "rawtypes"})
    void cat04a_invalidStatusStillEnforcesActiveFilter() throws Exception {
        mvc.perform(get("/api/v1/products").param("status", "INVALID"))
                .andExpect(status().isOk());

        ArgumentCaptor<Specification<Product>> specCaptor = ArgumentCaptor.forClass(Specification.class);
        verify(products).findAll(specCaptor.capture(), any(Pageable.class));

        Root<Product> root = mock(Root.class);
        CriteriaQuery<?> query = mock(CriteriaQuery.class);
        CriteriaBuilder cb = mock(CriteriaBuilder.class);
        Path statusPath = mock(Path.class);
        Predicate eqPred = mock(Predicate.class);

        when(root.get("status")).thenReturn(statusPath);
        when(cb.equal(any(), any())).thenReturn(eqPred);
        when(cb.and(any(Predicate[].class))).thenReturn(eqPred);

        specCaptor.getValue().toPredicate(root, query, cb);

        verify(cb).equal(statusPath, ProductStatus.ACTIVE);
    }

    @Test
    @SuppressWarnings({"unchecked", "rawtypes"})
    void cat04b_priceFilterSubqueryExcludesInactiveVariants() throws Exception {
        mvc.perform(get("/api/v1/products")
                        .param("minPrice", "10000000")
                        .param("maxPrice", "30000000"))
                .andExpect(status().isOk());

        ArgumentCaptor<Specification<Product>> specCaptor = ArgumentCaptor.forClass(Specification.class);
        verify(products).findAll(specCaptor.capture(), any(Pageable.class));

        Root<Product> root = mock(Root.class);
        CriteriaQuery<?> query = mock(CriteriaQuery.class);
        CriteriaBuilder cb = mock(CriteriaBuilder.class);
        Subquery<Long> subquery = mock(Subquery.class);
        Root<ProductVariant> variantRoot = mock(Root.class);
        Path productStatusPath = mock(Path.class);
        Path productIdPath = mock(Path.class);
        Path variantProductPath = mock(Path.class);
        Path variantProductIdPath = mock(Path.class);
        Path variantPricePath = mock(Path.class);
        Path variantStatusPath = mock(Path.class);
        Predicate pred = mock(Predicate.class);

        when(root.get("status")).thenReturn(productStatusPath);
        when(root.get("id")).thenReturn(productIdPath);
        when(query.subquery(Long.class)).thenReturn(subquery);
        when(subquery.from(ProductVariant.class)).thenReturn(variantRoot);
        when(variantRoot.get("product")).thenReturn(variantProductPath);
        when(variantProductPath.get("id")).thenReturn(variantProductIdPath);
        when(variantRoot.get("price")).thenReturn(variantPricePath);
        when(variantRoot.get("status")).thenReturn(variantStatusPath);
        when(subquery.select(any())).thenReturn(subquery);
        when(subquery.where(any(Predicate[].class))).thenReturn(subquery);
        when(cb.equal(any(), any())).thenReturn(pred);
        when(cb.greaterThanOrEqualTo(any(Expression.class), any(BigDecimal.class))).thenReturn(pred);
        when(cb.lessThanOrEqualTo(any(Expression.class), any(BigDecimal.class))).thenReturn(pred);
        when(productIdPath.in(any(Expression.class))).thenReturn(pred);
        when(cb.and(any(Predicate[].class))).thenReturn(pred);

        specCaptor.getValue().toPredicate(root, query, cb);

        verify(cb).equal(variantStatusPath, "ACTIVE");
    }

    @Test
    void cat05_getProductDetailByIdAndSlugAndNotFound() throws Exception {
        when(products.findWithDetailsById(100L)).thenReturn(Optional.of(sampleProduct));
        when(products.findWithDetailsBySlug("macbook-pro-14-m3")).thenReturn(Optional.of(sampleProduct));
        when(products.findWithDetailsById(999L)).thenReturn(Optional.empty());
        when(products.findWithDetailsBySlug("missing")).thenReturn(Optional.empty());

        mvc.perform(get("/api/v1/products/100"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.id").value(100))
                .andExpect(jsonPath("$.data.soldCount").value(12))
                .andExpect(jsonPath("$.data.variants[0].sku").value("MBP14-M3"))
                .andExpect(jsonPath("$.data.images[0].url").value("https://example.com/mbp14.png"))
                .andExpect(jsonPath("$.data.attributes[0].name").value("CPU"));

        mvc.perform(get("/api/v1/products/slug/macbook-pro-14-m3"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.slug").value("macbook-pro-14-m3"));

        mvc.perform(get("/api/v1/products/999"))
                .andExpect(status().isNotFound());

        mvc.perform(get("/api/v1/products/slug/missing"))
                .andExpect(status().isNotFound());
    }
}
