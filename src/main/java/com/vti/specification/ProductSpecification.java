package com.vti.specification;

import java.util.ArrayList;
import java.util.List;

import org.springframework.data.jpa.domain.Specification;

import com.vti.entity.Products;

import jakarta.persistence.criteria.Predicate;

public class ProductSpecification {
	public static Specification<Products> build(String search, String productName, String sku, String brand,
			String category) {
//		nếu viến hẳn ra nó sẽ thế này
//		return (Root<Products> root,
//		        CriteriaQuery<?> query,
//		        CriteriaBuilder cb) ->

//		đây là kiểu biết ngắn gọn
		return (root, query, cb) -> {
			List<Predicate> predicates = new ArrayList<>();
			if (search != null && !search.trim().isEmpty()) {
				String pattern = "%" + search.trim().toLowerCase() + "%";

				Predicate nameLike = cb.like(cb.lower(root.get("productName")), pattern);
				Predicate skuLike = cb.like(cb.lower(root.get("sku")), pattern);
				Predicate brandLike = cb.like(cb.lower(root.get("brand")), pattern);

				predicates.add(cb.or(nameLike, skuLike, brandLike));

			}
//			filter theo tên product
			if (productName != null && !productName.isBlank()) {
				predicates
						.add(cb.like(cb.lower(root.get("productName")), "%" + productName.toLowerCase().trim() + "%"));

			}

			if (sku != null && !sku.isBlank()) {
				predicates.add(cb.like(cb.lower(root.get("sku")), "%" + sku.toLowerCase().trim() + "%"));
			}

			if (brand != null && !brand.isBlank()) {
				predicates.add(cb.like(cb.lower(root.get("brand")), "%" + brand.toLowerCase().trim() + "%"));

			}
			if (category != null && !category.isBlank()) {
				// Truy cập vào thuộc tính categoryName bên trong bảng Category
				predicates.add(cb.like(cb.lower(root.get("category").get("categoryName")),
						"%" + category.toLowerCase().trim() + "%"));
			}

			return cb.and(predicates.toArray(new Predicate[0]));
		};

	}
}
