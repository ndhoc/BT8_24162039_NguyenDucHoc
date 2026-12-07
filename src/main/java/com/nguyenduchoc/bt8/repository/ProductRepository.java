package com.nguyenduchoc.bt8.repository;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.nguyenduchoc.bt8.entity.Product;

public interface ProductRepository extends JpaRepository<Product, Long> {
    @Query("select p from Product p where locate(upper(:keyword), upper(p.name)) > 0")
    Page<Product> findByNameContainingIgnoreCase(@Param("keyword") String keyword, Pageable pageable);
    boolean existsByCategoryCategoryId(Long categoryId);

    @EntityGraph(attributePaths = "images")
    List<Product> findAllByOrderByPriceAscIdAsc();

    @EntityGraph(attributePaths = "images")
    List<Product> findByCategoryCategoryIdOrderByPriceAscIdAsc(Long categoryId);
}
