package com.vti.products.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.vti.auth.repository.UserRepository;
import com.vti.entity.ProductAttribute;
import com.vti.entity.Products;
import com.vti.entity.User;
import com.vti.products.dto.ProductAttributesResponse;
import com.vti.products.form.ProductAttributesForm;
import com.vti.products.form.UpdateProductAttributesForm;
import com.vti.products.repository.ProductAttributesRepository;
import com.vti.products.repository.ProductRepository;

import jakarta.transaction.Transactional;

@Service
public class ProductAttributesService implements IProductAttributesService {

	@Autowired
	private ProductAttributesRepository productAttributesRepository;

	@Autowired
	private UserRepository userRepository;

	@Autowired
	private ProductRepository productRepository;

	public ProductAttributesResponse productAttributesToProductAttributesResponse(ProductAttribute productAttribute) {
		try {
			ProductAttributesResponse productAttributesResponse = new ProductAttributesResponse();
			productAttributesResponse.setAttributeId(productAttribute.getAttributeId());
			productAttributesResponse.setAttributeKey(productAttribute.getAttributeKey());
			productAttributesResponse.setAttributeValue(productAttribute.getAttributeValue());
			productAttributesResponse.setProduct_id(productAttribute.getProducts().getProductId());
			productAttributesResponse.setIsActive(productAttribute.getIsActive());
			return productAttributesResponse;
		} catch (Exception e) {
			return null;

		}

	}

	@Override
	@Transactional
	public ProductAttributesResponse creatProductAttribute(ProductAttributesForm req, String email) {

		User user = userRepository.findByEmail(email).orElseThrow(() -> new RuntimeException("not found admin"));

		Products products = productRepository.getById(req.getProduct_id());
		if (user.getRole().toString().equals("ADMIN") || (user.getRole().toString().equals("STAFF"))) {
			ProductAttribute productAttribute = new ProductAttribute();
			productAttribute.setAttributeKey(req.getAttributeKey());
			productAttribute.setAttributeValue(req.getAttributeValue());
			productAttribute.setProducts(products);
			productAttributesRepository.save(productAttribute);

			return productAttributesToProductAttributesResponse(productAttribute);
		} else {
			throw new RuntimeException("Only ADMIN can create product attribute");
		}

	}

	@Override
	@Transactional
	public ProductAttributesResponse updateProductAttribute(UpdateProductAttributesForm req, String email) {
		User user = userRepository.findByEmail(email).orElseThrow(() -> new RuntimeException("not found admin"));

//		Products products = productRepository.getById(req.getProduct_id());

		if (user.getRole().toString().equals("ADMIN") || (user.getRole().toString().equals("STAFF"))) {
			ProductAttribute productAttribute = productAttributesRepository.getById(req.getAttributeId());
			productAttribute.setAttributeKey(req.getAttributeKey());
			productAttribute.setAttributeValue(req.getAttributeValue());

			productAttributesRepository.save(productAttribute);

			return productAttributesToProductAttributesResponse(productAttribute);
		} else {
			throw new RuntimeException("Only ADMIN can update product attribute");
		}

	}

	@Override
	@Transactional
	public Boolean deleteProductAttribute(ProductAttributesForm req, String email) {

		User user = userRepository.findByEmail(email).orElseThrow(() -> new RuntimeException("not found admin"));

		ProductAttribute productAttribute = productAttributesRepository.getById(req.getAttributeId());

		if (user.getRole().toString().equals("ADMIN")
				|| (user.getRole().toString().equals("STAFF")) && productAttribute != null) {

			productAttributesRepository.deleteById(req.getAttributeId());
			return true;
		}

		else {
			return false;
		}

	}

	@Transactional
	@Override
	public Boolean clearAllProductAttribute(ProductAttributesForm req, String email) {

		User user = userRepository.findByEmail(email).orElseThrow(() -> new RuntimeException("not found admin"));

		Products products = productRepository.getById(req.getProduct_id());

		if (user.getRole().toString().equals("ADMIN")
				|| (user.getRole().toString().equals("STAFF")) && products != null) {

			productAttributesRepository.deleteAllByProducts(products);
			;
			return true;
		}

		else {
			return false;
		}

	}

//	@Override
//	public ProductAttributesResponse getAllAttributes(Integer productid) {
//ProductAttribute productAttribute = productAttributesRepository.
//		return null;
//	}

}
