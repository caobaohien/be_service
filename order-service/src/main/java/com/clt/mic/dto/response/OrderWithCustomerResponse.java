package com.clt.mic.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class OrderWithCustomerResponse {
    private Integer orderId;
    private LocalDateTime createdAt;
    private BigDecimal totalAmount;
    private CustomerResponse customer;
}
