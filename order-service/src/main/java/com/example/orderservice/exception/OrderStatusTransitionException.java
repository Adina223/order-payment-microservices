
package com.example.orderservice.exception;

public class OrderStatusTransitionException extends RuntimeException {

    public OrderStatusTransitionException(
            String currentStatus,
            String newStatus) {

        super("Order cannot be changed from "
                + currentStatus + " to " + newStatus);
    }
}
