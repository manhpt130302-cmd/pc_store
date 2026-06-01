package com.vti.auth.service;



import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import com.vti.auth.dto.UserResponse;

public interface IUserService {

	Page<UserResponse> getalluser(Pageable pageable);

}
