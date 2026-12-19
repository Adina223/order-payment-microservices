
package com.example.orderservice.service;

import com.example.orderservice.dto.OrderRequest;
import com.example.orderservice.dto.OrderResponse;
import com.example.orderservice.dto.PaymentResponse;
import com.example.orderservice.entity.Order;
import com.example.orderservice.enums.OrderStatus;
import com.example.orderservice.event.OrderEvent;
import com.example.orderservice.event.OrderEventProducer;
import com.example.orderservice.exception.OrderNotFoundException;
import com.example.orderservice.exception.OrderStatusTransitionException;
import com.example.orderservice.exception.PaymentProcessingException;
import com.example.orderservice.repository.OrderRepository;
import com.example.orderservice.validation.OrderStatusTransitionValidator;

import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import java.util.Map;

@Service
public class OrderService {
	
	@Value("${server.port}")
	private String serverPort;

	
    private final OrderRepository orderRepository;
    private final PaymentCircuitBreakerService paymentCircuitBreakerService;
    private final OrderEventProducer orderEventProducer;
    
    public OrderService(
            OrderRepository orderRepository,
            PaymentCircuitBreakerService paymentCircuitBreakerService,
            OrderEventProducer orderEventProducer
    		) {

        this.orderRepository = orderRepository;
        this.paymentCircuitBreakerService = paymentCircuitBreakerService;
        this.orderEventProducer = orderEventProducer;
    }


public OrderResponse createOrder(OrderRequest request) {

    // 1. Convert Request DTO to Entity
    Order order = new Order();
    order.setProductName(request.getProductName());
    order.setQuantity(request.getQuantity());
    order.setPrice(request.getPrice());
    order.setStatus(OrderStatus.CREATED);

    // 2. Save Order
    Order savedOrder = orderRepository.save(order);
    
 // 3. Publish Order Event to Kafka
    OrderEvent orderEvent = new OrderEvent(
            savedOrder.getId(),
            savedOrder.getProductName(),
            savedOrder.getQuantity(),
            savedOrder.getPrice()
    );

    orderEventProducer.publishOrderEvent(orderEvent);

    try {

        // 3. Prepare Payment Request
    	Map<String, Object> paymentRequest = Map.of(
    	        "orderId", savedOrder.getId(),
    	        "amount", savedOrder.getPrice() * savedOrder.getQuantity(),
    	        "paymentMethod", "UPI"
    	);

        // 4. Call Payment Service
    	PaymentResponse paymentResponse =
    	        paymentCircuitBreakerService.createPayment(paymentRequest);

        // 5. Check Payment Status
    	if (!"SUCCESS".equals(paymentResponse.getStatus())) {

            throw new PaymentProcessingException(
                    "Payment failed for order ID: " + savedOrder.getId()
            );
        }

        // 6. Update Order Status
        savedOrder.setStatus(OrderStatus.PAID);
        savedOrder = orderRepository.save(savedOrder);

        // 7. Convert Entity to Response DTO
        OrderResponse response = new OrderResponse();
        response.setId(savedOrder.getId());
        response.setProductName(savedOrder.getProductName());
        response.setQuantity(savedOrder.getQuantity());
        response.setPrice(savedOrder.getPrice());
        response.setStatus(savedOrder.getStatus().name());
        response.setCreatedAt(savedOrder.getCreatedAt());

        return response;
    } catch (Exception ex) {

        savedOrder.setStatus(OrderStatus.CANCELLED);
        orderRepository.save(savedOrder);

        System.out.println("Payment Fallback Executed!");
        System.out.println("Order ID: " + savedOrder.getId());
        System.out.println("Order Status: CANCELLED");

        throw new PaymentProcessingException(
            "Payment Service is unavailable. "
            + "Your order has been cancelled. Please try again later."
        );
    }
}

    

	
	
	public OrderResponse updateOrderStatus(Long id, String status) {
	
	    // 1. Find existing order
	    Order order = orderRepository.findById(id)
	            .orElseThrow(() -> new OrderNotFoundException(id));
	
	    // 2. Convert requested status to enum
	    OrderStatus newStatus = OrderStatus.valueOf(status.toUpperCase());
	
	    // 3. Check whether transition is allowed
	    boolean validTransition =
	            OrderStatusTransitionValidator.isValidTransition(
	                    order.getStatus(),
	                    newStatus
	            );
	
	    if (!validTransition) {
	        throw new OrderStatusTransitionException(
	                order.getStatus().name(),
	                newStatus.name()
	        );
	    }
	
	    // 4. Update and save order
	    order.setStatus(newStatus);
	
	    Order updatedOrder = orderRepository.save(order);
	
	    // 5. Convert Entity to Response DTO
	    OrderResponse response = new OrderResponse();
	    response.setId(updatedOrder.getId());
	    response.setProductName(updatedOrder.getProductName());
	    response.setQuantity(updatedOrder.getQuantity());
	    response.setPrice(updatedOrder.getPrice());
	    response.setStatus(updatedOrder.getStatus().name());
	    response.setCreatedAt(updatedOrder.getCreatedAt());
	
	    return response;
	}
	
		@Cacheable(
		    value = "orders",
		    key = "#id",
		    unless = "#result.status == 'UNAVAILABLE'"
		)
		@CircuitBreaker(
		    name = "orderCircuitBreaker",
		    fallbackMethod = "getOrderFallback"
		)
	public OrderResponse getOrderById(Long id) {

		System.out.println("Request received by Order Service instance: " + serverPort);

	    Order order = orderRepository.findById(id)
	            .orElseThrow(() -> new OrderNotFoundException(id));

	    OrderResponse response = new OrderResponse();
	    response.setId(order.getId());
	    response.setProductName(order.getProductName());
	    response.setQuantity(order.getQuantity());
	    response.setPrice(order.getPrice());
	    response.setStatus(order.getStatus().name());
	    response.setCreatedAt(order.getCreatedAt());

	    return response;
	}

	public OrderResponse getOrderFallback(Long id, Throwable exception) {

	    // Keep normal 404 behavior when the order does not exist.
	    if (exception instanceof OrderNotFoundException) {
	        throw (OrderNotFoundException) exception;
	    }

	    System.out.println("Get Order Fallback Executed!");
	    System.out.println("Order ID: " + id);

	    OrderResponse response = new OrderResponse();
	    response.setId(id);
	    response.setStatus("UNAVAILABLE");

	    return response;
	}

     
}
