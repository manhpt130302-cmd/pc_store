package com.vti.entity;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "orders")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Order {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "order_id")
	private Integer orderId;

	@ManyToOne
	@JoinColumn(name = "user_id")
	private User user;

	@ManyToOne
	@JoinColumn(name = "address_id", nullable = false)
	private UserAddress address;

	private BigDecimal subtotal;

	@ManyToOne
	@JoinColumn(name = "discount_id")
	private Discount discount;

	private BigDecimal discountamount;

	private BigDecimal totalafterdiscount;

	private BigDecimal taxrate;

	private BigDecimal taxamount;

	private BigDecimal shippingfee;

	private BigDecimal finalamount;

	@Enumerated(EnumType.STRING)
	private OrderStatus status = OrderStatus.NEW;

	@Enumerated(EnumType.STRING)
	private WarehouseStatus warehousestatus = WarehouseStatus.PENDING_PICK;

	@Enumerated(EnumType.STRING)
	@Column(name = "paymentmethod", nullable = false)
	private PaymentMethodEnum paymentmethod;

	@Enumerated(EnumType.STRING)
	private PaymentStatus paymentstatus = PaymentStatus.PENDING;

	@ManyToOne
	@JoinColumn(name = "branch_id")
	private Branch branch;

	@Column(length = 500)
	private String notes;

	@Column(name = "created_at")
	private LocalDateTime createdAt;

	@Column(name = "updated_at")
	private LocalDateTime updatedAt;

	@ManyToOne
	@JoinColumn(name = "created_by")
	private User createdBy;

	@ManyToOne
	@JoinColumn(name = "updated_by")
	private User updatedBy;

	@OneToMany(mappedBy = "order")
	private List<OrderDetail> orderDetails;

	@OneToMany(mappedBy = "order")
	private List<OrderHistory> histories;

	@OneToMany(mappedBy = "order")
	private List<OrderPayment> payments;
}
