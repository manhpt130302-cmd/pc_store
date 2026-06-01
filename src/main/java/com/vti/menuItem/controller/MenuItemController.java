package com.vti.menuItem.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.vti.menuItem.dto.MenuItemResponse;
import com.vti.menuItem.form.MenuItemSearchRequest;
import com.vti.menuItem.service.MenuItemService;

import lombok.RequiredArgsConstructor;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/menu-items")
public class MenuItemController {
	@Autowired
	private MenuItemService menuItemService;

//	@PreAuthorize("hasAnyRole('ADMIN', 'SALES_STAFF', 'CUSTOMER')")
	@GetMapping
	public ResponseEntity<List<MenuItemResponse>> getMenuItems(
			@RequestParam(required = false) MenuItemSearchRequest request) {

		String menuName = null;
		Integer parentItemId = null;

		if (request != null) {
			menuName = (request.getMenuName() != null && !request.getMenuName().trim().isEmpty())
					? request.getMenuName()
					: null;
			parentItemId = request.getParentItemId();
		}

		List<MenuItemResponse> menuItems = menuItemService.getMenuItems(menuName, parentItemId);
		return ResponseEntity.ok(menuItems);
	}
}
