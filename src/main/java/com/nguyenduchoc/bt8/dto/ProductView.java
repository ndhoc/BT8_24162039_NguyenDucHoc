package com.nguyenduchoc.bt8.dto;

import java.util.List;

public record ProductView(Long id, String name, String price, Integer quantity, String description,
                          Long categoryId, List<ProductImageDTO> images) {
    public static ProductView from(ProductDTO dto) {
        return new ProductView(dto.getId(), dto.getName(), dto.getPrice().toPlainString(), dto.getQuantity(),
                dto.getDescription(), dto.getCategoryId(), dto.getImages());
    }
}
