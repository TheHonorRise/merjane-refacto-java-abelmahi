package com.nimbleways.springboilerplate.strategies.stock.impl;

import java.time.LocalDate;

import org.springframework.stereotype.Component;

import com.nimbleways.springboilerplate.entities.Product;
import com.nimbleways.springboilerplate.services.implementations.NotificationService;
import com.nimbleways.springboilerplate.services.product.ProductService;
import com.nimbleways.springboilerplate.strategies.stock.StockUpdateStrategy;

@Component("SEASONAL")
public class SeasonalStockUpdateStrategy extends StockUpdateStrategy {

    public SeasonalStockUpdateStrategy(ProductService productService, NotificationService notificationService) {
        super(productService, notificationService);
    }

    @Override
    public void performOutOfStockAction(Product product) {
        this.handleSeasonalProduct(product);
    }

    @Override
    public boolean isAvailable(Product product) {
        return product.isWithinCurrentSeason()
            && product.hasStock();
    }

    private void handleSeasonalProduct(Product product) {
        if (LocalDate.now().plusDays(product.getLeadTime()).isAfter(product.getSeasonEndDate())) {
            getNotificationService().sendOutOfStockNotification(product.getName());
            getProductService().setOutOfStock(product);
            return;
        }

        if (product.getSeasonStartDate().isAfter(LocalDate.now())) {
            getNotificationService().sendOutOfStockNotification(product.getName());
            getProductService().saveProduct(product);
            return;
        }

        notifyDelay(product.getLeadTime(), product);
    }
}
