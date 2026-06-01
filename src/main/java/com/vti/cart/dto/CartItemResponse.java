package com.vti.cart.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CartItemResponse {
	private Integer cartItemId;

	private Integer cartID;

	private Integer productID;

	private String productName;

	private Integer quantity;

	private BigDecimal unitPrice;

	private BigDecimal discountedPrice;

	private LocalDateTime createdAt;

	private LocalDateTime updatedAt;

	private Integer createdByUserId;

	private Integer updatedByUserId;
}
