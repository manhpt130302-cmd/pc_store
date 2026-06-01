package com.vti.menuItem.service;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.vti.menuItem.dto.MenuItemResponse;
import com.vti.menuItem.repository.MenuItemRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class MenuItemService {
	@Autowired
	private MenuItemRepository menuItemRepository;

	public List<MenuItemResponse> getMenuItems(String menuName, Integer parentItemId) {
		List<Object[]> results = menuItemRepository.findActiveMenuItems(menuName, parentItemId);

		return results.stream().map(this::mapToMenuItemResponse).collect(Collectors.toList());
	}

	private MenuItemResponse mapToMenuItemResponse(Object[] row) {
		return MenuItemResponse.builder().menuId((Integer) row[0]).menuName((String) row[1]).url((String) row[2])
				.permissionKey((String) row[3]).parentItemId((Integer) row[4]).displayOrder((Integer) row[5])
				.target((String) row[6]).title((String) row[7]).build();
	}
}
