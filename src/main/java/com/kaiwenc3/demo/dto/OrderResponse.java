package com.kaiwenc3.demo.dto;

import com.kaiwenc3.demo.entity.OrderItem;
import com.kaiwenc3.demo.entity.OrderStatus;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Data
public class OrderResponse {
    private Long id;
    private BigDecimal totalAmount;
    private OrderStatus orderStatus;
    private List<OrderItemDTO> orderItems;
    private LocalDateTime createAt;
}
