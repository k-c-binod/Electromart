package com.electromart.service;

import com.electromart.dto.CheckoutDto;
import com.electromart.entity.*;
import com.electromart.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class OrderService {

    private final OrderRepository orderRepository;
    private final CartService cartService;
    private final UserRepository userRepository;

    @Transactional
    public Order placeOrder(Long userId, CheckoutDto dto) {
        Cart cart = cartService.getOrCreateCart(userId);
        if (cart.getItems().isEmpty()) {
            throw new RuntimeException("Cart is empty");
        }

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        Order order = Order.builder()
                .orderNumber("EM-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase())
                .user(user)
                .totalAmount(cart.getTotal())
                .shippingAddress(dto.getAddress())
                .shippingCity(dto.getCity())
                .shippingPincode(dto.getPincode())
                .shippingPhone(dto.getPhone())
                .paymentMethod(dto.getPaymentMethod())
                .notes(dto.getNotes())
                .status(Order.OrderStatus.PENDING)
                .paymentStatus("COD".equals(dto.getPaymentMethod())
                        ? Order.PaymentStatus.PENDING : Order.PaymentStatus.PAID)
                .build();

        for (CartItem cartItem : cart.getItems()) {
            OrderItem orderItem = OrderItem.builder()
                    .order(order)
                    .product(cartItem.getProduct())
                    .quantity(cartItem.getQuantity())
                    .price(cartItem.getProduct().getEffectivePrice())
                    .build();
            order.getItems().add(orderItem);

            // Reduce stock
            Product p = cartItem.getProduct();
            p.setStock(p.getStock() - cartItem.getQuantity());
        }

        Order saved = orderRepository.save(order);
        cartService.clearCart(userId);
        return saved;
    }

    public List<Order> getUserOrders(Long userId) {
        return orderRepository.findByUserIdOrderByCreatedAtDesc(userId);
    }

    public Order getOrderByIdAndUser(Long orderId, Long userId) {
        return orderRepository.findByIdAndUserId(orderId, userId)
                .orElseThrow(() -> new RuntimeException("Order not found"));
    }

    public Page<Order> getAllOrders(int page, int size) {
        return orderRepository.findAllByOrderByCreatedAtDesc(PageRequest.of(page, size));
    }

    @Transactional
    public Order updateOrderStatus(Long orderId, Order.OrderStatus status) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new RuntimeException("Order not found"));
        order.setStatus(status);
        return orderRepository.save(order);
    }
}
