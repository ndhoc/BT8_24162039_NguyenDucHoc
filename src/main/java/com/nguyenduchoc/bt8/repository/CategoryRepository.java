package com.nguyenduchoc.bt8.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.nguyenduchoc.bt8.entity.Category;

public interface CategoryRepository extends JpaRepository<Category, Long> {
    boolean existsByCategoryNameIgnoreCase(String categoryName);
    boolean existsByCategoryNameIgnoreCaseAndCategoryIdNot(String categoryName, Long categoryId);
}
