package com.vti.admin.dto;

import java.math.BigDecimal;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AdminProductRequest {
	private String productName;

	private String slug; // có thể để null, hệ thống sẽ tự sinh

	private String shortDescription;

	private String description;

	private String brand;

	private BigDecimal price;

	private BigDecimal discountPrice;

	private String imageUrl;

	private Integer categoryId;

	private Integer stock;

	private Boolean isActive = true; // mặc định đang hoạt động

	private Boolean isFeatured = false;
}
