package com.nguyenduchoc.bt8.mapper;

import org.springframework.stereotype.Component;
import java.util.stream.Collectors;

import com.nguyenduchoc.bt8.dto.ProductDTO;
import com.nguyenduchoc.bt8.entity.Product;
import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
public class ProductMapper {
    private final ProductImageMapper imageMapper;
    public ProductDTO toDTO(Product product) {
        if (product == null) {
            return null;
        }
        ProductDTO dto = new ProductDTO();
        dto.setId(product.getId());
        if (product.getCategory() != null) {
            dto.setCategoryId(product.getCategory().getCategoryId());
        }
        dto.setName(product.getName());
        dto.setPrice(product.getPrice());
        dto.setQuantity(product.getQuantity());
        dto.setDescription(product.getDescription());
        dto.setImages(product.getImages().stream().map(imageMapper::toDTO).collect(Collectors.toList()));
        return dto;
    }

    public Product toEntity(ProductDTO dto) {
        if (dto == null) {
            return null;
        }
        Product product = new Product();
        updateEntity(dto, product);
        return product;
    }

    public void updateEntity(ProductDTO dto, Product product) {
        product.setName(dto.getName());
        product.setPrice(dto.getPrice());
        product.setQuantity(dto.getQuantity());
        product.setDescription(dto.getDescription());
    }
}
