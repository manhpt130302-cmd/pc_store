package com.vti.admin.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class UpdatePaymentStatusRequest {
    private String paymentStatus; // PaymentStatus enum value
    private String reason; // Optional reason for status change
}

