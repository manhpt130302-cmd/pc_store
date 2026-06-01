package com.vti.admin.service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Objects;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.vti.admin.dto.AdminStaffRequest;
import com.vti.admin.dto.AdminStaffResponse;
import com.vti.admin.repository.StaffRepository;
import com.vti.auth.repository.UserRepository;
import com.vti.entity.Staff;
import com.vti.entity.User;

import jakarta.transaction.Transactional;

@Service
public class AdminInforManagerService {

	private String getEmail() {
		return SecurityContextHolder.getContext().getAuthentication().getName();
	}

	@Autowired
	private StaffRepository staffRepository;

	@Autowired
	private AdminStaffService adminStaffService;

	@Autowired
	private UserRepository userRepository;

	@Autowired
	private PasswordEncoder passwordEncoder;

	public AdminStaffResponse getInforAdmin() {
		String email = getEmail();
		User user = userRepository.findByEmail(email).orElseThrow(() -> new RuntimeException("not found user"));
		Staff admin = staffRepository.findByUser_Email(email).orElseGet(() -> {

			String employeeCode = "ADM" + String.format("%d", user.getUserId());
			Staff adminNew = new Staff();
			adminNew.setUser(user);
			adminNew.setEmployeeCode(employeeCode);
			adminNew.setHireDate(LocalDate.now());
			staffRepository.save(adminNew);
			return adminNew;

		});

		AdminStaffResponse adminStaffResponse = adminStaffService.mapToResponse(admin);
		return adminStaffResponse;
	}

	@Transactional
	public AdminStaffResponse updateInforAdmin(AdminStaffRequest req) {
		String email = getEmail();
		Staff adminUpdate = staffRepository.findByUser_Email(email)
				.orElseThrow(() -> new RuntimeException("not found admin"));
//		User user = adminUpdate.getUser();
		User user = userRepository.findByEmail(email).orElseThrow(() -> new RuntimeException("not found user"));

		if (req.getEmail() != null && !req.getEmail().trim().isEmpty()) {
			String newEmail = req.getEmail().trim();
			if (!newEmail.equalsIgnoreCase(user.getEmail())) {
				if (userRepository.existsByEmail(req.getEmail())) {
					throw new RuntimeException("Email already exists");
				}
				user.setEmail(req.getEmail());
			}

		}

		if (req.getPassword() != null && !req.getPassword().trim().isEmpty()) {

			user.setPasswordHash(passwordEncoder.encode(req.getPassword()));
		}
//employee
		if (req.getEmployeeCode() != null && !req.getEmployeeCode().trim().isEmpty()) {

			String newEmployeeCode = req.getEmployeeCode().trim();

			if (!Objects.equals(newEmployeeCode, adminUpdate.getEmployeeCode())) {

				// Kiểm tra trùng (xử lý cả khi admin cũ chưa có mã)
				if (staffRepository.existsByEmployeeCodeAndUserIdNot(newEmployeeCode, adminUpdate.getUserId())) {
					throw new RuntimeException("EmployeeCode already exists");
				}

				adminUpdate.setEmployeeCode(newEmployeeCode);
			}
		}

		if (req.getFullName() != null && !req.getFullName().trim().isEmpty()) {

			adminUpdate.setFullName(req.getFullName());
		}
// phone
		if (req.getPhone() != null && !req.getPhone().trim().isEmpty()) {
			String newPhone = req.getPhone().trim();
			if (!Objects.equals(newPhone, adminUpdate.getPhone())) {
				if (staffRepository.existsByPhoneAndUserIdNot(newPhone, adminUpdate.getUserId())) {
					throw new RuntimeException("Phone already exists");
				}
				adminUpdate.setPhone(req.getPhone());
			}
		}

		if (req.getDepartment() != null && !req.getDepartment().trim().isEmpty()) {
			adminUpdate.setDepartment(req.getDepartment());
		}

		if (req.getPosition() != null && !req.getPosition().trim().isEmpty()) {
			adminUpdate.setPosition(req.getPosition());
		}

		adminUpdate.setUpdatedAt(LocalDateTime.now());
		adminUpdate.setUpdatedBy(user);
		userRepository.save(user);
		staffRepository.save(adminUpdate);

		return adminStaffService.mapToResponse(adminUpdate);
	}

	public AdminStaffResponse toggleAdminStatus() {
		String email = getEmail();
		Staff adminUpdate = staffRepository.findByUser_Email(email)
				.orElseThrow(() -> new RuntimeException("not found admin"));

		User user = adminUpdate.getUser();

		user.setIsActive(!user.getIsActive());
		userRepository.save(user);

		return adminStaffService.mapToResponse(adminUpdate);
	}

}
