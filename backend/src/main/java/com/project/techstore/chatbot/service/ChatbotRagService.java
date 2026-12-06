package com.project.techstore.chatbot.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.project.techstore.chatbot.config.ChatbotProperties;
import com.project.techstore.chatbot.dto.ChatProductCardDto;
import com.project.techstore.chatbot.dto.ChatReindexResponse;
import com.project.techstore.chatbot.dto.ChatRequest;
import com.project.techstore.chatbot.dto.ChatResponse;
import com.project.techstore.chatbot.entity.ProductEmbedding;
import com.project.techstore.chatbot.repository.ProductEmbeddingRepository;
import com.project.techstore.product.entity.*;
import com.project.techstore.product.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionTemplate;
import org.springframework.web.client.HttpClientErrorException;

import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.text.Normalizer;
import java.text.NumberFormat;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

/**
 * Dịch vụ RAG (Retrieval-Augmented Generation) cho chatbot tư vấn sản phẩm, giá và tồn kho.
 * Vector embedding chỉ lưu thông tin mô tả/thông số; giá và tồn kho luôn được đọc live từ PostgreSQL.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ChatbotRagService {

    private static final Pattern BUDGET_UNDER_PATTERN = Pattern.compile("(?:duoi|toi da|max)\\s*(\\d+(?:[.,]\\d+)?)\\s*(?:trieu|tr|cu|m)");
    private static final Pattern BUDGET_OVER_PATTERN = Pattern.compile("(?:tren|tu|toi thieu|min)\\s*(\\d+(?:[.,]\\d+)?)\\s*(?:trieu|tr|cu|m)");
    private static final Pattern BUDGET_AROUND_PATTERN = Pattern.compile("(?:tam|khoang)\\s*(\\d+(?:[.,]\\d+)?)\\s*(?:trieu|tr|cu|m)");
    private static final Locale VI_LOCALE = Locale.forLanguageTag("vi-VN");
    private static final Set<String> STOP_WORDS = Set.of(
            "tu", "van", "cho", "viec", "phu", "hop", "can", "mua", "tim", "kiem",
            "co", "khong", "nao", "giup", "minh", "toi", "ban", "nhung", "cac", "mot",
            "san", "pham", "gia", "tam", "khoang", "duoi", "tren", "con", "hang", "voi",
            "nhu", "la", "va", "cua", "o", "tai", "de", "lam", "dung", "tot", "nhat",
            "hien", "nay", "bao", "nhieu", "tien", "trieu", "dong", "a", "nhi", "nhe"
    );

    private final ChatbotProperties properties;
    private final ExternalLlmClient llmClient;
    private final ProductRepository productRepository;
    private final ProductEmbeddingRepository embeddingRepository;
    private final ObjectMapper objectMapper;
    private final TransactionTemplate transactionTemplate;

    private final ConcurrentHashMap<Long, double[]> vectorCache = new ConcurrentHashMap<>();
    private volatile boolean cacheInitialized = false;

    @Transactional
    public ChatResponse chat(ChatRequest request) {
        String query = request.getMessage().trim();
        ensureCacheLoaded();

        List<Product> matchedProducts = retrieveLiveProducts(query, properties.getTopK());
        List<ChatProductCardDto> productCards = matchedProducts.stream()
                .map(this::toProductCard)
                .toList();

        if (!llmClient.isAvailable()) {
            return ChatResponse.builder()
                    .reply(buildFallbackReply(query, productCards, false))
                    .products(productCards)
                    .mode("fallback")
                    .build();
        }

        try {
            String systemPrompt = buildSystemPrompt();
            String userPrompt = buildAugmentedPrompt(query, matchedProducts);
            String reply = llmClient.generateReply(systemPrompt, request.getHistory(), userPrompt);
            return ChatResponse.builder()
                    .reply(reply)
                    .products(productCards)
                    .mode("rag")
                    .build();
        } catch (Exception e) {
            log.warn("Gọi LLM API thất bại, chuyển sang fallback tìm kiếm trực tiếp: {}", e.getMessage());
            return ChatResponse.builder()
                    .reply(buildFallbackReply(query, productCards, true))
                    .products(productCards)
                    .mode("fallback")
                    .build();
        }
    }

    private record PendingEmbedding(Product product, String docText, String hash, ProductEmbedding existing) {}

    public ChatReindexResponse reindexAllProducts() {
        List<Product> activeProducts = transactionTemplate.execute(status -> {
            List<Product> products = productRepository.findByStatus(ProductStatus.ACTIVE);
            products.forEach(p -> {
                if (p.getAttributes() != null) p.getAttributes().size();
            });
            return products;
        });
        if (activeProducts == null) {
            activeProducts = List.of();
        }

        Map<Long, ProductEmbedding> existingByProductId = embeddingRepository.findAll().stream()
                .filter(pe -> pe.getProduct() != null)
                .collect(Collectors.toMap(pe -> pe.getProduct().getId(), pe -> pe, (a, b) -> a));

        List<PendingEmbedding> toEmbed = new ArrayList<>();
        int skipped = 0;

        for (Product product : activeProducts) {
            String docText = buildProductDocument(product);
            String hash = sha256(docText);
            ProductEmbedding existing = existingByProductId.get(product.getId());

            if (existing != null
                    && hash.equals(existing.getContentHash())
                    && properties.getEmbeddingModel().equals(existing.getModelName())) {
                double[] vec = parseVector(existing.getEmbeddingJson());
                if (vec.length > 0) {
                    vectorCache.put(product.getId(), vec);
                }
                skipped++;
                continue;
            }
            toEmbed.add(new PendingEmbedding(product, docText, hash, existing));
        }

        int updated = 0;
        int failed = 0;
        int batchSize = 40;

        for (int i = 0; i < toEmbed.size(); i += batchSize) {
            List<PendingEmbedding> batch = toEmbed.subList(i, Math.min(i + batchSize, toEmbed.size()));
            List<String> texts = batch.stream().map(PendingEmbedding::docText).toList();
            try {
                List<double[]> vectors = embedBatchWithRetry(texts);
                transactionTemplate.executeWithoutResult(status -> {
                    List<ProductEmbedding> toSave = new ArrayList<>(batch.size());
                    for (int j = 0; j < batch.size(); j++) {
                        PendingEmbedding item = batch.get(j);
                        double[] vector = vectors.get(j);
                        try {
                            String vectorJson = objectMapper.writeValueAsString(vector);
                            ProductEmbedding entity = item.existing() != null
                                    ? item.existing()
                                    : ProductEmbedding.builder().product(item.product()).build();
                            entity.setContentHash(item.hash());
                            entity.setDocumentText(item.docText());
                            entity.setEmbeddingJson(vectorJson);
                            entity.setModelName(properties.getEmbeddingModel());
                            toSave.add(entity);
                            vectorCache.put(item.product().getId(), vector);
                        } catch (Exception ex) {
                            throw new RuntimeException(ex);
                        }
                    }
                    embeddingRepository.saveAll(toSave);
                });
                updated += batch.size();
            } catch (Exception e) {
                failed += batch.size();
                log.warn("Batch embedding thất bại ({} sản phẩm): {}", batch.size(), e.getMessage());
            }
        }

        cacheInitialized = true;
        return ChatReindexResponse.builder()
                .totalActiveProducts(activeProducts.size())
                .embeddedUpdated(updated)
                .skippedUnchanged(skipped)
                .failedCount(failed)
                .build();
    }

    private List<double[]> embedBatchWithRetry(List<String> texts) throws InterruptedException {
        int maxAttempts = 4;
        for (int attempt = 1; attempt <= maxAttempts; attempt++) {
            try {
                return llmClient.embedBatch(texts);
            } catch (HttpClientErrorException.TooManyRequests e) {
                if (attempt == maxAttempts) {
                    throw e;
                }
                log.info("Gặp giới hạn rate-limit embedding (429), chờ 25s rồi thử lại (lần {}/{})...", attempt, maxAttempts - 1);
                Thread.sleep(25_000L);
            }
        }
        throw new IllegalStateException("Không thể tạo batch embedding");
    }

    private void ensureCacheLoaded() {
        if (cacheInitialized) {
            return;
        }
        synchronized (this) {
            if (cacheInitialized) {
                return;
            }
            List<ProductEmbedding> rows = embeddingRepository.findAllActiveProductEmbeddings();
            for (ProductEmbedding row : rows) {
                double[] vec = parseVector(row.getEmbeddingJson());
                if (vec.length > 0 && row.getProduct() != null) {
                    vectorCache.put(row.getProduct().getId(), vec);
                }
            }
            cacheInitialized = true;
        }
    }

    private List<Product> retrieveLiveProducts(String query, int topK) {
        List<Product> allActive = productRepository.findByStatus(ProductStatus.ACTIVE);
        if (allActive.isEmpty()) {
            return List.of();
        }

        String normalizedQuery = normalizeText(query);
        BigDecimal maxBudget = extractBudget(BUDGET_UNDER_PATTERN, normalizedQuery);
        BigDecimal minBudget = extractBudget(BUDGET_OVER_PATTERN, normalizedQuery);
        BigDecimal aroundBudget = extractBudget(BUDGET_AROUND_PATTERN, normalizedQuery);
        if (aroundBudget != null) {
            if (minBudget == null) minBudget = aroundBudget.multiply(BigDecimal.valueOf(0.75));
            if (maxBudget == null) maxBudget = aroundBudget.multiply(BigDecimal.valueOf(1.25));
        }
        boolean requireInStock = normalizedQuery.contains("con hang") || normalizedQuery.contains("san hang");

        Map<Long, Double> semanticScores = computeSemanticScores(query);
        Set<String> queryTokens = tokenizeQuery(normalizedQuery);

        BigDecimal finalMinBudget = minBudget;
        BigDecimal finalMaxBudget = maxBudget;

        List<Product> filtered = allActive.stream()
                .filter(p -> matchesBudgetAndStock(p, finalMinBudget, finalMaxBudget, requireInStock))
                .sorted(Comparator.comparingDouble((Product p) -> scoreProduct(p, normalizedQuery, queryTokens, semanticScores)).reversed())
                .limit(topK)
                .toList();

        if (!filtered.isEmpty() || (finalMinBudget == null && finalMaxBudget == null)) {
            return filtered;
        }

        // Nếu lọc tầm giá không ra sản phẩm nào, trả về các sản phẩm sát nhu cầu nhất để bot gợi ý thay thế
        return allActive.stream()
                .filter(p -> !requireInStock || hasActiveStock(p))
                .sorted(Comparator.comparingDouble((Product p) -> scoreProduct(p, normalizedQuery, queryTokens, semanticScores)).reversed())
                .limit(topK)
                .toList();
    }

    private Map<Long, Double> computeSemanticScores(String query) {
        if (!llmClient.isAvailable() || vectorCache.isEmpty()) {
            return Collections.emptyMap();
        }
        try {
            double[] queryVector = llmClient.embed(query);
            Map<Long, Double> scores = new HashMap<>(vectorCache.size());
            for (Map.Entry<Long, double[]> entry : vectorCache.entrySet()) {
                scores.put(entry.getKey(), cosineSimilarity(queryVector, entry.getValue()));
            }
            return scores;
        } catch (Exception e) {
            log.warn("Không thể embed câu truy vấn, dùng tìm kiếm từ khóa: {}", e.getMessage());
            return Collections.emptyMap();
        }
    }

    private double scoreProduct(Product product, String normalizedQuery, Set<String> queryTokens, Map<Long, Double> semanticScores) {
        double semantic = semanticScores.getOrDefault(product.getId(), 0.0);

        String categoryNorm = product.getCategory() != null ? normalizeText(product.getCategory().getName()) : "";
        String titleAndBrand = normalizeText(product.getName() + " " + (product.getBrand() != null ? product.getBrand().getName() : ""));
        Set<String> titleTokens = tokenizeWords(titleAndBrand);
        Set<String> docTokens = tokenizeWords(normalizeText(buildProductSearchableText(product)));

        double categoryBoost = (!categoryNorm.isBlank() && normalizedQuery.contains(categoryNorm)) ? 0.60 : 0.0;

        double titleHits = 0.0;
        double docHits = 0.0;
        for (String token : queryTokens) {
            if (titleTokens.contains(token)) {
                titleHits += 1.0;
            }
            if (docTokens.contains(token)) {
                docHits += 1.0;
            }
        }
        double titleScore = queryTokens.isEmpty() ? 0.0 : (titleHits / queryTokens.size());
        double docScore = queryTokens.isEmpty() ? 0.0 : (docHits / queryTokens.size());
        double lexicalScore = categoryBoost + (titleScore * 0.65) + (docScore * 0.35);
        double stockBoost = hasActiveStock(product) ? 0.05 : -0.15;

        if (semanticScores.isEmpty()) {
            return lexicalScore + stockBoost;
        }
        return (semantic * 0.55) + (lexicalScore * 0.45) + stockBoost;
    }

    private boolean matchesBudgetAndStock(Product product, BigDecimal minBudget, BigDecimal maxBudget, boolean requireInStock) {
        List<ProductVariant> activeVariants = activeVariants(product);
        if (requireInStock && activeVariants.stream().mapToInt(v -> safeInt(v.getStock())).sum() <= 0) {
            return false;
        }
        if (minBudget == null && maxBudget == null) {
            return true;
        }
        BigDecimal minPrice = minVariantPrice(activeVariants);
        if (minPrice == null) {
            return false;
        }
        if (maxBudget != null && minPrice.compareTo(maxBudget) > 0) {
            return false;
        }
        if (minBudget != null && minPrice.compareTo(minBudget) < 0) {
            return false;
        }
        return true;
    }

    private String buildSystemPrompt() {
        return """
                Bạn là trợ lý tư vấn bán hàng của TechStore (cửa hàng thiết bị công nghệ).
                Nhiệm vụ: Tư vấn sản phẩm, báo giá và kiểm tra số lượng tồn kho cho khách hàng bằng tiếng Việt.
                Quy tắc bắt buộc:
                1. CHỈ sử dụng thông tin sản phẩm, giá bán, biến thể và số lượng tồn kho có trong PRODUCT_CONTEXT bên dưới.
                2. Tuyệt đối KHÔNG bịa thông số, giá bán hoặc tình trạng tồn kho ngoài dữ liệu được cung cấp.
                3. Khi khách hỏi "tầm X triệu" hoặc "khoảng X triệu", các sản phẩm có giá xấp xỉ (ví dụ 7.990.000đ cho tầm 8 triệu) là ĐÚNG tầm giá — hãy tư vấn trực tiếp, KHÔNG nói "chưa có sản phẩm giá chính xác X triệu".
                4. Khi báo giá, định dạng rõ ràng theo tiền VND (ví dụ: 24.990.000đ) và nêu rõ còn hàng hay hết hàng.
                5. Trả lời ngắn gọn, tự nhiên, lịch sự, dùng gạch đầu dòng (-) khi liệt kê.
                6. Chỉ báo "chưa có sản phẩm phù hợp" khi PRODUCT_CONTEXT thực sự không có sản phẩm nào gần với tầm giá hoặc nhu cầu của khách.
                """;
    }

    private String buildAugmentedPrompt(String userQuery, List<Product> products) {
        StringBuilder context = new StringBuilder();
        context.append("PRODUCT_CONTEXT (dữ liệu thực tế mới nhất từ hệ thống):\n");
        if (products.isEmpty()) {
            context.append("- Không có sản phẩm nào khớp với điều kiện lọc hiện tại.\n");
        } else {
            for (int i = 0; i < products.size(); i++) {
                Product p = products.get(i);
                context.append(i + 1).append(". ").append(formatProductLiveContext(p)).append("\n");
            }
        }
        context.append("\nCÂU HỎI CỦA KHÁCH HÀNG:\n").append(userQuery);
        return context.toString();
    }

    private String formatProductLiveContext(Product product) {
        List<ProductVariant> variants = activeVariants(product);
        int totalStock = variants.stream().mapToInt(v -> safeInt(v.getStock())).sum();

        StringBuilder sb = new StringBuilder();
        sb.append(product.getName())
                .append(" | Thương hiệu: ").append(product.getBrand() != null ? product.getBrand().getName() : "N/A")
                .append(" | Danh mục: ").append(product.getCategory() != null ? product.getCategory().getName() : "N/A")
                .append(" | Tổng tồn kho: ").append(totalStock > 0 ? totalStock + " sản phẩm" : "Tạm hết hàng");

        if (!variants.isEmpty()) {
            String variantDetails = variants.stream()
                    .limit(4)
                    .map(v -> String.format("%s (%s, tồn: %d)",
                            v.getName(), formatVnd(v.getPrice()), safeInt(v.getStock())))
                    .collect(Collectors.joining("; "));
            sb.append(" | Biến thể: ").append(variantDetails);
        }

        if (product.getAttributes() != null && !product.getAttributes().isEmpty()) {
            String specs = product.getAttributes().stream()
                    .limit(6)
                    .map(a -> a.getName() + ": " + a.getValue())
                    .collect(Collectors.joining(", "));
            sb.append(" | Thông số: ").append(specs);
        }
        return sb.toString();
    }

    private String buildProductDocument(Product product) {
        StringBuilder sb = new StringBuilder();
        sb.append("Sản phẩm: ").append(product.getName()).append("\n");
        if (product.getBrand() != null) {
            sb.append("Thương hiệu: ").append(product.getBrand().getName()).append("\n");
        }
        if (product.getCategory() != null) {
            sb.append("Danh mục: ").append(product.getCategory().getName()).append("\n");
        }
        if (product.getAttributes() != null && !product.getAttributes().isEmpty()) {
            String attrs = product.getAttributes().stream()
                    .map(a -> a.getName() + ": " + a.getValue())
                    .collect(Collectors.joining("; "));
            sb.append("Thông số kỹ thuật: ").append(attrs).append("\n");
        }
        if (product.getDescription() != null && !product.getDescription().isBlank()) {
            String desc = product.getDescription().replaceAll("<[^>]*>", " ").replaceAll("\\s+", " ").trim();
            if (desc.length() > 1000) {
                desc = desc.substring(0, 1000);
            }
            sb.append("Mô tả: ").append(desc);
        }
        return sb.toString();
    }

    private String buildProductSearchableText(Product product) {
        StringBuilder sb = new StringBuilder(product.getName());
        if (product.getBrand() != null) sb.append(' ').append(product.getBrand().getName());
        if (product.getCategory() != null) sb.append(' ').append(product.getCategory().getName());
        if (product.getAttributes() != null) {
            product.getAttributes().forEach(a -> sb.append(' ').append(a.getName()).append(' ').append(a.getValue()));
        }
        if (product.getDescription() != null) {
            sb.append(' ').append(product.getDescription());
        }
        return sb.toString();
    }

    private String buildFallbackReply(String query, List<ChatProductCardDto> cards, boolean apiFailed) {
        if (cards.isEmpty()) {
            return "Hiện chưa tìm thấy sản phẩm phù hợp với yêu cầu \"" + query
                    + "\". Bạn thử nêu rõ hơn tên dòng máy, danh mục hoặc tầm giá giúp mình nhé.";
        }
        StringBuilder sb = new StringBuilder();
        if (apiFailed) {
            sb.append("Trợ lý AI đang bận, dưới đây là các sản phẩm phù hợp nhất theo dữ liệu kho hiện tại:\n\n");
        } else {
            sb.append("Dưới đây là các sản phẩm phù hợp với nhu cầu của bạn (kèm giá và tồn kho mới nhất):\n\n");
        }
        for (ChatProductCardDto card : cards) {
            String priceText = card.getMinPrice() != null ? formatVnd(card.getMinPrice()) : "Liên hệ";
            String stockText = card.isInStock() ? "Còn " + card.getTotalStock() + " sp" : "Tạm hết hàng";
            sb.append("• **").append(card.getName()).append("** — ")
                    .append(priceText).append(" (").append(stockText).append(")\n");
        }
        return sb.toString().trim();
    }

    private ChatProductCardDto toProductCard(Product product) {
        List<ProductVariant> variants = activeVariants(product);
        ProductVariant lowestVariant = variants.stream()
                .filter(v -> v.getPrice() != null)
                .min(Comparator.comparing(ProductVariant::getPrice))
                .orElse(null);

        int totalStock = variants.stream().mapToInt(v -> safeInt(v.getStock())).sum();
        String thumbnail = product.getImages().stream()
                .sorted(Comparator.comparing((ProductImage img) -> !Boolean.TRUE.equals(img.getIsThumbnail()))
                        .thenComparingInt(img -> safeInt(img.getSortOrder())))
                .map(ProductImage::getUrl)
                .findFirst()
                .orElse(null);

        return ChatProductCardDto.builder()
                .id(product.getId())
                .name(product.getName())
                .slug(product.getSlug())
                .brandName(product.getBrand() != null ? product.getBrand().getName() : null)
                .categoryName(product.getCategory() != null ? product.getCategory().getName() : null)
                .minPrice(lowestVariant != null ? lowestVariant.getPrice() : null)
                .originalPrice(lowestVariant != null ? lowestVariant.getOriginalPrice() : null)
                .totalStock(totalStock)
                .inStock(totalStock > 0)
                .thumbnailUrl(thumbnail)
                .build();
    }

    private List<ProductVariant> activeVariants(Product product) {
        if (product.getVariants() == null) {
            return List.of();
        }
        return product.getVariants().stream()
                .filter(v -> "ACTIVE".equalsIgnoreCase(v.getStatus()))
                .toList();
    }

    private boolean hasActiveStock(Product product) {
        return activeVariants(product).stream().mapToInt(v -> safeInt(v.getStock())).sum() > 0;
    }

    private BigDecimal minVariantPrice(List<ProductVariant> variants) {
        return variants.stream()
                .map(ProductVariant::getPrice)
                .filter(Objects::nonNull)
                .min(Comparator.naturalOrder())
                .orElse(null);
    }

    private BigDecimal extractBudget(Pattern pattern, String normalizedQuery) {
        Matcher matcher = pattern.matcher(normalizedQuery);
        if (!matcher.find()) {
            return null;
        }
        String num = matcher.group(1).replace(",", ".");
        try {
            return new BigDecimal(num).multiply(BigDecimal.valueOf(1_000_000L));
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private Set<String> tokenizeQuery(String normalized) {
        return Arrays.stream(normalized.split("[^a-z0-9]+"))
                .filter(t -> t.length() >= 2 && !STOP_WORDS.contains(t))
                .collect(Collectors.toSet());
    }

    private Set<String> tokenizeWords(String normalized) {
        return Arrays.stream(normalized.split("[^a-z0-9]+"))
                .filter(t -> t.length() >= 2)
                .collect(Collectors.toSet());
    }

    private String normalizeText(String input) {
        if (input == null) return "";
        String decomposed = Normalizer.normalize(input, Normalizer.Form.NFD);
        return decomposed.replaceAll("\\p{InCombiningDiacriticalMarks}+", "")
                .replace('đ', 'd')
                .replace('Đ', 'd')
                .toLowerCase(Locale.ROOT);
    }

    private String formatVnd(BigDecimal amount) {
        if (amount == null) return "Liên hệ";
        NumberFormat nf = NumberFormat.getInstance(VI_LOCALE);
        nf.setMaximumFractionDigits(0);
        return nf.format(amount) + "đ";
    }

    private int safeInt(Integer value) {
        return value == null ? 0 : value;
    }

    private double cosineSimilarity(double[] a, double[] b) {
        if (a.length == 0 || a.length != b.length) return 0.0;
        double dot = 0.0;
        double normA = 0.0;
        double normB = 0.0;
        for (int i = 0; i < a.length; i++) {
            dot += a[i] * b[i];
            normA += a[i] * a[i];
            normB += b[i] * b[i];
        }
        if (normA == 0.0 || normB == 0.0) return 0.0;
        return dot / (Math.sqrt(normA) * Math.sqrt(normB));
    }

    private double[] parseVector(String json) {
        try {
            return objectMapper.readValue(json, double[].class);
        } catch (Exception e) {
            return new double[0];
        }
    }

    private String sha256(String text) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(text.getBytes(StandardCharsets.UTF_8));
            StringBuilder hex = new StringBuilder(hash.length * 2);
            for (byte b : hash) {
                hex.append(String.format("%02x", b));
            }
            return hex.toString();
        } catch (Exception e) {
            return Integer.toHexString(text.hashCode());
        }
    }
}
