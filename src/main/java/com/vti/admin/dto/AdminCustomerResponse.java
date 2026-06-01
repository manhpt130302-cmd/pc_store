package com.vti.admin.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AdminCustomerResponse {
    // User info
    private Integer userId;
    private String email;
    private String role;
    private Boolean isEmailVerified;
    private Boolean isActive;
    private Boolean isDeleted;
    
    // Customer info
    private String firstName;
    private String lastName;
    private String fullName; // firstName + lastName
    private String phone;
    private LocalDate dateOfBirth;
    private String gender;
    private BigDecimal totalSpent;
    private Integer loyaltyPoints;
    private LocalDateTime lastOrderDate;
    
    // Timestamps
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    
    // Created/Updated by
    private Integer createdById;
    private String createdByEmail;
    private Integer updatedById;
    private String updatedByEmail;
}

