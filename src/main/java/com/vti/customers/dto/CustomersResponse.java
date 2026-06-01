package com.vti.customers.dto;

import java.time.LocalDate;
import java.time.LocalDateTime;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class CustomersResponse {
	private Integer userId;

	private String firstName;

	private String lastName;

	private String phone;

	private LocalDate dateOfBirth;

	private String gender;

	private LocalDateTime lastOrderDate;

	private LocalDateTime createdAt;

	private LocalDateTime updatedAt;

	private String createdBy;

	private String updatedBy;

	private String email;

	private Boolean active;

}
