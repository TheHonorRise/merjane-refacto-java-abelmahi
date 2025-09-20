package com.nimbleways.springboilerplate.strategies.stock.impl;

import org.springframework.stereotype.Component;

import com.nimbleways.springboilerplate.entities.Product;
import com.nimbleways.springboilerplate.services.implementations.NotificationService;
import com.nimbleways.springboilerplate.services.product.ProductService;
import com.nimbleways.springboilerplate.strategies.stock.StockUpdateStrategy;

@Component("EXPIRABLE")
public class ExpirableStockUpdateStrategy extends StockUpdateStrategy {

    public ExpirableStockUpdateStrategy(ProductService productService, NotificationService notificationService) {
        super(productService, notificationService);
    }

    @Override
    public boolean isAvailable(Product product) {
        return product.hasStock() && !product.hasExpired();
    }

    @Override
    protected void performOutOfStockAction(Product product) {
        this.handleExpiredProduct(product);
    }

    private void handleExpiredProduct(Product product) {
        if (isAvailable(product)) {
            getProductService().reduceStock(product, 1);
            return;
        }

        getNotificationService().sendExpirationNotification(product.getName(), product.getExpiryDate());
        getProductService().setOutOfStock(product);
    }
}
