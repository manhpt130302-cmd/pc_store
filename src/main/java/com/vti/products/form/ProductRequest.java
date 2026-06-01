package com.vti.products.form;

import java.math.BigDecimal;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ProductRequest {
    private String productName;
    private String slug;              // có thể để null, hệ thống sẽ tự sinh
    private String shortDescription;
    private String description;
    private String brand;
    private BigDecimal price;
    private BigDecimal discountPrice;
    private String imageUrl;
    private Boolean isActive = true;  // mặc định đang hoạt động
    private Boolean isFeatured = false;
    private Integer categoryId;       // id loại sản phẩm gửi lên
}
