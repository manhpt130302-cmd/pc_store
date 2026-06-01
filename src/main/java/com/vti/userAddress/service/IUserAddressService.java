package com.vti.userAddress.service;

import java.util.List;

import com.vti.userAddress.dto.UserAddressResponse;
import com.vti.userAddress.form.UserAddressForm;

public interface IUserAddressService {

	UserAddressResponse creatAddress(String email, UserAddressForm req);

	UserAddressResponse updateUserAddress(String email, UserAddressForm req);

	boolean deleteUserAddress(String email, UserAddressForm req);

	List<UserAddressResponse> getAllAddress(String email);

}
