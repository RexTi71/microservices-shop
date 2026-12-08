package com.dominik.productsservice.specification;


import com.dominik.productsservice.model.entity.Product;
import org.springframework.data.jpa.domain.PredicateSpecification;

import java.math.BigDecimal;

public class ProductsSpec {

    public static PredicateSpecification<Product> minPrice(BigDecimal value){
        if(value == null){
            return PredicateSpecification.unrestricted();
        }

        return (from, builder) ->
                builder.greaterThanOrEqualTo(from.get("price"), value);
    }

    public static PredicateSpecification<Product> maxPrice(BigDecimal value){
        if(value == null){
            return PredicateSpecification.unrestricted();
        }

        return (from, builder) ->
                builder.lessThanOrEqualTo(from.get("price"), value);
    }

    public static PredicateSpecification<Product> withName(String name){
        if(name == null || name.isBlank()){
            return PredicateSpecification.unrestricted();
        }

        return (from, builder) ->
                builder.like(builder.lower(from.get("name")),"%" + name.toLowerCase() + "%");
    }

}
