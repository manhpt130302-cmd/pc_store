package com.vti.products.service;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import com.vti.products.dto.ProductResponse;
import com.vti.products.form.ProductForm;

public interface IProductService {

	Page<ProductResponse> getAllProducts(Pageable pageable, String search, String productName, String sku, String brand,
			String category);

	ProductResponse getProductById(Integer id);

	Page<ProductResponse> findByProductName(String name, Pageable pageable);

	Page<ProductResponse> findByCategoryName(String categoryName, Pageable pageable);

	ProductResponse createProduct(ProductForm request);

	ProductResponse updateProduct(Integer id, ProductForm request);

	void deleteProduct(Integer id);
}
