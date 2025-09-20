package com.nimbleways.springboilerplate.services.product;

import java.time.LocalDate;

import org.springframework.stereotype.Service;

import com.nimbleways.springboilerplate.entities.Product;
import com.nimbleways.springboilerplate.repositories.ProductRepository;
import com.nimbleways.springboilerplate.services.implementations.NotificationService;

@Service
public class ProductService {

    private static final Integer OUT_OF_STOCK = 0;
    private static final Integer DECREMENT_STOCK_VALUE = 1;

    private final ProductRepository productRepository;

    public ProductService(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    public void updateStock(Product product) {
        product.setAvailable(product.getAvailable() - DECREMENT_STOCK_VALUE);
        productRepository.save(product);
    }

    public void setOutOfStock(Product product) {
        product.setAvailable(OUT_OF_STOCK);
        productRepository.save(product);
    }

    public void saveProduct(Product product) {
        productRepository.save(product);
    }

    public void reduceStock(Product product, int quantity) {
        product.setAvailable(product.getAvailable() - quantity);
        productRepository.save(product);
    }

    public void setLeadTime(Product product, int leadTime) {
        product.setLeadTime(leadTime);
        productRepository.save(product);
    }
}