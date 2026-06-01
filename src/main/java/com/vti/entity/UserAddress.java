package com.vti.entity;

import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "user_addresses")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UserAddress {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "address_id")
	private Integer addressId;

	@ManyToOne
	@JoinColumn(name = "user_id")
	private User user;

	@Column(name = "email_order", length = 100)
	private String emailOrder;

	@Column(name = "recipient_name", nullable = false, length = 100)
	private String recipientName;

	@Column(name = "phone", nullable = false, length = 100)
	private String phone;

	@Column(name = "address_line", nullable = false, length = 255)
	private String addressLine;

	@Column(name = "ward", nullable = false, length = 255)
	private String ward;

	@Column(name = "city", nullable = false, length = 255)
	private String city;

	@Column(name = "is_default")
	private Boolean isDefault = false;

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

	@Column(name = "is_active", columnDefinition = "BOOLEAN DEFAULT TRUE")
	private Boolean isActive = true;

	@Column(name = "deleted_at")
	private LocalDateTime deletedAt;
}
