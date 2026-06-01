package com.vti.config;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import com.vti.exception.ApiException;
import com.vti.exception.dto.ApiResponse;

@RestControllerAdvice
public class GlobalExceptionHandler {
	@ExceptionHandler(ApiException.class)
	public ResponseEntity<ApiResponse<Object>> handleApiException(ApiException ex) {
		ApiResponse<Object> response = new ApiResponse<>(ex.getErrorCode(), ex.getMessage(), null);
		return ResponseEntity.ok(response); // HTTP 200 nhưng errorCode != 0
	}
}
