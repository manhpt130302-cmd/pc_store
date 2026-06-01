package com.vti.order.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class CheckDiscoutResponse {
	private String code;

	private BigDecimal discountpercent;

	private LocalDate startdate;

	private LocalDate enddate;

}
