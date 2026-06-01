package com.vti.entity;

import java.time.LocalDateTime;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonIgnore;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "categories")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Category {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "category_id")
	private Integer categoryId;

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "parent_category_id")
	private Category parentCategory;

	@Column(name = "category_name", nullable = false, length = 100)
	private String categoryName;

	@Column(nullable = false, length = 150, unique = true)
	private String slug;

	@Column(length = 255)
	private String description;

	@Column(name = "image_url")
	private String imageUrl;

	@Column(name = "display_order")
	private Integer displayOrder = 0;

	@Column(name = "is_active")
	private Boolean isActive = true;

	@Column(name = "is_show")
	private Boolean isShow = true;

	@Column(name = "is_deleted")
	private Boolean isDeleted = false;

	@Column(name = "created_at")
	private LocalDateTime createdAt;

	@Column(name = "updated_at")
	private LocalDateTime updatedAt;

	@JsonIgnore
	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "created_by")
	private User createdBy;

	@JsonIgnore
	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "updated_by")
	private User updatedBy;

	@JsonIgnore
	@OneToMany(mappedBy = "category")
	private List<Products> products;

	@PrePersist
	public void prePersist() {
		if (this.slug == null || this.slug.isEmpty()) {
			this.slug = generateSlug(this.categoryName);
		}

		this.createdAt = LocalDateTime.now();
		this.updatedAt = LocalDateTime.now();
	}

	private String generateSlug(String name) {
		return name == null ? null : name.toLowerCase().trim().replaceAll("[^a-z0-9]+", "-").replaceAll("(^-|-$)", "");
	}
}
