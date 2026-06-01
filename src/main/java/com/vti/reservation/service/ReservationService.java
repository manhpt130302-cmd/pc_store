package com.vti.reservation.service;

import java.util.Arrays;
import java.util.Collection;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.vti.auth.repository.UserRepository;
import com.vti.entity.Order;
import com.vti.entity.OrderDetail;
import com.vti.entity.Products;
import com.vti.entity.Reservation;
import com.vti.entity.ReservationStatus;
import com.vti.entity.User;
import com.vti.order.repository.OrderDetailRepository;
import com.vti.order.repository.OrderRepository;
import com.vti.products.repository.ProductRepository;
import com.vti.reservation.repository.ReservationRepository;

@Service
public class ReservationService {
	@Autowired
	private UserRepository userRepository;

	@Autowired
	private OrderDetailRepository orderDetailRepository;

	@Autowired
	private OrderRepository orderRepository;

	@Autowired
	private ProductRepository productRepository;

	@Autowired
	private ReservationRepository reservationRepository;

	public int totalRevervationAlive(Integer productId, ReservationStatus status) {
		Collection<String> activeStatuses = Arrays.asList(status.name());

		int total = reservationRepository.sumActiveQty(productId, activeStatuses);

		return total;

	}

	public Reservation creatReservation(Integer productId, Integer orderDetailId) {
		OrderDetail orderDetail = orderDetailRepository.getById(orderDetailId);
		if (orderDetail == null) {
			throw new IllegalArgumentException("OrderDetail cannot be null");
		}
		Order order = orderRepository.getById(orderDetail.getOrder().getOrderId());
		User user = order.getUser();
		Products products = productRepository.getById(productId);

		Reservation reservation = new Reservation();
		reservation.setProducts(products);
		reservation.setOrder(order);
		reservation.setUser(user);
		reservation.setQuantity(orderDetail.getQuantity());
		reservation.setStatus(ReservationStatus.ACTIVE);
		reservationRepository.save(reservation);

		return reservation;
	}
}
