package com.vti.auth.service;

import java.util.function.Function;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import com.vti.auth.dto.UserResponse;
import com.vti.auth.repository.UserRepository;
import com.vti.entity.User;

@Service
public class UserService implements IUserService {
	private UserRepository userRepository;

	@Autowired
	public UserService(UserRepository userRepository) {
		this.userRepository = userRepository;
	}

	@Override
	public Page<UserResponse> getalluser(Pageable pageable) {

		Page<User> userPage = userRepository.findAll(pageable);
		Page<UserResponse> userResponse = userPage.map(new Function<User, UserResponse>() {

			@Override
			public UserResponse apply(User user) {
				UserResponse userRepResponse = new UserResponse();
				userRepResponse.setUserId(user.getUserId());
				userRepResponse.setEmail(user.getEmail());
				userRepResponse.setRole(user.getRole());
				userRepResponse.setIsEmailVerified(user.getIsEmailVerified());
				userRepResponse.setIsActive(user.getIsActive());
				userRepResponse.setIsDeleted(user.getIsDeleted());
				userRepResponse.setCreatedAt(user.getCreatedAt());
				userRepResponse.setCreatedBy(user.getCreatedBy());
				return userRepResponse;
			}

		});
		return userResponse;
	}

}
