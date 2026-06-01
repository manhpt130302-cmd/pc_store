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
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.vti.admin.dto.AdminOrderResponse;
import com.vti.admin.dto.UpdateOrderStatusRequest;
import com.vti.admin.dto.UpdatePaymentStatusRequest;
import com.vti.admin.dto.UpdateWarehouseStatusRequest;
import com.vti.auth.repository.UserRepository;
import com.vti.entity.Order;
import com.vti.entity.OrderDetail;
import com.vti.entity.OrderStatus;
import com.vti.entity.PaymentStatus;
import com.vti.entity.User;
import com.vti.entity.WarehouseStatus;
import com.vti.order.dto.OrderDetailResponse;
import com.vti.order.repository.OrderRepository;

import jakarta.persistence.EntityNotFoundException;

@Service
@Transactional
public class AdminOrderService {

    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private UserRepository userRepository;

    /**
     * Get current authenticated admin email
     */
    private String getCurrentAdminEmail() {
        return SecurityContextHolder.getContext().getAuthentication().getName();
    }

    /**
     * Map Order entity to AdminOrderResponse
     */
    private AdminOrderResponse mapToAdminOrderResponse(Order order) {
        AdminOrderResponse response = AdminOrderResponse.builder()
                .orderId(order.getOrderId())
                .userId(order.getUser() != null ? order.getUser().getUserId() : null)
                .userEmail(order.getUser() != null ? order.getUser().getEmail() : null)
                .userName(order.getUser() != null ? order.getUser().getEmail() : null)
                .addressId(order.getAddress() != null ? order.getAddress().getAddressId() : null)
                .recipientName(order.getAddress() != null ? order.getAddress().getRecipientName() : null)
                .phone(order.getAddress() != null ? order.getAddress().getPhone() : null)
                .emailOrder(order.getAddress() != null ? order.getAddress().getEmailOrder() : null)
                .addressLine(order.getAddress() != null ? order.getAddress().getAddressLine() : null)
                .ward(order.getAddress() != null ? order.getAddress().getWard() : null)
                .city(order.getAddress() != null ? order.getAddress().getCity() : null)
                .subtotal(order.getSubtotal())
                .discountamount(order.getDiscountamount())
                .totalafterdiscount(order.getTotalafterdiscount())
                .taxrate(order.getTaxrate() != null ? order.getTaxrate() : new java.math.BigDecimal("0.08"))
                .taxamount(order.getTaxamount())
                .shippingfee(order.getShippingfee())
                .finalamount(order.getFinalamount())
                .status(order.getStatus() != null ? order.getStatus().toString() : null)
                .paymentstatus(order.getPaymentstatus() != null ? order.getPaymentstatus().toString() : null)
                .paymentmethod(order.getPaymentmethod() != null ? order.getPaymentmethod().toString() : null)
                .warehousestatus(order.getWarehousestatus() != null ? order.getWarehousestatus().toString() : null)
                .branchId(order.getBranch() != null ? order.getBranch().getBranchId() : null)
                .branchName(order.getBranch() != null ? order.getBranch().getBranchName() : null)
                .discountId(order.getDiscount() != null ? order.getDiscount().getDiscountId() : null)
                .discountCode(order.getDiscount() != null ? order.getDiscount().getCode() : null)
                .notes(order.getNotes())
                .createdAt(order.getCreatedAt())
                .updatedAt(order.getUpdatedAt())
                .createdById(order.getCreatedBy() != null ? order.getCreatedBy().getUserId() : null)
                .createdByEmail(order.getCreatedBy() != null ? order.getCreatedBy().getEmail() : null)
                .updatedById(order.getUpdatedBy() != null ? order.getUpdatedBy().getUserId() : null)
                .updatedByEmail(order.getUpdatedBy() != null ? order.getUpdatedBy().getEmail() : null)
                .build();

        // Map order details
        if (order.getOrderDetails() != null && !order.getOrderDetails().isEmpty()) {
            List<OrderDetailResponse> orderDetailResponses = order.getOrderDetails().stream()
                    .map(this::mapToOrderDetailResponse)
                    .collect(Collectors.toList());
            response.setOrderDetails(orderDetailResponses);
        }

        return response;
    }

    /**
     * Map OrderDetail to OrderDetailResponse
     */
    private OrderDetailResponse mapToOrderDetailResponse(OrderDetail orderDetail) {
        OrderDetailResponse response = new OrderDetailResponse();
        response.setOrderDetailId(orderDetail.getOrderDetailId());
        response.setQuantity(orderDetail.getQuantity());
        response.setUnitprice(orderDetail.getUnitprice());
        response.setTaxrate(orderDetail.getTaxrate());
        response.setTaxamount(orderDetail.getTaxamount());
        response.setDiscountpercent(orderDetail.getDiscountpercent());
        response.setFinalprice(orderDetail.getFinalprice());
        response.setProductsnapshot(orderDetail.getProductsnapshot());
        response.setCreatedAt(orderDetail.getCreatedAt());
        response.setUpdatedAt(orderDetail.getUpdatedAt());
        if (orderDetail.getProducts() != null) {
            response.setProductname(orderDetail.getProducts().getProductName());
        }
        return response;
    }

    /**
     * Get all orders with pagination and filters
     */
    public Page<AdminOrderResponse> getAllOrders(
            Pageable pageable,
            String search,
            String status,
            String paymentStatus,
            String warehouseStatus,
            String userEmail,
            LocalDateTime startDate,
            LocalDateTime endDate) {

        // Fetch all orders
        List<Order> allOrders = orderRepository.findAll();

        // Apply filters
        List<Order> filteredOrders = allOrders.stream()
                .filter(order -> {
                    // Search filter (by order ID, user email, recipient name, phone)
                    if (search != null && !search.trim().isEmpty()) {
                        String searchLower = search.toLowerCase();
                        boolean matches = false;
                        if (order.getOrderId() != null && String.valueOf(order.getOrderId()).contains(search)) {
                            matches = true;
                        }
                        if (order.getUser() != null && order.getUser().getEmail() != null
                                && order.getUser().getEmail().toLowerCase().contains(searchLower)) {
                            matches = true;
                        }
                        if (order.getAddress() != null) {
                            if (order.getAddress().getRecipientName() != null
                                    && order.getAddress().getRecipientName().toLowerCase().contains(searchLower)) {
                                matches = true;
                            }
                            if (order.getAddress().getPhone() != null
                                    && order.getAddress().getPhone().contains(search)) {
                                matches = true;
                            }
                        }
                        if (!matches) {
                            return false;
                        }
                    }

                    // Status filter
                    if (status != null && !status.trim().isEmpty()) {
                        if (order.getStatus() == null || !order.getStatus().toString().equalsIgnoreCase(status)) {
                            return false;
                        }
                    }

                    // Payment status filter
                    if (paymentStatus != null && !paymentStatus.trim().isEmpty()) {
                        if (order.getPaymentstatus() == null
                                || !order.getPaymentstatus().toString().equalsIgnoreCase(paymentStatus)) {
                            return false;
                        }
                    }

                    // Warehouse status filter
                    if (warehouseStatus != null && !warehouseStatus.trim().isEmpty()) {
                        if (order.getWarehousestatus() == null
                                || !order.getWarehousestatus().toString().equalsIgnoreCase(warehouseStatus)) {
                            return false;
                        }
                    }

                    // User email filter
                    if (userEmail != null && !userEmail.trim().isEmpty()) {
                        if (order.getUser() == null || order.getUser().getEmail() == null
                                || !order.getUser().getEmail().equalsIgnoreCase(userEmail)) {
                            return false;
                        }
                    }

                    // Date range filter
                    if (startDate != null) {
                        if (order.getCreatedAt() == null || order.getCreatedAt().isBefore(startDate)) {
                            return false;
                        }
                    }
                    if (endDate != null) {
                        if (order.getCreatedAt() == null || order.getCreatedAt().isAfter(endDate)) {
                            return false;
                        }
                    }

                    return true;
                })
                .collect(Collectors.toList());

        // Apply sorting
        if (pageable.getSort().isSorted()) {
            Sort.Order sortOrder = pageable.getSort().iterator().next();
            String property = sortOrder.getProperty();
            Sort.Direction direction = sortOrder.getDirection();

            filteredOrders.sort((a, b) -> {
                int result = 0;
                switch (property) {
                    case "orderId":
                        result = Integer.compare(
                                a.getOrderId() != null ? a.getOrderId() : 0,
                                b.getOrderId() != null ? b.getOrderId() : 0);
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
                    case "finalamount":
                        result = a.getFinalamount() != null && b.getFinalamount() != null
                                ? a.getFinalamount().compareTo(b.getFinalamount())
                                : 0;
                        break;
                    case "status":
                        result = (a.getStatus() != null ? a.getStatus().toString() : "")
                                .compareTo(b.getStatus() != null ? b.getStatus().toString() : "");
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
        int end = Math.min(start + size, filteredOrders.size());

        List<Order> paginatedOrders = start < filteredOrders.size()
                ? filteredOrders.subList(start, end)
                : new ArrayList<>();

        // Convert to DTOs
        List<AdminOrderResponse> responses = paginatedOrders.stream()
                .map(this::mapToAdminOrderResponse)
                .collect(Collectors.toList());

        return new PageImpl<>(responses, pageable, filteredOrders.size());
    }

    /**
     * Get order by ID
     */
    public AdminOrderResponse getOrderById(Integer id) {
        Order order = orderRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Không tìm thấy đơn hàng có ID: " + id));
        return mapToAdminOrderResponse(order);
    }

    /**
     * Update order status
     */
    @Transactional
    public AdminOrderResponse updateOrderStatus(Integer id, UpdateOrderStatusRequest request) {
        Order order = orderRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Không tìm thấy đơn hàng có ID: " + id));

        // Validate status
        try {
            OrderStatus newStatus = OrderStatus.valueOf(request.getStatus().toUpperCase());
            order.setStatus(newStatus);
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("Trạng thái đơn hàng không hợp lệ: " + request.getStatus());
        }

        // Update timestamps and updated by
        String adminEmail = getCurrentAdminEmail();
        User admin = userRepository.findByEmail(adminEmail)
                .orElseThrow(() -> new EntityNotFoundException("Không tìm thấy admin: " + adminEmail));
        order.setUpdatedAt(LocalDateTime.now());
        order.setUpdatedBy(admin);

        order = orderRepository.save(order);
        return mapToAdminOrderResponse(order);
    }

    /**
     * Update payment status
     */
    @Transactional
    public AdminOrderResponse updatePaymentStatus(Integer id, UpdatePaymentStatusRequest request) {
        Order order = orderRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Không tìm thấy đơn hàng có ID: " + id));

        // Validate payment status
        try {
            PaymentStatus newStatus = PaymentStatus.valueOf(request.getPaymentStatus().toUpperCase());
            order.setPaymentstatus(newStatus);
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("Trạng thái thanh toán không hợp lệ: " + request.getPaymentStatus());
        }

        // Update timestamps and updated by
        String adminEmail = getCurrentAdminEmail();
        User admin = userRepository.findByEmail(adminEmail)
                .orElseThrow(() -> new EntityNotFoundException("Không tìm thấy admin: " + adminEmail));
        order.setUpdatedAt(LocalDateTime.now());
        order.setUpdatedBy(admin);

        order = orderRepository.save(order);
        return mapToAdminOrderResponse(order);
    }

    /**
     * Update warehouse status
     */
    @Transactional
    public AdminOrderResponse updateWarehouseStatus(Integer id, UpdateWarehouseStatusRequest request) {
        Order order = orderRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Không tìm thấy đơn hàng có ID: " + id));

        // Validate warehouse status
        try {
            WarehouseStatus newStatus = WarehouseStatus.valueOf(request.getWarehouseStatus().toUpperCase());
            order.setWarehousestatus(newStatus);
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("Trạng thái kho không hợp lệ: " + request.getWarehouseStatus());
        }

        // Update timestamps and updated by
        String adminEmail = getCurrentAdminEmail();
        User admin = userRepository.findByEmail(adminEmail)
                .orElseThrow(() -> new EntityNotFoundException("Không tìm thấy admin: " + adminEmail));
        order.setUpdatedAt(LocalDateTime.now());
        order.setUpdatedBy(admin);

        order = orderRepository.save(order);
        return mapToAdminOrderResponse(order);
    }
}

