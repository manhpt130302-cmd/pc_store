package com.vti.customers.dto;

import java.time.LocalDate;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class CustomersRequest {
	private Integer userId;

	private String firstName;

	private String lastName;

	private String phone;

	private LocalDate dateOfBirth;

	private String gender;

}
