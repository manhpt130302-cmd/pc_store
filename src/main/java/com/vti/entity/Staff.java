package com.vti.entity;

import java.time.LocalDate;
import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.MapsId;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "staffs")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Staff {
	@Id
	@Column(name = "user_id")
	private Integer userId;

	@OneToOne
	@MapsId
	@JoinColumn(name = "user_id")
	private User user;

	@Column(name = "employee_code", nullable = false, length = 20, unique = true)
	private String employeeCode;

	@Column(name = "full_name", length = 100)
	private String fullName;

	@Column(name = "phone")
	private String phone;

	@Column(name = "department")
	private String department;

	@Column(name = "position")
	private String position;

	@Column(name = "hire_date")
	private LocalDate hireDate;

	@ManyToOne
	@JoinColumn(name = "manager_id")
	private User manager;

	@Column(name = "created_at")
	private LocalDateTime createdAt;

	@Column(name = "updated_at")
	private LocalDateTime updatedAt;

	@ManyToOne
	@JoinColumn(name = "created_by")
	private User createdBy;

	@ManyToOne
	@JoinColumn(name = "updated_by")
	private User updatedBy;
}
