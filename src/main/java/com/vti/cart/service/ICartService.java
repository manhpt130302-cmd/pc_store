package com.vti.cart.service;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import com.vti.cart.dto.CartItemResponse;
import com.vti.cart.dto.CartResponse;
import com.vti.cart.form.CartFrom;
import com.vti.cart.form.RemoveItemFrom;

public interface ICartService {
	CartResponse getMyCart(String email);

	CartItemResponse addToCart(String email, Integer id);

	CartItemResponse updateQuantity(String email, CartFrom req);

	Boolean clearCart(String email);

	Boolean removeItem(String email, RemoveItemFrom reqFrom);

	Page<CartItemResponse> getallcartitem(String email, Pageable pageable, String search);

}
