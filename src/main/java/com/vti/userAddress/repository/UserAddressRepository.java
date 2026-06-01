package com.vti.userAddress.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.vti.entity.User;
import com.vti.entity.UserAddress;

public interface UserAddressRepository extends JpaRepository<UserAddress, Integer> {

	List<UserAddress> findByUser(User user);
}
