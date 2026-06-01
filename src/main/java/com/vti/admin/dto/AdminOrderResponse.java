package com.vti.admin.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import com.vti.order.dto.OrderDetailResponse;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AdminOrderResponse {
    private Integer orderId;
    
    // User information
    private Integer userId;
    private String userEmail;
    private String userName;
    
    // Address information
    private Integer addressId;
    private String recipientName;
    private String phone;
    private String emailOrder;
    private String addressLine;
    private String ward;
    private String city;
    
    // Order amounts
    private BigDecimal subtotal;
    private BigDecimal discountamount;
    private BigDecimal totalafterdiscount;
    private BigDecimal taxrate;
    private BigDecimal taxamount;
    private BigDecimal shippingfee;
    private BigDecimal finalamount;
    
    // Status information
    private String status; // OrderStatus
    private String paymentstatus; // PaymentStatus
    private String paymentmethod; // PaymentMethodEnum
    private String warehousestatus; // WarehouseStatus
    
    // Branch information
    private Integer branchId;
    private String branchName;
    
    // Discount information
    private Integer discountId;
    private String discountCode;
    
    // Notes and timestamps
    private String notes;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    
    // Created/Updated by
    private Integer createdById;
    private String createdByEmail;
    private Integer updatedById;
    private String updatedByEmail;
    
    // Order details
    private List<OrderDetailResponse> orderDetails;
}

