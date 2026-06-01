package com.vti.cart.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.vti.cart.dto.CartItemResponse;
import com.vti.cart.dto.CartResponse;
import com.vti.cart.form.CartFrom;
import com.vti.cart.form.RemoveItemFrom;
import com.vti.cart.service.ICartService;
import com.vti.exception.ApiException;
import com.vti.exception.dto.ApiResponse;

@RestController
@RequestMapping("/cart")
public class CartController {

	private String getEmail() {
		return SecurityContextHolder.getContext().getAuthentication().getName();
	}

	@Autowired
	private ICartService cartService;

	@GetMapping("/getcartitem")
	public ResponseEntity<ApiResponse<Page<CartItemResponse>>> getallcartitem(Pageable pageable,
			@RequestParam(required = false) String search) {
		String email = getEmail();
		try {
			Page<CartItemResponse> listcartitemresponse = cartService.getallcartitem(email, pageable, search);

			ApiResponse<Page<CartItemResponse>> response = new ApiResponse<Page<CartItemResponse>>(0,
					"lấy item thành công", listcartitemresponse);
			return ResponseEntity.ok(response);

		} catch (Exception e) {
			throw new ApiException(1303, "lỗi lấy giỏ hàng");
			// TODO: handle exception
		}

	}

	@GetMapping("/getcart")
	public ResponseEntity<ApiResponse<CartResponse>> getMyCart() {
		String email = getEmail();
		try {
			ApiResponse<CartResponse> response = new ApiResponse<CartResponse>(0, "lấy giỏ hàng thành công",
					cartService.getMyCart(email));
			return ResponseEntity.ok(response);

		} catch (Exception e) {
			throw new ApiException(1303, "lỗi lấy gỏ hàng");
			// TODO: handle exception
		}

	}

	@PostMapping("/add")
	public ResponseEntity<ApiResponse<CartItemResponse>> addToCart(@RequestParam(name = "productId") Integer id) {
		String email = getEmail();
		try {
			ApiResponse<CartItemResponse> response = new ApiResponse<CartItemResponse>(0,
					"thêm mới thành công sản phẩm có id:" + id, cartService.addToCart(email, id));
			return ResponseEntity.ok(response);
		} catch (Exception e) {
			throw new ApiException(401, "lỗi thêm mới giỏ hàng");
			// TODO: handle exception
		}

	}

	@PutMapping("/update")
	public ResponseEntity<ApiResponse<CartItemResponse>> updateQuantity(@RequestBody CartFrom req) {
		String email = getEmail();
		try {
			CartItemResponse cartItemResponse = cartService.updateQuantity(email, req);
			ApiResponse<CartItemResponse> response = new ApiResponse<CartItemResponse>(0,
					"update thành công cartId:" + req.getCartId(), cartItemResponse);
			return ResponseEntity.ok(response);
		} catch (Exception e) {
			throw new ApiException(404, "update không thành công");
		}

	}

	@DeleteMapping("/remove")
	public ResponseEntity<ApiResponse<String>> removeItem(@RequestBody RemoveItemFrom reqFrom) {
		String email = getEmail();
		try {

			cartService.removeItem(email, reqFrom);
			ApiResponse<String> response = new ApiResponse<String>(0,
					"xoá thành công sản phẩm id:" + reqFrom.getProductId(), null);
			return ResponseEntity.ok(response);

		} catch (ApiException e) {
			throw new ApiException(404, "lỗi xoá sản phẩm");
		}

	}

	@DeleteMapping("/clear")
	public ResponseEntity<ApiResponse<String>> clearCart() {
		String email = getEmail();
		boolean is_result = cartService.clearCart(email);
		if (is_result) {
			ApiResponse<String> response = new ApiResponse<>(0, "xoá giỏ hàng thành công", null);
			return ResponseEntity.ok(response);
		} else {
			ApiResponse<String> response = new ApiResponse<>(404, "xoá giỏ hàng không công", null);
			return ResponseEntity.ok(response);
		}

	}

}
