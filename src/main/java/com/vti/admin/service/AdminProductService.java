package com.vti.admin.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.vti.admin.dto.AdminProductRequest;
import com.vti.admin.dto.AdminProductResponse;
import com.vti.cart.repository.CartItemRepository;
import com.vti.category.repository.CategoryRepository;
import com.vti.entity.Category;
import com.vti.entity.Products;
import com.vti.products.repository.ProductRepository;

import jakarta.persistence.EntityNotFoundException;

@Service
@Transactional
public class AdminProductService {

	@Autowired
	private ProductRepository productRepository;

	@Autowired
	private CategoryRepository categoryRepository;

	@Autowired
	private CartItemRepository cartItemRepository;

	/**
	 * Map entity to AdminProductResponse
	 */
	private AdminProductResponse mapToResponse(Products product) {
		return AdminProductResponse.builder().productId(product.getProductId()).productName(product.getProductName())
				.slug(product.getSlug()).shortDescription(product.getShortDescription())
				.description(product.getDescription()).brand(product.getBrand()).sku(product.getSku())
				.price(product.getPrice()).discountPrice(product.getDiscountPrice()).imageUrl(product.getImageUrl())
				.isActive(product.getIsActive()).isFeatured(product.getIsFeatured()).isDeleted(product.getIsDeleted())
				.categoryId(product.getCategory() != null ? product.getCategory().getCategoryId() : null)
				.categoryName(product.getCategory() != null ? product.getCategory().getCategoryName() : null)
				.createdAt(product.getCreatedAt()).updatedAt(product.getUpdatedAt()).stock(product.getStock())
				.createdById(product.getCreatedBy() != null ? product.getCreatedBy().getUserId() : null)
				.createdByName(product.getCreatedBy() != null ? product.getCreatedBy().getEmail() : null)
				.updatedById(product.getUpdatedBy() != null ? product.getUpdatedBy().getUserId() : null)
				.updatedByName(product.getUpdatedBy() != null ? product.getUpdatedBy().getEmail() : null).build();
	}

	/**
	 * Get all products with pagination and optional filters Default: is_deleted = 0
	 * (lấy tất cả không phân biệt is_active)
	 */
	public Page<AdminProductResponse> getAllProducts(Pageable pageable, String search, Integer categoryId,
			Boolean isActive, Boolean isFeatured, java.math.BigDecimal minPrice, java.math.BigDecimal maxPrice,
			Boolean includeDeleted) {
		Page<Products> products;

		// If includeDeleted is true, bypass default filters and show all (including
		// deleted)
		if (includeDeleted != null && includeDeleted) {
			products = productRepository.findAll(pageable);
			return products.map(this::mapToResponse);
		}

		// Default behavior: is_deleted = 0 (lấy tất cả không phân biệt is_active)
		// Query base data: lấy tất cả không bị xóa, sau đó apply TẤT CẢ filters cùng
		// lúc

		// Fetch tất cả products không bị xóa (base query)
		// Use same sort as original pageable to maintain consistency
		// Use a reasonable limit instead of Integer.MAX_VALUE to avoid memory issues
		Pageable largePageable;
		try {
			// Try to use the same sort as original pageable
			if (pageable.getSort().isSorted()) {
				largePageable = PageRequest.of(0, 10000, pageable.getSort());
			} else {
				largePageable = PageRequest.of(0, 10000, Sort.by(Sort.Direction.ASC, "productId"));
			}
		} catch (Exception e) {
			// If sort field is invalid, use default sort
			System.err.println("Error creating pageable with sort: " + e.getMessage());
			largePageable = PageRequest.of(0, 10000, Sort.by(Sort.Direction.ASC, "productId"));
		}

		try {
			products = productRepository.findByIsDeletedFalse(largePageable);
		} catch (Exception e) {
			System.err.println("Error fetching products: " + e.getMessage());
			e.printStackTrace();
			throw new RuntimeException("Lỗi khi lấy danh sách sản phẩm từ database: " + e.getMessage(), e);
		}

		// Convert to DTO và apply TẤT CẢ filters CÙNG LÚC (AND logic)
		// Tất cả điều kiện phải thỏa mãn cùng một lúc
		java.util.List<AdminProductResponse> filteredContent = products.getContent().stream().map(this::mapToResponse)
				.filter(product -> {
					// Tất cả điều kiện được kiểm tra, nếu có bất kỳ điều kiện nào không thỏa ->
					// loại bỏ

					// 1. Filter theo isActive (chỉ filter nếu có chỉ định, mặc định lấy tất cả)
					if (isActive != null) {
						// Chỉ filter khi isActive được chỉ định rõ ràng
						if (product.getIsActive() == null || !product.getIsActive().equals(isActive)) {
							return false;
						}
					}
					// Nếu isActive == null, không filter (lấy tất cả cả active và inactive)

					// 2. Filter theo category - kết hợp với các filter khác
					if (categoryId != null) {
						if (product.getCategoryId() == null || !product.getCategoryId().equals(categoryId)) {
							return false;
						}
					}

					// 3. Filter theo isFeatured - kết hợp với các filter khác
					if (isFeatured != null) {
						boolean featuredMatch = product.getIsFeatured() != null
								&& product.getIsFeatured().equals(isFeatured);
						if (!featuredMatch)
							return false;
					}

					// 4. Filter theo price - kết hợp với các filter khác
					if (product.getPrice() == null) {
						if (minPrice != null || maxPrice != null)
							return false;
					} else {
						if (minPrice != null && product.getPrice().compareTo(minPrice) < 0) {
							return false;
						}
						if (maxPrice != null && product.getPrice().compareTo(maxPrice) > 0) {
							return false;
						}
					}

					// 5. Filter theo search - kết hợp với TẤT CẢ filters khác (applied cuối cùng)
					if (search != null && !search.trim().isEmpty()) {
						if (product.getProductName() == null
								|| !product.getProductName().toLowerCase().contains(search.toLowerCase())) {
							return false;
						}
					}

					// Tất cả điều kiện đều thỏa mãn
					return true;
				}).collect(java.util.stream.Collectors.toList());

		// Apply sorting to filtered results if needed
		if (pageable.getSort().isSorted()) {
			pageable.getSort().forEach(order -> {
				String property = order.getProperty();
				org.springframework.data.domain.Sort.Direction direction = order.getDirection();

				java.util.Comparator<AdminProductResponse> comparator = null;

				switch (property) {
				case "productId":
					comparator = (a, b) -> {
						Integer idA = a.getProductId() != null ? a.getProductId() : 0;
						Integer idB = b.getProductId() != null ? b.getProductId() : 0;
						return direction.isAscending() ? idA.compareTo(idB) : idB.compareTo(idA);
					};
					break;
				case "productName":
					comparator = (a, b) -> {
						String nameA = a.getProductName() != null ? a.getProductName() : "";
						String nameB = b.getProductName() != null ? b.getProductName() : "";
						return direction.isAscending() ? nameA.compareToIgnoreCase(nameB)
								: nameB.compareToIgnoreCase(nameA);
					};
					break;
				case "price":
					comparator = (a, b) -> {
						java.math.BigDecimal priceA = a.getPrice() != null ? a.getPrice() : java.math.BigDecimal.ZERO;
						java.math.BigDecimal priceB = b.getPrice() != null ? b.getPrice() : java.math.BigDecimal.ZERO;
						return direction.isAscending() ? priceA.compareTo(priceB) : priceB.compareTo(priceA);
					};
					break;
				case "createdAt":
					comparator = (a, b) -> {
						if (a.getCreatedAt() == null && b.getCreatedAt() == null)
							return 0;
						if (a.getCreatedAt() == null)
							return direction.isAscending() ? -1 : 1;
						if (b.getCreatedAt() == null)
							return direction.isAscending() ? 1 : -1;
						return direction.isAscending() ? a.getCreatedAt().compareTo(b.getCreatedAt())
								: b.getCreatedAt().compareTo(a.getCreatedAt());
					};
					break;
				}

				if (comparator != null) {
					filteredContent.sort(comparator);
				}
			});
		}

		// Apply pagination to filtered results
		int page = pageable.getPageNumber();
		int size = pageable.getPageSize();
		int start = page * size;
		int end = Math.min(start + size, filteredContent.size());

		java.util.List<AdminProductResponse> paginatedContent = start < filteredContent.size()
				? filteredContent.subList(start, end)
				: java.util.Collections.emptyList();

		return new PageImpl<>(paginatedContent, pageable, filteredContent.size());
	}

	/**
	 * Get product by ID
	 */
	public AdminProductResponse getProductById(Integer id) {
		Products product = productRepository.findById(id)
				.orElseThrow(() -> new EntityNotFoundException("Không tìm thấy sản phẩm có ID: " + id));
		return mapToResponse(product);
	}

	/**
	 * Create new product
	 */
	public AdminProductResponse createProduct(AdminProductRequest request) {
		Category category = categoryRepository.findById(request.getCategoryId()).orElseThrow(
				() -> new EntityNotFoundException("Không tìm thấy danh mục với ID: " + request.getCategoryId()));

		Products product = Products.builder().productName(request.getProductName()).slug(request.getSlug())
				.shortDescription(request.getShortDescription()).description(request.getDescription())
				.brand(request.getBrand()).price(request.getPrice()).discountPrice(request.getDiscountPrice())
				.imageUrl(request.getImageUrl()).isActive(request.getIsActive() != null ? request.getIsActive() : true)
				.isFeatured(request.getIsFeatured() != null ? request.getIsFeatured() : false).isDeleted(false)
				.category(category).stock(request.getStock() != null ? request.getStock() : 0).build();

		productRepository.save(product);
		return mapToResponse(product);
	}

	/**
	 * Update existing product
	 */
	public AdminProductResponse updateProduct(Integer id, AdminProductRequest request) {
		Products existing = productRepository.findById(id)
				.orElseThrow(() -> new EntityNotFoundException("Không tìm thấy sản phẩm với ID: " + id));

		Category category = categoryRepository.findById(request.getCategoryId()).orElseThrow(
				() -> new EntityNotFoundException("Không tìm thấy danh mục với ID: " + request.getCategoryId()));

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
		existing.setStock(request.getStock());

		productRepository.save(existing);
		return mapToResponse(existing);
	}

	/**
	 * Soft delete product (set isDeleted = true, từ 0 về 1)
	 */

	public void deleteProduct(Integer id) {

		Products existing = productRepository.findById(id)
				.orElseThrow(() -> new EntityNotFoundException("Không tìm thấy sản phẩm với ID: " + id));

		// Kiểm tra nếu sản phẩm đã bị xóa rồi
		if (existing.getIsDeleted() != null && existing.getIsDeleted()) {
			throw new RuntimeException("Sản phẩm đã bị xóa trước đó");
		}

		// Set isDeleted = true (từ false/0 về true/1)
		existing.setIsDeleted(true);
		productRepository.save(existing);
	}

	/**
	 * Hard delete product (permanently remove from database)
	 */
	public void hardDeleteProduct(Integer id) {
		Products existing = productRepository.findById(id)
				.orElseThrow(() -> new EntityNotFoundException("Không tìm thấy sản phẩm với ID: " + id));
		cartItemRepository.deleteByProduct(existing);
		productRepository.delete(existing);
	}

	/**
	 * Toggle product active status
	 */
	@Modifying
	@Transactional
	public AdminProductResponse toggleProductStatus(Integer id) {
		Products existing = productRepository.findById(id)
				.orElseThrow(() -> new EntityNotFoundException("Không tìm thấy sản phẩm với ID: " + id));
		existing.setIsActive(!existing.getIsActive());
		productRepository.save(existing);
		return mapToResponse(existing);
	}

	/**
	 * Update product active status
	 */
	public AdminProductResponse toggleProductFeatured(Integer id) {
		Products existing = productRepository.findById(id)
				.orElseThrow(() -> new EntityNotFoundException("Không tìm thấy sản phẩm với ID: " + id));
		existing.setIsFeatured(!existing.getIsFeatured());
		productRepository.save(existing);
		return mapToResponse(existing);
	}
}
