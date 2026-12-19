
package com.example.orderservice.dto;

import com.example.orderservice.validation.ValidOrderStatus;

public class OrderStatusRequest {

    @ValidOrderStatus
    private String status;

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}
