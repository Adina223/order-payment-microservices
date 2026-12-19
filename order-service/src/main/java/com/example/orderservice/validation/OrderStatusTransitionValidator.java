
package com.example.orderservice.validation;

import com.example.orderservice.enums.OrderStatus;

import java.util.Map;
import java.util.Set;

public class OrderStatusTransitionValidator {

    private static final Map<OrderStatus, Set<OrderStatus>> ALLOWED_TRANSITIONS =
            Map.of(
                    OrderStatus.CREATED,
                    Set.of(OrderStatus.PAID, OrderStatus.CANCELLED),

                    OrderStatus.PAID,
                    Set.of(OrderStatus.SHIPPED, OrderStatus.CANCELLED),

                    OrderStatus.SHIPPED,
                    Set.of(OrderStatus.DELIVERED),

                    OrderStatus.DELIVERED,
                    Set.of(),

                    OrderStatus.CANCELLED,
                    Set.of()
            );

    public static boolean isValidTransition(
            OrderStatus currentStatus,
            OrderStatus newStatus) {

        return ALLOWED_TRANSITIONS
                .getOrDefault(currentStatus, Set.of())
                .contains(newStatus);
    }
}
