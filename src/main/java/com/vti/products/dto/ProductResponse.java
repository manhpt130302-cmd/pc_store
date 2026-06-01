package com.vti.products.dto;

import java.math.BigDecimal;
import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ProductResponse {
	private Integer productId;
	private String productName;
	private String slug;
	private String shortDescription;
	private String description; // ✅ thêm để client xem chi tiết
	private String brand;
	private BigDecimal price;
	private BigDecimal discountPrice;
	private String imageUrl;
	private Boolean isActive;
	private Boolean isFeatured; // ✅ thêm để client hiển thị “sản phẩm nổi bật”
	private String sku; // ✅ hiển thị để admin xem SKU
	private Integer categoryId;
	private String categoryName;
	private List<ProductAttributesResponse> productAttributesResponses;
	private Integer stock;
}
