package com.vti.customers.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.vti.customers.dto.CustomersRequest;
import com.vti.customers.dto.CustomersResponse;
import com.vti.customers.service.ICustomersService;
import com.vti.exception.ApiException;
import com.vti.exception.dto.ApiResponse;

@RestController
@RequestMapping("/api/customers")
@PreAuthorize("hasRole('CUSTOMER')")
public class CustomersController {

	@Autowired
	private ICustomersService customersService;

//	private final ICustomersService customersService;
//
//	public CustomersController(ICustomersService customersService) {
//		this.customersService = customersService;
//	}

	private String getEmail() {
		return SecurityContextHolder.getContext().getAuthentication().getName();
	}

	@GetMapping
	public ResponseEntity<ApiResponse<CustomersResponse>> showInForCustomer() {

		String email = getEmail();
		try {
			CustomersResponse customersResponse = customersService.showInForCustomer(email);

			ApiResponse<CustomersResponse> response = new ApiResponse<CustomersResponse>(0, "lấy dữ liệu thành công",
					customersResponse);

			return ResponseEntity.ok(response);
		} catch (Exception e) {
			throw new ApiException(404, e.getMessage());
		}

	}

	@PutMapping
	public ResponseEntity<ApiResponse<CustomersResponse>> updateInfor(@RequestBody CustomersRequest request) {
		String email = getEmail();
		try {
			CustomersResponse customersResponse = customersService.updateInfor(email, request);
			ApiResponse<CustomersResponse> response = new ApiResponse<CustomersResponse>(0,
					"update tài khoản thành công", customersResponse);
			return ResponseEntity.ok(response);
		} catch (Exception e) {
			throw new ApiException(404, e.getMessage());
		}

	}

	@PatchMapping
	public ResponseEntity<ApiResponse<CustomersResponse>> lookAccount() {
		String email = getEmail();
		try {
			CustomersResponse accoutlook = customersService.lookAccount(email);
			ApiResponse<CustomersResponse> response = new ApiResponse<CustomersResponse>(0, "khóa tài khoản thành công",
					accoutlook);
			return ResponseEntity.ok(response);
		} catch (Exception e) {
			throw new ApiException(404, e.getMessage());
		}

	}

}
