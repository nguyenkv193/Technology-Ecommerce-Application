package com.project.techstore.order.controller;

import com.project.techstore.common.exception.AppException;
import com.project.techstore.common.exception.ErrorCode;
import com.project.techstore.common.response.ApiResponse;
import com.project.techstore.order.dto.OrderResponse;
import com.project.techstore.order.dto.PaymentUrlResponse;
import com.project.techstore.order.dto.SandboxPaymentConfirmRequest;
import com.project.techstore.order.service.PaymentGatewayService;
import com.project.techstore.user.entity.Role;
import com.project.techstore.user.entity.User;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/payments")
@RequiredArgsConstructor
@Tag(name = "VNPay & MoMo Payment", description = "Tạo liên kết thanh toán và nhận IPN/Return từ VNPay, MoMo")
public class PaymentGatewayController {

    private final PaymentGatewayService paymentGatewayService;

    @PostMapping("/orders/{orderId}/create-url")
    @SecurityRequirement(name = "BearerAuth")
    @Operation(summary = "Tạo URL thanh toán VNPay hoặc MoMo cho đơn hàng")
    public ResponseEntity<ApiResponse<PaymentUrlResponse>> createPaymentUrl(
            @AuthenticationPrincipal User currentUser,
            @PathVariable Long orderId,
            HttpServletRequest request
    ) {
        if (currentUser == null) {
            throw new AppException(ErrorCode.UNAUTHORIZED);
        }
        String clientIp = request.getHeader("X-Forwarded-For");
        if (clientIp == null || clientIp.isBlank()) {
            clientIp = request.getRemoteAddr();
        } else if (clientIp.contains(",")) {
            clientIp = clientIp.split(",")[0].trim();
        }
        boolean isAdmin = currentUser.getRole() == Role.ADMIN;
        PaymentUrlResponse res = paymentGatewayService.createPaymentUrl(currentUser.getId(), orderId, isAdmin, clientIp);
        return ResponseEntity.ok(ApiResponse.success("Đã tạo liên kết thanh toán", res));
    }

    @PostMapping("/sandbox/confirm")
    @SecurityRequirement(name = "BearerAuth")
    @Operation(summary = "Xác nhận giao dịch mô phỏng Sandbox (chỉ hoạt động khi chưa cấu hình key thật)")
    public ResponseEntity<ApiResponse<OrderResponse>> confirmSandboxPayment(
            @AuthenticationPrincipal User currentUser,
            @Valid @RequestBody SandboxPaymentConfirmRequest request
    ) {
        if (currentUser == null) {
            throw new AppException(ErrorCode.UNAUTHORIZED);
        }
        boolean isAdmin = currentUser.getRole() == Role.ADMIN;
        OrderResponse order = paymentGatewayService.confirmSimulatedPayment(
                currentUser.getId(),
                isAdmin,
                request.getOrderCode(),
                request.getStatus()
        );
        return ResponseEntity.ok(ApiResponse.success("Đã cập nhật kết quả thanh toán", order));
    }

    @GetMapping("/vnpay/ipn")
    @Operation(summary = "Webhook IPN từ VNPay")
    public ResponseEntity<Map<String, String>> handleVnPayIpn(@RequestParam Map<String, String> queryParams) {
        return ResponseEntity.ok(paymentGatewayService.processVnPayIpn(queryParams));
    }

    @GetMapping("/vnpay/return")
    @Operation(summary = "URL Return từ VNPay sau khi người dùng thanh toán")
    public ResponseEntity<Void> handleVnPayReturn(@RequestParam Map<String, String> queryParams) {
        String redirectUrl = paymentGatewayService.processVnPayReturn(queryParams);
        return ResponseEntity.status(HttpStatus.FOUND)
                .header(HttpHeaders.LOCATION, URI.create(redirectUrl).toString())
                .build();
    }

    @PostMapping("/momo/ipn")
    @Operation(summary = "Webhook IPN từ MoMo")
    public ResponseEntity<Void> handleMoMoIpn(@RequestBody Map<String, Object> payload) {
        paymentGatewayService.processMoMoIpn(payload);
        return ResponseEntity.noContent().build();
    }
}
