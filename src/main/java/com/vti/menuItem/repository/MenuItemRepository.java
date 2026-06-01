package com.vti.menuItem.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.vti.entity.MenuItem;

@Repository
public interface MenuItemRepository extends JpaRepository<MenuItem, Integer> {

	@Query(value = """
			SELECT
			    m.menu_id,
			    m.menu_name,
			    m.url,
			    m.permission_key,
			    m.parent_item_id,
			    m.display_order,
			    m.target,
			    m.title
			FROM menu_items m
			WHERE m.is_active = 1
			    AND m.is_deleted = 0
			    AND (:menuName IS NULL OR m.menu_name LIKE CONCAT('%', :menuName, '%'))
			    AND (:parentItemId IS NULL OR m.parent_item_id = :parentItemId)
			ORDER BY m.display_order ASC
			""", nativeQuery = true)
	List<Object[]> findActiveMenuItems(@Param("menuName") String menuName, @Param("parentItemId") Integer parentItemId);
}
