package com.vti.auth.dto;

import java.time.LocalDateTime;

import com.vti.entity.Role;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class AuthResponse {
	private String token;
	private String tokenType;
	private Integer userId;
	private String email;
	private Role role;
	private Boolean isActive;
	private Boolean isEmailVerified;
	private Boolean isDeleted;
	private LocalDateTime createdAt;
	private LocalDateTime updatedAt;
}
