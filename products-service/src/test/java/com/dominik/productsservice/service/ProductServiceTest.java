package com.dominik.productsservice.service;

import com.dominik.productsservice.exception.ProductStockException;
import com.dominik.productsservice.model.dto.ProductQuantityRequest;
import com.dominik.productsservice.model.entity.Product;
import com.dominik.productsservice.repository.ProductRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jpa.test.autoconfigure.TestEntityManager;
import org.springframework.context.annotation.Import;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
@Import(ProductService.class)
class ProductServiceTest {
    @Autowired
    private ProductRepository repository;

    @Autowired
    private ProductService service;

    @Autowired
    private TestEntityManager em;

    private UUID productId;
    @BeforeEach
    public void setUp(){
        Product product = new Product();
        product.setName("Water");
        product.setPrice(BigDecimal.valueOf(25));
        product.setQuantity(4);

        productId = repository.save(product).getProductId();

        em.flush();
        em.clear();
    }

    @Test
    void reserveProducts_whenValidRequest_updatesProductQuantity() {

        List<ProductQuantityRequest> requests = List.of(new ProductQuantityRequest(productId, 2));

        service.reserveProducts(requests);

        assertEquals(2, repository.findById(productId).orElseThrow(RuntimeException::new)
                .getQuantity());
    }

    @Test
    void reserveProducts_whenQuantityHigherThanStock_throwsProductStockException(){

        List<ProductQuantityRequest> requests = List.of(new ProductQuantityRequest(productId, 5));


        assertThrows(ProductStockException.class,
                     () -> service.reserveProducts(requests),
                        "Does not throw exception");
    }
}