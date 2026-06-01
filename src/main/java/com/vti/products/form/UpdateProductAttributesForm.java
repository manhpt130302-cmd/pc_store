package com.vti.products.form;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class UpdateProductAttributesForm {
	private Integer attributeId;

	private String attributeKey;

	private String attributeValue;

	private Integer product_id;

}
