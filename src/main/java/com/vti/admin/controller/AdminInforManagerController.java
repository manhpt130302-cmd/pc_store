package com.vti.admin.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.vti.admin.dto.AdminStaffRequest;
import com.vti.admin.dto.AdminStaffResponse;
import com.vti.admin.service.AdminInforManagerService;
import com.vti.exception.ApiException;
import com.vti.exception.dto.ApiResponse;

@RestController
@RequestMapping("/api/admin/infor")
@PreAuthorize("hasRole('ADMIN')")
public class AdminInforManagerController {
	@Autowired
	private AdminInforManagerService adminInforManagerService;

	@GetMapping
	public ResponseEntity<ApiResponse<AdminStaffResponse>> getInforAdmin() {

		try {
			AdminStaffResponse adminStaffResponse = adminInforManagerService.getInforAdmin();
			ApiResponse<AdminStaffResponse> response = new ApiResponse<AdminStaffResponse>(0, null, adminStaffResponse);
			return ResponseEntity.ok(response);
		} catch (Exception e) {
			throw new ApiException(404, e.getMessage());
		}

	}

	@PutMapping
	public ResponseEntity<ApiResponse<AdminStaffResponse>> updateInforAdmin(
			@RequestBody AdminStaffRequest adminUpdateReq) {

		try {
			AdminStaffResponse adminStaffResponse = adminInforManagerService.updateInforAdmin(adminUpdateReq);
			ApiResponse<AdminStaffResponse> response = new ApiResponse<AdminStaffResponse>(0, null, adminStaffResponse);
			return ResponseEntity.ok(response);
		} catch (Exception e) {
			throw new ApiException(404, e.getMessage());
		}

	}

	@PatchMapping
	public ResponseEntity<ApiResponse<AdminStaffResponse>> toggleAdminStatus() {

		try {
			AdminStaffResponse adminStaffResponse = adminInforManagerService.toggleAdminStatus();
			ApiResponse<AdminStaffResponse> response = new ApiResponse<AdminStaffResponse>(0, null, adminStaffResponse);
			return ResponseEntity.ok(response);
		} catch (Exception e) {
			throw new ApiException(404, e.getMessage());
		}

	}

}
