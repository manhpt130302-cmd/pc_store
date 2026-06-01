package com.vti.admin.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.vti.entity.Staff;

@Repository
public interface StaffRepository extends JpaRepository<Staff, Integer> {
	Optional<Staff> findByUser_UserId(Integer userId);

	Optional<Staff> findByUser_Email(String email);

	Optional<Staff> findByEmployeeCode(String employeeCode);

	Boolean existsByPhoneAndUserIdNot(String phone, Integer userId);

	Boolean existsByEmployeeCodeAndUserIdNot(String employeeCode, Integer userId);
}
