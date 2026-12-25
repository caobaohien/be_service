package com.clt.mic.repository;

import com.clt.mic.entity.Order;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

public interface OrderRepository extends JpaRepository<Order, Integer> {

    @EntityGraph(attributePaths = "customer")
    Page<Order> findAllBy(Pageable pageable);
}
