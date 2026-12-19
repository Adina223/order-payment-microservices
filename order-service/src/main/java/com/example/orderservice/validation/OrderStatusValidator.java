
package com.example.orderservice.validation;

import com.example.orderservice.enums.OrderStatus;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

public class OrderStatusValidator
        implements ConstraintValidator<ValidOrderStatus, String> {

    @Override
    public boolean isValid(
            String status,
            ConstraintValidatorContext context) {

        if (status == null || status.isBlank()) {
            return false;
        }

        try {
            OrderStatus.valueOf(status.toUpperCase());
            return true;

        } catch (IllegalArgumentException ex) {
            return false;
        }
    }
}
