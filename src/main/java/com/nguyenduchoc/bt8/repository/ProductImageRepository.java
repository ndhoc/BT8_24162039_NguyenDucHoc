package com.nguyenduchoc.bt8.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.nguyenduchoc.bt8.entity.ProductImage;

public interface ProductImageRepository extends JpaRepository<ProductImage, Long> {
    List<ProductImage> findByProductIdOrderByDisplayOrderAsc(Long productId);
    long countByProductId(Long productId);
}
