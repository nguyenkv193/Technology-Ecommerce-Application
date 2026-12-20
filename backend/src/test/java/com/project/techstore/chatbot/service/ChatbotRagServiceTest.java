package com.project.techstore.chatbot.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.project.techstore.brand.entity.Brand;
import com.project.techstore.category.entity.Category;
import com.project.techstore.chatbot.config.ChatbotProperties;
import com.project.techstore.chatbot.dto.ChatRequest;
import com.project.techstore.chatbot.dto.ChatResponse;
import com.project.techstore.chatbot.repository.ProductEmbeddingRepository;
import com.project.techstore.product.entity.Product;
import com.project.techstore.product.entity.ProductStatus;
import com.project.techstore.product.entity.ProductVariant;
import com.project.techstore.product.repository.ProductRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.transaction.support.TransactionTemplate;

import java.math.BigDecimal;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ChatbotRagServiceTest {

    @Mock
    private ExternalLlmClient llmClient;
    @Mock
    private ProductRepository productRepository;
    @Mock
    private ProductEmbeddingRepository embeddingRepository;
    @Mock
    private TransactionTemplate transactionTemplate;

    private ChatbotRagService service;

    @BeforeEach
    void setUp() {
        ChatbotProperties properties = new ChatbotProperties();
        properties.setEnabled(true);
        properties.setProvider("gemini");
        properties.setEmbeddingModel("gemini-embedding-001");
        properties.setTopK(5);
        properties.setRateLimitPerMinute(20);
        service = new ChatbotRagService(properties, llmClient, productRepository, embeddingRepository, new ObjectMapper(), transactionTemplate);
    }

    @Test
    void chat_whenApiKeyUnavailable_returnsFallbackWithLiveBudgetAndStockFilter() {
        Product cheapLaptop = buildProduct(1L, "Laptop Acer Nitro 5", "Acer", "Laptop", new BigDecimal("21990000"), 7);
        Product expensiveLaptop = buildProduct(2L, "Laptop MacBook Pro 16", "Apple", "Laptop", new BigDecimal("59990000"), 3);

        when(embeddingRepository.findAllActiveProductEmbeddings()).thenReturn(List.of());
        when(productRepository.findByStatus(ProductStatus.ACTIVE)).thenReturn(List.of(cheapLaptop, expensiveLaptop));
        when(llmClient.isAvailable()).thenReturn(false);

        ChatResponse response = service.chat(ChatRequest.builder()
                .message("Tư vấn laptop dưới 25 triệu còn hàng")
                .build());

        assertThat(response.getMode()).isEqualTo("fallback");
        assertThat(response.getProducts()).hasSize(1);
        assertThat(response.getProducts().get(0).getName()).isEqualTo("Laptop Acer Nitro 5");
        assertThat(response.getProducts().get(0).getTotalStock()).isEqualTo(7);
        assertThat(response.getProducts().get(0).isInStock()).isTrue();
    }

    @Test
    void chat_whenLlmAvailable_returnsRagResponseWithProductCards() {
        Product laptop = buildProduct(1L, "Laptop ASUS ROG Strix", "ASUS", "Laptop", new BigDecimal("24500000"), 4);

        when(embeddingRepository.findAllActiveProductEmbeddings()).thenReturn(List.of());
        when(productRepository.findByStatus(ProductStatus.ACTIVE)).thenReturn(List.of(laptop));
        when(llmClient.isAvailable()).thenReturn(true);
        when(llmClient.generateReply(anyString(), any(), anyString()))
                .thenReturn("Mẫu Laptop ASUS ROG Strix hiện có giá 24.500.000đ và còn 4 sản phẩm trong kho.");

        ChatResponse response = service.chat(ChatRequest.builder()
                .message("ASUS ROG Strix còn hàng không?")
                .build());

        assertThat(response.getMode()).isEqualTo("rag");
        assertThat(response.getReply()).contains("24.500.000đ");
        assertThat(response.getProducts()).hasSize(1);
    }

    @Test
    void chat_whenLexicalFallback_prioritizesMatchingCategoryOverStopwordSubstrings() {
        Product laptop = buildProduct(1L, "Laptop ASUS Vivobook 15", "ASUS", "Laptop", new BigDecimal("16500000"), 10);
        Product software = buildProduct(2L, "Phần mềm văn phòng lắp đặt cho tủ mạng", "Microsoft", "Phần mềm", new BigDecimal("2500000"), 50);

        when(embeddingRepository.findAllActiveProductEmbeddings()).thenReturn(List.of());
        when(productRepository.findByStatus(ProductStatus.ACTIVE)).thenReturn(List.of(software, laptop));
        when(llmClient.isAvailable()).thenReturn(false);

        ChatResponse response = service.chat(ChatRequest.builder()
                .message("tư vấn laptop phù hợp cho việc lập trình")
                .build());

        assertThat(response.getProducts()).isNotEmpty();
        assertThat(response.getProducts().get(0).getName()).isEqualTo("Laptop ASUS Vivobook 15");
    }

    private Product buildProduct(Long id, String name, String brandName, String categoryName, BigDecimal price, int stock) {
        Brand brand = Brand.builder().name(brandName).slug(brandName.toLowerCase()).build();
        Category category = Category.builder().name(categoryName).slug(categoryName.toLowerCase()).build();
        Product product = Product.builder()
                .name(name)
                .slug(name.toLowerCase().replace(" ", "-"))
                .brand(brand)
                .category(category)
                .status(ProductStatus.ACTIVE)
                .build();
        product.setId(id);

        ProductVariant variant = ProductVariant.builder()
                .sku("SKU-" + id)
                .name("Standard")
                .price(price)
                .stock(stock)
                .status("ACTIVE")
                .build();
        product.addVariant(variant);
        return product;
    }
}
