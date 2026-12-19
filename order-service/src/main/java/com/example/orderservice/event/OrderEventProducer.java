
package com.example.orderservice.event;

import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

@Service
public class OrderEventProducer {

    private final KafkaTemplate<String, OrderEvent> kafkaTemplate;

    public OrderEventProducer(
            KafkaTemplate<String, OrderEvent> kafkaTemplate) {
        this.kafkaTemplate = kafkaTemplate;
    }

    public void publishOrderEvent(OrderEvent orderEvent) {

        kafkaTemplate.send(
                "order-events",
                orderEvent.getOrderId().toString(),
                orderEvent
        );

        System.out.println("Order Event Published to Kafka: "
                + orderEvent.getOrderId());
    }
}
