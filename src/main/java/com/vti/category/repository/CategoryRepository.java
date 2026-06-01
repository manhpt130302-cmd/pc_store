package com.vti.category.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.vti.entity.Category;

@Repository
public interface CategoryRepository extends JpaRepository<Category, Integer> {

}
