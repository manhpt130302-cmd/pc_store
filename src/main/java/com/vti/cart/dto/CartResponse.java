package com.vti.cart.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CartResponse {
	private Integer cartId;

	private Integer userId;
	private BigDecimal totalAmount;
	private Integer itemCount;
	private LocalDateTime createdAt;
	private LocalDateTime updatedAt;
	private List<CartItemResponse> items;
}
