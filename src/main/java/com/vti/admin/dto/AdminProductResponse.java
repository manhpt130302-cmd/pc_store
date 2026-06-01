package com.vti.admin.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AdminProductResponse {
	private Integer productId;
	private String productName;
	private String slug;
	private String shortDescription;
	private String description;
	private String brand;
	private String sku;
	private BigDecimal price;
	private BigDecimal discountPrice;
	private String imageUrl;
	private Boolean isActive;
	private Boolean isFeatured;
	private Boolean isDeleted;
	private Integer categoryId;
	private String categoryName;
	private LocalDateTime createdAt;
	private LocalDateTime updatedAt;
	private Integer createdById;
	private String createdByName;
	private Integer updatedById;
	private String updatedByName;
	private Integer stock;
}
