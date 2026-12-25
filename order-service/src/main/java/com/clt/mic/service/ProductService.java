package com.clt.mic.service;

import com.clt.mic.dto.response.ProductResponse;

import java.util.List;

public interface ProductService {

    List<ProductResponse> getProductsByCategoryName(String categoryName);

    List<ProductResponse> searchProducts(String categoryName, String query, Double priceMin, Double priceMax,
                                         String sortBy, int page, int limit);
}
