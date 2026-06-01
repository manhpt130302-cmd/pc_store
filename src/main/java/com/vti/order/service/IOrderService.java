package com.vti.order.service;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import com.vti.order.dto.CheckDiscoutResponse;
import com.vti.order.dto.OrderResponse;
import com.vti.order.form.CheckDiscountFrom;
import com.vti.order.form.CreateOrderRequest;

public interface IOrderService {

	OrderResponse creatOrder(String email, CreateOrderRequest req);

	void deleteOrder(String email, Integer orderId);

	CheckDiscoutResponse checkDiscount(CheckDiscountFrom req);

	Page<OrderResponse> getAllOrder(String email, Pageable pageable, String search);

}
