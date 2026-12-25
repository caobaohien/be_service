package com.clt.mic.service;

import com.clt.mic.dto.response.ProductCategoryResponse;

import java.util.List;

public interface ProductCategoryService {
    List<ProductCategoryResponse> getAllCategories();
}
