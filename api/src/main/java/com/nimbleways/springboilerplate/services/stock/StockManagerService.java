package com.nimbleways.springboilerplate.services.stock;

import java.util.Map;
import java.util.Set;

import org.springframework.stereotype.Service;

import com.nimbleways.springboilerplate.entities.Product;
import com.nimbleways.springboilerplate.strategies.stock.StockUpdateStrategy;

@Service
public class StockManagerService {

    private final Map<String, StockUpdateStrategy> stockUpdateStrategies;

    public StockManagerService(Map<String, StockUpdateStrategy> stockUpdateStrategies) {
        this.stockUpdateStrategies = stockUpdateStrategies;
    }

    public void updateProductsStock(Set<Product> products) {
        for (Product p : products) {
            StockUpdateStrategy stockUpdateStrategy = stockUpdateStrategies.get(p.getType());
            stockUpdateStrategy.processProduct(p);
        }
    }
}
