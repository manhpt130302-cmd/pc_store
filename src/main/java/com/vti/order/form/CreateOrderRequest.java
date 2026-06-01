package com.vti.order.form;

import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CreateOrderRequest {
//	private CustomerForm customerForm;
//	private ShippingAddressForm shippingAddressForm;
//	private String codeDiscount;

	private Integer addressId;

	private String shippingMethod;

//	private String shippingFee;

	private String paymentMethod;

	private String paymentNote;

	private String codeDiscount;

	private List<Integer> idCartItemList;
}
