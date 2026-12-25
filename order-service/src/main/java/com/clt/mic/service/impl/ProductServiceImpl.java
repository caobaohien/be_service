package com.clt.mic.service.impl;

import com.clt.mic.dto.response.ProductResponse;
import com.clt.mic.entity.Product;
import com.clt.mic.exception.BadRequestException;
import com.clt.mic.mapper.ProductMapper;
import com.clt.mic.repository.ProductRepository;
import com.clt.mic.service.ProductService;
import com.clt.mic.specification.ProductSpecification;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ProductServiceImpl implements ProductService {

    private final ProductRepository productRepository;
    private final ProductMapper mapper;

    @Override
    public List<ProductResponse> getProductsByCategoryName(String categoryName) {
        return mapper.toResponses(productRepository.findByCategory_NameOrderByIdAsc(categoryName));
    }

    @Override
    public List<ProductResponse> searchProducts(String categoryName, String query, Double priceMin, Double priceMax,
                                                String sortBy, int page, int limit) {
        if (page < 1) {
            throw new BadRequestException("page must be >= 1");
        }
        if (limit < 1) {
            throw new BadRequestException("limit must be >= 1");
        }

        Sort sort;
        if ("price_asc".equalsIgnoreCase(sortBy)) {
            sort = Sort.by("price").ascending();
        } else if ("price_desc".equalsIgnoreCase(sortBy)) {
            sort = Sort.by("price").descending();
        } else {
            sort = Sort.by("id");
        }

        Specification<Product> spec = Specification
                .where(ProductSpecification.hasCategoryName(categoryName))
                .and(ProductSpecification.nameContains(query))
                .and(ProductSpecification.priceGreaterOrEqual(priceMin))
                .and(ProductSpecification.priceLessOrEqual(priceMax));

        List<Product> products = productRepository
                .findAll(spec, PageRequest.of(page - 1, limit, sort))
                .getContent();
        return mapper.toResponses(products);
    }
}
