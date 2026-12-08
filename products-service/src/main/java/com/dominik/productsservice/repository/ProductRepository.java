package com.dominik.productsservice.repository;

import com.dominik.productsservice.model.entity.Product;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.UUID;

public interface ProductRepository extends JpaRepository<Product, UUID>, JpaSpecificationExecutor<Product> {
    @Modifying
    @Query("""
        UPDATE Product p set p.quantity = p.quantity - :qty
        where p.productId = :productId
        and p.quantity >= :qty
""")
    int reserveProducts(@Param("productId") UUID productId,
                         @Param("qty") Integer quantity);
    @Modifying
    @Query("""
        UPDATE Product p set p.quantity = p.quantity + :qty
        where p.productId = :productId
""")
    int releaseProducts(@Param("productId") UUID productId,
                        @Param("qty") Integer quantity);
}
