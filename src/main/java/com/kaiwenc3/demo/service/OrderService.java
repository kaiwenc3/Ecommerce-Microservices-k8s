package com.kaiwenc3.demo.service;

import com.kaiwenc3.demo.dto.OrderResponse;
import com.kaiwenc3.demo.entity.*;
import com.kaiwenc3.demo.repository.OrderRepository;
import com.kaiwenc3.demo.repository.UserRepository;
import com.kaiwenc3.demo.dto.OrderItemDTO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class OrderService {
    private final CartService cartService;
    private final UserRepository userRepository;
    private final OrderRepository orderRepository;

    public Optional<OrderResponse> createOrder(String userId) {
        // validate for cart items
        List<CartItem> cartItems = cartService.getAllCartItems(userId);
        if (cartItems.isEmpty()) {
            return Optional.empty();
        }
        // validate for user
        Optional<User> userOptional = userRepository.findById(Long.valueOf(userId));
        if (userOptional.isEmpty()) {
            return Optional.empty();
        }
        User user = userOptional.get();

        // calculate total price
        BigDecimal totalPrice = cartItems.stream()
                .map(CartItem::getPrice)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        // create order
        Order order = new Order();
        order.setUser(user);
        order.setStatus(OrderStatus.CONFIREMED);
        order.setTotalAmount(totalPrice);
        List<OrderItem> orderItems = cartItems.stream()
                .map(Item -> new OrderItem(
                        null,
                        Item.getProduct(),
                        Item.getQuantity(),
                        Item.getPrice(),
                        order
                )).toList();

        order.setOrderItems(orderItems);
        Order savedOrder = orderRepository.save(order);

        // clear the cart
        cartService.clearCart(userId);

        // map order to response and return
        return Optional.of(mapOrderToResponse(savedOrder));
    }
    private OrderResponse mapOrderToResponse(Order order) {
        OrderResponse orderResponse = new OrderResponse();
        orderResponse.setId(order.getId());
        orderResponse.setTotalAmount(order.getTotalAmount());
        orderResponse.setOrderStatus(order.getStatus());
        orderResponse.setCreateAt(order.getCreatedAt());

        List<OrderItemDTO> orderItemDTOs = order.getOrderItems().stream().map(orderItem -> {
            OrderItemDTO dto = new OrderItemDTO();
            dto.setId(orderItem.getId());
            dto.setProductId(orderItem.getProduct().getId());
            dto.setQuantity(orderItem.getQuantity());
            dto.setPrice(orderItem.getPrice());
            dto.setSubtotal(orderItem.getPrice().multiply(BigDecimal.valueOf(orderItem.getQuantity())));
            return dto;
        }).toList();

        orderResponse.setOrderItems(orderItemDTOs);
        return orderResponse;
    }
}
