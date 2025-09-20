package com.nimbleways.springboilerplate.strategies.stock.impl;

import com.nimbleways.springboilerplate.entities.Product;
import com.nimbleways.springboilerplate.services.implementations.NotificationService;
import com.nimbleways.springboilerplate.services.product.ProductService;
import com.nimbleways.springboilerplate.utils.Annotations.UnitTest;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@UnitTest
public class SeasonalStockUpdateStrategyTest {

    @Mock
    private ProductService productService;

    @Mock
    private NotificationService notificationService;

    private SeasonalStockUpdateStrategy strategy;

    @BeforeEach
    void setUp() {
        strategy = new SeasonalStockUpdateStrategy(productService, notificationService);
    }

    @Test
    void shouldReturnTrueWhenProductIsWithinSeasonAndHasStock() {
        // GIVEN
        Product product = createSeasonalProduct("Seasonal Product", 5, 10,
                LocalDate.now().minusDays(1), LocalDate.now().plusDays(30));

        // WHEN
        boolean result = strategy.isAvailable(product);

        // THEN
        assertTrue(result);
    }

    @Test
    void shouldReturnFalseWhenProductIsWithinSeasonButHasNoStock() {
        // GIVEN
        Product product = createSeasonalProduct("Seasonal Product", 0, 10,
                LocalDate.now().minusDays(1), LocalDate.now().plusDays(30));

        // WHEN
        boolean result = strategy.isAvailable(product);

        // THEN
        assertFalse(result);
    }

    @Test
    void shouldReturnFalseWhenProductHasStockButNotWithinSeason() {
        // GIVEN
        Product product = createSeasonalProduct("Seasonal Product", 5, 10,
                LocalDate.now().plusDays(1), LocalDate.now().plusDays(30));

        // WHEN
        boolean result = strategy.isAvailable(product);

        // THEN
        assertFalse(result);
    }

    private Product createSeasonalProduct(String name, int available, int leadTime,
                                        LocalDate seasonStart, LocalDate seasonEnd) {
        Product product = new Product();
        product.setName(name);
        product.setAvailable(available);
        product.setLeadTime(leadTime);
        product.setType("SEASONAL");
        product.setSeasonStartDate(seasonStart);
        product.setSeasonEndDate(seasonEnd);
        product.setExpiryDate(LocalDate.now().plusDays(60));
        return product;
    }
}