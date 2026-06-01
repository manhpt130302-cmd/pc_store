package com.vti.products.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.vti.entity.ProductAttribute;
import com.vti.entity.Products;

@Repository
public interface ProductAttributesRepository extends JpaRepository<ProductAttribute, Integer> {

	void deleteAllByProducts(Products products);

	List<ProductAttribute> findAllByProducts(Products products);

}
