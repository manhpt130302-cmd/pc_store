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

import com.vti.admin.dto.AdminCustomerRequest;
import com.vti.admin.dto.AdminCustomerResponse;
import com.vti.admin.service.AdminCustomerService;
import com.vti.exception.ApiException;
import com.vti.exception.dto.ApiResponse;

@RestController
@RequestMapping("/api/admin/customers")
@PreAuthorize("hasRole('ADMIN')")
public class AdminCustomerController {

    @Autowired
    private AdminCustomerService adminCustomerService;

    /**
     * GET /api/admin/customers
     * Get all customers with pagination and filters
     * Query params:
     * - page: page number (default: 0)
     * - size: page size (default: 10)
     * - sort: sort field (default: userId)
     * - direction: sort direction ASC/DESC (default: DESC)
     * - search: search by email, firstName, lastName, phone
     * - isActive: filter by active status
     * - isEmailVerified: filter by email verified status
     * - gender: filter by gender
     */
    @GetMapping
    public ResponseEntity<ApiResponse<Page<AdminCustomerResponse>>> getAllCustomers(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "userId") String sort,
            @RequestParam(defaultValue = "DESC") String direction,
            @RequestParam(required = false) String search,
            @RequestParam(required = false) Boolean isActive,
            @RequestParam(required = false) Boolean isEmailVerified,
            @RequestParam(required = false) String gender) {

        try {
            Sort.Direction sortDirection = direction.equalsIgnoreCase("DESC")
                    ? Sort.Direction.DESC
                    : Sort.Direction.ASC;

            // Validate and sanitize sort field
            String validSortField = sort;
            java.util.Set<String> allowedSortFields = java.util.Set.of(
                    "userId", "email", "firstName", "lastName", "totalSpent", "createdAt");

            if (!allowedSortFields.contains(sort)) {
                validSortField = "userId";
            }

            Pageable pageable = PageRequest.of(page, size, Sort.by(sortDirection, validSortField));

            Page<AdminCustomerResponse> customers = adminCustomerService.getAllCustomers(
                    pageable, search, isActive, isEmailVerified, gender);

            ApiResponse<Page<AdminCustomerResponse>> response = new ApiResponse<>(
                    0, "Lấy danh sách khách hàng thành công", customers);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            System.err.println("Error getting customers: " + e.getMessage());
            e.printStackTrace();
            throw new ApiException(500, "Lỗi khi lấy danh sách khách hàng: " + e.getMessage());
        }
    }

    /**
     * GET /api/admin/customers/{id}
     * Get customer by ID
     */
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<AdminCustomerResponse>> getCustomerById(@PathVariable Integer id) {
        try {
            AdminCustomerResponse customer = adminCustomerService.getCustomerById(id);
            ApiResponse<AdminCustomerResponse> response = new ApiResponse<>(
                    0, "Lấy thông tin khách hàng thành công", customer);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            throw new ApiException(404, "Không tìm thấy khách hàng có ID: " + id);
        }
    }

    /**
     * POST /api/admin/customers
     * Create new customer
     */
    @PostMapping
    public ResponseEntity<ApiResponse<AdminCustomerResponse>> createCustomer(
            @RequestBody AdminCustomerRequest request) {
        try {
            AdminCustomerResponse customer = adminCustomerService.createCustomer(request);
            ApiResponse<AdminCustomerResponse> response = new ApiResponse<>(
                    0, "Tạo khách hàng thành công", customer);
            return ResponseEntity.status(HttpStatus.CREATED).body(response);
        } catch (Exception e) {
            throw new ApiException(500, "Lỗi khi tạo khách hàng: " + e.getMessage());
        }
    }

    /**
     * PUT /api/admin/customers/{id}
     * Update existing customer
     */
    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<AdminCustomerResponse>> updateCustomer(
            @PathVariable Integer id,
            @RequestBody AdminCustomerRequest request) {
        try {
            AdminCustomerResponse customer = adminCustomerService.updateCustomer(id, request);
            ApiResponse<AdminCustomerResponse> response = new ApiResponse<>(
                    0, "Cập nhật khách hàng thành công", customer);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            throw new ApiException(500, "Lỗi khi cập nhật khách hàng: " + e.getMessage());
        }
    }

    /**
     * DELETE /api/admin/customers/{id}
     * Soft delete customer (set isDeleted = true)
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<String>> deleteCustomer(@PathVariable Integer id) {
        try {
            adminCustomerService.deleteCustomer(id);
            ApiResponse<String> response = new ApiResponse<>(
                    0, "Xóa khách hàng thành công", "Đã xóa khách hàng ID: " + id);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            throw new ApiException(500, "Lỗi khi xóa khách hàng: " + e.getMessage());
        }
    }

    /**
     * PATCH /api/admin/customers/{id}/toggle-status
     * Toggle customer active status
     */
    @PatchMapping("/{id}/toggle-status")
    public ResponseEntity<ApiResponse<AdminCustomerResponse>> toggleCustomerStatus(@PathVariable Integer id) {
        try {
            AdminCustomerResponse customer = adminCustomerService.toggleCustomerStatus(id);
            ApiResponse<AdminCustomerResponse> response = new ApiResponse<>(
                    0, "Đã thay đổi trạng thái khách hàng thành công", customer);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            throw new ApiException(500, "Lỗi khi thay đổi trạng thái khách hàng: " + e.getMessage());
        }
    }
}

