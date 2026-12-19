
package com.example.paymentservice.event;

import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

@Service
public class OrderEventConsumer {

    @KafkaListener(
        topics = "order-events",
        groupId = "payment-group"
    )
    public void consumeOrderEvent(OrderEvent event) {

        System.out.println("========== KAFKA EVENT RECEIVED ==========");

        System.out.println("Order ID: " + event.getOrderId());
        System.out.println("Product: " + event.getProductName());
        System.out.println("Quantity: " + event.getQuantity());
        System.out.println("Price: " + event.getPrice());

        System.out.println("==========================================");
    }
}
