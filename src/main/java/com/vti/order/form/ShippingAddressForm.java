package com.vti.order.form;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ShippingAddressForm {
	private String address;
	private String province;
	private String district;
	private String ward;
}
