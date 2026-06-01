package com.vti.userAddress.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class UserAddressResponse {
	private Integer addressId;

	private String emailOrder;

	private String recipientName;

	private String phone;

	private String addressLine;

	private String ward;

	private String city;

}
