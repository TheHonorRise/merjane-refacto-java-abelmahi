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
public class NormalStockUpdateStrategyTest {

    @Mock
    private ProductService productService;

    @Mock
    private NotificationService notificationService;

    private NormalStockUpdateStrategy strategy;

    @BeforeEach
    void setUp() {
        strategy = new NormalStockUpdateStrategy(productService, notificationService);
    }

    @Test
    void shouldReturnTrueWhenProductHasStock() {
        // GIVEN
        Product product = createProduct("Test Product", 5, 0);

        // WHEN
        boolean result = strategy.isAvailable(product);

        // THEN
        assertTrue(result);
    }

    @Test
    void shouldReturnFalseWhenProductHasNoStock() {
        // GIVEN
        Product product = createProduct("Test Product", 0, 0);

        // WHEN
        boolean result = strategy.isAvailable(product);

        // THEN
        assertFalse(result);
    }

    @Test
    void shouldReturnTrueWhenProductHasStockWithPositiveLeadTime() {
        // GIVEN
        Product product = createProduct("Test Product", 10, 15);

        // WHEN
        boolean result = strategy.isAvailable(product);

        // THEN
        assertTrue(result);
    }

    @Test
    void shouldNotifyDelayWhenPerformOutOfStockActionCalledWithPositiveLeadTime() {
        // GIVEN
        Product product = createProduct("Test Product", 0, 15);

        // WHEN
        strategy.performOutOfStockAction(product);

        // THEN
        verify(productService, times(1)).setLeadTime(product, 15);
        verify(notificationService, times(1)).sendDelayNotification(15, "Test Product");
    }

    @Test
    void shouldNotNotifyDelayWhenPerformOutOfStockActionCalledWithZeroLeadTime() {
        // GIVEN
        Product product = createProduct("Test Product", 0, 0);

        // WHEN
        strategy.performOutOfStockAction(product);

        // THEN
        verify(productService, never()).setLeadTime(any(), anyInt());
        verify(notificationService, never()).sendDelayNotification(anyInt(), any());
    }

    @Test
    void shouldProcessProductCorrectlyWhenNotAvailableWithPositiveLeadTime() {
        // GIVEN
        Product product = createProduct("Test Product", 0, 10);

        // WHEN
        strategy.processProduct(product);

        // THEN
        verify(productService, never()).updateStock(any());
        verify(productService, times(1)).setLeadTime(product, 10);
        verify(notificationService, times(1)).sendDelayNotification(10, "Test Product");
    }


    private Product createProduct(String name, int available, int leadTime) {
        Product product = new Product();
        product.setName(name);
        product.setAvailable(available);
        product.setLeadTime(leadTime);
        product.setType("NORMAL");
        product.setExpiryDate(LocalDate.now().plusDays(30));
        return product;
    }
}