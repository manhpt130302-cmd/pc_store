package com.vti.entity;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "order_details")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class OrderDetail {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "order_detail_id")
	private Integer orderDetailId;

	@ManyToOne
	@JoinColumn(name = "order_id")
	private Order order;

	// THAY ĐỔI: Thay vì product_id, giờ liên kết với cart_item_id
//	@ManyToOne
//	@JoinColumn(name = "cart_item_id")
//	private CartItem cartItem;

//	@OneToMany
//	@JoinColumn(name = "order_detail_id") // CartItem sẽ có order_detail_id
//	private List<CartItem> cartItems;

	@ManyToOne
	@JoinColumn(name = "product_id")
	private Products products;

	private Integer quantity;

	private BigDecimal unitprice;

	private BigDecimal taxrate;

	private BigDecimal taxamount;

	private BigDecimal discountpercent;

	private BigDecimal finalprice;

	@Column(columnDefinition = "json")
	private String productsnapshot;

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
}
