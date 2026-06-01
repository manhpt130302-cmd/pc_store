package com.vti.admin.dto;

import java.time.LocalDate;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class AdminStaffRequest {
	private String email;
	private String password;
	private String employeeCode;
	private String fullName;
	private String phone;
	private String department;
	private String position;
	private LocalDate hireDate;
	private Integer managerId;
	private Boolean isActive;
}
