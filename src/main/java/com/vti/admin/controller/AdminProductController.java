package com.vti.admin.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.vti.admin.dto.AdminProductRequest;
import com.vti.admin.dto.AdminProductResponse;
import com.vti.admin.service.AdminProductService;
import com.vti.exception.ApiException;
import com.vti.exception.dto.ApiResponse;

@RestController
@RequestMapping("/api/admin/products")
@PreAuthorize("hasRole('ADMIN')")
public class AdminProductController {

	@Autowired
	private AdminProductService adminProductService;

	/**
	 * GET /api/admin/products Get all products with pagination and filters Query
	 * params: - page: page number (default: 0) - size: page size (default: 10) -
	 * sort: sort field (default: productId) - direction: sort direction ASC/DESC
	 * (default: ASC) - search: search by product name - categoryId: filter by
	 * category ID - isActive: filter by active status (optional, mặc định lấy tất
	 * cả không phân biệt is_active) - isFeatured: filter by featured status -
	 * minPrice: minimum price filter - maxPrice: maximum price filter -
	 * includeDeleted: include deleted products (default: false)
	 */
	@GetMapping
	public ResponseEntity<ApiResponse<Page<AdminProductResponse>>> getAllProducts(
			@RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "10") int size,
			@RequestParam(defaultValue = "productId") String sort, @RequestParam(defaultValue = "ASC") String direction,
			@RequestParam(required = false) String search, @RequestParam(required = false) Integer categoryId,
			@RequestParam(required = false) Boolean isActive, @RequestParam(required = false) Boolean isFeatured,
			@RequestParam(required = false) java.math.BigDecimal minPrice,
			@RequestParam(required = false) java.math.BigDecimal maxPrice,
			@RequestParam(required = false) Boolean includeDeleted) {

		try {
			Sort.Direction sortDirection = direction.equalsIgnoreCase("DESC") ? Sort.Direction.DESC
					: Sort.Direction.ASC;

			// Validate and sanitize sort field
			String validSortField = sort;
			// Allowed sort fields
			java.util.Set<String> allowedSortFields = java.util.Set.of("productId", "productName", "price", "createdAt",
					"updatedAt", "categoryId", "isActive", "isFeatured");

			if (!allowedSortFields.contains(sort)) {
				validSortField = "productId"; // Default to productId if invalid
			}

			Pageable pageable = PageRequest.of(page, size, Sort.by(sortDirection, validSortField));

			Page<AdminProductResponse> products = adminProductService.getAllProducts(pageable, search, categoryId,
					isActive, isFeatured, minPrice, maxPrice, includeDeleted);

			ApiResponse<Page<AdminProductResponse>> response = new ApiResponse<>(0, "Lấy danh sách sản phẩm thành công",
					products);
			return ResponseEntity.ok(response);
		} catch (Exception e) {
			// Log error for debugging
			System.err.println("Error getting products: " + e.getMessage());
			e.printStackTrace();
			throw new ApiException(500, "Lỗi khi lấy danh sách sản phẩm: " + e.getMessage());
		}
	}

	/**
	 * GET /api/admin/products/{id} Get product by ID
	 */
	@GetMapping("/{id}")
	public ResponseEntity<ApiResponse<AdminProductResponse>> getProductById(@PathVariable Integer id) {
		try {
			AdminProductResponse product = adminProductService.getProductById(id);
			ApiResponse<AdminProductResponse> response = new ApiResponse<>(0, "Lấy sản phẩm thành công", product);
			return ResponseEntity.ok(response);
		} catch (Exception e) {
			throw new ApiException(404, "Không tìm thấy sản phẩm có ID: " + id);
		}
	}

	/**
	 * POST /api/admin/products Create new product
	 */
	@PostMapping
	public ResponseEntity<ApiResponse<AdminProductResponse>> createProduct(@RequestBody AdminProductRequest request) {
		try {
			AdminProductResponse product = adminProductService.createProduct(request);
			ApiResponse<AdminProductResponse> response = new ApiResponse<>(0, "Tạo sản phẩm thành công", product);
			return ResponseEntity.status(HttpStatus.CREATED).body(response);
		} catch (Exception e) {
			throw new ApiException(500, "Lỗi khi tạo sản phẩm: " + e.getMessage() + e);
		}
	}

	/**
	 * PUT /api/admin/products/{id} Update existing product
	 */
	@PutMapping("/{id}")
	public ResponseEntity<ApiResponse<AdminProductResponse>> updateProduct(@PathVariable Integer id,
			@RequestBody AdminProductRequest request) {
		try {
			AdminProductResponse product = adminProductService.updateProduct(id, request);
			ApiResponse<AdminProductResponse> response = new ApiResponse<>(0, "Cập nhật sản phẩm thành công", product);
			return ResponseEntity.ok(response);
		} catch (Exception e) {
			throw new ApiException(500, "Lỗi khi cập nhật sản phẩm: " + e.getMessage());
		}
	}

	/**
	 * DELETE /api/admin/products/{id} Soft delete product (set isDeleted = true)
	 */
	@DeleteMapping("/{id}")
	public ResponseEntity<ApiResponse<String>> deleteProduct(@PathVariable Integer id) {
		try {
			adminProductService.deleteProduct(id);
			ApiResponse<String> response = new ApiResponse<>(0, "Xóa sản phẩm thành công", "Đã xóa sản phẩm ID: " + id);
			return ResponseEntity.ok(response);
		} catch (Exception e) {
			throw new ApiException(500, "Lỗi khi xóa sản phẩm: " + e.getMessage());
		}
	}

	/**
	 * DELETE /api/admin/products/{id}/permanent Hard delete product (permanently
	 * remove from database)
	 */
	@DeleteMapping("/{id}/permanent")
	public ResponseEntity<ApiResponse<String>> hardDeleteProduct(@PathVariable Integer id) {
		try {
			adminProductService.hardDeleteProduct(id);
			ApiResponse<String> response = new ApiResponse<>(0, "Xóa vĩnh viễn sản phẩm thành công",
					"Đã xóa vĩnh viễn sản phẩm ID: " + id);
			return ResponseEntity.ok(response);
		} catch (Exception e) {
			throw new ApiException(500, "Lỗi khi xóa vĩnh viễn sản phẩm: " + e.getMessage());
		}
	}

	/**
	 * PATCH /api/admin/products/{id}/toggle-status Toggle product active status
	 */
	@PatchMapping("/{id}/toggle-status")
	public ResponseEntity<ApiResponse<AdminProductResponse>> toggleProductStatus(@PathVariable Integer id) {
		try {
			AdminProductResponse product = adminProductService.toggleProductStatus(id);
			ApiResponse<AdminProductResponse> response = new ApiResponse<>(0,
					"Đã thay đổi trạng thái sản phẩm thành công", product);
			return ResponseEntity.ok(response);
		} catch (Exception e) {
			throw new ApiException(500, "Lỗi khi thay đổi trạng thái sản phẩm: " + e.getMessage());
		}
	}

	/**
	 * PATCH /api/admin/products/{id}/featured Update product active status Request
	 * body: { "isActive": true/false }
	 */
	@PatchMapping("/{id}/featured")
	public ResponseEntity<ApiResponse<AdminProductResponse>> toggleProductFeatured(@PathVariable Integer id) {
		try {

			AdminProductResponse product = adminProductService.toggleProductFeatured(id);
			ApiResponse<AdminProductResponse> response = new ApiResponse<>(0,
					"Đã cập nhật trạng thái sản phẩm thành công", product);
			return ResponseEntity.ok(response);
		} catch (ApiException e) {
			throw e;
		} catch (Exception e) {
			throw new ApiException(500, "Lỗi khi cập nhật trạng thái sản phẩm: " + e.getMessage());
		}
	}
}
