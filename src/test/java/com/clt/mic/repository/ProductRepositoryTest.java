package com.clt.mic.repository;

import com.clt.mic.entity.Product;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
class ProductRepositoryTest {

    @Autowired
    private ProductRepository productRepository;

    @Test
    void findByCategoryName_returnsProducts() {
        List<Product> products = productRepository.findByCategory_NameOrderByIdAsc("Giày Thể Thao");
        assertThat(products).isNotEmpty();
        assertThat(products.get(0).getId()).isEqualTo("P001");
    }
}
