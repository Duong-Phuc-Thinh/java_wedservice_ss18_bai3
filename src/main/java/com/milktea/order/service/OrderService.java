package com.milktea.order.service;

import com.milktea.order.dto.CreateOrderRequest;
import com.milktea.order.dto.OrderResponse;
import com.milktea.order.dto.OrderStatusRequest;
import com.milktea.order.entity.Order;
import com.milktea.order.entity.OrderItem;
import com.milktea.order.entity.Product;
import com.milktea.order.entity.User;
import com.milktea.order.repository.OrderRepository;
import com.milktea.order.repository.ProductRepository;
import com.milktea.order.repository.UserRepository;
import jakarta.persistence.EntityNotFoundException;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class OrderService {

    private static final Set<String> ALLOWED_STATUSES = Set.of(
            "PENDING",
            "PREPARING",
            "COMPLETED",
            "CANCELED"
    );

    private final OrderRepository orderRepository;
    private final ProductRepository productRepository;
    private final UserRepository userRepository;

    @Transactional
    public OrderResponse createOrder(CreateOrderRequest request, String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new EntityNotFoundException("User not found"));

        Order order = Order.builder()
                .user(user)
                .createdDate(LocalDateTime.now())
                .status("PENDING")
                .totalMoney(BigDecimal.ZERO)
                .build();

        BigDecimal totalMoney = BigDecimal.ZERO;
        for (var itemRequest : request.items()) {
            Product product = productRepository.findById(itemRequest.productId())
                    .orElseThrow(() -> new EntityNotFoundException("Product not found: " + itemRequest.productId()));
            BigDecimal priceBuy = product.getPrice();
            OrderItem item = OrderItem.builder()
                    .product(product)
                    .quantity(itemRequest.quantity())
                    .priceBuy(priceBuy)
                    .build();
            order.addItem(item);
            totalMoney = totalMoney.add(priceBuy.multiply(BigDecimal.valueOf(itemRequest.quantity())));
        }

        order.setTotalMoney(totalMoney);
        return OrderResponse.from(orderRepository.save(order));
    }

    @Transactional(readOnly = true)
    public List<OrderResponse> findMyOrders(String email) {
        return orderRepository.findByUserEmailOrderByCreatedDateDesc(email)
                .stream()
                .map(OrderResponse::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<OrderResponse> findAllOrders() {
        return orderRepository.findAllByOrderByCreatedDateDesc()
                .stream()
                .map(OrderResponse::from)
                .toList();
    }

    @Transactional
    public OrderResponse updateStatus(Long id, OrderStatusRequest request) {
        String status = normalizeStatus(request.status());
        Order order = orderRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Order not found"));
        order.setStatus(status);
        return OrderResponse.from(order);
    }

    private String normalizeStatus(String status) {
        String normalized = status.trim().toUpperCase();
        if (!ALLOWED_STATUSES.contains(normalized)) {
            throw new IllegalArgumentException("Status must be PENDING, PREPARING, COMPLETED, or CANCELED");
        }
        return normalized;
    }
}
