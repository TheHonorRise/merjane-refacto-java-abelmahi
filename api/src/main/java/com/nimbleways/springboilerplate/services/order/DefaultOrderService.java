package com.nimbleways.springboilerplate.services.order;

import org.springframework.stereotype.Service;

import com.nimbleways.springboilerplate.entities.Order;
import com.nimbleways.springboilerplate.exception.OrderNotFoundException;
import com.nimbleways.springboilerplate.repositories.OrderRepository;
import com.nimbleways.springboilerplate.services.stock.StockManagerService;

@Service
public class DefaultOrderService implements OrderService {

    private final OrderRepository orderRepository;
    private final StockManagerService stockManagerService;

    public DefaultOrderService(
        OrderRepository orderRepository,
        StockManagerService stockManagerService
    ) {
        this.orderRepository = orderRepository;
        this.stockManagerService = stockManagerService;
    }

    @Override
    public Long processOrder(Long orderId) {
        Order order = orderRepository.findById(orderId).orElseThrow(() -> new OrderNotFoundException(orderId));
        stockManagerService.updateProductsStock(order.getItems());
        return order.getId();
    }
}
