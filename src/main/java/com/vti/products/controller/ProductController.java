package com.vti.products.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.vti.exception.ApiException;
import com.vti.exception.dto.ApiResponse;
import com.vti.products.dto.ProductResponse;
import com.vti.products.form.ProductForm;
import com.vti.products.service.IProductService;

@RestController
@RequestMapping("/api/products")
public class ProductController {

	@Autowired
	private IProductService productService;

	@GetMapping
	public ResponseEntity<ApiResponse<Page<ProductResponse>>> getAllProducts(@RequestParam(defaultValue = "0") int page,
			@RequestParam(defaultValue = "10") int size, @RequestParam(required = false) String search,
			@RequestParam(required = false) String productName, @RequestParam(required = false) String sku,
			@RequestParam(required = false) String brand, @RequestParam(required = false) String category) {
		// return ResponseEntity.ok(productService.getAllProducts(PageRequest.of(page,
		// size)));
		try {
			Page<ProductResponse> products = productService.getAllProducts(PageRequest.of(page, size), search,
					productName, sku, brand, category);
			ApiResponse<Page<ProductResponse>> response = new ApiResponse<>(0, null, products);
			return ResponseEntity.ok(response);
		} catch (Exception e) {
			throw new ApiException(500, e + "Lỗi khi lấy danh sách sản phẩm");
		}
	}

	@GetMapping("/{id}")
	public ResponseEntity<ApiResponse<ProductResponse>> getById(@PathVariable Integer id) {
		//
		try {
			ProductResponse product = productService.getProductById(id);
			ApiResponse<ProductResponse> response = new ApiResponse<>(0, null, product);
			return ResponseEntity.ok(response);
		} catch (Exception e) {
			throw new ApiException(404, "Không tìm thấy sản phẩm có ID: " + id);
		}
	}

	@GetMapping("/name")
	public ResponseEntity<ApiResponse<Page<ProductResponse>>> searchProductByName(@RequestParam String name,
			@RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "10") int size) {
		// return ResponseEntity.ok(productService.findByProductName(name,
		// PageRequest.of(page, size)));
		try {
			Page<ProductResponse> products = productService.findByProductName(name, PageRequest.of(page, size));
			ApiResponse<Page<ProductResponse>> response = new ApiResponse<>(0, null, products);
			return ResponseEntity.ok(response);
		} catch (Exception e) {
			throw new ApiException(404, "không tìm thấy sản phẩm với tên: " + name);
		}
	}

	@GetMapping("/category")
	public ResponseEntity<ApiResponse<Page<ProductResponse>>> searchByCategoryName(@RequestParam String name,
			@RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "10") int size) {
		try {
			Page<ProductResponse> products = productService.findByCategoryName(name, PageRequest.of(page, size));
			ApiResponse<Page<ProductResponse>> response = new ApiResponse<>(0,
					"Tìm kiếm sản phẩm theo danh mục thành công", products);
			return ResponseEntity.ok(response);
		} catch (Exception e) {
			throw new ApiException(404, "không tìm thấy sản phẩm với danh mục: " + name);
		}
		// return ResponseEntity.ok(productService.findByCategoryName(name,
		// PageRequest.of(page, size)));
	}

	@PostMapping
	public ResponseEntity<ApiResponse<ProductResponse>> create(@RequestBody ProductForm request) {
		try {
			ProductResponse product = productService.createProduct(request);
			ApiResponse<ProductResponse> response = new ApiResponse<>(0, "Tạo sản phẩm thành công", product);
			return ResponseEntity.ok(response);
		} catch (Exception e) {
			throw new ApiException(500, "Lỗi khi tạo sản phẩm");
		}
	}

	@PutMapping("/{id}")
	public ResponseEntity<ApiResponse<ProductResponse>> update(@PathVariable Integer id,
			@RequestBody ProductForm request) {
		try {
			ProductResponse product = productService.updateProduct(id, request);
			ApiResponse<ProductResponse> response = new ApiResponse<>(0, "Cập nhật sản phẩm thành công", product);
			return ResponseEntity.ok(response);
		} catch (Exception e) {
			throw new ApiException(500, "Lỗi khi cập nhật sản phẩm" + e.getMessage());
		}
	}

	@DeleteMapping("/{id}")
	public ResponseEntity<ApiResponse<String>> delete(@PathVariable Integer id) {
		// productService.deleteProduct(id);
		// return ResponseEntity.ok("Đã xóa sản phẩm ID: " + id);
		// tại sao đoạn code này khi xóa thành công mà trên database vẫn không mất ?
		try {
			productService.deleteProduct(id);
			ApiResponse<String> response = new ApiResponse<>(0, "Xóa sản phẩm thành công", "Đã xóa sản phẩm ID: " + id);
			return ResponseEntity.ok(response);
		} catch (Exception e) {
			throw new ApiException(500, "Lỗi khi xóa sản phẩm");
		}
	}
}
