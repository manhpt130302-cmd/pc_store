package com.vti.auth.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.vti.auth.dto.UserResponse;
import com.vti.auth.service.IUserService;

@RestController
@RequestMapping(value = "/user")

public class UserController {
	private IUserService userService;

	@Autowired
	public UserController(IUserService userService) {
		this.userService = userService;
	}

	@GetMapping("/admin")
	@PreAuthorize("hasAnyRole('ADMIN', 'SALES_STAFF', 'CUSTOMER')")
	public ResponseEntity<?> getalluser(Pageable pageable) {
		Page<UserResponse> userdto = userService.getalluser(pageable);
		return new ResponseEntity<>(userdto, HttpStatus.OK);

	}

}
