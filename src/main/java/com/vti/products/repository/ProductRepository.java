package com.vti.products.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import com.vti.entity.Products;

@Repository
public interface ProductRepository extends JpaRepository<Products, Integer>, JpaSpecificationExecutor<Products> {

	Page<Products> findByIsDeletedFalse(Pageable pageable);

	Page<Products> findByProductNameContainingIgnoreCaseAndIsDeletedFalse(String name, Pageable pageable);

	Page<Products> findByCategory_CategoryNameContainingIgnoreCaseAndIsDeletedFalse(String categoryName,
			Pageable pageable);

	// For admin filtering - default: isActive = true, isDeleted = false
	Page<Products> findByIsActiveTrueAndIsDeletedFalse(Pageable pageable);

	Page<Products> findByProductNameContainingIgnoreCaseAndIsActiveTrueAndIsDeletedFalse(String name,
			Pageable pageable);

	Page<Products> findByCategory_CategoryIdAndIsActiveTrueAndIsDeletedFalse(Integer categoryId, Pageable pageable);

	// Additional filters
	Page<Products> findByCategory_CategoryIdAndIsDeletedFalse(Integer categoryId, Pageable pageable);

	Page<Products> findByIsActiveAndIsDeletedFalse(Boolean isActive, Pageable pageable);

	Page<Products> findByIsFeaturedAndIsDeletedFalse(Boolean isFeatured, Pageable pageable);

	// Price filters
	Page<Products> findByPriceBetweenAndIsActiveTrueAndIsDeletedFalse(java.math.BigDecimal minPrice,
			java.math.BigDecimal maxPrice, Pageable pageable);

	Page<Products> findByPriceBetweenAndIsDeletedFalse(java.math.BigDecimal minPrice, java.math.BigDecimal maxPrice,
			Pageable pageable);
}
