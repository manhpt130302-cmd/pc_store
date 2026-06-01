package com.vti.specification;

import java.util.ArrayList;
import java.util.List;

import org.springframework.data.jpa.domain.Specification;

import com.vti.entity.Order;
import com.vti.entity.OrderDetail;
import com.vti.entity.Products;
import com.vti.entity.User;

import jakarta.persistence.criteria.Join;
import jakarta.persistence.criteria.JoinType;
import jakarta.persistence.criteria.Predicate;

public class OrderSpecification {

	public static Specification<Order> build(String search) {
		return (root, query, cb) -> {
			List<Predicate> predicates = new ArrayList<>();
			if (search != null && !search.trim().isEmpty()) {
				query.distinct(true);
				String pattern = "%" + search.trim().toLowerCase() + "%";
				Join<Order, OrderDetail> orderDetailJoin = root.join("orderDetails", JoinType.LEFT);
				Join<OrderDetail, Products> productJoin = orderDetailJoin.join("products", JoinType.LEFT);

				Predicate productLike = cb.like(cb.lower(productJoin.get("productName")), pattern);
				Predicate brandLike = cb.like(productJoin.get("brand"), pattern);

				predicates.add(cb.or(productLike, brandLike));
			}
			return cb.and(predicates.toArray(new Predicate[0]));
		};
	}

	public static Specification<Order> hasUser(User user) {
		return (root, query, cb) -> {
			if (user == null)
				return cb.conjunction();
			return cb.equal(root.get("user"), user);
		};
	}

}
