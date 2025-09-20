package com.nimbleways.springboilerplate.strategies.stock.impl;

import org.springframework.stereotype.Component;

import com.nimbleways.springboilerplate.entities.Product;
import com.nimbleways.springboilerplate.services.implementations.NotificationService;
import com.nimbleways.springboilerplate.services.product.ProductService;
import com.nimbleways.springboilerplate.strategies.stock.StockUpdateStrategy;

@Component("NORMAL")
public class NormalStockUpdateStrategy extends StockUpdateStrategy {

    public NormalStockUpdateStrategy(ProductService productService, NotificationService notificationService) {
        super(productService, notificationService);
    }

    @Override
    public boolean isAvailable(Product product) {
        return product.hasStock();
    }

    @Override
    protected void performOutOfStockAction(Product product) {
        int leadTime = product.getLeadTime();
        if (leadTime > 0) {
            notifyDelay(leadTime, product);
        }
    }
}
