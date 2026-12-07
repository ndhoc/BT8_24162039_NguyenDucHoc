package com.nguyenduchoc.bt8.controller;

import static org.springframework.http.MediaType.APPLICATION_JSON_VALUE;
import static org.springframework.http.MediaType.MULTIPART_FORM_DATA_VALUE;

import java.math.BigDecimal;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.nguyenduchoc.bt8.dto.ApiResponse;
import com.nguyenduchoc.bt8.dto.ProductDTO;
import com.nguyenduchoc.bt8.dto.ProductImageDTO;
import com.nguyenduchoc.bt8.service.ProductService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.parameters.RequestBody;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping(path = "/api/product", produces = APPLICATION_JSON_VALUE)
@RequiredArgsConstructor
@Tag(name = "Product", description = "CRUD sản phẩm")
public class ProductApiController {
    private final ProductService service;

    @GetMapping
    @Operation(summary = "Lấy danh sách sản phẩm có phân trang")
    public ApiResponse<ProductPage> list(@RequestParam(defaultValue = "") String keyword,
                                         @RequestParam(defaultValue = "0") int page,
                                         @RequestParam(defaultValue = "10") int size) {
        var result = service.findAll(keyword, page, size);
        return new ApiResponse<>(true, "Thành công", new ProductPage(
                result.map(ProductView::from).getContent(), result.getNumber(), result.getSize(),
                result.getTotalPages(), result.getTotalElements()));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Lấy sản phẩm theo ID")
    public ApiResponse<ProductView> get(@PathVariable Long id) {
        return new ApiResponse<>(true, "Thành công", ProductView.from(service.findById(id)));
    }

    @PostMapping(consumes = MULTIPART_FORM_DATA_VALUE)
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Thêm sản phẩm", requestBody = @RequestBody(required = true,
            content = @Content(mediaType = MULTIPART_FORM_DATA_VALUE, schema = @Schema(implementation = ProductForm.class))))
    public ApiResponse<ProductView> create(@Parameter(hidden = true) @Valid @ModelAttribute ProductForm form) {
        return new ApiResponse<>(true, "Đã thêm sản phẩm", ProductView.from(service.create(form.toDto())));
    }

    @PutMapping(path = "/{id}", consumes = MULTIPART_FORM_DATA_VALUE)
    @Operation(summary = "Cập nhật sản phẩm", requestBody = @RequestBody(required = true,
            content = @Content(mediaType = MULTIPART_FORM_DATA_VALUE, schema = @Schema(implementation = ProductForm.class))))
    public ApiResponse<ProductView> update(@PathVariable Long id,
                                           @Parameter(hidden = true) @Valid @ModelAttribute ProductForm form) {
        return new ApiResponse<>(true, "Đã cập nhật sản phẩm", ProductView.from(service.update(id, form.toDto())));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Xóa sản phẩm")
    public ApiResponse<Void> delete(@PathVariable Long id) {
        service.delete(id);
        return new ApiResponse<>(true, "Đã xóa sản phẩm", null);
    }

    public record ProductForm(
            @NotBlank(message = "Vui lòng nhập tên sản phẩm")
            @Size(max = 200, message = "Tên sản phẩm tối đa 200 ký tự") String name,
            @NotNull(message = "Vui lòng nhập giá")
            @DecimalMin(value = "0", message = "Giá phải lớn hơn hoặc bằng 0")
            @Digits(integer = 16, fraction = 2, message = "Giá tối đa 16 chữ số nguyên và 2 chữ số thập phân") BigDecimal price,
            @NotNull(message = "Vui lòng nhập số lượng")
            @Min(value = 0, message = "Số lượng phải lớn hơn hoặc bằng 0") Integer quantity,
            @Size(max = 1000, message = "Mô tả tối đa 1000 ký tự") String description,
            Long categoryId,
            @ArraySchema(schema = @Schema(type = "string", format = "binary")) List<MultipartFile> imageFiles) {
        ProductDTO toDto() {
            ProductDTO dto = new ProductDTO();
            dto.setName(name.strip());
            dto.setPrice(price);
            dto.setQuantity(quantity);
            dto.setDescription(description);
            dto.setCategoryId(categoryId);
            dto.setImageFiles(imageFiles);
            return dto;
        }
    }

    public record ProductView(Long id, String name, String price, Integer quantity, String description,
                              Long categoryId, List<ProductImageDTO> images) {
        static ProductView from(ProductDTO dto) {
            return new ProductView(dto.getId(), dto.getName(), dto.getPrice().toPlainString(), dto.getQuantity(),
                    dto.getDescription(), dto.getCategoryId(), dto.getImages());
        }
    }

    public record ProductPage(List<ProductView> items, int page, int size, int totalPages, long totalItems) {
    }
}
