package com.vti.cart.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.vti.entity.Cart;

@Repository
public interface CartRepository extends JpaRepository<Cart, Integer> {
//	Cart findByUser_UserId(Integer userId);
//	@Query("SELECT c FROM Cart c WHERE c.user.userId = :userId")
//	Cart findCartByUserId(@Param("userId") Integer userId);
//
//	Optional<Cart> findByUser_UserIdAndProducts_ProductId(Integer userId, Integer productId);
//
//	void deleteByUser_UserIdAndProducts_ProductId(Integer userId, Integer productId);
	Optional<Cart> findByUser_UserId(Integer userId);

}
