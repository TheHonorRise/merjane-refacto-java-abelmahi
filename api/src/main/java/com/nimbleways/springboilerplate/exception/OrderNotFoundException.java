package com.nimbleways.springboilerplate.exception;

public class OrderNotFoundException extends IllegalArgumentException {
    public OrderNotFoundException(Long orderId) {
        super("Order with ID " + orderId + " not found.");
    }
}
