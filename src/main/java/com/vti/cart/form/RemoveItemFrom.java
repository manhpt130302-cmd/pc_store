package com.vti.cart.form;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class RemoveItemFrom {
	private Integer cartId;
	private Integer userRemoteId;
	private Integer productId;

}
