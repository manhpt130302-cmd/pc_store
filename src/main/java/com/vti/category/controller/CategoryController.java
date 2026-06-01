package com.vti.category.controller;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.vti.category.DTO.CategoryResponse;
import com.vti.category.repository.CategoryRepository;
import com.vti.entity.Category;
import com.vti.exception.ApiException;
import com.vti.exception.dto.ApiResponse;

import lombok.RequiredArgsConstructor;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/categories")
public class CategoryController {

	@Autowired
	private CategoryRepository categoryRepository;

	@GetMapping
	public ResponseEntity<ApiResponse<List<CategoryResponse>>> getAllCategories() {
		try {
			List<Category> categories = categoryRepository.findAll().stream()
					.filter(cat -> cat.getIsDeleted() == null || !cat.getIsDeleted()).collect(Collectors.toList());

			List<CategoryResponse> response = categories.stream()
					.map(cat -> new CategoryResponse(cat.getCategoryId(), cat.getCategoryName()))
					.collect(Collectors.toList());

			ApiResponse<List<CategoryResponse>> apiResponse = new ApiResponse<>(0, "lấy thành công danh mục", response);
			return ResponseEntity.ok(apiResponse);

		} catch (Exception e) {
			throw new ApiException(401, "lỗi lấy danh mục");
		}

	}

	// Simple DTO for category response
//	public static class CategoryResponse {
//		private Integer categoryId;
//		private String categoryName;
//
//		public CategoryResponse(Integer categoryId, String categoryName) {
//			this.categoryId = categoryId;
//			this.categoryName = categoryName;
//		}
//
//		public Integer getCategoryId() {
//			return categoryId;
//		}
//
//		public void setCategoryId(Integer categoryId) {
//			this.categoryId = categoryId;
//		}
//
//		public String getCategoryName() {
//			return categoryName;
//		}
//
//		public void setCategoryName(String categoryName) {
//			this.categoryName = categoryName;
//		}
//	}
}
