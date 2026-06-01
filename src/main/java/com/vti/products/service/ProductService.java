package com.vti.products.service;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import com.vti.category.repository.CategoryRepository;
import com.vti.entity.Category;
import com.vti.entity.ProductAttribute;
import com.vti.entity.Products;
import com.vti.products.dto.ProductAttributesResponse;
import com.vti.products.dto.ProductResponse;
import com.vti.products.form.ProductForm;
import com.vti.products.repository.ProductAttributesRepository;
import com.vti.products.repository.ProductRepository;
import com.vti.specification.ProductSpecification;

import jakarta.persistence.EntityNotFoundException;

@Service
public class ProductService implements IProductService {

	@Autowired
	private ProductAttributesRepository productAttributesRepository;

	@Autowired
	private ProductRepository productRepository;

	@Autowired
	private CategoryRepository categoryRepository;
	@Autowired
	private ProductAttributesService productAttributesService;

	private ProductResponse mapToResponse(Products product) {
		return ProductResponse.builder().productId(product.getProductId()).productName(product.getProductName())
				.slug(product.getSlug()).shortDescription(product.getShortDescription())
				.description(product.getDescription()).brand(product.getBrand()).price(product.getPrice())
				.discountPrice(product.getDiscountPrice()).imageUrl(product.getImageUrl())
				.isActive(product.getIsActive()).categoryId(product.getCategory().getCategoryId())
				.categoryName(product.getCategory() != null ? product.getCategory().getCategoryName() : null)
				.stock(product.getStock()).build();
	}

	@Override
	public Page<ProductResponse> getAllProducts(Pageable pageable, String search, String productName, String sku,
			String brand, String category) {

		Specification<Products> spe = ProductSpecification.build(search, productName, sku, brand, category);
		return productRepository.findAll(spe, pageable).map(this::mapToResponse);
	}

	@Override
	public ProductResponse getProductById(Integer id) {

		Products product = productRepository.findById(id)
				.orElseThrow(() -> new EntityNotFoundException("Không tìm thấy sản phẩm có ID: " + id));
		List<ProductAttribute> listProductAttribute = productAttributesRepository.findAllByProducts(product);

		ProductResponse productResponse = mapToResponse(product);

		List<ProductAttributesResponse> listProductAttributesResponse = new ArrayList<>();
		for (ProductAttribute productAttribute : listProductAttribute) {
			ProductAttributesResponse attrResponse = productAttributesService
					.productAttributesToProductAttributesResponse(productAttribute);
			listProductAttributesResponse.add(attrResponse);

		}
		productResponse.setProductAttributesResponses(listProductAttributesResponse);

		return productResponse;
	}

	@Override
	public Page<ProductResponse> findByProductName(String name, Pageable pageable) {
		// return productRepository
		// .findByProductNameContainingIgnoreCaseAndIsDeletedFalse(name, pageable)
		// .map(this::mapToResponse);

		Page<ProductResponse> products = productRepository
				.findByProductNameContainingIgnoreCaseAndIsDeletedFalse(name, pageable).map(this::mapToResponse);
		if (products.isEmpty()) {
			throw new EntityNotFoundException("không tìm thấy sản phẩm với tên: " + name);

		}
		return products;
	}

	@Override
	public Page<ProductResponse> findByCategoryName(String categoryName, Pageable pageable) {
		// return productRepository
		// .findByCategory_CategoryNameContainingIgnoreCaseAndIsDeletedFalse(categoryName,
		// pageable)
		// .map(this::mapToResponse);
		Page<ProductResponse> products = productRepository
				.findByCategory_CategoryNameContainingIgnoreCaseAndIsDeletedFalse(categoryName, pageable)
				.map(this::mapToResponse);
		if (products.isEmpty()) {
			throw new EntityNotFoundException("không tìm thấy sản phẩm với danh mục: " + categoryName);
		}
		return products;
	}

	@Override
	public ProductResponse createProduct(ProductForm request) {
		Category category = categoryRepository.findById(request.getCategoryId())
				.orElseThrow(() -> new EntityNotFoundException("Không tìm thấy loại sản phẩm"));

		Products product = Products.builder().productName(request.getProductName()).slug(request.getSlug())
				.shortDescription(request.getShortDescription()).description(request.getDescription())
				.brand(request.getBrand()).price(request.getPrice()).discountPrice(request.getDiscountPrice())
				.imageUrl(request.getImageUrl()).isActive(request.getIsActive() != null ? request.getIsActive() : true)
				.isFeatured(request.getIsFeatured() != null ? request.getIsFeatured() : false).isDeleted(false)
				.category(category).sku("SKU-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase()) // ✅ thêm
																												// dòng
																												// này
				.build();

		productRepository.save(product);
		return mapToResponse(product);
	}

	@Override
	public ProductResponse updateProduct(Integer id, ProductForm request) {
		Products existing = productRepository.findById(id)
				.orElseThrow(() -> new EntityNotFoundException("Không tìm thấy sản phẩm ID: " + id));

		Category category = categoryRepository.findById(request.getCategoryId())
				.orElseThrow(() -> new EntityNotFoundException("Không tìm thấy loại sản phẩm"));

		existing.setProductName(request.getProductName());
		existing.setSlug(request.getSlug());
		existing.setShortDescription(request.getShortDescription());
		existing.setDescription(request.getDescription());
		existing.setBrand(request.getBrand());
		existing.setPrice(request.getPrice());
		existing.setDiscountPrice(request.getDiscountPrice());
		existing.setImageUrl(request.getImageUrl());
		existing.setIsActive(request.getIsActive());
		existing.setIsFeatured(request.getIsFeatured());
		existing.setCategory(category);

		productRepository.save(existing);
		return mapToResponse(existing);
	}

	@Override
	public void deleteProduct(Integer id) {
		// tại sao khi xóa ko xóa hẳn mà chỉ set isDeleted = true
		Products existing = productRepository.findById(id)
				.orElseThrow(() -> new EntityNotFoundException("Không tìm thấy sản phẩm ID: " + id));
		existing.setIsDeleted(true);
		productRepository.save(existing);
	}
}
