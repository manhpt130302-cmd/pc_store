package com.vti.order.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.vti.exception.ApiException;
import com.vti.exception.dto.ApiResponse;
import com.vti.order.dto.CheckDiscoutResponse;
import com.vti.order.dto.OrderResponse;
import com.vti.order.form.CheckDiscountFrom;
import com.vti.order.form.CreateOrderRequest;
import com.vti.order.service.IOrderService;

@RestController
@RequestMapping("/order")
public class OrderController {

	private String getEmail() {
		return SecurityContextHolder.getContext().getAuthentication().getName();
	}

	@Autowired
	private IOrderService orderService;

	@GetMapping("/check_discount")
	public ResponseEntity<ApiResponse<CheckDiscoutResponse>> checkDiscount(@RequestBody CheckDiscountFrom req) {
		try {
			CheckDiscoutResponse checkDiscoutResponse = orderService.checkDiscount(req);
			if (checkDiscoutResponse != null) {
				ApiResponse<CheckDiscoutResponse> response = new ApiResponse<CheckDiscoutResponse>(0,
						"Mã giảm giá tồn tại", checkDiscoutResponse);
				return ResponseEntity.ok(response);

			} else {
				ApiResponse<CheckDiscoutResponse> response = new ApiResponse<CheckDiscoutResponse>(0,
						"Mã giảm giá không tồn tại", checkDiscoutResponse);
				return ResponseEntity.ok(response);
			}

		} catch (Exception e) {
			throw new ApiException(0, e.getMessage());
		}

	}

	@GetMapping("/getallorder")
	ResponseEntity<ApiResponse<Page<OrderResponse>>> getAllOrder(Pageable pageable,
			@RequestParam(required = false) String search) {
		try {
			String email = getEmail();
			Page<OrderResponse> listOrderResponse = orderService.getAllOrder(email, pageable, search);
			ApiResponse<Page<OrderResponse>> response = new ApiResponse<Page<OrderResponse>>(0,
					"lấy danh sách đơn hàng thành công", listOrderResponse);

			return ResponseEntity.ok(response);
		} catch (Exception e) {
			throw new ApiException(404, "lỗi lấy dánh sách đơn" + e.getMessage());
		}

	}

	@PostMapping("/creatoder")
	public ResponseEntity<ApiResponse<OrderResponse>> creatOrder(@RequestBody CreateOrderRequest req) {
		try {
			String email = getEmail();
			OrderResponse orderResponse = orderService.creatOrder(email, req);
			ApiResponse<OrderResponse> response = new ApiResponse<OrderResponse>(0, "tạo đơn thành công",
					orderResponse);

			return ResponseEntity.ok(response);
		} catch (Exception e) {
			throw new ApiException(404, "lỗi tạo đơn" + e.getMessage());
		}

	}

	@DeleteMapping("/delete/{orderId}")

	public ResponseEntity<ApiResponse<String>> deleteOrder(@PathVariable Integer orderId) {
		try {
			String email = getEmail();
			orderService.deleteOrder(email, orderId);
			ApiResponse<String> response = new ApiResponse<String>(0, "xoá thành công  đơn hàng id:" + orderId, null);
			return ResponseEntity.ok(response);
		} catch (Exception e) {
			throw new ApiException(404, e.getMessage());
		}
	}
}
