package com.clt.mic.repository;

import com.clt.mic.entity.Order;
import org.hibernate.Hibernate;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;

import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
class OrderRepositoryTest {

    @Autowired
    private OrderRepository orderRepository;

    @Test
    void findAllByOrderByIdAsc_fetchesCustomerInSingleQuery() {
        List<Order> orders = orderRepository
                .findAllBy(PageRequest.of(0, 2, Sort.by("id").ascending())).getContent();
        assertThat(orders).isNotEmpty().hasSizeLessThanOrEqualTo(2);
        assertThat(orders).allSatisfy(order -> {
            assertThat(Hibernate.isInitialized(order.getCustomer())).isTrue();
            assertThat(order.getCustomer().getId()).isNotBlank();
        });
    }
}
