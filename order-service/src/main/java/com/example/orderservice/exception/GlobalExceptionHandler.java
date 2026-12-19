
package com.example.orderservice.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;

import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.Map;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(OrderNotFoundException.class)
    public ResponseEntity<Map<String, Object>> handleOrderNotFound(
            OrderNotFoundException ex,
            WebRequest request) {

        Map<String, Object> error = new LinkedHashMap<>();

        error.put("timestamp", LocalDateTime.now());
        error.put("status", HttpStatus.NOT_FOUND.value());
        error.put("error", "Not Found");
        error.put("message", ex.getMessage());
        error.put("path", request.getDescription(false).replace("uri=", ""));

        return new ResponseEntity<>(error, HttpStatus.NOT_FOUND);
    }
    

	@ExceptionHandler(IllegalArgumentException.class)
	public ResponseEntity<Map<String, Object>> handleInvalidStatus(
	        IllegalArgumentException ex,
	        WebRequest request) {
	
	    Map<String, Object> error = new LinkedHashMap<>();
	
	    error.put("timestamp", LocalDateTime.now());
	    error.put("status", HttpStatus.BAD_REQUEST.value());
	    error.put("error", "Bad Request");
	    error.put("message",
	            "Invalid order status. Allowed values: CREATED, PAID, SHIPPED, DELIVERED, CANCELLED");
	    error.put("path", request.getDescription(false).replace("uri=", ""));
	
	    return new ResponseEntity<>(error, HttpStatus.BAD_REQUEST);
	}

    
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, Object>> handleValidationErrors(
            MethodArgumentNotValidException ex,
            WebRequest request) {

        Map<String, String> validationErrors = new LinkedHashMap<>();

        ex.getBindingResult().getFieldErrors().forEach(error ->
                validationErrors.put(
                        error.getField(),
                        error.getDefaultMessage()
                )
        );

        Map<String, Object> error = new LinkedHashMap<>();

        error.put("timestamp", LocalDateTime.now());
        error.put("status", HttpStatus.BAD_REQUEST.value());
        error.put("error", "Bad Request");
        error.put("message", "Validation failed");
        error.put("details", validationErrors);
        error.put("path", request.getDescription(false).replace("uri=", ""));

        return new ResponseEntity<>(error, HttpStatus.BAD_REQUEST);
    }
    

	@ExceptionHandler(OrderStatusTransitionException.class)
	public ResponseEntity<Map<String, Object>> handleInvalidTransition(
	        OrderStatusTransitionException ex,
	        WebRequest request) {
	
	    Map<String, Object> error = new LinkedHashMap<>();
	
	    error.put("timestamp", LocalDateTime.now());
	    error.put("status", HttpStatus.BAD_REQUEST.value());
	    error.put("error", "Bad Request");
	    error.put("message", ex.getMessage());
	    error.put("path", request.getDescription(false).replace("uri=", ""));
	
	    return new ResponseEntity<>(error, HttpStatus.BAD_REQUEST);
	}
	

	@ExceptionHandler(PaymentProcessingException.class)
	public ResponseEntity<Map<String, Object>> handlePaymentFailure(
	        PaymentProcessingException ex,
	        WebRequest request) {
	
	    Map<String, Object> error = new LinkedHashMap<>();
	
	    error.put("timestamp", LocalDateTime.now());
	    error.put("status", HttpStatus.BAD_GATEWAY.value());
	    error.put("error", "Bad Gateway");
	    error.put("message", ex.getMessage());
	    error.put("path", request.getDescription(false).replace("uri=", ""));
	
	    return new ResponseEntity<>(error, HttpStatus.BAD_GATEWAY);
	}



    @ExceptionHandler(Exception.class)
    public ResponseEntity<Map<String, Object>> handleGeneralException(
            Exception ex,
            WebRequest request) {

        Map<String, Object> error = new LinkedHashMap<>();

        error.put("timestamp", LocalDateTime.now());
        error.put("status", HttpStatus.INTERNAL_SERVER_ERROR.value());
        error.put("error", "Internal Server Error");
        error.put("message", ex.getMessage());
        error.put("path", request.getDescription(false).replace("uri=", ""));

        return new ResponseEntity<>(
                error,
                HttpStatus.INTERNAL_SERVER_ERROR
        );
    }
}
