package com.vti.products.form;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ProductAttributesForm {
	private Integer attributeId;

	private String attributeKey;

	private String attributeValue;

	private Integer product_id;

}
