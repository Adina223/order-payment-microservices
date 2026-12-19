
package com.example.orderservice.service;

import com.example.orderservice.client.PaymentClient;
import com.example.orderservice.dto.PaymentResponse;

import io.github.resilience4j.retry.annotation.Retry;
import org.springframework.stereotype.Service;

import java.util.Map;

@Service
public class PaymentServiceCaller {

    private final PaymentClient paymentClient;

    public PaymentServiceCaller(PaymentClient paymentClient) {
        this.paymentClient = paymentClient;
    }

    @Retry(name = "paymentRetry")
    public PaymentResponse createPayment(
            Map<String, Object> paymentRequest) {

        System.out.println("Calling Payment Service...");

        return paymentClient.createPayment(paymentRequest);
    }

    // Fallback Method
    public PaymentResponse paymentFallback(
            Map<String, Object> paymentRequest,
            Throwable exception) {

        System.out.println("Payment Service is unavailable!");
        System.out.println("Fallback method executed.");
        System.out.println("Reason: " + exception.getMessage());

        return null;
    }
}
