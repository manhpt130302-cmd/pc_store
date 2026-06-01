package com.vti.reservation.repository;

import java.util.Collection;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.vti.entity.Reservation;

@Repository
public interface ReservationRepository extends JpaRepository<Reservation, Integer> {

	@Query("SELECT COALESCE(SUM(r.quantity), 0) " + "FROM Reservation r " + "WHERE r.products.productId = :productId "
			+ "AND r.status IN :activeStatuses")
	int sumActiveQty(@Param("productId") int productId, @Param("activeStatuses") Collection<String> activeStatuses);
}
