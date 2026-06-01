package com.vti.admin.service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.vti.admin.dto.AdminDiscountRequest;
import com.vti.admin.dto.AdminDiscountResponse;
import com.vti.auth.repository.UserRepository;
import com.vti.discounts.repository.DiscountsRepository;
import com.vti.entity.Discount;
import com.vti.entity.User;

import jakarta.persistence.EntityNotFoundException;

@Service
@Transactional
public class AdminDiscountService {

	@Autowired
	private DiscountsRepository discountRepository;

	@Autowired
	private UserRepository userRepository;

	/**
	 * Get current authenticated admin email
	 */
	private String getCurrentAdminEmail() {
		return SecurityContextHolder.getContext().getAuthentication().getName();
	}

	/**
	 * Get current authenticated user
	 */
	private User getCurrentUser() {
		String email = getCurrentAdminEmail();
		return userRepository.findByEmail(email)
				.orElseThrow(() -> new EntityNotFoundException("User not found: " + email));
	}

	/**
	 * Map Discount entity to AdminVATResponse
	 */
	private AdminDiscountResponse mapToResponse(Discount discount) {
		return AdminDiscountResponse.builder().discountId(discount.getDiscountId()).code(discount.getCode())
				.name(discount.getCode()) // Use code as name since Discount doesn't have name field
				.description(discount.getDescription()).discountpercent(discount.getDiscountpercent())
				.startDate(discount.getStartdate()).endDate(discount.getEnddate()).isActive(discount.getIsActive())
				.isDefault(false) // Discount doesn't have isDefault field
				.createdAt(discount.getCreatedAt()).updatedAt(discount.getUpdatedAt())
				.createdById(discount.getCreatedBy() != null ? discount.getCreatedBy().getUserId() : null)
				.createdByEmail(discount.getCreatedBy() != null ? discount.getCreatedBy().getEmail() : null)
				.updatedById(discount.getUpdatedBy() != null ? discount.getUpdatedBy().getUserId() : null)
				.updatedByEmail(discount.getUpdatedBy() != null ? discount.getUpdatedBy().getEmail() : null).build();
	}

	/**
	 * Get all VATs with pagination and filters
	 */
	public Page<AdminDiscountResponse> getAllDiscounts(Pageable pageable, String search, Boolean isActive) {

		// Fetch all Discounts (using discounts table for VAT management)
		List<Discount> allDiscounts = discountRepository.findAll();

		// Apply filters
		List<Discount> filteredDiscounts = allDiscounts.stream().filter(discount -> {
			// Search filter (by code, description)
			if (search != null && !search.trim().isEmpty()) {
				String searchLower = search.toLowerCase();
				boolean matches = false;
				if (discount.getCode() != null && discount.getCode().toLowerCase().contains(searchLower)) {
					matches = true;
				}
				if (discount.getDescription() != null
						&& discount.getDescription().toLowerCase().contains(searchLower)) {
					matches = true;
				}
				if (!matches) {
					return false;
				}
			}

			// isActive filter
			if (isActive != null) {
				if (discount.getIsActive() == null || !discount.getIsActive().equals(isActive)) {
					return false;
				}
			}

			return true;
		}).collect(Collectors.toList());

		// Apply sorting
		if (pageable.getSort().isSorted()) {
			Sort.Order sortOrder = pageable.getSort().iterator().next();
			String property = sortOrder.getProperty();
			boolean ascending = sortOrder.getDirection().isAscending();

			filteredDiscounts.sort((d1, d2) -> {
				int result = 0;
				switch (property) {
				case "vatId":
					result = d1.getDiscountId().compareTo(d2.getDiscountId());
					break;
				case "code":
					result = (d1.getCode() != null && d2.getCode() != null)
							? d1.getCode().compareToIgnoreCase(d2.getCode())
							: 0;
					break;
				case "taxRate":
					result = (d1.getDiscountpercent() != null && d2.getDiscountpercent() != null)
							? d1.getDiscountpercent().compareTo(d2.getDiscountpercent())
							: 0;
					break;
				case "startDate":
					result = (d1.getStartdate() != null && d2.getStartdate() != null)
							? d1.getStartdate().compareTo(d2.getStartdate())
							: 0;
					break;
				case "createdAt":
					result = (d1.getCreatedAt() != null && d2.getCreatedAt() != null)
							? d1.getCreatedAt().compareTo(d2.getCreatedAt())
							: 0;
					break;
				default:
					result = 0;
				}
				return ascending ? result : -result;
			});
		}

		// Apply pagination
		int start = (int) pageable.getOffset();
		int end = Math.min((start + pageable.getPageSize()), filteredDiscounts.size());
		List<Discount> pagedDiscounts = filteredDiscounts.subList(start, end);

		List<AdminDiscountResponse> responseList = pagedDiscounts.stream().map(this::mapToResponse)
				.collect(Collectors.toList());

		return new PageImpl<>(responseList, pageable, filteredDiscounts.size());
	}

	/**
	 * Get VAT by ID
	 */
	public AdminDiscountResponse getDiscountById(Integer id) {
		Discount discount = discountRepository.findById(id)
				.orElseThrow(() -> new EntityNotFoundException("Discount not found with ID: " + id));
		return mapToResponse(discount);
	}

	/**
	 * Create new VAT (using Discount entity)
	 */
	public AdminDiscountResponse createDiscount(AdminDiscountRequest request) {
		// Check if code already exists
		if (discountRepository.findByCode(request.getCode()).isPresent()) {
			throw new IllegalArgumentException("Mã VAT đã tồn tại: " + request.getCode());
		}

		// Validate dates
		if (request.getStartDate() != null && request.getEndDate() != null) {
			if (request.getStartDate().isAfter(request.getEndDate())) {
				throw new IllegalArgumentException("Ngày bắt đầu phải trước ngày kết thúc");
			}
		}

		// Validate tax rate
		if (request.getDiscountpercent() != null) {
			if (request.getDiscountpercent().compareTo(java.math.BigDecimal.ZERO) < 0
					|| request.getDiscountpercent().compareTo(new java.math.BigDecimal("100")) > 0) {
				throw new IllegalArgumentException("% giảm giá phải từ 0 đến 100");
			}
		}

		User currentUser = getCurrentUser();
		LocalDateTime now = LocalDateTime.now();

		Discount discount = Discount.builder().code(request.getCode()).description(request.getDescription())
				.discountpercent(request.getDiscountpercent()).startdate(request.getStartDate())
				.enddate(request.getEndDate()).isActive(request.getIsActive() != null ? request.getIsActive() : true)
				.createdAt(now).updatedAt(now).createdBy(currentUser).updatedBy(currentUser).build();

		Discount savedDiscount = discountRepository.save(discount);
		return mapToResponse(savedDiscount);
	}

	/**
	 * Update existing VAT (using Discount entity)
	 */
	public AdminDiscountResponse updateDiscount(Integer id, AdminDiscountRequest request) {
		Discount discount = discountRepository.findById(id)
				.orElseThrow(() -> new EntityNotFoundException("VAT not found with ID: " + id));

		// Check if code already exists (excluding current discount)
		if (request.getCode() != null && !request.getCode().equals(discount.getCode())) {
			if (discountRepository.findByCode(request.getCode()).isPresent()) {
				throw new IllegalArgumentException("Mã VAT đã tồn tại: " + request.getCode());
			}
		}

		// Validate dates
		LocalDate startDate = request.getStartDate() != null ? request.getStartDate() : discount.getStartdate();
		LocalDate endDate = request.getEndDate() != null ? request.getEndDate() : discount.getEnddate();
		if (startDate != null && endDate != null) {
			if (startDate.isAfter(endDate)) {
				throw new IllegalArgumentException("Ngày bắt đầu phải trước ngày kết thúc");
			}
		}

		// Validate tax rate
		if (request.getDiscountpercent() != null) {
			if (request.getDiscountpercent().compareTo(java.math.BigDecimal.ZERO) < 0
					|| request.getDiscountpercent().compareTo(new java.math.BigDecimal("100")) > 0) {
				throw new IllegalArgumentException("Thuế suất phải từ 0 đến 100");
			}
		}

		User currentUser = getCurrentUser();

		// Update fields
		if (request.getCode() != null) {
			discount.setCode(request.getCode());
		}
		if (request.getDescription() != null) {
			discount.setDescription(request.getDescription());
		}
		if (request.getDiscountpercent() != null) {
			discount.setDiscountpercent(request.getDiscountpercent());
		}
		if (request.getStartDate() != null) {
			discount.setStartdate(request.getStartDate());
		}
		if (request.getEndDate() != null) {
			discount.setEnddate(request.getEndDate());
		}
		if (request.getIsActive() != null) {
			discount.setIsActive(request.getIsActive());
		}
		discount.setUpdatedAt(LocalDateTime.now());
		discount.setUpdatedBy(currentUser);

		Discount updatedDiscount = discountRepository.save(discount);
		return mapToResponse(updatedDiscount);
	}

	/**
	 * Delete VAT
	 */
	public void deleteDiscount(Integer id) {
		Discount discount = discountRepository.findById(id)
				.orElseThrow(() -> new EntityNotFoundException("VAT not found with ID: " + id));
		discountRepository.delete(discount);
	}

	/**
	 * Toggle VAT active status
	 */
	public AdminDiscountResponse toggleDiscountStatus(Integer id) {
		Discount discount = discountRepository.findById(id)
				.orElseThrow(() -> new EntityNotFoundException("VAT not found with ID: " + id));

		User currentUser = getCurrentUser();

		discount.setIsActive(!discount.getIsActive());
		discount.setUpdatedAt(LocalDateTime.now());
		discount.setUpdatedBy(currentUser);

		Discount updatedDiscount = discountRepository.save(discount);
		return mapToResponse(updatedDiscount);
	}
}
