package com.clt.mic.mapper;

import com.clt.mic.dto.response.CustomerResponse;
import com.clt.mic.entity.Customer;
import org.springframework.stereotype.Component;

@Component
public class CustomerMapper {

    public CustomerResponse toResponse(Customer c) {
        return CustomerResponse.builder()
                .id(c.getId())
                .name(c.getName())
                .email(c.getEmail())
                .phone(c.getPhone())
                .province(c.getProvince())
                .district(c.getDistrict())
                .commune(c.getCommune())
                .address(c.getAddress())
                .houseType(c.getHouseType())
                .build();
    }
}
