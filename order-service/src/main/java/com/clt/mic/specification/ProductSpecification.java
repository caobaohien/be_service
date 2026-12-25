package com.clt.mic.specification;

import com.clt.mic.entity.Product;
import org.springframework.data.jpa.domain.Specification;

public final class ProductSpecification {

    private ProductSpecification() {
    }

    public static Specification<Product> hasCategoryName(String categoryName) {
        return (root, query, cb) -> (categoryName == null || categoryName.isBlank())
                ? cb.conjunction()
                : cb.equal(root.get("category").get("name"), categoryName);
    }

    public static Specification<Product> nameContains(String keyword) {
        return (root, query, cb) -> (keyword == null || keyword.isBlank())
                ? cb.conjunction()
                : cb.like(cb.lower(root.get("name")), "%" + keyword.toLowerCase() + "%");
    }

    public static Specification<Product> priceGreaterOrEqual(Double min) {
        return (root, query, cb) -> min == null
                ? cb.conjunction()
                : cb.greaterThanOrEqualTo(root.<Double>get("price"), min);
    }

    public static Specification<Product> priceLessOrEqual(Double max) {
        return (root, query, cb) -> max == null
                ? cb.conjunction()
                : cb.lessThanOrEqualTo(root.<Double>get("price"), max);
    }
}
