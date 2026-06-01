package com.vti.auth.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.vti.auth.RegisterRequest;
import com.vti.auth.dto.AuthRequest;
import com.vti.auth.dto.AuthResponse;
import com.vti.auth.service.IAuthService;
import com.vti.exception.ApiException;
import com.vti.exception.dto.ApiResponse;

@RestController
@RequestMapping("/auth")
public class AuthController {
	@Autowired
	private IAuthService authService;

	@PostMapping(value = "/login", produces = "application/json")
	public ResponseEntity<ApiResponse<AuthResponse>> login(@RequestBody AuthRequest req) {

		try {
			AuthResponse authResponse = authService.login(req);
			ApiResponse<AuthResponse> response = new ApiResponse<>(0, "Đăng nhập thành công", authResponse);
			return ResponseEntity.ok(response);
		} catch (Exception e) {
			throw new ApiException(401, "Email hoặc mật khẩu không chính xác");
		}
	}

	@PostMapping("/register")
	public ResponseEntity<?> register(@RequestBody RegisterRequest req) {

		try {
			return ResponseEntity.ok(authService.register(req));

		} catch (Exception e) {
			throw new ApiException(404, "lỗi đăng ký: " + e.getMessage());
		}

	}

}
