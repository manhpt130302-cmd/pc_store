package com.vti.auth.service;

import java.time.LocalDateTime;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.vti.auth.JwtService;
import com.vti.auth.RegisterRequest;
import com.vti.auth.dto.AuthRequest;
import com.vti.auth.dto.AuthResponse;
import com.vti.auth.repository.UserRepository;
import com.vti.customers.repository.CustomersRepository;
import com.vti.entity.Customer;
import com.vti.entity.Role;
import com.vti.entity.User;

@Service
public class AuthService implements IAuthService {
	private final AuthenticationManager authManager;
	private final JwtService jwtService;
	private final UserDetailsService userService;

	private final PasswordEncoder passwordEncoder;

	@Autowired
	private UserRepository userRepository;

	public AuthService(AuthenticationManager authManager, JwtService jwtService, UserDetailsService userService,
			PasswordEncoder passwordEncoder, UserRepository userRepository) {
		this.authManager = authManager;
		this.jwtService = jwtService;
		this.userService = userService;
		this.passwordEncoder = passwordEncoder;
		this.userRepository = userRepository;
	}

	public AuthResponse login(AuthRequest req) {

		authManager.authenticate(new UsernamePasswordAuthenticationToken(req.getEmail(), req.getPassword()));
		UserDetails userDetails = userService.loadUserByUsername(req.getEmail());
		// Lấy đối tượng User entity để lấy thêm thông tin
		User user = userRepository.findByEmail(req.getEmail())
				.orElseThrow(() -> new UsernameNotFoundException("User not found"));
		String token = jwtService.generateToken(userDetails);

//			lấy các trường từ user truyền vào contructor AuthRespose
		return new AuthResponse(token, "Bearer", user.getUserId(), user.getEmail(), user.getRole(), user.getIsActive(),
				user.getIsEmailVerified(), user.getIsDeleted(), user.getCreatedAt(), user.getUpdatedAt());

	}

	@Autowired
	private CustomersRepository customersRepository;

	public String register(RegisterRequest req) {
		if (userRepository.findByEmail(req.getEmail()).isPresent()) {
			throw new RuntimeException("Email đã tồn tại!");
		}

		User user = new User();
		user.setEmail(req.getEmail());
		user.setPasswordHash(passwordEncoder.encode(req.getPassword()));
		user.setRole(req.getRole() != null ? req.getRole() : Role.CUSTOMER);
		user.setIsActive(true);
		user.setIsEmailVerified(false);
		user.setIsDeleted(false);
		user.setCreatedAt(LocalDateTime.now());
		userRepository.save(user);

		if (user.getRole().equals(Role.CUSTOMER)) {

			Customer customer = new Customer();
			customer.setUser(user);
			customer.setCreatedBy(user);
			customer.setCreatedAt(LocalDateTime.now());
			customersRepository.save(customer);

		}

		return "Tạo tài khoản thành công!";
	}
}
