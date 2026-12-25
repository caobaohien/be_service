package com.clt.mic.mapper;

import com.clt.mic.dto.response.OrderResponse;
import com.clt.mic.dto.response.OrderWithCustomerResponse;
import com.clt.mic.dto.response.ProductResponse;
import com.clt.mic.entity.Order;
import com.clt.mic.entity.OrderDetail;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@RequiredArgsConstructor
public class OrderMapper {

    private final CustomerMapper customerMapper;

    public OrderResponse toResponse(Order order) {
        List<ProductResponse> items = order.getDetails().stream().map(this::toItem).toList();
        return OrderResponse.builder()
                .orderId(order.getId())
                .customerId(order.getCustomer().getId())
                .createdAt(order.getOrderDate())
                .totalAmount(order.getTotalAmount())
                .items(items)
                .build();
    }

    public OrderWithCustomerResponse toWithCustomerResponse(Order order) {
        return OrderWithCustomerResponse.builder()
                .orderId(order.getId())
                .createdAt(order.getOrderDate())
                .totalAmount(order.getTotalAmount())
                .customer(customerMapper.toResponse(order.getCustomer()))
                .build();
    }

    public List<OrderWithCustomerResponse> toWithCustomerResponses(List<Order> orders) {
        return orders.stream().map(this::toWithCustomerResponse).toList();
    }

    private ProductResponse toItem(OrderDetail d) {
        return ProductResponse.builder()
                .id(d.getProduct().getId())
                .name(d.getProduct().getName())
                .size(d.getProduct().getSize())
                .color(d.getProduct().getColor())
                .price(d.getPrice())
                .quantity(d.getQuantity())
                .discount(d.getDiscount() == null ? 0f : d.getDiscount().floatValue())
                .build();
    }
}
