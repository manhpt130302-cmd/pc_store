package com.vti.products.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.vti.exception.ApiException;
import com.vti.exception.dto.ApiResponse;
import com.vti.products.dto.ProductAttributesResponse;
import com.vti.products.form.ProductAttributesForm;
import com.vti.products.form.UpdateProductAttributesForm;
import com.vti.products.service.IProductAttributesService;

@RestController
@RequestMapping("/product_attribute")
public class ProductAttributesController {

	private String getEmail() {
		return SecurityContextHolder.getContext().getAuthentication().getName();
	}

	@Autowired
	private IProductAttributesService productAttributesService;

//	@GetMapping("path")
//	public ResponseEntity<ApiResponse<ProductAttributesResponse>> getAllAttributes(@RequestParam Integer productid) {
//		try {
//			ProductAttributesResponse productAttributesResponse = productAttributesService.getAllAttributes(productid);
//
//			ApiResponse<ProductAttributesResponse> response = new ApiResponse<ProductAttributesResponse>(0,
//					"lấy danh sách thành công", productAttributesResponse);
//
//			return ResponseEntity.ok(response);
//		} catch (Exception e) {
//			throw new ApiException(0, e.getMessage());
//		}
//
//	}

	@PostMapping("/creat")
	@PreAuthorize("hasAnyRole('ADMIN', 'STAFF')")
	public ResponseEntity<ApiResponse<ProductAttributesResponse>> creatProductAttribute(
			@RequestBody ProductAttributesForm req) {
		try {
			String email = getEmail();

			ProductAttributesResponse productAttributesResponse = productAttributesService.creatProductAttribute(req,
					email);
			ApiResponse<ProductAttributesResponse> response = new ApiResponse<ProductAttributesResponse>(0,
					"tạo mới thuộc tính thành công", productAttributesResponse);
			return ResponseEntity.ok(response);
		} catch (Exception e) {
			throw new ApiException(0, e.getMessage());
		}

	}

	@PutMapping("/update")
	@PreAuthorize("hasAnyRole('ADMIN', 'STAFF')")
	public ResponseEntity<ApiResponse<ProductAttributesResponse>> updateProductAttribute(
			@RequestBody UpdateProductAttributesForm req) {
		try {
			String email = getEmail();

			ProductAttributesResponse productAttributesResponse = productAttributesService.updateProductAttribute(req,
					email);
			ApiResponse<ProductAttributesResponse> response = new ApiResponse<ProductAttributesResponse>(0,
					"update thuộc tính thành công", productAttributesResponse);
			return ResponseEntity.ok(response);
		} catch (Exception e) {
			throw new ApiException(0, e.getMessage());
		}

	}

	@DeleteMapping("/delete")
	@PreAuthorize("hasAnyRole('ADMIN', 'STAFF')")
	public ResponseEntity<ApiResponse<String>> deleteProductAttribute(@RequestBody ProductAttributesForm req) {
		try {
			String email = getEmail();

			productAttributesService.deleteProductAttribute(req, email);
			ApiResponse<String> response = new ApiResponse<String>(0,
					"xoá thành công thuộc tính sản phẩm id:" + req.getAttributeId(), null);
			return ResponseEntity.ok(response);

		} catch (ApiException e) {
			throw new ApiException(404, "lỗi xoá thuộc tính sản phẩm");
		}

	}

	@DeleteMapping("/clear")
	@PreAuthorize("hasAnyRole('ADMIN', 'STAFF')")
	public ResponseEntity<ApiResponse<String>> clearAllProductAttribute(@RequestBody ProductAttributesForm req) {
		try {
			String email = getEmail();

			productAttributesService.clearAllProductAttribute(req, email);
			ApiResponse<String> response = new ApiResponse<String>(0,
					"xoá thành công tất cả thuộc tính sản phẩm id:" + req.getProduct_id(), null);
			return ResponseEntity.ok(response);

		} catch (ApiException e) {
			throw new ApiException(404, "lỗi xoá thuộc tính sản phẩm");
		}

	}
}
