package com.vti.admin.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.vti.auth.repository.UserRepository;
import com.vti.category.DTO.CategoryRequest;
import com.vti.category.DTO.CategoryResponse;
import com.vti.category.repository.CategoryRepository;
import com.vti.entity.Category;
import com.vti.entity.User;

import jakarta.persistence.EntityNotFoundException;

@Service
public class AdminCategoryService {
	@Autowired
	private CategoryRepository categoryRepository;

	@Autowired
	private UserRepository userRepository;

	private CategoryResponse conveCategoryResponse(Category category) {
		CategoryResponse categoryResponse = new CategoryResponse(category.getCategoryId(), category.getCategoryName());

		return categoryResponse;
	}

	public void deleteCategoryById(Integer id) {
		Category category = categoryRepository.findById(id)
				.orElseThrow(() -> new EntityNotFoundException("Discount not found with ID: " + id));
		categoryRepository.deleteById(category.getCategoryId());

	}

	public CategoryResponse createCategory(CategoryRequest request, String email) {
		User user = userRepository.findByEmail(email).orElseThrow(() -> new RuntimeException("not found user"));
		Category category = new Category();
		category.setCategoryName(request.getCategoryName());
//		category.setSlug(request.getSlug());
		categoryRepository.save(category);

		return conveCategoryResponse(category);
	}

	public CategoryResponse updateCategory(Integer id, CategoryRequest request, String email) {
		Category category = categoryRepository.findById(id)
				.orElseThrow(() -> new RuntimeException("not found category"));
		category.setCategoryName(request.getCategoryName());
		categoryRepository.save(category);
		return conveCategoryResponse(category);
	}

}
