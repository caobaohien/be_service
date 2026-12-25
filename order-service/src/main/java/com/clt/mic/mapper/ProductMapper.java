package com.clt.mic.mapper;

import com.clt.mic.dto.response.ProductResponse;
import com.clt.mic.entity.Product;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class ProductMapper {

    public ProductResponse toResponse(Product p) {
        return ProductResponse.builder()
                .id(p.getId())
                .name(p.getName())
                .size(p.getSize())
                .color(p.getColor())
                .price(p.getPrice())
                .build();
    }

    public List<ProductResponse> toResponses(List<Product> products) {
        return products.stream().map(this::toResponse).toList();
    }
}
