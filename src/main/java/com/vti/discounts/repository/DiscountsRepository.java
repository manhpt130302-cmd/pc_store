package com.vti.discounts.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.vti.entity.Discount;

public interface DiscountsRepository extends JpaRepository<Discount, Integer> {
	Optional<Discount> findByCode(String code);

}
