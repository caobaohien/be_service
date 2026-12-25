package com.clt.mic.service.impl;

import com.clt.mic.dto.response.ProductCategoryResponse;
import com.clt.mic.mapper.ProductCategoryMapper;
import com.clt.mic.repository.ProductCategoryRepository;
import com.clt.mic.service.ProductCategoryService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ProductCategoryServiceImpl implements ProductCategoryService {

    private final ProductCategoryRepository repository;
    private final ProductCategoryMapper mapper;

    @Override
    public List<ProductCategoryResponse> getAllCategories() {
        return repository.findAll().stream().map(mapper::toResponse).toList();
    }
}
