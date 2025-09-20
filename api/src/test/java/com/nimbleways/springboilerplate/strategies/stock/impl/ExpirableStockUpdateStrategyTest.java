package com.nimbleways.springboilerplate.strategies.stock.impl;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.anyInt;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

import java.time.LocalDate;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.nimbleways.springboilerplate.entities.Product;
import com.nimbleways.springboilerplate.services.implementations.NotificationService;
import com.nimbleways.springboilerplate.services.product.ProductService;
import com.nimbleways.springboilerplate.utils.Annotations.UnitTest;

@ExtendWith(MockitoExtension.class)
@UnitTest
public class ExpirableStockUpdateStrategyTest {

    @Mock
    private ProductService productService;

    @Mock
    private NotificationService notificationService;

    private ExpirableStockUpdateStrategy strategy;

    @BeforeEach
    void setUp() {
        strategy = new ExpirableStockUpdateStrategy(productService, notificationService);
    }

    @Test
    void shouldReturnTrueWhenProductHasStockAndNotExpired() {
        // GIVEN
        Product product = createProduct("Test Product", 5, LocalDate.now().plusDays(1));

        // WHEN
        boolean result = strategy.isAvailable(product);

        // THEN
        assertTrue(result);
    }

    @Test
    void shouldReturnFalseWhenProductHasNoStockAndExpired() {
        // GIVEN
        Product product = createProduct("Test Product", 0, LocalDate.now().minusDays(1));

        // WHEN
        boolean result = strategy.isAvailable(product);

        // THEN
        assertFalse(result);
    }

    @Test
    void shouldReduceStockWhenProductIsAvailableInPerformOutOfStockAction() {
        // GIVEN
        Product product = createProduct("Test Product", 5, LocalDate.now().plusDays(1));

        // WHEN
        strategy.performOutOfStockAction(product);

        // THEN
        verify(productService, times(1)).reduceStock(product, 1);
        verify(notificationService, never()).sendExpirationNotification(any(), any());
        verify(productService, never()).setOutOfStock(any());
    }

    @Test
    void shouldSendNotificationAndSetOutOfStockWhenProductHasNoStock() {
        // GIVEN
        Product product = createProduct("Test Product", 0, LocalDate.now().plusDays(1));

        // WHEN
        strategy.performOutOfStockAction(product);

        // THEN
        verify(productService, never()).reduceStock(any(), anyInt());
        verify(notificationService, times(1)).sendExpirationNotification(eq("Test Product"), eq(product.getExpiryDate()));
        verify(productService, times(1)).setOutOfStock(product);
    }

    @Test
    void shouldSendNotificationAndSetOutOfStockWhenProductHasExpired() {
        // GIVEN
        Product product = createProduct("Test Product", 5, LocalDate.now().minusDays(1));

        // WHEN
        strategy.performOutOfStockAction(product);

        // THEN
        verify(productService, never()).reduceStock(any(), anyInt());
        verify(notificationService, times(1)).sendExpirationNotification(eq("Test Product"), eq(product.getExpiryDate()));
        verify(productService, times(1)).setOutOfStock(product);
    }

    @Test
    void shouldSendNotificationAndSetOutOfStockWhenProductHasNoStockAndExpired() {
        // GIVEN
        Product product = createProduct("Test Product", 0, LocalDate.now().minusDays(1));

        // WHEN
        strategy.performOutOfStockAction(product);

        // THEN
        verify(productService, never()).reduceStock(any(), anyInt());
        verify(notificationService, times(1)).sendExpirationNotification(eq("Test Product"), eq(product.getExpiryDate()));
        verify(productService, times(1)).setOutOfStock(product);
    }

    @Test
    void shouldCallHandleExpiredProductWhenPerformOutOfStockActionCalled() {
        // GIVEN
        Product product = createProduct("Test Product", 0, LocalDate.now().plusDays(1));

        // WHEN
        strategy.performOutOfStockAction(product);

        // THEN
        verify(notificationService, times(1)).sendExpirationNotification(any(), any());
        verify(productService, times(1)).setOutOfStock(any());
    }

    @Test
    void shouldProcessProductCorrectlyWhenAvailable() {
        // GIVEN
        Product product = createProduct("Test Product", 5, LocalDate.now().plusDays(1));

        // WHEN
        strategy.processProduct(product);

        // THEN
        verify(productService, times(1)).updateStock(product);
        verify(productService, never()).reduceStock(any(), anyInt());
        verify(notificationService, never()).sendExpirationNotification(any(), any());
        verify(productService, never()).setOutOfStock(any());
    }

    private Product createProduct(String name, int available, LocalDate expiryDate) {
        Product product = new Product();
        product.setName(name);
        product.setAvailable(available);
        product.setExpiryDate(expiryDate);
        product.setType("EXPIRABLE");
        return product;
    }
}