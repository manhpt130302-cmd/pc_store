package com.vti.entity;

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
@Table(name = "product_attributes")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ProductAttribute {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "attribute_id")
	private Integer attributeId;

	@Column(name = "attribute_key", nullable = false, length = 100)
	private String attributeKey;

	@Column(name = "attribute_value", nullable = false, length = 100)
	private String attributeValue;

	@ManyToOne
	@JoinColumn(name = "product_id")
	private Products products;

	@Column(name = "is_active")
	private Boolean isActive = true;

}
