package com.vti.admin.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AdminDiscountResponse {
	private Integer discountId;
	private String code;
	private String name;
	private String description;
	private BigDecimal discountpercent;
	private LocalDate startDate;
	private LocalDate endDate;
	private Boolean isActive;
	private Boolean isDefault;
	private LocalDateTime createdAt;
	private LocalDateTime updatedAt;
	private Integer createdById;
	private String createdByEmail;
	private Integer updatedById;
	private String updatedByEmail;
}
