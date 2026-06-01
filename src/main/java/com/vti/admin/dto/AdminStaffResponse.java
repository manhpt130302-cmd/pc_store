package com.vti.admin.dto;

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
public class AdminStaffResponse {
    // User info
    private Integer userId;
    private String email;
    private String role;
    private Boolean isEmailVerified;
    private Boolean isActive;
    private Boolean isDeleted;
    
    // Staff info
    private String employeeCode;
    private String fullName;
    private String phone;
    private String department;
    private String position;
    private LocalDate hireDate;
    private Integer managerId;
    private String managerEmail;
    private String managerName;
    
    // Timestamps
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    
    // Created/Updated by
    private Integer createdById;
    private String createdByEmail;
    private Integer updatedById;
    private String updatedByEmail;
}

