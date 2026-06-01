package com.vti.admin.service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.vti.admin.dto.AdminStaffRequest;
import com.vti.admin.dto.AdminStaffResponse;
import com.vti.admin.repository.StaffRepository;
import com.vti.auth.repository.UserRepository;
import com.vti.entity.Role;
import com.vti.entity.Staff;
import com.vti.entity.User;

import jakarta.persistence.EntityNotFoundException;

@Service
@Transactional
public class AdminStaffService {

	@Autowired
	private StaffRepository staffRepository;

	@Autowired
	private UserRepository userRepository;

	@Autowired
	private PasswordEncoder passwordEncoder;

	/**
	 * Get current authenticated admin email
	 */
	private String getCurrentAdminEmail() {
		return SecurityContextHolder.getContext().getAuthentication().getName();
	}

	/**
	 * Map Staff entity to AdminStaffResponse
	 */
	public AdminStaffResponse mapToResponse(Staff staff) {
		User user = staff.getUser();
		return AdminStaffResponse.builder().userId(user.getUserId()).email(user.getEmail())
				.role(user.getRole() != null ? user.getRole().toString() : null)
				.isEmailVerified(user.getIsEmailVerified()).isActive(user.getIsActive()).isDeleted(user.getIsDeleted())
				.employeeCode(staff.getEmployeeCode()).fullName(staff.getFullName()).phone(staff.getPhone())
				.department(staff.getDepartment()).position(staff.getPosition()).hireDate(staff.getHireDate())
				.managerId(staff.getManager() != null ? staff.getManager().getUserId() : null)
				.managerEmail(staff.getManager() != null ? staff.getManager().getEmail() : null)
				.managerName(staff.getManager() != null ? staff.getManager().getEmail() : null)
				.createdAt(staff.getCreatedAt()).updatedAt(staff.getUpdatedAt())
				.createdById(staff.getCreatedBy() != null ? staff.getCreatedBy().getUserId() : null)
				.createdByEmail(staff.getCreatedBy() != null ? staff.getCreatedBy().getEmail() : null)
				.updatedById(staff.getUpdatedBy() != null ? staff.getUpdatedBy().getUserId() : null)
				.updatedByEmail(staff.getUpdatedBy() != null ? staff.getUpdatedBy().getEmail() : null).build();
	}

	/**
	 * Get all staff with pagination and filters
	 */
	public Page<AdminStaffResponse> getAllStaff(Pageable pageable, String search, Boolean isActive, String department,
			String position) {

		// Fetch all staff
		List<Staff> allStaff = staffRepository.findAll();

		// Apply filters
		List<Staff> filteredStaff = allStaff.stream().filter(staff -> {
			User user = staff.getUser();

			// Search filter (by email, employeeCode, fullName, phone)
			if (search != null && !search.trim().isEmpty()) {
				String searchLower = search.toLowerCase();
				boolean matches = false;
				if (user.getEmail() != null && user.getEmail().toLowerCase().contains(searchLower)) {
					matches = true;
				}
				if (staff.getEmployeeCode() != null && staff.getEmployeeCode().toLowerCase().contains(searchLower)) {
					matches = true;
				}
				if (staff.getFullName() != null && staff.getFullName().toLowerCase().contains(searchLower)) {
					matches = true;
				}
				if (staff.getPhone() != null && staff.getPhone().contains(search)) {
					matches = true;
				}
				if (!matches) {
					return false;
				}
			}

			// isActive filter
			if (isActive != null) {
				if (user.getIsActive() == null || !user.getIsActive().equals(isActive)) {
					return false;
				}
			}

			// Department filter
			if (department != null && !department.trim().isEmpty()) {
				if (staff.getDepartment() == null || !staff.getDepartment().equalsIgnoreCase(department)) {
					return false;
				}
			}

			// Position filter
			if (position != null && !position.trim().isEmpty()) {
				if (staff.getPosition() == null || !staff.getPosition().equalsIgnoreCase(position)) {
					return false;
				}
			}

			// Only show non-deleted staff
			if (user.getIsDeleted() != null && user.getIsDeleted()) {
				return false;
			}

			return true;
		}).collect(Collectors.toList());

		// Apply sorting
		if (pageable.getSort().isSorted()) {
			Sort.Order sortOrder = pageable.getSort().iterator().next();
			String property = sortOrder.getProperty();
			Sort.Direction direction = sortOrder.getDirection();

			filteredStaff.sort((a, b) -> {
				int result = 0;
				User userA = a.getUser();
				User userB = b.getUser();

				switch (property) {
				case "userId":
					result = Integer.compare(userA.getUserId() != null ? userA.getUserId() : 0,
							userB.getUserId() != null ? userB.getUserId() : 0);
					break;
				case "email":
					result = (userA.getEmail() != null ? userA.getEmail() : "")
							.compareTo(userB.getEmail() != null ? userB.getEmail() : "");
					break;
				case "employeeCode":
					result = (a.getEmployeeCode() != null ? a.getEmployeeCode() : "")
							.compareTo(b.getEmployeeCode() != null ? b.getEmployeeCode() : "");
					break;
				case "fullName":
					result = (a.getFullName() != null ? a.getFullName() : "")
							.compareTo(b.getFullName() != null ? b.getFullName() : "");
					break;
				case "department":
					result = (a.getDepartment() != null ? a.getDepartment() : "")
							.compareTo(b.getDepartment() != null ? b.getDepartment() : "");
					break;
				case "position":
					result = (a.getPosition() != null ? a.getPosition() : "")
							.compareTo(b.getPosition() != null ? b.getPosition() : "");
					break;
				case "createdAt":
					if (a.getCreatedAt() == null && b.getCreatedAt() == null)
						result = 0;
					else if (a.getCreatedAt() == null)
						result = -1;
					else if (b.getCreatedAt() == null)
						result = 1;
					else
						result = a.getCreatedAt().compareTo(b.getCreatedAt());
					break;
				default:
					result = 0;
				}
				return direction.isAscending() ? result : -result;
			});
		}

		// Apply pagination
		int page = pageable.getPageNumber();
		int size = pageable.getPageSize();
		int start = page * size;
		int end = Math.min(start + size, filteredStaff.size());

		List<Staff> paginatedStaff = start < filteredStaff.size() ? filteredStaff.subList(start, end)
				: new ArrayList<>();

		// Convert to DTOs
		List<AdminStaffResponse> responses = paginatedStaff.stream().map(this::mapToResponse)
				.collect(Collectors.toList());

		return new PageImpl<>(responses, pageable, filteredStaff.size());
	}

	/**
	 * Get staff by ID
	 */
	public AdminStaffResponse getStaffById(Integer id) {
		Staff staff = staffRepository.findById(id)
				.orElseThrow(() -> new EntityNotFoundException("Không tìm thấy nhân viên có ID: " + id));
		return mapToResponse(staff);
	}

	/**
	 * Create new staff
	 */
	@Transactional
	public AdminStaffResponse createStaff(AdminStaffRequest request) {
		// Check if email already exists
		if (userRepository.existsByEmail(request.getEmail())) {
			throw new RuntimeException("Email đã tồn tại: " + request.getEmail());
		}

		// Check if employeeCode already exists
//		if (staffRepository.findByEmployeeCode(request.getEmployeeCode()).isPresent()) {
//			throw new RuntimeException("Mã nhân viên đã tồn tại: " + request.getEmployeeCode());
//		}

		// Get current admin
		String adminEmail = getCurrentAdminEmail();
		User admin = userRepository.findByEmail(adminEmail)
				.orElseThrow(() -> new EntityNotFoundException("Không tìm thấy admin: " + adminEmail));

		// Get manager if provided
		User manager = null;
		if (request.getManagerId() != null) {
			manager = userRepository.findById(request.getManagerId()).orElseThrow(
					() -> new EntityNotFoundException("Không tìm thấy manager có ID: " + request.getManagerId()));
		}

		// Create User
		User user = User.builder().email(request.getEmail())
				.passwordHash(passwordEncoder.encode(request.getPassword() != null ? request.getPassword() : "123456"))
				.role(Role.STAFF).isActive(request.getIsActive() != null ? request.getIsActive() : true)
				.isEmailVerified(true).isDeleted(false).createdAt(LocalDateTime.now()).updatedAt(LocalDateTime.now())
				.createdBy(admin).build();

		user = userRepository.save(user);

		// Create Staff
		Staff staff = Staff.builder().user(user).employeeCode("EMP" + String.format("%d", user.getUserId()))
				.fullName(request.getFullName()).phone(request.getPhone()).department(request.getDepartment())
				.position(request.getPosition()).hireDate(request.getHireDate()).manager(manager)
				.createdAt(LocalDateTime.now()).updatedAt(LocalDateTime.now()).createdBy(admin).build();

		staff = staffRepository.save(staff);
		return mapToResponse(staff);
	}

	/**
	 * Update staff
	 */
	@Transactional
	public AdminStaffResponse updateStaff(Integer id, AdminStaffRequest request) {
		Staff staff = staffRepository.findById(id)
				.orElseThrow(() -> new EntityNotFoundException("Không tìm thấy nhân viên có ID: " + id));

		User user = staff.getUser();
		String adminEmail = getCurrentAdminEmail();
		User admin = userRepository.findByEmail(adminEmail)
				.orElseThrow(() -> new EntityNotFoundException("Không tìm thấy admin: " + adminEmail));

		// Update User if email changed
		if (request.getEmail() != null && !request.getEmail().equals(user.getEmail())) {
			if (userRepository.existsByEmail(request.getEmail())) {
				throw new RuntimeException("Email đã tồn tại: " + request.getEmail());
			}
			user.setEmail(request.getEmail());
		}

		// Update password if provided
		if (request.getPassword() != null && !request.getPassword().trim().isEmpty()) {
			user.setPasswordHash(passwordEncoder.encode(request.getPassword()));
		}

		if (request.getIsActive() != null) {
			user.setIsActive(request.getIsActive());
		}
		user.setUpdatedAt(LocalDateTime.now());
		user.setUpdatedBy(admin);
		user = userRepository.save(user);

		// Update Staff
		if (request.getEmployeeCode() != null && !request.getEmployeeCode().equals(staff.getEmployeeCode())) {
			if (staffRepository.findByEmployeeCode(request.getEmployeeCode()).isPresent()) {
				throw new RuntimeException("Mã nhân viên đã tồn tại: " + request.getEmployeeCode());
			}
			staff.setEmployeeCode(request.getEmployeeCode());
		}
		if (request.getFullName() != null) {
			staff.setFullName(request.getFullName());
		}
		if (request.getPhone() != null) {
			String newPhone = request.getPhone().trim();

			if (!Objects.equals(newPhone, staff.getPhone())) {
				if (staffRepository.existsByPhoneAndUserIdNot(newPhone, staff.getUserId())) {
					throw new RuntimeException("Exists phone number");
				}
				staff.setPhone(request.getPhone());
			}

		}
		if (request.getDepartment() != null) {
			staff.setDepartment(request.getDepartment());
		}
		if (request.getPosition() != null) {
			staff.setPosition(request.getPosition());
		}
		if (request.getHireDate() != null) {
			staff.setHireDate(request.getHireDate());
		}
		if (request.getManagerId() != null) {
			User manager = userRepository.findById(request.getManagerId()).orElseThrow(
					() -> new EntityNotFoundException("Không tìm thấy manager có ID: " + request.getManagerId()));
			staff.setManager(manager);
		} else if (request.getManagerId() == null && staff.getManager() != null) {
			// Clear manager if null is explicitly provided
			staff.setManager(null);
		}
		staff.setUpdatedAt(LocalDateTime.now());
		staff.setUpdatedBy(admin);
		staff = staffRepository.save(staff);

		return mapToResponse(staff);
	}

	/**
	 * Delete staff (soft delete)
	 */
	@Transactional
	public void deleteStaff(Integer id) {
		Staff staff = staffRepository.findById(id)
				.orElseThrow(() -> new EntityNotFoundException("Không tìm thấy nhân viên có ID: " + id));

		User user = staff.getUser();
		String adminEmail = getCurrentAdminEmail();
		User admin = userRepository.findByEmail(adminEmail)
				.orElseThrow(() -> new EntityNotFoundException("Không tìm thấy admin: " + adminEmail));

		user.setIsDeleted(true);
		user.setUpdatedAt(LocalDateTime.now());
		user.setUpdatedBy(admin);
		userRepository.save(user);
	}

	/**
	 * Toggle staff active status
	 */
	@Transactional
	public AdminStaffResponse toggleStaffStatus(Integer id) {
		Staff staff = staffRepository.findById(id)
				.orElseThrow(() -> new EntityNotFoundException("Không tìm thấy nhân viên có ID: " + id));

		User user = staff.getUser();
		String adminEmail = getCurrentAdminEmail();
		User admin = userRepository.findByEmail(adminEmail)
				.orElseThrow(() -> new EntityNotFoundException("Không tìm thấy admin: " + adminEmail));

		user.setIsActive(!(user.getIsActive() != null && user.getIsActive()));
		user.setUpdatedAt(LocalDateTime.now());
		user.setUpdatedBy(admin);
		user = userRepository.save(user);

		return mapToResponse(staff);
	}

	public AdminStaffResponse createAdmin(AdminStaffRequest request) {
		// TODO Auto-generated method stub
		return null;
	}
}
