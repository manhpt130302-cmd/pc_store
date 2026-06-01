package com.vti.cart.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import com.vti.entity.CartItem;
import com.vti.entity.Products;
import com.vti.entity.User;

@Repository
public interface CartItemRepository extends JpaRepository<CartItem, Integer>, JpaSpecificationExecutor<CartItem> {
	Optional<CartItem> findByCart_CartIdAndProduct_ProductId(Integer cartId, Integer productId);

	List<CartItem> findByCart_CartId(Integer cartId);

	void deleteByCart_CartIdAndProduct_ProductId(Integer cartId, Integer productId);

	// Tìm cart items theo user
	List<CartItem> findByCart_User(User user);

	Page<CartItem> findByCart_CartId(Integer cartId, Pageable pageable);

	void deleteByCart_CartId(Integer cartId);

	Page<CartItem> findByCart_User(User user, Pageable pageable, Specification<CartItem> spec);

	void deleteByProduct(Products products);
}
