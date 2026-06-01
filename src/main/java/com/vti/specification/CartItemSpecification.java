package com.vti.specification;

import java.util.ArrayList;
import java.util.List;

import org.springframework.data.jpa.domain.Specification;

import com.vti.entity.CartItem;
import com.vti.entity.User;

import jakarta.persistence.criteria.Predicate;

public class CartItemSpecification {
	public static Specification<CartItem> build(String search) {

		return (root, query, cb) -> {
			List<Predicate> predicates = new ArrayList<>();

			if (search != null && !search.trim().isEmpty()) {
				String pattern = "%" + search.trim().toLowerCase() + "%";
				Predicate likeProductName = cb.like(cb.lower(root.get("product").get("productName")), pattern);

				Predicate likeBrand = cb.like(cb.lower(root.get("product").get("brand")), pattern);

				Predicate likeSku = cb.like(cb.lower(root.get("product").get("sku")), pattern);
				predicates.add(cb.or(likeBrand, likeProductName, likeSku));

			}
			return cb.and(predicates.toArray(new Predicate[0]));
		};

	}

	public static Specification<CartItem> hasUser(User user) {
		return (root, query, cb) -> {
			if (user == null)
				return cb.conjunction();
			return cb.equal(root.get("cart").get("user"), user);
		};
	}
}
