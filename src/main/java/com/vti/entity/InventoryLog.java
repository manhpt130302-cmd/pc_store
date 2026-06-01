package com.vti.entity;

import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "inventory_logs")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class InventoryLog {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "id")
	private Long id;

	@ManyToOne
	@JoinColumn(name = "product_id", nullable = false)
	private Products products;

	@Column(name = "type", length = 20)
	private String type; // RESERVE, COMMIT, RELEASE, ADJUST, STOCK_IN

	@Column(name = "quantity_change", nullable = false)
	private Integer quantityChange;

	@Column(name = "old_stock", nullable = false)
	private Integer oldStock;

	@Column(name = "new_stock", nullable = false)
	private Integer newStock;

	@ManyToOne
	@JoinColumn(name = "reservation_id")
	private Reservation reservation;

	@ManyToOne
	@JoinColumn(name = "order_id")
	private Order order;

	@Column(name = "notes", columnDefinition = "TEXT")
	private String notes;

	@Column(name = "created_at")
	private LocalDateTime createdAt;

	// Relationships
	@PrePersist
	protected void onCreate() {
		createdAt = LocalDateTime.now();
	}
}
