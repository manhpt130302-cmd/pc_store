package com.vti.userAddress.service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.vti.auth.repository.UserRepository;
import com.vti.entity.User;
import com.vti.entity.UserAddress;
import com.vti.userAddress.dto.UserAddressResponse;
import com.vti.userAddress.form.UserAddressForm;
import com.vti.userAddress.repository.UserAddressRepository;

@Service
public class UserAddressService implements IUserAddressService {
	@Autowired
	private UserAddressRepository userAddressRepository;
	@Autowired
	private UserRepository userRepository;

	private UserAddressResponse userAddress_to_UserAddressResponse(UserAddress userAddress) {
		UserAddressResponse userAddressResponse = new UserAddressResponse();
		userAddressResponse.setAddressId(userAddress.getAddressId());
		userAddressResponse.setEmailOrder(userAddress.getEmailOrder());
		userAddressResponse.setPhone(userAddress.getPhone());
		userAddressResponse.setRecipientName(userAddress.getRecipientName());
		userAddressResponse.setAddressLine(userAddress.getAddressLine());
		userAddressResponse.setWard(userAddress.getWard());
		userAddressResponse.setCity(userAddress.getCity());
		return userAddressResponse;

	}

	@Override
	public UserAddressResponse creatAddress(String email, UserAddressForm req) {
		User user = userRepository.findByEmail(email).orElseThrow(() -> new RuntimeException("không tìm thấy user"));
		try {

			UserAddress userAddress = new UserAddress();
			userAddress.setUser(user);
			userAddress.setEmailOrder(req.getEmailOrder());
			userAddress.setRecipientName(req.getRecipientName());
			userAddress.setPhone(req.getPhone());
			userAddress.setAddressLine(req.getAddressLine());
			userAddress.setWard(req.getWard());
			userAddress.setCity(req.getCity());
			userAddress.setCreatedAt(LocalDateTime.now());
			userAddress.setCreatedBy(user);

			userAddressRepository.save(userAddress);

			return userAddress_to_UserAddressResponse(userAddress);

		} catch (Exception e) {
			new RuntimeException("lỗi tạo mới address");
			return null;

		}

	}

	@Override
	public UserAddressResponse updateUserAddress(String email, UserAddressForm req) {
		User user = userRepository.findByEmail(email).orElseThrow(() -> new RuntimeException("không tìm thấy user"));

		UserAddress userAddress = userAddressRepository.findById(req.getAddressId())
				.orElseThrow(() -> new RuntimeException("không tìm thấy address"));

		try {
			userAddress.setEmailOrder(req.getEmailOrder());
			userAddress.setRecipientName(req.getRecipientName());
			userAddress.setPhone(req.getPhone());
			userAddress.setAddressLine(req.getAddressLine());
			userAddress.setWard(req.getWard());
			userAddress.setCity(req.getCity());
			userAddress.setUpdatedAt(LocalDateTime.now());
			userAddress.setUpdatedBy(user);
			userAddressRepository.save(userAddress);

			return userAddress_to_UserAddressResponse(userAddress);
		} catch (Exception e) {
			new RuntimeException("update thất bại");
			return null;
		}

	}

	@Override
	public boolean deleteUserAddress(String email, UserAddressForm req) {
		User user = userRepository.findByEmail(email).orElseThrow(() -> new RuntimeException("không tìm thấy user"));
		UserAddress userAddress = userAddressRepository.findById(req.getAddressId())
				.orElseThrow(() -> new RuntimeException("không tìm thấy address"));
		if (user.getUserId().equals(userAddress.getUser().getUserId())) {
//			userAddressRepository.deleteById(req.getAddressId());

			userAddress.setIsActive(false);
			userAddress.setDeletedAt(LocalDateTime.now());
			userAddressRepository.save(userAddress);
			return true;
		}

		else {
			return false;
		}
	}

	@Override
	public List<UserAddressResponse> getAllAddress(String email) {
		User user = userRepository.findByEmail(email).orElseThrow(() -> new RuntimeException("không tìm thấy user"));
		List<UserAddress> listUserAddresses = userAddressRepository.findByUser(user);

//		return listUserAddresses.stream().map(this::userAddress_to_UserAddressResponse) // SỬA: sử dụng method reference
//				.collect(Collectors.toList());
		List<UserAddressResponse> listUssAddressResponses = listUserAddresses.stream()
				.map(this::userAddress_to_UserAddressResponse).collect(Collectors.toList());
		return listUssAddressResponses;
	}

}
