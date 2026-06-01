package com.vti.customers.service;

import java.time.LocalDateTime;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.vti.auth.repository.UserRepository;
import com.vti.customers.dto.CustomersRequest;
import com.vti.customers.dto.CustomersResponse;
import com.vti.customers.repository.CustomersRepository;
import com.vti.entity.Customer;
import com.vti.entity.User;

import jakarta.transaction.Transactional;

@Service
public class CustomersService implements ICustomersService {

	@Autowired
	private UserRepository userRepository;

	@Autowired
	private CustomersRepository customersRepository;

	private CustomersResponse customersResponseToCustomer(Customer customer) {
		CustomersResponse customersResponse = new CustomersResponse();
		customersResponse.setUserId(customer.getUserId());
		customersResponse.setFirstName(customer.getFirstName());
		customersResponse.setLastName(customer.getLastName());
		customersResponse.setPhone(customer.getPhone());
		customersResponse.setDateOfBirth(customer.getDateOfBirth());
		customersResponse.setGender(customer.getGender());
		customersResponse.setLastOrderDate(customer.getLastOrderDate());
		customersResponse.setCreatedAt(customer.getCreatedAt());
		customersResponse.setUpdatedAt(customer.getUpdatedAt());
		customersResponse.setCreatedBy(customer.getCreatedBy() != null ? customer.getCreatedBy().getEmail() : null);
		customersResponse.setUpdatedBy(customer.getUpdatedBy() != null ? customer.getCreatedBy().getEmail() : null);
		customersResponse.setEmail(customer.getUser().getEmail());
		customersResponse.setActive(customer.getUser().getIsActive());

		return customersResponse;

	};

	@Transactional
	@Override
	public CustomersResponse showInForCustomer(String email) {
		User user = userRepository.findByEmail(email).orElseThrow(() -> new RuntimeException("not found user"));
		Customer customer = customersRepository.findByUser_Email(email).orElseGet(() -> {
			Customer customerNew = new Customer();
			customerNew.setUser(user);
			customerNew.setCreatedBy(user);
			customerNew.setCreatedAt(user.getCreatedAt());
			customersRepository.save(customerNew);
			return customerNew;
		});
		return customersResponseToCustomer(customer);
	}

	@Override
	public CustomersResponse updateInfor(String email, CustomersRequest request) {
		Customer customer = customersRepository.findByUser_Email(email)
				.orElseThrow(() -> new RuntimeException("not found customer")

				);
		User user = userRepository.findByEmail(email).orElseThrow(() -> new RuntimeException("not found user"));
		if (request.getFirstName() != null && !request.getFirstName().trim().isEmpty()) {
			customer.setFirstName(request.getFirstName());
		}
		if (request.getLastName() != null && !request.getLastName().trim().isEmpty()) {
			customer.setLastName(request.getLastName());
		}

		if (request.getPhone() != null && !request.getPhone().trim().isEmpty()) {
			if (customersRepository.existsByPhone(request.getPhone())) {
				throw new RuntimeException("Phone number already exists");
			}
			customer.setPhone(request.getPhone());
		}
		if (request.getDateOfBirth() != null) {
			customer.setDateOfBirth(request.getDateOfBirth());
		}

		if (request.getGender() != null && !request.getGender().trim().isEmpty()) {
			customer.setGender(request.getGender());
		}

		customer.setUpdatedAt(LocalDateTime.now());
		customer.setUpdatedBy(user);
		customersRepository.save(customer);

		return customersResponseToCustomer(customer);
	}

	@Override
	public CustomersResponse lookAccount(String email) {
		Customer customer = customersRepository.findByUser_Email(email)
				.orElseThrow(() -> new RuntimeException("not found customer")

				);
		User user = customer.getUser();
		user.setIsActive(false);
		userRepository.save(user);
		return customersResponseToCustomer(customer);
	}

}
