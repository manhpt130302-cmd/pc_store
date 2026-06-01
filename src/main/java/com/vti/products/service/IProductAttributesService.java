package com.vti.products.service;

import com.vti.products.dto.ProductAttributesResponse;
import com.vti.products.form.ProductAttributesForm;
import com.vti.products.form.UpdateProductAttributesForm;

public interface IProductAttributesService {

	ProductAttributesResponse creatProductAttribute(ProductAttributesForm req, String email);

	ProductAttributesResponse updateProductAttribute(UpdateProductAttributesForm req, String email);

	Boolean deleteProductAttribute(ProductAttributesForm req, String email);

	Boolean clearAllProductAttribute(ProductAttributesForm req, String email);

//	ProductAttributesResponse getAllAttributes(Integer productid);

}
