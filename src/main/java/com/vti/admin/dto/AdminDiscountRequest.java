package com.vti.admin.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class AdminDiscountRequest {
	private String code;
	private String name; // Optional: for display purposes, will use code if not provided
	private String description;
	private BigDecimal discountpercent;
	private LocalDate startDate;
	private LocalDate endDate;
	private Boolean isActive;
	private Boolean isDefault; // Optional: Discount entity doesn't have this field
}
