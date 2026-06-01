package com.vti.products.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ProductAttributesResponse {
	private Integer attributeId;

	private String attributeKey;

	private String attributeValue;

	private Integer product_id;

	private Boolean isActive;

}
