package com.vti.customers.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.vti.entity.Customer;

@Repository
public interface CustomersRepository extends JpaRepository<Customer, Integer> {
	Optional<Customer> findByUser_UserId(Integer userId);

	Optional<Customer> findByUser_Email(String email);

	Boolean existsByPhone(String phone);

}
