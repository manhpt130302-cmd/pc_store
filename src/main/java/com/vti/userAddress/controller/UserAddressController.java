package com.vti.userAddress.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.vti.exception.ApiException;
import com.vti.exception.dto.ApiResponse;
import com.vti.userAddress.dto.UserAddressResponse;
import com.vti.userAddress.form.UserAddressForm;
import com.vti.userAddress.service.IUserAddressService;

@RestController
@RequestMapping("/Address")
public class UserAddressController {
	@Autowired
	private IUserAddressService userAddressService;

	private String getEmail() {
		return SecurityContextHolder.getContext().getAuthentication().getName();
	}

	@PostMapping("/creat")
	public ResponseEntity<ApiResponse<UserAddressResponse>> creatAddress(@RequestBody UserAddressForm req) {
		String email = getEmail();
		try {
			UserAddressResponse userAddressResponse = userAddressService.creatAddress(email, req);
			ApiResponse<UserAddressResponse> response = new ApiResponse<UserAddressResponse>(0,
					"tạo mới Address thành công", userAddressResponse);
			return ResponseEntity.ok(response);
		} catch (Exception e) {
			throw new ApiException(404, e.getMessage());

		}

	}

	@PutMapping("/update")
	public ResponseEntity<ApiResponse<UserAddressResponse>> updateUserAddress(@RequestBody UserAddressForm req) {
		String email = getEmail();
		try {
			UserAddressResponse userAddressResponse = userAddressService.updateUserAddress(email, req);
			ApiResponse<UserAddressResponse> response = new ApiResponse<UserAddressResponse>(0, "update thành công",
					userAddressResponse);
			return ResponseEntity.ok(response);
		} catch (Exception e) {
			throw new ApiException(404, e.getMessage());

		}
	}

	@DeleteMapping("/delete")
	public ResponseEntity<ApiResponse<Boolean>> deleteUserAddress(@RequestBody UserAddressForm req) {
		String email = getEmail();
		try {
			boolean result = userAddressService.deleteUserAddress(email, req);
			if (result) {
				ApiResponse<Boolean> response = new ApiResponse<Boolean>(0, "delete thành công", null);
				return ResponseEntity.ok(response);
			} else {
				ApiResponse<Boolean> response = new ApiResponse<Boolean>(0, "delete không thành công", null);
				return ResponseEntity.ok(response);
			}

		} catch (Exception e) {
			throw new ApiException(404, e.getMessage());

		}
	}

	@GetMapping("all_address")
	public ResponseEntity<ApiResponse<List<UserAddressResponse>>> getAllAddress() {
		try {
			String email = getEmail();

			List<UserAddressResponse> listAddressResponses = userAddressService.getAllAddress(email);
			ApiResponse<List<UserAddressResponse>> response = new ApiResponse<List<UserAddressResponse>>(0, email,
					listAddressResponses);
			return ResponseEntity.ok(response);

		} catch (Exception e) {
			throw new ApiException(404, e.getMessage());
		}

	}

}
