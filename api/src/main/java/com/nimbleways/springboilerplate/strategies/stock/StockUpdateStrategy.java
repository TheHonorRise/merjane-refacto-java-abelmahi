package com.nimbleways.springboilerplate.strategies.stock;

import com.nimbleways.springboilerplate.entities.Product;
import com.nimbleways.springboilerplate.services.implementations.NotificationService;
import com.nimbleways.springboilerplate.services.product.ProductService;

public abstract class StockUpdateStrategy {

    private final ProductService productService;
    private final NotificationService notificationService;


    protected StockUpdateStrategy(ProductService productService,
                                  NotificationService notificationService
    ) {
        this.productService = productService;
        this.notificationService = notificationService;
    }

    public void processProduct(Product product) {
        if (updateStockIfAvailable(product)) {
            return;
        }
        performOutOfStockAction(product);
    }

    public boolean updateStockIfAvailable(Product product) {
        if (isAvailable(product)) {
            productService.updateStock(product);
            return true;
        }
        return false;
    }

    public void notifyDelay(int leadTime, Product product) {
        productService.setLeadTime(product, leadTime);
        notificationService.sendDelayNotification(leadTime, product.getName());
    }

    protected abstract boolean isAvailable(Product product);

    protected abstract void performOutOfStockAction(Product product);

    protected ProductService getProductService() {
        return productService;
    }

    public NotificationService getNotificationService() {
        return notificationService;
    }
}
