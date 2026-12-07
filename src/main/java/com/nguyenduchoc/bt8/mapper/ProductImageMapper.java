package com.nguyenduchoc.bt8.mapper;

import org.springframework.stereotype.Component;

import com.nguyenduchoc.bt8.dto.ProductImageDTO;
import com.nguyenduchoc.bt8.entity.ProductImage;

@Component
public class ProductImageMapper {
    public ProductImageDTO toDTO(ProductImage image) {
        if (image == null) {
            return null;
        }
        ProductImageDTO dto = new ProductImageDTO();
        dto.setId(image.getId());
        dto.setImageUrl(image.getImageUrl());
        dto.setPrimary(image.getPrimary());
        dto.setDisplayOrder(image.getDisplayOrder());
        return dto;
    }
}
