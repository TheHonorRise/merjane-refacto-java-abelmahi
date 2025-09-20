package com.nimbleways.springboilerplate.services.order;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.LocalDate;
import java.util.Optional;
import java.util.Set;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.nimbleways.springboilerplate.entities.Order;
import com.nimbleways.springboilerplate.entities.Product;
import com.nimbleways.springboilerplate.repositories.OrderRepository;
import com.nimbleways.springboilerplate.services.stock.StockManagerService;
import com.nimbleways.springboilerplate.utils.Annotations.UnitTest;

@ExtendWith(MockitoExtension.class)
@UnitTest
public class DefaultOrderServiceTest {

    @Mock
    private OrderRepository orderRepository;

    @Mock
    private StockManagerService stockManagerService;

    private DefaultOrderService orderService;

    @BeforeEach
    void setUp() {
        orderService = new DefaultOrderService(orderRepository, stockManagerService);
    }

    @Test
    void shouldReturnOrderIdWhenOrderExistsAndProcessingSucceeds() {
        // GIVEN
        Long orderId = 1L;
        Order order = createOrder(orderId);
        when(orderRepository.findById(orderId)).thenReturn(Optional.of(order));

        // WHEN
        Long result = orderService.processOrder(orderId);

        // THEN
        assertEquals(orderId, result);
        verify(orderRepository, times(1)).findById(orderId);
        verify(stockManagerService, times(1)).updateProductsStock(order.getItems());
    }

    @Test
    void shouldReturnOrderIdWhenOrderExistsWithEmptyItems() {
        // GIVEN
        Long orderId = 2L;
        Order order = createOrderWithEmptyItems(orderId);
        when(orderRepository.findById(orderId)).thenReturn(Optional.of(order));

        // WHEN
        Long result = orderService.processOrder(orderId);

        // THEN
        assertEquals(orderId, result);
        verify(orderRepository, times(1)).findById(orderId);
        verify(stockManagerService, times(1)).updateProductsStock(order.getItems());
    }

    private Order createOrder(Long orderId) {
        Product product = createProduct("Test Product", 5, "NORMAL");
        return createOrderWithItems(orderId, Set.of(product));
    }

    private Order createOrderWithEmptyItems(Long orderId) {
        return createOrderWithItems(orderId, Set.of());
    }

    private Order createOrderWithItems(Long orderId, Set<Product> items) {
        Order order = new Order();
        order.setId(orderId);
        order.setItems(items);
        return order;
    }

    private Product createProduct(String name, int available, String type) {
        Product product = new Product();
        product.setId(1L);
        product.setName(name);
        product.setAvailable(available);
        product.setType(type);
        product.setLeadTime(10);
        product.setExpiryDate(LocalDate.now().plusDays(30));
        product.setSeasonStartDate(LocalDate.now().minusDays(10));
        product.setSeasonEndDate(LocalDate.now().plusDays(20));
        return product;
    }
}