package com.vti.cart.form;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CartFrom {
	private Integer cartId;
	private Integer userUpdateId;
	private Integer productId;
	private Integer quantity;
}
