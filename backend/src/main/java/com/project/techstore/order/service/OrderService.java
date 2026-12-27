package com.project.techstore.order.service;

import com.project.techstore.cart.entity.Cart;
import com.project.techstore.cart.entity.CartItem;
import com.project.techstore.cart.repository.CartRepository;
import com.project.techstore.common.dto.PageResponse;
import com.project.techstore.common.exception.AppException;
import com.project.techstore.common.exception.ErrorCode;
import com.project.techstore.notification.service.NotificationService;
import com.project.techstore.order.dto.CreateOrderFromCartRequest;
import com.project.techstore.order.dto.OrderResponse;
import com.project.techstore.order.dto.UpdateOrderStatusRequest;
import com.project.techstore.order.entity.Order;
import com.project.techstore.order.entity.OrderItem;
import com.project.techstore.order.entity.OrderStatus;
import com.project.techstore.order.entity.PaymentMethod;
import com.project.techstore.order.entity.PaymentStatus;
import com.project.techstore.order.repository.OrderRepository;
import com.project.techstore.product.entity.Product;
import com.project.techstore.product.entity.ProductImage;
import com.project.techstore.product.entity.ProductStatus;
import com.project.techstore.product.entity.ProductVariant;
import com.project.techstore.product.repository.ProductVariantRepository;
import com.project.techstore.user.entity.PointTransaction;
import com.project.techstore.user.entity.PointTransactionType;
import com.project.techstore.user.entity.User;
import com.project.techstore.user.repository.PointTransactionRepository;
import com.project.techstore.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class OrderService {

    private static final int POINT_VALUE_VND = 100;

    private final OrderRepository orderRepository;
    private final CartRepository cartRepository;
    private final ProductVariantRepository productVariantRepository;
    private final UserRepository userRepository;
    private final PointTransactionRepository pointTransactionRepository;
    private final NotificationService notificationService;

    @Value("${payment.vietqr.expire-minutes:15}")
    private long vietQrExpireMinutes = 15;

    @Transactional
    public OrderResponse createOrderFromCart(Long userId, CreateOrderFromCartRequest request) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new AppException(ErrorCode.USER_NOT_FOUND));

        Cart cart = cartRepository.findWithDetailsByUserId(userId)
                .orElseThrow(() -> new AppException(ErrorCode.CART_NOT_FOUND, "Không tìm thấy giỏ hàng"));

        if (cart.getItems() == null || cart.getItems().isEmpty()) {
            throw new AppException(ErrorCode.INVALID_REQUEST, "Giỏ hàng của bạn đang trống, không thể đặt hàng");
        }

        // 1. Kiểm tra tồn kho và khấu trừ số lượng kho nguyên tử (Inventory Reservation)
        BigDecimal totalAmount = BigDecimal.ZERO;
        int pointsEarned = 0;

        List<CartItem> sortedItems = new ArrayList<>(cart.getItems());
        sortedItems.sort(Comparator.comparing(item -> item.getVariant().getId()));

        for (CartItem item : sortedItems) {
            ProductVariant variant = item.getVariant();
            if (!"ACTIVE".equalsIgnoreCase(variant.getStatus())
                    || (variant.getProduct() != null
                        && variant.getProduct().getStatus() != null
                        && variant.getProduct().getStatus() != ProductStatus.ACTIVE)) {
                throw new AppException(ErrorCode.INVALID_REQUEST,
                        "Sản phẩm " + variant.getName() + " (SKU: " + variant.getSku() + ") hiện không khả dụng");
            }
            int updated = productVariantRepository.decrementStockIfAvailable(variant.getId(), item.getQuantity());
            if (updated == 0) {
                throw new AppException(ErrorCode.OUT_OF_STOCK,
                        "Sản phẩm " + variant.getName() + " (SKU: " + variant.getSku() + ") không đủ số lượng trong kho");
            }

            BigDecimal lineTotal = variant.getPrice().multiply(BigDecimal.valueOf(item.getQuantity()));
            totalAmount = totalAmount.add(lineTotal);

            int variantPoints = variant.getRewardPoints() != null ? Math.max(0, variant.getRewardPoints().intValue()) : 0;
            pointsEarned += variantPoints * item.getQuantity();
        }

        // 1b. Xử lý quy đổi điểm thưởng TechRewards (1 điểm = 100đ)
        int pointsToUse = request.getPointsToUse() != null ? Math.max(0, request.getPointsToUse()) : 0;
        BigDecimal discountAmount = BigDecimal.ZERO;
        if (pointsToUse > 0) {
            int availablePoints = user.getRewardPoints() != null ? user.getRewardPoints() : 0;
            if (pointsToUse > availablePoints) {
                throw new AppException(ErrorCode.INVALID_REQUEST,
                        "Số dư điểm thưởng không đủ (hiện có " + availablePoints + " điểm)");
            }
            int maxRedeemablePoints = totalAmount
                    .divide(BigDecimal.valueOf(POINT_VALUE_VND), 0, RoundingMode.FLOOR)
                    .intValue();
            if (pointsToUse > maxRedeemablePoints) {
                throw new AppException(ErrorCode.INVALID_REQUEST,
                        "Số điểm sử dụng tối đa cho đơn hàng này là " + maxRedeemablePoints + " điểm");
            }
            discountAmount = BigDecimal.valueOf(pointsToUse).multiply(BigDecimal.valueOf(POINT_VALUE_VND));
            int deducted = userRepository.decrementRewardPointsIfAvailable(userId, pointsToUse);
            if (deducted == 0) {
                throw new AppException(ErrorCode.INVALID_REQUEST,
                        "Số dư điểm thưởng không đủ (hiện có " + availablePoints + " điểm)");
            }
            user.setRewardPoints(availablePoints - pointsToUse);
        }
        BigDecimal finalAmount = totalAmount.subtract(discountAmount).max(BigDecimal.ZERO);

        // 2. Tạo mã đơn hàng duy nhất (chỉ gồm chữ và số để ngân hàng không lọc ký tự '-')
        String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"));
        String shortId = UUID.randomUUID().toString().replace("-", "").substring(0, 6).toUpperCase();
        String orderCode = "ORD" + timestamp + shortId;

        PaymentMethod paymentMethod = request.getPaymentMethod() != null
                ? request.getPaymentMethod()
                : PaymentMethod.COD;
        boolean isQrPayment = paymentMethod == PaymentMethod.BANK_TRANSFER
                || paymentMethod == PaymentMethod.VNPAY;
        Instant paymentExpiresAt = isQrPayment
                ? Instant.now().plus(Math.max(1, vietQrExpireMinutes), ChronoUnit.MINUTES)
                : null;

        // 3. Khởi tạo thực thể Order
        Order order = Order.builder()
                .orderCode(orderCode)
                .user(user)
                .recipientName(request.getRecipientName().trim())
                .phoneNumber(request.getPhoneNumber().trim())
                .shippingAddress(request.getShippingAddress().trim())
                .note(request.getNote())
                .totalAmount(totalAmount)
                .shippingFee(BigDecimal.ZERO)
                .discountAmount(discountAmount)
                .finalAmount(finalAmount)
                .pointsUsed(pointsToUse)
                .pointsEarned(pointsEarned)
                .orderStatus(OrderStatus.PENDING)
                .paymentMethod(paymentMethod)
                .paymentStatus(PaymentStatus.PENDING)
                .paymentExpiresAt(paymentExpiresAt)
                .items(new ArrayList<>())
                .build();

        // 4. Lưu dữ liệu Snapshot vào OrderItems
        for (CartItem item : cart.getItems()) {
            ProductVariant variant = item.getVariant();
            Product product = variant.getProduct();

            String thumb = null;
            if (product.getImages() != null && !product.getImages().isEmpty()) {
                thumb = product.getImages().stream()
                        .filter(ProductImage::getIsThumbnail)
                        .map(ProductImage::getUrl)
                        .findFirst()
                        .orElse(product.getImages().get(0).getUrl());
            }

            BigDecimal lineTotal = variant.getPrice().multiply(BigDecimal.valueOf(item.getQuantity()));

            OrderItem orderItem = OrderItem.builder()
                    .variant(variant)
                    .productName(product.getName())
                    .variantName(variant.getName())
                    .sku(variant.getSku())
                    .thumbnailUrl(thumb)
                    .price(variant.getPrice())
                    .quantity(item.getQuantity())
                    .totalPrice(lineTotal)
                    .build();

            order.addItem(orderItem);
        }

        Order savedOrder = orderRepository.save(order);

        if (pointsToUse > 0) {
            pointTransactionRepository.save(PointTransaction.builder()
                    .user(user)
                    .orderId(savedOrder.getId())
                    .pointsDelta(-pointsToUse)
                    .type(PointTransactionType.REDEEM)
                    .description("Dùng điểm giảm giá đơn hàng " + orderCode)
                    .build());
        }

        // 5. Làm trống giỏ hàng sau khi đặt thành công
        cart.clearItems();
        cartRepository.save(cart);

        log.info("Người dùng id={} đã đặt đơn hàng thành công: mã={} (tổng tiền={})", userId, orderCode, totalAmount);
        return OrderResponse.from(savedOrder);
    }

    @Transactional(readOnly = true)
    public PageResponse<OrderResponse> getUserOrders(Long userId, int page, int size) {
        return getUserOrders(userId, null, null, page, size);
    }

    @Transactional(readOnly = true)
    public PageResponse<OrderResponse> getUserOrders(Long userId, OrderStatus status, String keyword, int page, int size) {
        Pageable pageable = PageRequest.of(Math.max(0, page), Math.max(1, size));
        Page<Order> orderPage;
        if (StringUtils.hasText(keyword)) {
            String pattern = "%" + keyword.trim().toLowerCase() + "%";
            orderPage = orderRepository.searchUserOrders(userId, status, pattern, pageable);
        } else if (status != null) {
            orderPage = orderRepository.findByUserIdAndOrderStatusOrderByCreatedAtDesc(userId, status, pageable);
        } else {
            orderPage = orderRepository.findByUserIdOrderByCreatedAtDesc(userId, pageable);
        }
        return PageResponse.of(orderPage.map(OrderResponse::from));
    }

    @Transactional(readOnly = true)
    public PageResponse<OrderResponse> getAllOrders(OrderStatus status, int page, int size) {
        Pageable pageable = PageRequest.of(Math.max(0, page), Math.max(1, size));
        Page<Order> orderPage;
        if (status != null) {
            orderPage = orderRepository.findByOrderStatusOrderByCreatedAtDesc(status, pageable);
        } else {
            orderPage = orderRepository.findAllByOrderByCreatedAtDesc(pageable);
        }
        return PageResponse.of(orderPage.map(OrderResponse::from));
    }

    @Transactional(readOnly = true)
    public OrderResponse getOrderDetails(Long userId, Long orderId, boolean isAdmin) {
        Order order = orderRepository.findWithDetailsById(orderId)
                .orElseThrow(() -> new AppException(ErrorCode.ORDER_NOT_FOUND, "Không tìm thấy đơn hàng với ID: " + orderId));

        if (!isAdmin && !order.getUser().getId().equals(userId)) {
            throw new AppException(ErrorCode.ACCESS_DENIED, "Bạn không có quyền truy cập đơn hàng này");
        }

        return OrderResponse.from(order);
    }

    @Transactional
    public OrderResponse cancelOrder(Long userId, Long orderId, boolean isAdmin) {
        Order order = orderRepository.findWithDetailsById(orderId)
                .orElseThrow(() -> new AppException(ErrorCode.ORDER_NOT_FOUND, "Không tìm thấy đơn hàng với ID: " + orderId));

        if (!isAdmin && !order.getUser().getId().equals(userId)) {
            throw new AppException(ErrorCode.ACCESS_DENIED, "Bạn không có quyền hủy đơn hàng này");
        }

        if (order.getOrderStatus() == OrderStatus.SHIPPING ||
            order.getOrderStatus() == OrderStatus.DELIVERED ||
            order.getOrderStatus() == OrderStatus.CANCELLED) {
            throw new AppException(ErrorCode.INVALID_REQUEST,
                    "Không thể hủy đơn hàng đang ở trạng thái: " + order.getOrderStatus());
        }

        // Hoàn lại số lượng tồn kho cho từng biến thể
        restoreOrderStock(order);

        order.setOrderStatus(OrderStatus.CANCELLED);
        if (order.getPaymentStatus() == PaymentStatus.PAID) {
            order.setPaymentStatus(PaymentStatus.REFUNDED);
        }

        Order saved = orderRepository.save(order);
        refundUsedPointsIfNeeded(saved);
        log.info("Đơn hàng mã={} đã bị hủy và hoàn lại tồn kho", order.getOrderCode());
        return OrderResponse.from(saved);
    }

    @Transactional
    public OrderResponse updateOrderStatus(Long orderId, UpdateOrderStatusRequest request) {
        Order order = orderRepository.findWithDetailsById(orderId)
                .orElseThrow(() -> new AppException(ErrorCode.ORDER_NOT_FOUND, "Không tìm thấy đơn hàng với ID: " + orderId));

        OrderStatus oldStatus = order.getOrderStatus();
        OrderStatus newStatus = request.getOrderStatus();
        PaymentStatus oldPaymentStatus = order.getPaymentStatus();

        validateStatusTransition(oldStatus, newStatus);

        // Nếu admin chuyển trạng thái sang CANCELLED mà trước đó chưa hủy -> hoàn tồn kho
        if (newStatus == OrderStatus.CANCELLED && oldStatus != OrderStatus.CANCELLED) {
            restoreOrderStock(order);
        }

        order.setOrderStatus(newStatus);
        if (request.getPaymentStatus() != null) {
            order.setPaymentStatus(request.getPaymentStatus());
            if (request.getPaymentStatus() == PaymentStatus.PAID && order.getPaidAt() == null) {
                order.setPaidAt(Instant.now());
            }
        } else if (newStatus == OrderStatus.CANCELLED
                && oldStatus != OrderStatus.CANCELLED
                && order.getPaymentStatus() == PaymentStatus.PAID) {
            order.setPaymentStatus(PaymentStatus.REFUNDED);
        }

        Order saved = orderRepository.save(order);
        if (newStatus == OrderStatus.CANCELLED && oldStatus != OrderStatus.CANCELLED) {
            refundUsedPointsIfNeeded(saved);
        }
        awardPointsIfEligible(saved);
        notificationService.notifyOrderStatusChanged(saved, oldStatus, newStatus);
        if (request.getPaymentStatus() != null) {
            notificationService.notifyPaymentStatusChanged(saved, oldPaymentStatus, request.getPaymentStatus());
        }
        log.info("Admin đã cập nhật trạng thái đơn hàng mã={} từ {} sang {}", order.getOrderCode(), oldStatus, newStatus);
        return OrderResponse.from(saved);
    }

    private void validateStatusTransition(OrderStatus oldStatus, OrderStatus newStatus) {
        if (oldStatus == newStatus) {
            return;
        }
        if (oldStatus == OrderStatus.CANCELLED) {
            throw new AppException(ErrorCode.INVALID_REQUEST, "Không thể thay đổi trạng thái của đơn hàng đã hủy");
        }
        if (oldStatus == OrderStatus.DELIVERED) {
            throw new AppException(ErrorCode.INVALID_REQUEST, "Không thể thay đổi trạng thái của đơn hàng đã giao");
        }
        if (oldStatus == OrderStatus.CONFIRMED && newStatus == OrderStatus.PENDING) {
            throw new AppException(ErrorCode.INVALID_REQUEST, "Không thể chuyển lùi trạng thái đơn hàng");
        }
        if (oldStatus == OrderStatus.SHIPPING
                && (newStatus == OrderStatus.PENDING || newStatus == OrderStatus.CONFIRMED)) {
            throw new AppException(ErrorCode.INVALID_REQUEST, "Không thể chuyển lùi trạng thái đơn hàng");
        }
    }

    @Transactional
    public OrderResponse confirmPayment(Long userId, Long orderId, boolean isAdmin) {
        Order order = orderRepository.findWithDetailsById(orderId)
                .orElseThrow(() -> new AppException(ErrorCode.ORDER_NOT_FOUND, "Không tìm thấy đơn hàng với ID: " + orderId));

        if (!isAdmin && !order.getUser().getId().equals(userId)) {
            throw new AppException(ErrorCode.ACCESS_DENIED, "Bạn không có quyền xác nhận thanh toán cho đơn hàng này");
        }

        if (order.getOrderStatus() == OrderStatus.CANCELLED) {
            throw new AppException(ErrorCode.INVALID_REQUEST, "Không thể xác nhận thanh toán cho đơn hàng đã hủy");
        }

        if (order.getPaymentMethod() != PaymentMethod.BANK_TRANSFER
                && order.getPaymentMethod() != PaymentMethod.VNPAY) {
            throw new AppException(ErrorCode.INVALID_REQUEST, "Chỉ hỗ trợ xác nhận thanh toán trực tuyến cho đơn VietQR hoặc VNPay");
        }

        order.setPaymentStatus(PaymentStatus.PAID);
        if (order.getPaidAt() == null) {
            order.setPaidAt(Instant.now());
        }
        if (order.getOrderStatus() == OrderStatus.PENDING) {
            order.setOrderStatus(OrderStatus.CONFIRMED);
        }

        Order saved = orderRepository.save(order);
        awardPointsIfEligible(saved);
        log.info("Đã xác nhận thanh toán VietQR cho đơn hàng mã={}", order.getOrderCode());
        return OrderResponse.from(saved);
    }

    @Transactional
    public OrderResponse changePaymentMethod(Long userId, Long orderId, boolean isAdmin, PaymentMethod newMethod) {
        Order order = orderRepository.findWithDetailsById(orderId)
                .orElseThrow(() -> new AppException(ErrorCode.ORDER_NOT_FOUND, "Không tìm thấy đơn hàng với ID: " + orderId));

        if (!isAdmin && !order.getUser().getId().equals(userId)) {
            throw new AppException(ErrorCode.ACCESS_DENIED, "Bạn không có quyền thay đổi phương thức thanh toán cho đơn hàng này");
        }
        if (order.getOrderStatus() != OrderStatus.PENDING) {
            throw new AppException(ErrorCode.INVALID_REQUEST, "Chỉ có thể đổi phương thức thanh toán khi đơn hàng đang ở trạng thái chờ xử lý");
        }
        if (order.getPaymentStatus() == PaymentStatus.PAID || order.getPaymentStatus() == PaymentStatus.REFUNDED) {
            throw new AppException(ErrorCode.INVALID_REQUEST, "Không thể đổi phương thức cho đơn hàng đã thanh toán");
        }

        order.setPaymentMethod(newMethod);
        if (order.getPaymentStatus() == PaymentStatus.FAILED) {
            order.setPaymentStatus(PaymentStatus.PENDING);
        }

        boolean isOnline = newMethod == PaymentMethod.BANK_TRANSFER
                || newMethod == PaymentMethod.VNPAY;
        order.setPaymentExpiresAt(isOnline
                ? Instant.now().plus(Math.max(1, vietQrExpireMinutes), ChronoUnit.MINUTES)
                : null);

        Order saved = orderRepository.save(order);
        log.info("Đơn hàng mã={} đã đổi phương thức thanh toán sang {}", order.getOrderCode(), newMethod);
        return OrderResponse.from(saved);
    }

    @Transactional
    public int expireOverdueQrOrders() {
        List<Order> expiredOrders = orderRepository
                .findByOrderStatusAndPaymentStatusAndPaymentMethodInAndPaymentExpiresAtBefore(
                        OrderStatus.PENDING,
                        PaymentStatus.PENDING,
                        List.of(PaymentMethod.BANK_TRANSFER, PaymentMethod.VNPAY),
                        Instant.now()
                );

        for (Order order : expiredOrders) {
            restoreOrderStock(order);
            order.setOrderStatus(OrderStatus.CANCELLED);
            order.setPaymentStatus(PaymentStatus.FAILED);
            Order savedExpired = orderRepository.save(order);
            refundUsedPointsIfNeeded(savedExpired);
            log.info("Tự động hủy đơn VietQR quá hạn thanh toán: mã={}", order.getOrderCode());
        }

        return expiredOrders.size();
    }

    private void restoreOrderStock(Order order) {
        if (order.getItems() == null) return;
        order.getItems().stream()
                .filter(item -> item.getVariant() != null)
                .sorted(Comparator.comparing(item -> item.getVariant().getId()))
                .forEach(item -> productVariantRepository.incrementStock(item.getVariant().getId(), item.getQuantity()));
    }

    private void refundUsedPointsIfNeeded(Order order) {
        int pointsUsed = order.getPointsUsed() != null ? order.getPointsUsed() : 0;
        if (pointsUsed <= 0) return;
        if (pointTransactionRepository.existsByOrderIdAndType(order.getId(), PointTransactionType.REFUND)) return;

        User user = order.getUser();
        int current = user.getRewardPoints() != null ? user.getRewardPoints() : 0;
        user.setRewardPoints(current + pointsUsed);
        userRepository.save(user);

        pointTransactionRepository.save(PointTransaction.builder()
                .user(user)
                .orderId(order.getId())
                .pointsDelta(pointsUsed)
                .type(PointTransactionType.REFUND)
                .description("Hoàn điểm do hủy đơn hàng " + order.getOrderCode())
                .build());
    }

    @Transactional
    public void awardPointsIfEligible(Order order) {
        if (order.getOrderStatus() != OrderStatus.DELIVERED || order.getPaymentStatus() != PaymentStatus.PAID) {
            return;
        }
        int pointsEarned = order.getPointsEarned() != null ? order.getPointsEarned() : 0;
        if (pointsEarned <= 0) return;
        if (pointTransactionRepository.existsByOrderIdAndType(order.getId(), PointTransactionType.EARN)) return;

        User user = order.getUser();
        int current = user.getRewardPoints() != null ? user.getRewardPoints() : 0;
        user.setRewardPoints(current + pointsEarned);
        userRepository.save(user);

        pointTransactionRepository.save(PointTransaction.builder()
                .user(user)
                .orderId(order.getId())
                .pointsDelta(pointsEarned)
                .type(PointTransactionType.EARN)
                .description("Tích điểm từ đơn hàng " + order.getOrderCode())
                .build());
    }
}
