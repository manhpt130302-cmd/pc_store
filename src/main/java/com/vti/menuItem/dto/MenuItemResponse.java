package com.vti.menuItem.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MenuItemResponse {
	private Integer menuId;
	private String menuName;

	private String url;
	private String permissionKey;
	private Integer parentItemId;
	private Integer displayOrder;
	private String target;
	private String title;

}
