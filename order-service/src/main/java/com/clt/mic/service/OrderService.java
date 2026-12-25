package com.clt.mic.service;

import com.clt.mic.dto.request.OrderRequest;
import com.clt.mic.dto.response.OrderResponse;
import com.clt.mic.dto.response.OrderWithCustomerResponse;
import jakarta.validation.Valid;

import java.util.List;

public interface OrderService {
    List<OrderWithCustomerResponse> getAllOrdersWithCustomer(int page, int limit);

    OrderResponse createOrder(@Valid OrderRequest request);

    void deleteOrder(int orderId);
}
