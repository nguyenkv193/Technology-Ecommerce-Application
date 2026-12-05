package com.project.techstore.order.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.project.techstore.common.exception.AppException;
import com.project.techstore.common.exception.ErrorCode;
import com.project.techstore.order.dto.OrderResponse;
import com.project.techstore.order.dto.PaymentUrlResponse;
import com.project.techstore.order.entity.Order;
import com.project.techstore.order.entity.OrderStatus;
import com.project.techstore.order.entity.PaymentMethod;
import com.project.techstore.order.entity.PaymentStatus;
import com.project.techstore.order.entity.PaymentTransaction;
import com.project.techstore.order.repository.OrderRepository;
import com.project.techstore.order.repository.PaymentTransactionRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import org.springframework.web.client.RestClient;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.math.BigDecimal;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.HexFormat;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.TreeMap;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class PaymentGatewayService {

    private static final DateTimeFormatter VNPAY_DATE_FORMAT =
            DateTimeFormatter.ofPattern("yyyyMMddHHmmss").withZone(ZoneId.of("Asia/Ho_Chi_Minh"));

    private final OrderRepository orderRepository;
    private final PaymentTransactionRepository paymentTransactionRepository;
    private final ObjectMapper objectMapper;

    @Value("${payment.frontend-return-url:http://localhost:3000/payment/result}")
    private String frontendReturnUrl;

    @Value("${payment.vnpay.tmn-code:}")
    private String vnpTmnCode;

    @Value("${payment.vnpay.hash-secret:}")
    private String vnpHashSecret;

    @Value("${payment.vnpay.pay-url:https://sandbox.vnpayment.vn/paymentv2/vpcpay.html}")
    private String vnpPayUrl;

    @Value("${payment.vnpay.return-url:http://localhost:8080/api/v1/payments/vnpay/return}")
    private String vnpReturnUrl;

    @Value("${payment.momo.partner-code:}")
    private String momoPartnerCode;

    @Value("${payment.momo.access-key:}")
    private String momoAccessKey;

    @Value("${payment.momo.secret-key:}")
    private String momoSecretKey;

    @Value("${payment.momo.endpoint:https://test-payment.momo.vn/v2/gateway/api/create}")
    private String momoEndpoint;

    @Value("${payment.momo.return-url:http://localhost:3000/payment/result}")
    private String momoReturnUrl;

    @Value("${payment.momo.ipn-url:http://localhost:8080/api/v1/payments/momo/ipn}")
    private String momoIpnUrl;

    @Transactional(readOnly = true)
    public PaymentUrlResponse createPaymentUrl(Long userId, Long orderId, boolean isAdmin, String clientIp) {
        Order order = orderRepository.findWithDetailsById(orderId)
                .orElseThrow(() -> new AppException(ErrorCode.ORDER_NOT_FOUND, "Không tìm thấy đơn hàng với ID: " + orderId));

        if (!isAdmin && !order.getUser().getId().equals(userId)) {
            throw new AppException(ErrorCode.ACCESS_DENIED, "Bạn không có quyền thanh toán đơn hàng này");
        }
        if (order.getOrderStatus() == OrderStatus.CANCELLED) {
            throw new AppException(ErrorCode.INVALID_REQUEST, "Đơn hàng đã bị hủy, không thể thanh toán");
        }
        if (order.getPaymentStatus() == PaymentStatus.PAID) {
            throw new AppException(ErrorCode.INVALID_REQUEST, "Đơn hàng này đã được thanh toán");
        }

        if (order.getPaymentMethod() == PaymentMethod.VNPAY) {
            return createVnPayUrl(order, clientIp);
        }
        if (order.getPaymentMethod() == PaymentMethod.MOMO) {
            return createMoMoUrl(order);
        }
        throw new AppException(ErrorCode.INVALID_REQUEST, "Phương thức thanh toán này không hỗ trợ tạo liên kết cổng thanh toán");
    }

    private PaymentUrlResponse createVnPayUrl(Order order, String clientIp) {
        if (!isVnPayConfigured()) {
            String simUrl = frontendReturnUrl
                    + "?gateway=VNPAY&simulated=true&orderCode=" + encode(order.getOrderCode())
                    + "&amount=" + order.getFinalAmount().longValue();
            return PaymentUrlResponse.builder()
                    .paymentUrl(simUrl)
                    .gateway("VNPAY")
                    .simulated(true)
                    .build();
        }

        Instant now = Instant.now();
        Instant expiresAt = order.getPaymentExpiresAt() != null ? order.getPaymentExpiresAt() : now.plusSeconds(900);

        Map<String, String> params = new TreeMap<>();
        params.put("vnp_Version", "2.1.0");
        params.put("vnp_Command", "pay");
        params.put("vnp_TmnCode", vnpTmnCode.trim());
        params.put("vnp_Amount", String.valueOf(order.getFinalAmount().multiply(BigDecimal.valueOf(100)).longValue()));
        params.put("vnp_CurrCode", "VND");
        params.put("vnp_TxnRef", order.getOrderCode());
        params.put("vnp_OrderInfo", "Thanh toan don hang " + order.getOrderCode());
        params.put("vnp_OrderType", "other");
        params.put("vnp_Locale", "vn");
        params.put("vnp_ReturnUrl", vnpReturnUrl);
        params.put("vnp_IpAddr", StringUtils.hasText(clientIp) ? clientIp : "127.0.0.1");
        params.put("vnp_CreateDate", VNPAY_DATE_FORMAT.format(now));
        params.put("vnp_ExpireDate", VNPAY_DATE_FORMAT.format(expiresAt));

        String query = buildQueryString(params);
        String secureHash = hmacHex("HmacSHA512", vnpHashSecret.trim(), query);
        String fullUrl = vnpPayUrl + "?" + query + "&vnp_SecureHash=" + secureHash;

        return PaymentUrlResponse.builder()
                .paymentUrl(fullUrl)
                .gateway("VNPAY")
                .simulated(false)
                .build();
    }

    private PaymentUrlResponse createMoMoUrl(Order order) {
        if (!isMoMoConfigured()) {
            String simUrl = frontendReturnUrl
                    + "?gateway=MOMO&simulated=true&orderCode=" + encode(order.getOrderCode())
                    + "&amount=" + order.getFinalAmount().longValue();
            return PaymentUrlResponse.builder()
                    .paymentUrl(simUrl)
                    .gateway("MOMO")
                    .simulated(true)
                    .build();
        }

        String requestId = UUID.randomUUID().toString();
        String orderId = order.getOrderCode();
        String amount = String.valueOf(order.getFinalAmount().longValue());
        String orderInfo = "Thanh toan don hang " + order.getOrderCode();
        String redirectUrl = momoReturnUrl + (momoReturnUrl.contains("?") ? "&" : "?") + "gateway=MOMO";
        String extraData = "";
        String requestType = "captureWallet";

        String rawSignature = "accessKey=" + momoAccessKey.trim()
                + "&amount=" + amount
                + "&extraData=" + extraData
                + "&ipnUrl=" + momoIpnUrl
                + "&orderId=" + orderId
                + "&orderInfo=" + orderInfo
                + "&partnerCode=" + momoPartnerCode.trim()
                + "&redirectUrl=" + redirectUrl
                + "&requestId=" + requestId
                + "&requestType=" + requestType;

        String signature = hmacHex("HmacSHA256", momoSecretKey.trim(), rawSignature);

        Map<String, Object> body = new LinkedHashMap<>();
        body.put("partnerCode", momoPartnerCode.trim());
        body.put("partnerName", "TechStore");
        body.put("storeId", "TechStore");
        body.put("requestId", requestId);
        body.put("amount", Long.parseLong(amount));
        body.put("orderId", orderId);
        body.put("orderInfo", orderInfo);
        body.put("redirectUrl", redirectUrl);
        body.put("ipnUrl", momoIpnUrl);
        body.put("lang", "vi");
        body.put("extraData", extraData);
        body.put("requestType", requestType);
        body.put("signature", signature);

        try {
            String responseText = RestClient.create()
                    .post()
                    .uri(momoEndpoint)
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(body)
                    .retrieve()
                    .body(String.class);

            JsonNode json = objectMapper.readTree(responseText);
            int resultCode = json.path("resultCode").asInt(-1);
            String payUrl = json.path("payUrl").asText("");
            if (resultCode != 0 || !StringUtils.hasText(payUrl)) {
                String message = json.path("message").asText("Không thể tạo giao dịch MoMo");
                throw new AppException(ErrorCode.INVALID_REQUEST, "MoMo từ chối tạo giao dịch: " + message);
            }

            return PaymentUrlResponse.builder()
                    .paymentUrl(payUrl)
                    .gateway("MOMO")
                    .simulated(false)
                    .build();
        } catch (AppException e) {
            throw e;
        } catch (Exception e) {
            log.error("Lỗi gọi MoMo API cho đơn hàng {}: {}", order.getOrderCode(), e.getMessage());
            throw new AppException(ErrorCode.INTERNAL_SERVER_ERROR, "Không thể kết nối cổng thanh toán MoMo");
        }
    }

    @Transactional
    public Map<String, String> processVnPayIpn(Map<String, String> queryParams) {
        if (!isVnPayConfigured()) {
            return Map.of("RspCode", "99", "Message", "VNPay chưa được cấu hình");
        }
        if (!verifyVnPaySignature(queryParams)) {
            return Map.of("RspCode", "97", "Message", "Invalid Checksum");
        }

        String orderCode = queryParams.get("vnp_TxnRef");
        Order order = orderRepository.findWithDetailsByNormalizedOrderCode(orderCode).orElse(null);
        if (order == null) {
            return Map.of("RspCode", "01", "Message", "Order not Found");
        }

        long expectedAmount = order.getFinalAmount().multiply(BigDecimal.valueOf(100)).longValue();
        long receivedAmount;
        try {
            receivedAmount = Long.parseLong(queryParams.getOrDefault("vnp_Amount", "-1"));
        } catch (NumberFormatException e) {
            return Map.of("RspCode", "04", "Message", "Invalid Amount");
        }
        if (expectedAmount != receivedAmount) {
            return Map.of("RspCode", "04", "Message", "Invalid Amount");
        }

        if (order.getPaymentStatus() == PaymentStatus.PAID) {
            return Map.of("RspCode", "02", "Message", "Order already confirmed");
        }

        String txNo = queryParams.getOrDefault("vnp_TransactionNo", orderCode + "-" + System.currentTimeMillis());
        String gatewayTxId = "VNPAY-" + txNo;
        String responseCode = queryParams.get("vnp_ResponseCode");
        String txStatus = queryParams.get("vnp_TransactionStatus");

        if ("00".equals(responseCode) && "00".equals(txStatus)) {
            markOrderPaid(order, "VNPAY", gatewayTxId, order.getFinalAmount(), "VNPay IPN", toJsonSafe(queryParams));
            return Map.of("RspCode", "00", "Message", "Confirm Success");
        }

        order.setPaymentStatus(PaymentStatus.FAILED);
        orderRepository.save(order);
        saveTransaction(order, "VNPAY", gatewayTxId, order.getFinalAmount(), "FAILED", "VNPay IPN failed: " + responseCode, toJsonSafe(queryParams));
        return Map.of("RspCode", "00", "Message", "Confirm Success");
    }

    @Transactional
    public String processVnPayReturn(Map<String, String> queryParams) {
        String orderCode = queryParams.getOrDefault("vnp_TxnRef", "");
        boolean valid = isVnPayConfigured() && verifyVnPaySignature(queryParams);
        boolean success = valid
                && "00".equals(queryParams.get("vnp_ResponseCode"))
                && "00".equals(queryParams.get("vnp_TransactionStatus"));

        if (success) {
            processVnPayIpn(queryParams);
        }

        return frontendReturnUrl
                + "?gateway=VNPAY&status=" + (success ? "success" : "failed")
                + "&orderCode=" + encode(orderCode);
    }

    @Transactional
    public void processMoMoIpn(Map<String, Object> payload) {
        if (!isMoMoConfigured()) {
            throw new AppException(ErrorCode.INVALID_REQUEST, "MoMo chưa được cấu hình");
        }

        String partnerCode = String.valueOf(payload.getOrDefault("partnerCode", ""));
        String orderId = String.valueOf(payload.getOrDefault("orderId", ""));
        String requestId = String.valueOf(payload.getOrDefault("requestId", ""));
        String amount = String.valueOf(payload.getOrDefault("amount", ""));
        String orderInfo = String.valueOf(payload.getOrDefault("orderInfo", ""));
        String orderType = String.valueOf(payload.getOrDefault("orderType", ""));
        String transId = String.valueOf(payload.getOrDefault("transId", ""));
        String resultCode = String.valueOf(payload.getOrDefault("resultCode", ""));
        String message = String.valueOf(payload.getOrDefault("message", ""));
        String payType = String.valueOf(payload.getOrDefault("payType", ""));
        String responseTime = String.valueOf(payload.getOrDefault("responseTime", ""));
        String extraData = String.valueOf(payload.getOrDefault("extraData", ""));
        String signature = String.valueOf(payload.getOrDefault("signature", ""));

        String rawSignature = "accessKey=" + momoAccessKey.trim()
                + "&amount=" + amount
                + "&extraData=" + extraData
                + "&message=" + message
                + "&orderId=" + orderId
                + "&orderInfo=" + orderInfo
                + "&orderType=" + orderType
                + "&partnerCode=" + partnerCode
                + "&payType=" + payType
                + "&requestId=" + requestId
                + "&responseTime=" + responseTime
                + "&resultCode=" + resultCode
                + "&transId=" + transId;

        String expectedSignature = hmacHex("HmacSHA256", momoSecretKey.trim(), rawSignature);
        if (!constantTimeEquals(expectedSignature, signature)) {
            throw new AppException(ErrorCode.UNAUTHORIZED, "Chữ ký MoMo IPN không hợp lệ");
        }

        Order order = orderRepository.findWithDetailsByNormalizedOrderCode(orderId)
                .orElseThrow(() -> new AppException(ErrorCode.ORDER_NOT_FOUND, "Không tìm thấy đơn hàng: " + orderId));

        if (order.getPaymentStatus() == PaymentStatus.PAID) {
            return;
        }

        String gatewayTxId = "MOMO-" + (StringUtils.hasText(transId) ? transId : requestId);
        if ("0".equals(resultCode)) {
            markOrderPaid(order, "MOMO", gatewayTxId, order.getFinalAmount(), "MoMo IPN", toJsonSafe(payload));
        } else {
            order.setPaymentStatus(PaymentStatus.FAILED);
            orderRepository.save(order);
            saveTransaction(order, "MOMO", gatewayTxId, order.getFinalAmount(), "FAILED", "MoMo failed: " + message, toJsonSafe(payload));
        }
    }

    @Transactional
    public OrderResponse confirmSimulatedPayment(Long userId, boolean isAdmin, String orderCode, String status) {
        Order order = orderRepository.findWithDetailsByNormalizedOrderCode(orderCode)
                .orElseThrow(() -> new AppException(ErrorCode.ORDER_NOT_FOUND, "Không tìm thấy đơn hàng: " + orderCode));

        if (!isAdmin && !order.getUser().getId().equals(userId)) {
            throw new AppException(ErrorCode.ACCESS_DENIED, "Bạn không có quyền thao tác đơn hàng này");
        }
        if (order.getPaymentMethod() == PaymentMethod.VNPAY && isVnPayConfigured()) {
            throw new AppException(ErrorCode.INVALID_REQUEST, "VNPay Sandbox đã cấu hình key thật, không cho phép mô phỏng");
        }
        if (order.getPaymentMethod() == PaymentMethod.MOMO && isMoMoConfigured()) {
            throw new AppException(ErrorCode.INVALID_REQUEST, "MoMo Sandbox đã cấu hình key thật, không cho phép mô phỏng");
        }
        if (order.getPaymentMethod() != PaymentMethod.VNPAY && order.getPaymentMethod() != PaymentMethod.MOMO) {
            throw new AppException(ErrorCode.INVALID_REQUEST, "Chỉ hỗ trợ mô phỏng cho đơn VNPay hoặc MoMo");
        }
        if (order.getOrderStatus() == OrderStatus.CANCELLED) {
            throw new AppException(ErrorCode.INVALID_REQUEST, "Đơn hàng đã bị hủy");
        }

        String gateway = order.getPaymentMethod().name();
        String gatewayTxId = gateway + "-SIM-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();

        if ("SUCCESS".equalsIgnoreCase(status)) {
            markOrderPaid(order, gateway, gatewayTxId, order.getFinalAmount(), "Simulated Sandbox Payment", "{\"simulated\":true}");
        } else {
            order.setPaymentStatus(PaymentStatus.FAILED);
            orderRepository.save(order);
            saveTransaction(order, gateway, gatewayTxId, order.getFinalAmount(), "FAILED", "Simulated Sandbox Failed", "{\"simulated\":true}");
        }

        return OrderResponse.from(order);
    }

    private void markOrderPaid(Order order, String gateway, String gatewayTxId, BigDecimal amount, String content, String rawPayload) {
        if (paymentTransactionRepository.existsByGatewayTransactionId(gatewayTxId)) {
            return;
        }
        order.setPaymentStatus(PaymentStatus.PAID);
        if (order.getPaidAt() == null) {
            order.setPaidAt(Instant.now());
        }
        if (order.getOrderStatus() == OrderStatus.PENDING) {
            order.setOrderStatus(OrderStatus.CONFIRMED);
        }
        orderRepository.save(order);
        saveTransaction(order, gateway, gatewayTxId, amount, "PAID", content, rawPayload);
        log.info("Đã xác nhận thanh toán {} cho đơn hàng mã={}", gateway, order.getOrderCode());
    }

    private void saveTransaction(Order order, String gateway, String gatewayTxId, BigDecimal amount, String status, String content, String rawPayload) {
        if (paymentTransactionRepository.existsByGatewayTransactionId(gatewayTxId)) {
            return;
        }
        paymentTransactionRepository.save(PaymentTransaction.builder()
                .order(order)
                .gateway(gateway)
                .gatewayTransactionId(gatewayTxId)
                .transferType("in")
                .transferAmount(amount != null ? amount : BigDecimal.ZERO)
                .content(content)
                .referenceCode(order != null ? order.getOrderCode() : null)
                .status(status)
                .rawPayload(rawPayload)
                .build());
    }

    public boolean isVnPayConfigured() {
        return StringUtils.hasText(vnpTmnCode) && StringUtils.hasText(vnpHashSecret);
    }

    public boolean isMoMoConfigured() {
        return StringUtils.hasText(momoPartnerCode) && StringUtils.hasText(momoAccessKey) && StringUtils.hasText(momoSecretKey);
    }

    public boolean verifyVnPaySignature(Map<String, String> queryParams) {
        String receivedHash = queryParams.get("vnp_SecureHash");
        if (!StringUtils.hasText(receivedHash)) return false;

        Map<String, String> sorted = new TreeMap<>();
        for (Map.Entry<String, String> entry : queryParams.entrySet()) {
            String key = entry.getKey();
            String val = entry.getValue();
            if ("vnp_SecureHash".equals(key) || "vnp_SecureHashType".equals(key)) continue;
            if (StringUtils.hasText(val)) {
                sorted.put(key, val);
            }
        }
        String hashData = buildQueryString(sorted);
        String expectedHash = hmacHex("HmacSHA512", vnpHashSecret.trim(), hashData);
        return constantTimeEquals(expectedHash, receivedHash);
    }

    private static String buildQueryString(Map<String, String> sortedParams) {
        StringBuilder sb = new StringBuilder();
        for (Map.Entry<String, String> entry : sortedParams.entrySet()) {
            if (!sb.isEmpty()) sb.append('&');
            sb.append(encode(entry.getKey())).append('=').append(encode(entry.getValue()));
        }
        return sb.toString();
    }

    private static String encode(String value) {
        return URLEncoder.encode(value != null ? value : "", StandardCharsets.US_ASCII);
    }

    public static String hmacHex(String algorithm, String secret, String data) {
        try {
            Mac mac = Mac.getInstance(algorithm);
            mac.init(new SecretKeySpec(secret.getBytes(StandardCharsets.UTF_8), algorithm));
            byte[] raw = mac.doFinal(data.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(raw);
        } catch (Exception e) {
            throw new IllegalStateException("Không thể ký HMAC: " + e.getMessage(), e);
        }
    }

    private static boolean constantTimeEquals(String a, String b) {
        if (a == null || b == null) return false;
        return MessageDigest.isEqual(
                a.toLowerCase().getBytes(StandardCharsets.UTF_8),
                b.toLowerCase().getBytes(StandardCharsets.UTF_8)
        );
    }

    private String toJsonSafe(Object obj) {
        try {
            return objectMapper.writeValueAsString(obj);
        } catch (Exception e) {
            return String.valueOf(obj);
        }
    }
}
