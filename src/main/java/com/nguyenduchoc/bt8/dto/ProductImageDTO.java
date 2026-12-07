package com.nguyenduchoc.bt8.dto;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ProductImageDTO {
    private Long id;
    private String imageUrl;
    private Boolean primary;
    private Integer displayOrder;
}
