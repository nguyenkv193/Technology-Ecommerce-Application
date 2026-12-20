package com.project.techstore.order;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.project.techstore.common.exception.AppException;
import com.project.techstore.common.exception.ErrorCode;
import com.project.techstore.order.dto.OrderResponse;
import com.project.techstore.order.dto.PaymentUrlResponse;
import com.project.techstore.order.entity.Order;
import com.project.techstore.order.entity.OrderStatus;
import com.project.techstore.order.entity.PaymentMethod;
import com.project.techstore.order.entity.PaymentStatus;
import com.project.techstore.order.repository.OrderRepository;
import com.project.techstore.order.repository.PaymentTransactionRepository;
import com.project.techstore.order.service.PaymentGatewayService;
import com.project.techstore.user.entity.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.math.BigDecimal;
import java.util.Map;
import java.util.Optional;
import java.util.TreeMap;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PaymentGatewayServiceTest {

    @Mock
    private OrderRepository orderRepository;

    @Mock
    private PaymentTransactionRepository paymentTransactionRepository;

    private PaymentGatewayService paymentGatewayService;
    private Order sampleOrder;

    @BeforeEach
    void setUp() {
        paymentGatewayService = new PaymentGatewayService(orderRepository, paymentTransactionRepository, new ObjectMapper());
        ReflectionTestUtils.setField(paymentGatewayService, "frontendReturnUrl", "http://localhost:3000/payment/result");
        ReflectionTestUtils.setField(paymentGatewayService, "vnpPayUrl", "https://sandbox.vnpayment.vn/paymentv2/vpcpay.html");
        ReflectionTestUtils.setField(paymentGatewayService, "vnpReturnUrl", "http://localhost:8080/api/v1/payments/vnpay/return");

        User user = User.builder().email("buyer@techstore.vn").build();
        user.setId(1L);

        sampleOrder = Order.builder()
                .orderCode("ORD20261205ABC123")
                .user(user)
                .finalAmount(new BigDecimal("15000000"))
                .orderStatus(OrderStatus.PENDING)
                .paymentMethod(PaymentMethod.VNPAY)
                .paymentStatus(PaymentStatus.PENDING)
                .build();
        sampleOrder.setId(10L);
    }

    @Test
    void createPaymentUrl_simulatedWhenKeysMissing() {
        when(orderRepository.findWithDetailsById(10L)).thenReturn(Optional.of(sampleOrder));

        PaymentUrlResponse res = paymentGatewayService.createPaymentUrl(1L, 10L, false, "127.0.0.1");

        assertTrue(res.isSimulated());
        assertEquals("VNPAY", res.getGateway());
        assertTrue(res.getPaymentUrl().contains("simulated=true"));
        assertTrue(res.getPaymentUrl().contains("orderCode=ORD20261205ABC123"));
    }

    @Test
    void confirmSimulatedPayment_marksOrderPaidAndConfirmed() {
        when(orderRepository.findWithDetailsByNormalizedOrderCode("ORD20261205ABC123"))
                .thenReturn(Optional.of(sampleOrder));
        when(paymentTransactionRepository.existsByGatewayTransactionId(any())).thenReturn(false);

        OrderResponse res = paymentGatewayService.confirmSimulatedPayment(1L, false, "ORD20261205ABC123", "SUCCESS");

        assertEquals("PAID", res.getPaymentStatus());
        assertEquals("CONFIRMED", res.getOrderStatus());
        verify(paymentTransactionRepository, times(1)).save(any());
    }

    @Test
    void processVnPayIpn_validSignatureMarksOrderPaid() {
        ReflectionTestUtils.setField(paymentGatewayService, "vnpTmnCode", "TESTTMN");
        ReflectionTestUtils.setField(paymentGatewayService, "vnpHashSecret", "SECRETKEY123");

        Map<String, String> params = new TreeMap<>();
        params.put("vnp_Amount", "1500000000");
        params.put("vnp_ResponseCode", "00");
        params.put("vnp_TransactionNo", "14422334");
        params.put("vnp_TransactionStatus", "00");
        params.put("vnp_TxnRef", "ORD20261205ABC123");

        StringBuilder hashData = new StringBuilder();
        for (Map.Entry<String, String> entry : params.entrySet()) {
            if (!hashData.isEmpty()) hashData.append('&');
            hashData.append(entry.getKey()).append('=').append(entry.getValue());
        }
        params.put("vnp_SecureHash", PaymentGatewayService.hmacHex("HmacSHA512", "SECRETKEY123", hashData.toString()));

        when(orderRepository.findWithDetailsByNormalizedOrderCode("ORD20261205ABC123"))
                .thenReturn(Optional.of(sampleOrder));
        when(paymentTransactionRepository.existsByGatewayTransactionId("VNPAY-14422334")).thenReturn(false);

        Map<String, String> result = paymentGatewayService.processVnPayIpn(params);

        assertEquals("00", result.get("RspCode"));
        assertEquals(PaymentStatus.PAID, sampleOrder.getPaymentStatus());
        assertEquals(OrderStatus.CONFIRMED, sampleOrder.getOrderStatus());
    }

    @Test
    void processVnPayIpn_invalidChecksumRejected() {
        ReflectionTestUtils.setField(paymentGatewayService, "vnpTmnCode", "TESTTMN");
        ReflectionTestUtils.setField(paymentGatewayService, "vnpHashSecret", "SECRETKEY123");

        Map<String, String> params = Map.of(
                "vnp_TxnRef", "ORD20261205ABC123",
                "vnp_Amount", "1500000000",
                "vnp_ResponseCode", "00",
                "vnp_TransactionStatus", "00",
                "vnp_SecureHash", "bad_checksum"
        );

        Map<String, String> result = paymentGatewayService.processVnPayIpn(params);
        assertEquals("97", result.get("RspCode"));
        assertEquals(PaymentStatus.PENDING, sampleOrder.getPaymentStatus());
    }
}
