package com.clt.mic.mapper;

import com.clt.mic.dto.response.ProductCategoryResponse;
import com.clt.mic.entity.ProductCategory;
import org.springframework.stereotype.Component;

@Component
public class ProductCategoryMapper {

    public ProductCategoryResponse toResponse(ProductCategory c) {
        return ProductCategoryResponse.builder().id(c.getId()).name(c.getName()).build();
    }
}
