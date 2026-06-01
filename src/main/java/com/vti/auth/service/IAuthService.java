package com.vti.auth.service;

import com.vti.auth.RegisterRequest;
import com.vti.auth.dto.AuthRequest;
import com.vti.auth.dto.AuthResponse;

public interface IAuthService {

	AuthResponse login(AuthRequest req);

	Object register(RegisterRequest req);


}
