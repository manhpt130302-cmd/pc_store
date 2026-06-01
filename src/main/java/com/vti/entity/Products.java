package com.vti.entity;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.Lob;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "products")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Products {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "product_id")
	private Integer productId;

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "category_id", nullable = false)
	private Category category;

	@Column(name = "product_name", nullable = false, length = 150)
	private String productName;

	@Column(name = "slug", nullable = false, length = 150, unique = true)
	private String slug;

	@Column(name = "short_description", length = 255)
	private String shortDescription;

	@Lob
	@Column(name = "description")
	private String description;

	@Column(name = "brand", length = 100)
	private String brand;

	@Column(name = "sku", nullable = false, length = 50, unique = true)
	private String sku;

	@Column(name = "price", nullable = false, precision = 12, scale = 2)
	private BigDecimal price;

	@Column(name = "discount_price", precision = 12, scale = 2)
	private BigDecimal discountPrice;

	@Column(name = "image_url", length = 10000)
	private String imageUrl;

	@Builder.Default
	@Column(name = "is_active")
	private Boolean isActive = true;

	@Column(name = "is_featured")
	private Boolean isFeatured = false;

	@Column(name = "is_deleted")
	private Boolean isDeleted = false;

	@Builder.Default
	@Column(name = "stock", nullable = false)
	private Integer stock = 0;

	@Column(name = "created_at", updatable = false)
	private LocalDateTime createdAt;

	@Column(name = "updated_at")
	private LocalDateTime updatedAt;

	// Relationships

	@OneToMany(mappedBy = "products", cascade = CascadeType.ALL)
	private List<Reservation> reservations;

	@OneToMany(mappedBy = "products", cascade = CascadeType.ALL)
	private List<InventoryLog> inventoryLogs;

	@ManyToOne
	@JoinColumn(name = "created_by")
	private User createdBy;

	@ManyToOne
	@JoinColumn(name = "updated_by")
	private User updatedBy;

	@OneToMany(mappedBy = "products")
	private List<ProductAttribute> productAttributes = new ArrayList<>();

	public void setProductAttributes(List<ProductAttribute> attrs) {
		this.productAttributes.clear();
		if (attrs != null) {
			attrs.forEach(a -> a.setProducts(this));
			this.productAttributes.addAll(attrs);

		}

	}

//    @OneToMany(mappedBy = "products")
//    private List<OrderDetail> orderDetails;

	@OneToMany(mappedBy = "products")
	private List<Review> reviews;

	// ✅ Tự động sinh slug và sku + cập nhật thời gian
	@PrePersist
	public void prePersist() {
		if (this.slug == null || this.slug.isEmpty()) {
			this.slug = generateSlug(this.productName);
		}
		if (this.sku == null || this.sku.isEmpty()) {
			this.sku = generateSku();
		}
		this.createdAt = LocalDateTime.now();
		this.updatedAt = LocalDateTime.now();
	}

	@PreUpdate
	public void preUpdate() {
		if (this.slug == null || this.slug.isEmpty()) {
			this.slug = generateSlug(this.productName);
		}
		this.updatedAt = LocalDateTime.now();
	}

	private String generateSku() {
		return "SKU-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
	}

	private String generateSlug(String name) {
		return name == null ? null : name.toLowerCase().trim().replaceAll("[^a-z0-9]+", "-").replaceAll("(^-|-$)", "");
	}
}
