package com.vti.admin.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.vti.admin.service.AdminCategoryService;
import com.vti.category.DTO.CategoryRequest;
import com.vti.category.DTO.CategoryResponse;
import com.vti.exception.ApiException;
import com.vti.exception.dto.ApiResponse;

@RequestMapping("/admin/api/categories")
@RestController
public class AdminCategoryController {
	@Autowired
	private AdminCategoryService adminCategoryService;

	private String getEmail() {
		return SecurityContextHolder.getContext().getAuthentication().getName();
	}

	@PostMapping("/create")
	public ResponseEntity<ApiResponse<CategoryResponse>> createCategory(@RequestBody CategoryRequest request) {
		try {
			String email = getEmail();
			CategoryResponse category = adminCategoryService.createCategory(request, email);
			ApiResponse<CategoryResponse> response = new ApiResponse<>(0, null, category);
			return ResponseEntity.ok().body(response);
		} catch (Exception e) {
			throw new ApiException(500, "Lỗi khi tạo danh mục: " + e.getMessage());
		}
	}

	@PutMapping("/{id}")
	public ResponseEntity<ApiResponse<CategoryResponse>> updateCategory(@PathVariable Integer id,
			@RequestBody CategoryRequest request) {
		try {
			String email = getEmail();
			CategoryResponse category = adminCategoryService.updateCategory(id, request, email);
			ApiResponse<CategoryResponse> response = new ApiResponse<>(0, null, category);
			return ResponseEntity.ok().body(response);
		} catch (Exception e) {
			throw new ApiException(500, "Lỗi khi sửa danh mục: " + e.getMessage());
		}
	}

	@DeleteMapping("/{id}")
	private ResponseEntity<ApiResponse<String>> deleteCategoryById(@PathVariable Integer id) {

		try {
			adminCategoryService.deleteCategoryById(id);
			ApiResponse<String> response = new ApiResponse<>(0, "Xóa danh mục thành công",
					"Đã xóa danh mục có ID: " + id);
			return ResponseEntity.ok(response);
		} catch (Exception e) {
			throw new ApiException(500, "Lỗi khi xóa danh mục: " + e.getMessage());
		}

	};

}
