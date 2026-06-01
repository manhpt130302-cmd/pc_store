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

import com.vti.admin.dto.AdminStaffRequest;
import com.vti.admin.dto.AdminStaffResponse;
import com.vti.admin.service.AdminStaffService;
import com.vti.exception.ApiException;
import com.vti.exception.dto.ApiResponse;

@RestController
@RequestMapping("/api/admin/staff")
@PreAuthorize("hasRole('ADMIN')")
public class AdminStaffController {

	@Autowired
	private AdminStaffService adminStaffService;

	/**
	 * GET /api/admin/staff Get all staff with pagination and filters Query params:
	 * - page: page number (default: 0) - size: page size (default: 10) - sort: sort
	 * field (default: userId) - direction: sort direction ASC/DESC (default: DESC)
	 * - search: search by email, employeeCode, fullName, phone - isActive: filter
	 * by active status - department: filter by department - position: filter by
	 * position
	 */
	@GetMapping
	public ResponseEntity<ApiResponse<Page<AdminStaffResponse>>> getAllStaff(@RequestParam(defaultValue = "0") int page,
			@RequestParam(defaultValue = "10") int size, @RequestParam(defaultValue = "userId") String sort,
			@RequestParam(defaultValue = "DESC") String direction, @RequestParam(required = false) String search,
			@RequestParam(required = false) Boolean isActive, @RequestParam(required = false) String department,
			@RequestParam(required = false) String position) {

		try {
			Sort.Direction sortDirection = direction.equalsIgnoreCase("DESC") ? Sort.Direction.DESC
					: Sort.Direction.ASC;

			// Validate and sanitize sort field
			String validSortField = sort;
			java.util.Set<String> allowedSortFields = java.util.Set.of("userId", "email", "employeeCode", "fullName",
					"department", "position", "createdAt");

			if (!allowedSortFields.contains(sort)) {
				validSortField = "userId";
			}

			Pageable pageable = PageRequest.of(page, size, Sort.by(sortDirection, validSortField));

			Page<AdminStaffResponse> staff = adminStaffService.getAllStaff(pageable, search, isActive, department,
					position);

			ApiResponse<Page<AdminStaffResponse>> response = new ApiResponse<>(0, "Lấy danh sách nhân viên thành công",
					staff);
			return ResponseEntity.ok(response);
		} catch (Exception e) {
			System.err.println("Error getting staff: " + e.getMessage());
			e.printStackTrace();
			throw new ApiException(500, "Lỗi khi lấy danh sách nhân viên: " + e.getMessage());
		}
	}

	/**
	 * GET /api/admin/staff/{id} Get staff by ID
	 */
	@GetMapping("/{id}")
	public ResponseEntity<ApiResponse<AdminStaffResponse>> getStaffById(@PathVariable Integer id) {
		try {
			AdminStaffResponse staff = adminStaffService.getStaffById(id);
			ApiResponse<AdminStaffResponse> response = new ApiResponse<>(0, "Lấy thông tin nhân viên thành công",
					staff);
			return ResponseEntity.ok(response);
		} catch (Exception e) {
			throw new ApiException(404, "Không tìm thấy nhân viên có ID: " + id);
		}
	}

	/**
	 * POST /api/admin/staff Create new staff
	 */
	@PostMapping
	public ResponseEntity<ApiResponse<AdminStaffResponse>> createStaff(@RequestBody AdminStaffRequest request) {
		try {
			AdminStaffResponse staff = adminStaffService.createStaff(request);
			ApiResponse<AdminStaffResponse> response = new ApiResponse<>(0, "Tạo nhân viên thành công", staff);
			return ResponseEntity.status(HttpStatus.CREATED).body(response);
		} catch (Exception e) {
			throw new ApiException(500, "Lỗi khi tạo nhân viên: " + e.getMessage());
		}
	}

	/**
	 * PUT /api/admin/staff/{id} Update existing staff
	 */
	@PutMapping("/{id}")
	public ResponseEntity<ApiResponse<AdminStaffResponse>> updateStaff(@PathVariable Integer id,
			@RequestBody AdminStaffRequest request) {
		try {
			AdminStaffResponse staff = adminStaffService.updateStaff(id, request);
			ApiResponse<AdminStaffResponse> response = new ApiResponse<>(0, "Cập nhật nhân viên thành công", staff);
			return ResponseEntity.ok(response);
		} catch (Exception e) {
			throw new ApiException(500, "Lỗi khi cập nhật nhân viên: " + e.getMessage());
		}
	}

	/**
	 * DELETE /api/admin/staff/{id} Soft delete staff (set isDeleted = true)
	 */
	@DeleteMapping("/{id}")
	public ResponseEntity<ApiResponse<String>> deleteStaff(@PathVariable Integer id) {
		try {
			adminStaffService.deleteStaff(id);
			ApiResponse<String> response = new ApiResponse<>(0, "Xóa nhân viên thành công",
					"Đã xóa nhân viên ID: " + id);
			return ResponseEntity.ok(response);
		} catch (Exception e) {
			throw new ApiException(500, "Lỗi khi xóa nhân viên: " + e.getMessage());
		}
	}

	/**
	 * PATCH /api/admin/staff/{id}/toggle-status Toggle staff active status
	 */
	@PatchMapping("/{id}/toggle-status")
	public ResponseEntity<ApiResponse<AdminStaffResponse>> toggleStaffStatus(@PathVariable Integer id) {
		try {
			AdminStaffResponse staff = adminStaffService.toggleStaffStatus(id);
			ApiResponse<AdminStaffResponse> response = new ApiResponse<>(0,
					"Đã thay đổi trạng thái nhân viên thành công", staff);
			return ResponseEntity.ok(response);
		} catch (Exception e) {
			throw new ApiException(500, "Lỗi khi thay đổi trạng thái nhân viên: " + e.getMessage());
		}
	}

	@PostMapping("/creat/admin")
	public ResponseEntity<ApiResponse<AdminStaffResponse>> createAdmin(@RequestBody AdminStaffRequest request) {
		try {
			AdminStaffResponse staff = adminStaffService.createAdmin(request);
			ApiResponse<AdminStaffResponse> response = new ApiResponse<>(0, "Creat admin success", staff);
			return ResponseEntity.status(HttpStatus.CREATED).body(response);
		} catch (Exception e) {
			throw new ApiException(500, "lỗi tạo admin " + e.getMessage());
		}
	}
}
