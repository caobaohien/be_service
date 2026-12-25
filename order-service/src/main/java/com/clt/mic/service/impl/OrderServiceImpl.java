package com.clt.mic.service.impl;

import com.clt.mic.dto.request.OrderItemRequest;
import com.clt.mic.dto.request.OrderRequest;
import com.clt.mic.dto.response.OrderResponse;
import com.clt.mic.dto.response.OrderWithCustomerResponse;
import com.clt.mic.entity.Customer;
import com.clt.mic.entity.Order;
import com.clt.mic.entity.OrderDetail;
import com.clt.mic.entity.Product;
import com.clt.mic.exception.BadRequestException;
import com.clt.mic.exception.ResourceNotFoundException;
import com.clt.mic.mapper.OrderMapper;
import com.clt.mic.repository.CustomerRepository;
import com.clt.mic.repository.OrderRepository;
import com.clt.mic.repository.ProductRepository;
import com.clt.mic.service.OrderService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@Validated
@RequiredArgsConstructor
public class OrderServiceImpl implements OrderService {

    private final OrderRepository orderRepository;
    private final CustomerRepository customerRepository;
    private final ProductRepository productRepository;
    private final OrderMapper orderMapper;

    @Override
    @Transactional(readOnly = true)
    public List<OrderWithCustomerResponse> getAllOrdersWithCustomer(int page, int limit) {
        if (page < 1) {
            throw new BadRequestException("page must be >= 1");
        }
        if (limit < 1) {
            throw new BadRequestException("limit must be >= 1");
        }
        Pageable pageable = PageRequest.of(page - 1, limit, Sort.by("id").ascending());
        return orderMapper.toWithCustomerResponses(orderRepository.findAllBy(pageable).getContent());
    }

    @Override
    @Transactional
    public OrderResponse createOrder(OrderRequest request) {
        Customer customer = customerRepository.findById(request.getCustomerId())
                .orElseThrow(() -> new ResourceNotFoundException("Customer not found: " + request.getCustomerId()));

        Order order = Order.builder().customer(customer).build();
        Set<String> seen = new HashSet<>();
        for (OrderItemRequest item : request.getItems()) {
            if (!seen.add(item.getId())) {
                throw new BadRequestException("Duplicate product in order: " + item.getId());
            }
        }

        // Load all products with a single query (avoid one SELECT per item)
        Map<String, Product> productMap = productRepository.findAllById(seen).stream()
                .collect(Collectors.toMap(Product::getId, Function.identity()));

        BigDecimal total = BigDecimal.ZERO;
        for (OrderItemRequest item : request.getItems()) {
            Product product = productMap.get(item.getId());
            if (product == null) {
                throw new ResourceNotFoundException("Product not found: " + item.getId());
            }

            double price = product.getPrice() == null ? 0d : product.getPrice();
            double discount = item.getDiscount() == null ? 0d : Double.parseDouble(item.getDiscount().toString());
            BigDecimal amount = BigDecimal.valueOf((price - price * discount) * item.getQuantity())
                    .setScale(4, RoundingMode.HALF_UP);

            order.addDetail(OrderDetail.builder()
                    .product(product)
                    .quantity(item.getQuantity())
                    .price(price)
                    .discount(discount)
                    .amount(amount)
                    .build());
            total = total.add(amount);
        }
        order.setTotalAmount(total);

        Order saved = orderRepository.save(order);
        return orderMapper.toResponse(saved);
    }

    /** order_detail rows are removed by cascade (CascadeType.ALL + orphanRemoval on Order.details). */
    @Override
    @Transactional
    public void deleteOrder(int orderId) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found: " + orderId));
        orderRepository.delete(order);
    }
}
