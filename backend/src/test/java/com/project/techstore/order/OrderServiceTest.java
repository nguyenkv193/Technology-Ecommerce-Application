package com.project.techstore.order;

import com.project.techstore.cart.entity.Cart;
import com.project.techstore.cart.entity.CartItem;
import com.project.techstore.cart.repository.CartRepository;
import com.project.techstore.common.exception.AppException;
import com.project.techstore.common.exception.ErrorCode;
import com.project.techstore.notification.service.NotificationService;
import com.project.techstore.order.dto.CreateOrderFromCartRequest;
import com.project.techstore.order.dto.OrderResponse;
import com.project.techstore.order.entity.Order;
import com.project.techstore.order.entity.OrderItem;
import com.project.techstore.order.entity.OrderStatus;
import com.project.techstore.order.entity.PaymentMethod;
import com.project.techstore.order.entity.PaymentStatus;
import com.project.techstore.order.repository.OrderRepository;
import com.project.techstore.order.service.OrderService;
import com.project.techstore.product.entity.Product;
import com.project.techstore.product.entity.ProductVariant;
import com.project.techstore.product.repository.ProductVariantRepository;
import com.project.techstore.user.entity.User;
import com.project.techstore.user.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class OrderServiceTest {

    @Mock
    private OrderRepository orderRepository;

    @Mock
    private CartRepository cartRepository;

    @Mock
    private ProductVariantRepository productVariantRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private NotificationService notificationService;

    @InjectMocks
    private OrderService orderService;

    private User sampleUser;
    private Cart sampleCart;
    private ProductVariant sampleVariant;

    @BeforeEach
    void setUp() {
        sampleUser = User.builder().email("buyer@example.com").build();
        sampleUser.setId(1L);

        Product sampleProduct = Product.builder().name("MacBook Pro").slug("macbook-pro").build();
        sampleProduct.setId(10L);

        sampleVariant = ProductVariant.builder()
                .product(sampleProduct)
                .sku("MBP-M3")
                .name("16GB RAM")
                .price(new BigDecimal("35000000"))
                .stock(10)
                .build();
        sampleVariant.setId(20L);

        sampleCart = Cart.builder()
                .user(sampleUser)
                .items(new ArrayList<>())
                .build();
        sampleCart.setId(100L);

        CartItem item = CartItem.builder()
                .cart(sampleCart)
                .variant(sampleVariant)
                .quantity(2)
                .build();
        item.setId(500L);
        sampleCart.addItem(item);
    }

    @Test
    void testCheckoutSuccess() {
        CreateOrderFromCartRequest request = CreateOrderFromCartRequest.builder()
                .recipientName("Nguyễn Văn A")
                .phoneNumber("0987654321")
                .shippingAddress("Hà Nội")
                .paymentMethod(PaymentMethod.COD)
                .build();

        when(userRepository.findById(1L)).thenReturn(Optional.of(sampleUser));
        when(cartRepository.findWithDetailsByUserId(1L)).thenReturn(Optional.of(sampleCart));
        when(productVariantRepository.decrementStockIfAvailable(20L, 2)).thenReturn(1);
        when(orderRepository.save(any(Order.class))).thenAnswer(inv -> {
            Order o = inv.getArgument(0);
            o.setId(1001L);
            return o;
        });

        OrderResponse response = orderService.createOrderFromCart(1L, request);

        assertNotNull(response);
        assertEquals(1001L, response.getId());
        assertEquals("Nguyễn Văn A", response.getRecipientName());
        assertEquals(new BigDecimal("70000000"), response.getFinalAmount());
        assertEquals("PENDING", response.getOrderStatus());
        assertEquals(1, response.getItems().size());

        // Kiểm tra tồn kho được trừ nguyên tử qua repository
        verify(productVariantRepository, times(1)).decrementStockIfAvailable(20L, 2);
        verify(productVariantRepository, never()).save(any());

        // Giỏ hàng phải được xóa trắng sau khi checkout
        assertTrue(sampleCart.getItems().isEmpty());
    }

    @Test
    void testCheckoutEmptyCartThrowsException() {
        sampleCart.getItems().clear();

        CreateOrderFromCartRequest request = CreateOrderFromCartRequest.builder()
                .recipientName("Nguyễn Văn A")
                .phoneNumber("0987654321")
                .shippingAddress("Hà Nội")
                .build();

        when(userRepository.findById(1L)).thenReturn(Optional.of(sampleUser));
        when(cartRepository.findWithDetailsByUserId(1L)).thenReturn(Optional.of(sampleCart));

        AppException ex = assertThrows(AppException.class, () -> orderService.createOrderFromCart(1L, request));
        assertEquals(ErrorCode.INVALID_REQUEST, ex.getErrorCode());
    }

    @Test
    void testCheckoutOutOfStockWhenConcurrentDecrementFails() {
        CreateOrderFromCartRequest request = CreateOrderFromCartRequest.builder()
                .recipientName("Nguyễn Văn A")
                .phoneNumber("0987654321")
                .shippingAddress("Hà Nội")
                .paymentMethod(PaymentMethod.COD)
                .build();

        when(userRepository.findById(1L)).thenReturn(Optional.of(sampleUser));
        when(cartRepository.findWithDetailsByUserId(1L)).thenReturn(Optional.of(sampleCart));
        when(productVariantRepository.decrementStockIfAvailable(20L, 2)).thenReturn(0);

        AppException ex = assertThrows(AppException.class, () -> orderService.createOrderFromCart(1L, request));
        assertEquals(ErrorCode.OUT_OF_STOCK, ex.getErrorCode());
        verify(orderRepository, never()).save(any());
    }

    @Test
    void testCancelOrderRestoresInventory() {
        sampleVariant.setStock(8);

        OrderItem orderItem = OrderItem.builder()
                .variant(sampleVariant)
                .quantity(2)
                .price(new BigDecimal("35000000"))
                .totalPrice(new BigDecimal("70000000"))
                .build();

        Order order = Order.builder()
                .user(sampleUser)
                .orderCode("ORD-123")
                .orderStatus(OrderStatus.PENDING)
                .items(new ArrayList<>(List.of(orderItem)))
                .build();
        order.setId(1001L);
        orderItem.setOrder(order);

        when(orderRepository.findWithDetailsById(1001L)).thenReturn(Optional.of(order));
        when(productVariantRepository.incrementStock(20L, 2)).thenReturn(1);
        when(orderRepository.save(any(Order.class))).thenAnswer(inv -> inv.getArgument(0));

        OrderResponse res = orderService.cancelOrder(1L, 1001L, false);

        assertNotNull(res);
        assertEquals("CANCELLED", res.getOrderStatus());
        // Tồn kho được hoàn lại nguyên tử qua repository
        verify(productVariantRepository, times(1)).incrementStock(20L, 2);
        verify(productVariantRepository, never()).save(any());
    }

    @Test
    void testChangePaymentMethodSuccess() {
        Order order = Order.builder()
                .user(sampleUser)
                .orderCode("ORD-456")
                .orderStatus(OrderStatus.PENDING)
                .paymentMethod(PaymentMethod.VNPAY)
                .paymentStatus(PaymentStatus.FAILED)
                .items(new ArrayList<>())
                .build();
        order.setId(2001L);

        when(orderRepository.findWithDetailsById(2001L)).thenReturn(Optional.of(order));
        when(orderRepository.save(any(Order.class))).thenAnswer(inv -> inv.getArgument(0));

        OrderResponse res = orderService.changePaymentMethod(1L, 2001L, false, PaymentMethod.BANK_TRANSFER);

        assertEquals("BANK_TRANSFER", res.getPaymentMethod());
        assertEquals("PENDING", res.getPaymentStatus());
        assertNotNull(order.getPaymentExpiresAt());

        OrderResponse codRes = orderService.changePaymentMethod(1L, 2001L, false, PaymentMethod.COD);
        assertEquals("COD", codRes.getPaymentMethod());
        assertNull(order.getPaymentExpiresAt());
    }

    @Test
    void testChangePaymentMethodRejectsPaidOrder() {
        Order order = Order.builder()
                .user(sampleUser)
                .orderCode("ORD-789")
                .orderStatus(OrderStatus.PENDING)
                .paymentMethod(PaymentMethod.VNPAY)
                .paymentStatus(PaymentStatus.PAID)
                .items(new ArrayList<>())
                .build();
        order.setId(2002L);

        when(orderRepository.findWithDetailsById(2002L)).thenReturn(Optional.of(order));

        AppException ex = assertThrows(AppException.class,
                () -> orderService.changePaymentMethod(1L, 2002L, false, PaymentMethod.COD));
        assertEquals(ErrorCode.INVALID_REQUEST, ex.getErrorCode());
    }
}
