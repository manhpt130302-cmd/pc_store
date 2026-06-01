package com.vti.admin.service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.vti.admin.dto.AdminCustomerRequest;
import com.vti.admin.dto.AdminCustomerResponse;
import com.vti.auth.repository.UserRepository;
import com.vti.customers.repository.CustomersRepository;
import com.vti.entity.Customer;
import com.vti.entity.Role;
import com.vti.entity.User;

import jakarta.persistence.EntityNotFoundException;

@Service
@Transactional
public class AdminCustomerService {

    @Autowired
    private CustomersRepository customersRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    /**
     * Get current authenticated admin email
     */
    private String getCurrentAdminEmail() {
        return SecurityContextHolder.getContext().getAuthentication().getName();
    }

    /**
     * Map Customer entity to AdminCustomerResponse
     */
    private AdminCustomerResponse mapToResponse(Customer customer) {
        User user = customer.getUser();
        return AdminCustomerResponse.builder()
                .userId(user.getUserId())
                .email(user.getEmail())
                .role(user.getRole() != null ? user.getRole().toString() : null)
                .isEmailVerified(user.getIsEmailVerified())
                .isActive(user.getIsActive())
                .isDeleted(user.getIsDeleted())
                .firstName(customer.getFirstName())
                .lastName(customer.getLastName())
                .fullName(customer.getFirstName() + " " + customer.getLastName())
                .phone(customer.getPhone())
                .dateOfBirth(customer.getDateOfBirth())
                .gender(customer.getGender())
                .totalSpent(customer.getTotalSpent())
                .loyaltyPoints(customer.getLoyaltyPoints())
                .lastOrderDate(customer.getLastOrderDate())
                .createdAt(customer.getCreatedAt())
                .updatedAt(customer.getUpdatedAt())
                .createdById(customer.getCreatedBy() != null ? customer.getCreatedBy().getUserId() : null)
                .createdByEmail(customer.getCreatedBy() != null ? customer.getCreatedBy().getEmail() : null)
                .updatedById(customer.getUpdatedBy() != null ? customer.getUpdatedBy().getUserId() : null)
                .updatedByEmail(customer.getUpdatedBy() != null ? customer.getUpdatedBy().getEmail() : null)
                .build();
    }

    /**
     * Get all customers with pagination and filters
     */
    public Page<AdminCustomerResponse> getAllCustomers(
            Pageable pageable,
            String search,
            Boolean isActive,
            Boolean isEmailVerified,
            String gender) {

        // Fetch all customers
        List<Customer> allCustomers = customersRepository.findAll();

        // Apply filters
        List<Customer> filteredCustomers = allCustomers.stream()
                .filter(customer -> {
                    User user = customer.getUser();
                    
                    // Search filter (by email, firstName, lastName, phone)
                    if (search != null && !search.trim().isEmpty()) {
                        String searchLower = search.toLowerCase();
                        boolean matches = false;
                        if (user.getEmail() != null && user.getEmail().toLowerCase().contains(searchLower)) {
                            matches = true;
                        }
                        if (customer.getFirstName() != null && customer.getFirstName().toLowerCase().contains(searchLower)) {
                            matches = true;
                        }
                        if (customer.getLastName() != null && customer.getLastName().toLowerCase().contains(searchLower)) {
                            matches = true;
                        }
                        if (customer.getPhone() != null && customer.getPhone().contains(search)) {
                            matches = true;
                        }
                        if (!matches) {
                            return false;
                        }
                    }

                    // isActive filter
                    if (isActive != null) {
                        if (user.getIsActive() == null || !user.getIsActive().equals(isActive)) {
                            return false;
                        }
                    }

                    // isEmailVerified filter
                    if (isEmailVerified != null) {
                        if (user.getIsEmailVerified() == null || !user.getIsEmailVerified().equals(isEmailVerified)) {
                            return false;
                        }
                    }

                    // Gender filter
                    if (gender != null && !gender.trim().isEmpty()) {
                        if (customer.getGender() == null || !customer.getGender().equalsIgnoreCase(gender)) {
                            return false;
                        }
                    }

                    // Only show non-deleted customers
                    if (user.getIsDeleted() != null && user.getIsDeleted()) {
                        return false;
                    }

                    return true;
                })
                .collect(Collectors.toList());

        // Apply sorting
        if (pageable.getSort().isSorted()) {
            Sort.Order sortOrder = pageable.getSort().iterator().next();
            String property = sortOrder.getProperty();
            Sort.Direction direction = sortOrder.getDirection();

            filteredCustomers.sort((a, b) -> {
                int result = 0;
                User userA = a.getUser();
                User userB = b.getUser();
                
                switch (property) {
                    case "userId":
                        result = Integer.compare(
                                userA.getUserId() != null ? userA.getUserId() : 0,
                                userB.getUserId() != null ? userB.getUserId() : 0);
                        break;
                    case "email":
                        result = (userA.getEmail() != null ? userA.getEmail() : "")
                                .compareTo(userB.getEmail() != null ? userB.getEmail() : "");
                        break;
                    case "firstName":
                        result = (a.getFirstName() != null ? a.getFirstName() : "")
                                .compareTo(b.getFirstName() != null ? b.getFirstName() : "");
                        break;
                    case "lastName":
                        result = (a.getLastName() != null ? a.getLastName() : "")
                                .compareTo(b.getLastName() != null ? b.getLastName() : "");
                        break;
                    case "totalSpent":
                        result = (a.getTotalSpent() != null && b.getTotalSpent() != null)
                                ? a.getTotalSpent().compareTo(b.getTotalSpent())
                                : 0;
                        break;
                    case "createdAt":
                        if (a.getCreatedAt() == null && b.getCreatedAt() == null)
                            result = 0;
                        else if (a.getCreatedAt() == null)
                            result = -1;
                        else if (b.getCreatedAt() == null)
                            result = 1;
                        else
                            result = a.getCreatedAt().compareTo(b.getCreatedAt());
                        break;
                    default:
                        result = 0;
                }
                return direction.isAscending() ? result : -result;
            });
        }

        // Apply pagination
        int page = pageable.getPageNumber();
        int size = pageable.getPageSize();
        int start = page * size;
        int end = Math.min(start + size, filteredCustomers.size());

        List<Customer> paginatedCustomers = start < filteredCustomers.size()
                ? filteredCustomers.subList(start, end)
                : new ArrayList<>();

        // Convert to DTOs
        List<AdminCustomerResponse> responses = paginatedCustomers.stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());

        return new PageImpl<>(responses, pageable, filteredCustomers.size());
    }

    /**
     * Get customer by ID
     */
    public AdminCustomerResponse getCustomerById(Integer id) {
        Customer customer = customersRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Không tìm thấy khách hàng có ID: " + id));
        return mapToResponse(customer);
    }

    /**
     * Create new customer
     */
    @Transactional
    public AdminCustomerResponse createCustomer(AdminCustomerRequest request) {
        // Check if email already exists
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new RuntimeException("Email đã tồn tại: " + request.getEmail());
        }

        // Get current admin
        String adminEmail = getCurrentAdminEmail();
        User admin = userRepository.findByEmail(adminEmail)
                .orElseThrow(() -> new EntityNotFoundException("Không tìm thấy admin: " + adminEmail));

        // Create User
        User user = User.builder()
                .email(request.getEmail())
                .passwordHash(passwordEncoder.encode(request.getPassword() != null ? request.getPassword() : "123456"))
                .role(Role.CUSTOMER)
                .isActive(request.getIsActive() != null ? request.getIsActive() : true)
                .isEmailVerified(request.getIsEmailVerified() != null ? request.getIsEmailVerified() : false)
                .isDeleted(false)
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .createdBy(admin)
                .build();

        user = userRepository.save(user);

        // Create Customer
        Customer customer = Customer.builder()
                .user(user)
                .firstName(request.getFirstName())
                .lastName(request.getLastName())
                .phone(request.getPhone())
                .dateOfBirth(request.getDateOfBirth())
                .gender(request.getGender())
                .totalSpent(java.math.BigDecimal.ZERO)
                .loyaltyPoints(0)
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .createdBy(admin)
                .build();

        customer = customersRepository.save(customer);
        return mapToResponse(customer);
    }

    /**
     * Update customer
     */
    @Transactional
    public AdminCustomerResponse updateCustomer(Integer id, AdminCustomerRequest request) {
        Customer customer = customersRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Không tìm thấy khách hàng có ID: " + id));

        User user = customer.getUser();
        String adminEmail = getCurrentAdminEmail();
        User admin = userRepository.findByEmail(adminEmail)
                .orElseThrow(() -> new EntityNotFoundException("Không tìm thấy admin: " + adminEmail));

        // Update User if email changed
        if (request.getEmail() != null && !request.getEmail().equals(user.getEmail())) {
            if (userRepository.existsByEmail(request.getEmail())) {
                throw new RuntimeException("Email đã tồn tại: " + request.getEmail());
            }
            user.setEmail(request.getEmail());
        }

        // Update password if provided
        if (request.getPassword() != null && !request.getPassword().trim().isEmpty()) {
            user.setPasswordHash(passwordEncoder.encode(request.getPassword()));
        }

        if (request.getIsActive() != null) {
            user.setIsActive(request.getIsActive());
        }
        if (request.getIsEmailVerified() != null) {
            user.setIsEmailVerified(request.getIsEmailVerified());
        }
        user.setUpdatedAt(LocalDateTime.now());
        user.setUpdatedBy(admin);
        user = userRepository.save(user);

        // Update Customer
        if (request.getFirstName() != null) {
            customer.setFirstName(request.getFirstName());
        }
        if (request.getLastName() != null) {
            customer.setLastName(request.getLastName());
        }
        if (request.getPhone() != null) {
            customer.setPhone(request.getPhone());
        }
        if (request.getDateOfBirth() != null) {
            customer.setDateOfBirth(request.getDateOfBirth());
        }
        if (request.getGender() != null) {
            customer.setGender(request.getGender());
        }
        customer.setUpdatedAt(LocalDateTime.now());
        customer.setUpdatedBy(admin);
        customer = customersRepository.save(customer);

        return mapToResponse(customer);
    }

    /**
     * Delete customer (soft delete)
     */
    @Transactional
    public void deleteCustomer(Integer id) {
        Customer customer = customersRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Không tìm thấy khách hàng có ID: " + id));

        User user = customer.getUser();
        String adminEmail = getCurrentAdminEmail();
        User admin = userRepository.findByEmail(adminEmail)
                .orElseThrow(() -> new EntityNotFoundException("Không tìm thấy admin: " + adminEmail));

        user.setIsDeleted(true);
        user.setUpdatedAt(LocalDateTime.now());
        user.setUpdatedBy(admin);
        userRepository.save(user);
    }

    /**
     * Toggle customer active status
     */
    @Transactional
    public AdminCustomerResponse toggleCustomerStatus(Integer id) {
        Customer customer = customersRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Không tìm thấy khách hàng có ID: " + id));

        User user = customer.getUser();
        String adminEmail = getCurrentAdminEmail();
        User admin = userRepository.findByEmail(adminEmail)
                .orElseThrow(() -> new EntityNotFoundException("Không tìm thấy admin: " + adminEmail));

        user.setIsActive(!(user.getIsActive() != null && user.getIsActive()));
        user.setUpdatedAt(LocalDateTime.now());
        user.setUpdatedBy(admin);
        user = userRepository.save(user);

        return mapToResponse(customer);
    }
}

