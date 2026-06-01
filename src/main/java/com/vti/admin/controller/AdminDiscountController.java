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

import com.vti.admin.dto.AdminDiscountRequest;
import com.vti.admin.dto.AdminDiscountResponse;
import com.vti.admin.service.AdminDiscountService;
import com.vti.exception.ApiException;
import com.vti.exception.dto.ApiResponse;

@RestController
@RequestMapping("/api/admin/discounts")
@PreAuthorize("hasRole('ADMIN')")
public class AdminDiscountController {

	@Autowired
	private AdminDiscountService adminDiscountService;

	/**
	 * GET /api/admin/vats Get all VATs with pagination and filters Query params: -
	 * page: page number (default: 0) - size: page size (default: 10) - sort: sort
	 * field (default: vatId) - direction: sort direction ASC/DESC (default: DESC) -
	 * search: search by code, name, description - isActive: filter by active status
	 */
	@GetMapping
	public ResponseEntity<ApiResponse<Page<AdminDiscountResponse>>> getAllDiscounts(
			@RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "10") int size,
			@RequestParam(defaultValue = "vatId") String sort, @RequestParam(defaultValue = "DESC") String direction,
			@RequestParam(required = false) String search, @RequestParam(required = false) Boolean isActive) {

		try {
			Sort.Direction sortDirection = direction.equalsIgnoreCase("DESC") ? Sort.Direction.DESC
					: Sort.Direction.ASC;

			// Validate and sanitize sort field
			String validSortField = sort;
			java.util.Set<String> allowedSortFields = java.util.Set.of("vatId", "code", "name", "taxRate", "startDate",
					"createdAt");

			if (!allowedSortFields.contains(sort)) {
				validSortField = "vatId";
			}

			Pageable pageable = PageRequest.of(page, size, Sort.by(sortDirection, validSortField));

			Page<AdminDiscountResponse> vats = adminDiscountService.getAllDiscounts(pageable, search, isActive);

			ApiResponse<Page<AdminDiscountResponse>> response = new ApiResponse<>(0, "Lấy danh sách VAT thành công",
					vats);
			return ResponseEntity.ok(response);
		} catch (Exception e) {
			System.err.println("Error getting VATs: " + e.getMessage());
			e.printStackTrace();
			throw new ApiException(500, "Lỗi khi lấy danh sách VAT: " + e.getMessage());
		}
	}

	/**
	 * GET /api/admin/discounts/{id} Get discounts by ID
	 */
	@GetMapping("/{id}")
	public ResponseEntity<ApiResponse<AdminDiscountResponse>> getDiscountById(@PathVariable Integer id) {
		try {
			AdminDiscountResponse vat = adminDiscountService.getDiscountById(id);
			ApiResponse<AdminDiscountResponse> response = new ApiResponse<>(0, "Lấy thông tin VAT thành công", vat);
			return ResponseEntity.ok(response);
		} catch (Exception e) {
			throw new ApiException(404, "Không tìm thấy VAT có ID: " + id);
		}
	}

	/**
	 * POST /api/admin/discounts Create new VAT
	 */
	@PostMapping
	public ResponseEntity<ApiResponse<AdminDiscountResponse>> createDiscount(
			@RequestBody AdminDiscountRequest request) {
		try {
			AdminDiscountResponse vat = adminDiscountService.createDiscount(request);
			ApiResponse<AdminDiscountResponse> response = new ApiResponse<>(0, "Tạo Discount thành công", vat);
			return ResponseEntity.status(HttpStatus.CREATED).body(response);
		} catch (IllegalArgumentException e) {
			throw new ApiException(400, e.getMessage());
		} catch (Exception e) {
			throw new ApiException(500, "Lỗi khi tạo Discount: " + e.getMessage());
		}
	}

	/**
	 * PUT /api/admin/vats/{id} Update existing VAT
	 */
	@PutMapping("/{id}")
	public ResponseEntity<ApiResponse<AdminDiscountResponse>> updateDiscount(@PathVariable Integer id,
			@RequestBody AdminDiscountRequest request) {
		try {
			AdminDiscountResponse vat = adminDiscountService.updateDiscount(id, request);
			ApiResponse<AdminDiscountResponse> response = new ApiResponse<>(0, "Cập nhật Discount thành công", vat);
			return ResponseEntity.ok(response);
		} catch (IllegalArgumentException e) {
			throw new ApiException(400, e.getMessage());
		} catch (Exception e) {
			throw new ApiException(500, "Lỗi khi cập nhật Discount: " + e.getMessage());
		}
	}

	/**
	 * DELETE /api/admin/vats/{id} Delete VAT
	 */
	@DeleteMapping("/{id}")
	public ResponseEntity<ApiResponse<String>> deleteDiscount(@PathVariable Integer id) {
		try {
			adminDiscountService.deleteDiscount(id);
			ApiResponse<String> response = new ApiResponse<>(0, "Xóa Discount thành công", "Đã xóa Discount ID: " + id);
			return ResponseEntity.ok(response);
		} catch (Exception e) {
			throw new ApiException(500, "Lỗi khi xóa Discount: " + e.getMessage());
		}
	}

	/**
	 * PATCH /api/admin/vats/{id}/toggle-status Toggle VAT active status
	 */
	@PatchMapping("/{id}/toggle-status")
	public ResponseEntity<ApiResponse<AdminDiscountResponse>> toggleDiscountStatus(@PathVariable Integer id) {
		try {
			AdminDiscountResponse vat = adminDiscountService.toggleDiscountStatus(id);
			ApiResponse<AdminDiscountResponse> response = new ApiResponse<>(0, "Đã thay đổi trạng thái VAT thành công",
					vat);
			return ResponseEntity.ok(response);
		} catch (Exception e) {
			throw new ApiException(500, "Lỗi khi thay đổi trạng thái Discount: " + e.getMessage());
		}
	}
}
