package com.project.techstore.notification.service;

import com.project.techstore.common.dto.PageResponse;
import com.project.techstore.common.exception.AppException;
import com.project.techstore.common.exception.ErrorCode;
import com.project.techstore.notification.dto.NotificationResponse;
import com.project.techstore.notification.entity.Notification;
import com.project.techstore.notification.repository.NotificationRepository;
import com.project.techstore.order.entity.Order;
import com.project.techstore.order.entity.OrderStatus;
import com.project.techstore.order.entity.PaymentStatus;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class NotificationService {

    private final NotificationRepository notificationRepository;

    @Transactional
    public void notifyOrderStatusChanged(Order order, OrderStatus oldStatus, OrderStatus newStatus) {
        if (order == null || order.getUser() == null || newStatus == null || oldStatus == newStatus) {
            return;
        }
        String statusText = switch (newStatus) {
            case PENDING -> "Đang chờ xác nhận";
            case CONFIRMED -> "Đã được xác nhận";
            case SHIPPING -> "Đang được giao đến bạn";
            case DELIVERED -> "Đã giao thành công";
            case CANCELLED -> "Đã bị hủy";
        };

        Notification notification = Notification.builder()
                .user(order.getUser())
                .title("Cập nhật đơn hàng #" + order.getOrderCode())
                .message("Đơn hàng #" + order.getOrderCode() + " của bạn: " + statusText + ".")
                .type("ORDER_STATUS")
                .referenceId(order.getId())
                .linkUrl("/orders")
                .isRead(false)
                .build();
        notificationRepository.save(notification);
    }

    @Transactional
    public void notifyPaymentStatusChanged(Order order, PaymentStatus oldStatus, PaymentStatus newStatus) {
        if (order == null || order.getUser() == null || newStatus == null || oldStatus == newStatus) {
            return;
        }
        String statusText = switch (newStatus) {
            case PAID -> "Thanh toán đã được xác nhận thành công";
            case FAILED -> "Thanh toán chưa thành công";
            case REFUNDED -> "Đơn hàng đã được hoàn tiền";
            case PENDING -> "Đang chờ thanh toán";
        };

        Notification notification = Notification.builder()
                .user(order.getUser())
                .title("Thanh toán đơn #" + order.getOrderCode())
                .message("Đơn hàng #" + order.getOrderCode() + ": " + statusText + ".")
                .type("PAYMENT_STATUS")
                .referenceId(order.getId())
                .linkUrl("/orders")
                .isRead(false)
                .build();
        notificationRepository.save(notification);
    }

    @Transactional(readOnly = true)
    public PageResponse<NotificationResponse> getUserNotifications(Long userId, int page, int size) {
        int safePage = Math.max(page, 0);
        int safeSize = Math.min(Math.max(size, 1), 30);
        Page<Notification> result = notificationRepository.findByUserIdOrderByCreatedAtDescIdDesc(
                userId, PageRequest.of(safePage, safeSize));
        return PageResponse.of(result.map(this::toResponse));
    }

    @Transactional(readOnly = true)
    public long getUnreadCount(Long userId) {
        return notificationRepository.countByUserIdAndIsReadFalse(userId);
    }

    @Transactional
    public NotificationResponse markAsRead(Long userId, Long notificationId) {
        Notification notification = notificationRepository.findByIdAndUserId(notificationId, userId)
                .orElseThrow(() -> new AppException(ErrorCode.RESOURCE_NOT_FOUND, "Không tìm thấy thông báo"));
        if (!Boolean.TRUE.equals(notification.getIsRead())) {
            notification.setIsRead(true);
            notification = notificationRepository.save(notification);
        }
        return toResponse(notification);
    }

    @Transactional
    public int markAllAsRead(Long userId) {
        return notificationRepository.markAllAsReadByUserId(userId);
    }

    private NotificationResponse toResponse(Notification n) {
        return NotificationResponse.builder()
                .id(n.getId())
                .title(n.getTitle())
                .message(n.getMessage())
                .type(n.getType())
                .referenceId(n.getReferenceId())
                .linkUrl(n.getLinkUrl())
                .isRead(n.getIsRead())
                .createdAt(n.getCreatedAt())
                .build();
    }
}
