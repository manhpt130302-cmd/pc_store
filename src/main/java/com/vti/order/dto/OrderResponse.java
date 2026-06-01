package com.vti.order.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import com.vti.entity.PaymentStatus;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class OrderResponse {

	private Integer orderId;

//	private User user;

	private String emailOrder;

	private String recipientName;

	private String phone;

	private String addressLine;

	private String ward;

	private String city;

	private BigDecimal subtotal;

//	private Discount discount;

	private BigDecimal discountamount;

	private BigDecimal totalafterdiscount;

	private BigDecimal taxrate;

	private BigDecimal taxamount;

	private BigDecimal shippingfee;

	private BigDecimal finalamount;

	private String status;

//	private WarehouseStatus warehousestatus = WarehouseStatus.PENDING_PICK;

	private String paymentmethod;

	private PaymentStatus paymentstatus = PaymentStatus.PENDING;

//	private Branch branch;

	private String notes;

	private LocalDateTime createdAt;

//	private LocalDateTime updatedAt;

//	private User createdBy;

//	private User updatedBy;

	private List<OrderDetailResponse> orderDetailResponses;

//	private List<OrderHistory> histories;

//	private List<OrderPayment> payments;
}
