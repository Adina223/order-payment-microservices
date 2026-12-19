
package com.example.orderservice.service;

import com.example.orderservice.dto.PaymentResponse;

import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import org.springframework.stereotype.Service;

import java.util.Map;

@Service
public class PaymentCircuitBreakerService {

    private final PaymentServiceCaller paymentServiceCaller;

    public PaymentCircuitBreakerService(
            PaymentServiceCaller paymentServiceCaller) {
        this.paymentServiceCaller = paymentServiceCaller;
    }

    @CircuitBreaker(
            name = "paymentCircuitBreaker",
            fallbackMethod = "paymentFallback"
    )
    public PaymentResponse createPayment(
            Map<String, Object> paymentRequest) {

        System.out.println("Circuit Breaker: Calling Payment Service...");

        return paymentServiceCaller.createPayment(paymentRequest);
    }

    public PaymentResponse paymentFallback(
            Map<String, Object> paymentRequest,
            Throwable exception) {

        System.out.println("Circuit Breaker Fallback Executed!");

        PaymentResponse response = new PaymentResponse();
        response.setStatus("FAILED");

        return response;
    }
}
