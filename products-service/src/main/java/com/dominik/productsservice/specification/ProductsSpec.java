package com.dominik.productsservice.specification;


import com.dominik.productsservice.model.entity.Product;
import org.springframework.data.jpa.domain.PredicateSpecification;

import java.math.BigDecimal;

public class ProductsSpec {

    static PredicateSpecification<Product> minPrice(BigDecimal value){
        return (from, builder) ->
                builder.greaterThanOrEqualTo(from.get("price"), value);
    }

    static PredicateSpecification<Product> maxPrice(BigDecimal value){
        return (from, builder) ->
                builder.lessThanOrEqualTo(from.get("price"), value);
    }

    static PredicateSpecification<Product> withName(String name){
        return (from, builder) ->
                builder.equal(builder.lower(from.get("name")), name.toLowerCase());
    }
}
