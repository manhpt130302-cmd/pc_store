package com.vti.order.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class OrderDetailResponse {
	private Integer orderDetailId;

//	private Order order;

	private Integer quantity;

	private BigDecimal unitprice;

	private BigDecimal taxrate;

	private BigDecimal taxamount;

	private BigDecimal discountpercent;

	private BigDecimal finalprice;

	private String productsnapshot;

	private LocalDateTime createdAt;

	private LocalDateTime updatedAt;

	private String productname;

//	private User createdBy;
//
//	private User updatedBy;
//	private List<CartItemResponse> cartItemResponses;
}
