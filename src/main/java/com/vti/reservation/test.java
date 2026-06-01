package com.vti.reservation;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.vti.entity.ReservationStatus;
import com.vti.reservation.service.ReservationService;

@RestController
@RequestMapping("/testrevation")
public class test {
	@Autowired
	private ReservationService reservation;

	@GetMapping
	public int totalRevervationAlive() {
		return reservation.totalRevervationAlive(2, ReservationStatus.ACTIVE);

	}
}
