package com.vti.menuItem.form;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class MenuItemSearchRequest {
	private String menuName;
	private Integer parentItemId;

}
