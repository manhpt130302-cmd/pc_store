package com.vti.userAddress.form;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class UserAddressForm {
	private Integer addressId;
	private String emailOrder;

	private String recipientName;

	private String phone;

	private String addressLine;

	private String ward;

	private String city;

}
