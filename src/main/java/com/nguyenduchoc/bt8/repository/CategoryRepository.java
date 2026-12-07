package com.nguyenduchoc.bt8.repository;

import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.nguyenduchoc.bt8.entity.Category;

public interface CategoryRepository extends JpaRepository<Category, Long> {
    Optional<Category> findFirstByCategoryNameIgnoreCaseOrderByCategoryIdAsc(String categoryName);
    boolean existsByCategoryNameIgnoreCase(String categoryName);
    boolean existsByCategoryNameIgnoreCaseAndCategoryIdNot(String categoryName, Long categoryId);

    @Query("select c from Category c where locate(upper(:keyword), upper(c.categoryName)) > 0")
    Page<Category> findByCategoryNameContainingIgnoreCase(@Param("keyword") String keyword, Pageable pageable);
}
