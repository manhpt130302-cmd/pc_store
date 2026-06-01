package com.vti.admin.controller;

import java.time.LocalDateTime;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.vti.admin.dto.AdminOrderResponse;
import com.vti.admin.dto.UpdateOrderStatusRequest;
import com.vti.admin.dto.UpdatePaymentStatusRequest;
import com.vti.admin.dto.UpdateWarehouseStatusRequest;
import com.vti.admin.service.AdminOrderService;
import com.vti.exception.ApiException;
import com.vti.exception.dto.ApiResponse;

@RestController
@RequestMapping("/api/admin/orders")
@PreAuthorize("hasRole('ADMIN')")
public class AdminOrderController {

	@Autowired
	private AdminOrderService adminOrderService;

	/**
	 * GET /api/admin/orders Get all orders with pagination and filters Query
	 * params: - page: page number (default: 0) - size: page size (default: 10) -
	 * sort: sort field (default: orderId) - direction: sort direction ASC/DESC
	 * (default: DESC) - search: search by order ID, user email, recipient name,
	 * phone - status: filter by order status (NEW, PENDING_PAYMENT, PROCESSING,
	 * SHIPPED, COMPLETED, CANCELLED, RETURNED) - paymentStatus: filter by payment
	 * status (PENDING, PAID, FAILED) - warehouseStatus: filter by warehouse status
	 * (PENDING_PICK, PICKING, PACKING, READY_TO_SHIP, PICKED_UP) - userEmail:
	 * filter by user email - startDate: filter by start date (format:
	 * yyyy-MM-ddTHH:mm:ss) - endDate: filter by end date (format:
	 * yyyy-MM-ddTHH:mm:ss)
	 */
	@GetMapping
	public ResponseEntity<ApiResponse<Page<AdminOrderResponse>>> getAllOrders(
			@RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "10") int size,
			@RequestParam(defaultValue = "orderId") String sort, @RequestParam(defaultValue = "DESC") String direction,
			@RequestParam(required = false) String search, @RequestParam(required = false) String status,
			@RequestParam(required = false) String paymentStatus,
			@RequestParam(required = false) String warehouseStatus, @RequestParam(required = false) String userEmail,
			@RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startDate,
			@RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endDate) {

		try {
			Sort.Direction sortDirection = direction.equalsIgnoreCase("DESC") ? Sort.Direction.DESC
					: Sort.Direction.ASC;

			// Validate and sanitize sort field
			String validSortField = sort;
			java.util.Set<String> allowedSortFields = java.util.Set.of("orderId", "createdAt", "finalamount", "status");

			if (!allowedSortFields.contains(sort)) {
				validSortField = "orderId"; // Default to orderId if invalid
			}

			Pageable pageable = PageRequest.of(page, size, Sort.by(sortDirection, validSortField));

			Page<AdminOrderResponse> orders = adminOrderService.getAllOrders(pageable, search, status, paymentStatus,
					warehouseStatus, userEmail, startDate, endDate);

			ApiResponse<Page<AdminOrderResponse>> response = new ApiResponse<>(0, "Lấy danh sách đơn hàng thành công",
					orders);
			return ResponseEntity.ok(response);
		} catch (Exception e) {
			System.err.println("Error getting orders: " + e.getMessage());
			e.printStackTrace();
			throw new ApiException(500, "Lỗi khi lấy danh sách đơn hàng: " + e.getMessage());
		}
	}

	/**
	 * GET /api/admin/orders/{id} Get order by ID
	 */
	@GetMapping("/{id}")
	public ResponseEntity<ApiResponse<AdminOrderResponse>> getOrderById(@PathVariable Integer id) {
		try {
			AdminOrderResponse order = adminOrderService.getOrderById(id);
			ApiResponse<AdminOrderResponse> response = new ApiResponse<>(0, "Lấy đơn hàng thành công", order);
			return ResponseEntity.ok(response);
		} catch (Exception e) {
			throw new ApiException(404, "Không tìm thấy đơn hàng có ID: " + id);
		}
	}

	/**
	 * PATCH /api/admin/orders/{id}/status Update order status Request body: {
	 * "status": "PROCESSING", "reason": "Optional reason" }
	 */
	@PatchMapping("/{id}/status")
	public ResponseEntity<ApiResponse<AdminOrderResponse>> updateOrderStatus(@PathVariable Integer id,
			@RequestBody UpdateOrderStatusRequest request) {
		try {
			if (request.getStatus() == null || request.getStatus().trim().isEmpty()) {
				throw new ApiException(400, "Trường status không được để trống");
			}

			AdminOrderResponse order = adminOrderService.updateOrderStatus(id, request);
			ApiResponse<AdminOrderResponse> response = new ApiResponse<>(0,
					"Đã cập nhật trạng thái đơn hàng thành công", order);
			return ResponseEntity.ok(response);
		} catch (IllegalArgumentException e) {
			throw new ApiException(400, e.getMessage());
		} catch (ApiException e) {
			throw e;
		} catch (Exception e) {
			throw new ApiException(500, "Lỗi khi cập nhật trạng thái đơn hàng: " + e.getMessage());
		}
	}

	/**
	 * PATCH /api/admin/orders/{id}/payment-status Update payment status Request
	 * body: { "paymentStatus": "PAID", "reason": "Optional reason" }
	 */
	@PatchMapping("/{id}/payment-status")
	public ResponseEntity<ApiResponse<AdminOrderResponse>> updatePaymentStatus(@PathVariable Integer id,
			@RequestBody UpdatePaymentStatusRequest request) {
		try {
			if (request.getPaymentStatus() == null || request.getPaymentStatus().trim().isEmpty()) {
				throw new ApiException(400, "Trường paymentStatus không được để trống");
			}

			AdminOrderResponse order = adminOrderService.updatePaymentStatus(id, request);
			ApiResponse<AdminOrderResponse> response = new ApiResponse<>(0,
					"Đã cập nhật trạng thái thanh toán thành công", order);
			return ResponseEntity.ok(response);
		} catch (IllegalArgumentException e) {
			throw new ApiException(400, e.getMessage());
		} catch (ApiException e) {
			throw e;
		} catch (Exception e) {
			throw new ApiException(500, "Lỗi khi cập nhật trạng thái thanh toán: " + e.getMessage());
		}
	}

	/**
	 * PATCH /api/admin/orders/{id}/warehouse-status Update warehouse status Request
	 * body: { "warehouseStatus": "PICKING", "reason": "Optional reason" }
	 */
	@PatchMapping("/{id}/warehouse-status")
	public ResponseEntity<ApiResponse<AdminOrderResponse>> updateWarehouseStatus(@PathVariable Integer id,
			@RequestBody UpdateWarehouseStatusRequest request) {
		try {
			if (request.getWarehouseStatus() == null || request.getWarehouseStatus().trim().isEmpty()) {
				throw new ApiException(400, "Trường warehouseStatus không được để trống");
			}

			AdminOrderResponse order = adminOrderService.updateWarehouseStatus(id, request);
			ApiResponse<AdminOrderResponse> response = new ApiResponse<>(0, "Đã cập nhật trạng thái kho thành công",
					order);
			return ResponseEntity.ok(response);
		} catch (IllegalArgumentException e) {
			throw new ApiException(400, e.getMessage());
		} catch (ApiException e) {
			throw e;
		} catch (Exception e) {
			throw new ApiException(500, "Lỗi khi cập nhật trạng thái kho: " + e.getMessage());
		}
	}
}
