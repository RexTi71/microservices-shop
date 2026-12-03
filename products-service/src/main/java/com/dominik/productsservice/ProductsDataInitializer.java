package com.dominik.productsservice;

import com.dominik.productsservice.model.entity.Product;
import com.dominik.productsservice.repository.ProductRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.List;

@Component
public class ProductsDataInitializer implements CommandLineRunner {

    private final ProductRepository repository;
    public ProductsDataInitializer(ProductRepository repository){
        this.repository = repository;
    }
    @Override
    public void run(String... args) throws Exception {
        if (repository.count() > 0) {
            return;
        }

        List<Product> products = List.of(
                product("Laptop Lenovo ThinkPad E14", "3499.00", 2),
                product("Laptop Apple MacBook Air 13", "5299.00", 1),
                product("Smartfon Samsung Galaxy S24", "3299.00", 3),
                product("Smartfon Apple iPhone 15", "3899.00",1),
                product("Słuchawki Sony WH-1000XM5", "1399.00", 5),
                product("Słuchawki bezprzewodowe JBL Tune 520BT", "199.99", 2),
                product("Monitor Dell 27\" 4K", "1599.00", 6),
                product("Monitor LG UltraGear 27\" 144Hz", "999.00", 7),
                product("Klawiatura mechaniczna Keychron K2", "429.00", 25),
                product("Mysz Logitech MX Master 3S", "449.00", 10),
                product("Mysz bezprzewodowa Logitech M185", "59.90", 2),
                product("Kamera internetowa Logitech C920", "299.00", 1),
                product("Dysk SSD Samsung 970 EVO 1TB", "379.00",56),
                product("Pendrive SanDisk 128GB", "39.99", 120),
                product("Powerbank Xiaomi 20000 mAh", "129.00", 150),
                product("Ładowarka USB-C 65W Anker", "149.00", 200),
                product("Kabel USB-C - USB-C 2m", "29.99",15),
                product("Głośnik Bluetooth JBL Flip 6", "549.00", 32),
                product("Smartwatch Garmin Forerunner 255", "1299.00", 12),
                product("Tablet Apple iPad 10. generacji", "1999.00", 16),
                product("Konsola Sony PlayStation 5", "2299.00", 23),
                product("Kontroler Xbox Wireless", "299.00", 10),
                product("Router TP-Link Archer AX55", "349.00", 52),
                product("Drukarka HP LaserJet M110w", "449.00", 102),
                product("Krzesło biurowe ergonomiczne", "899.00", 20)
        );

        repository.saveAll(products);
    }

    private Product product(String name, String price, Integer quantity) {
        Product product = new Product();
        product.setName(name);
        product.setPrice(new BigDecimal(price));
        product.setQuantity(quantity);
        return product;
    }
}
