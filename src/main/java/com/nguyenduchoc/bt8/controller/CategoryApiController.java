package com.nguyenduchoc.bt8.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.nguyenduchoc.bt8.dto.ApiResponse;
import com.nguyenduchoc.bt8.dto.CategoryDTO;
import com.nguyenduchoc.bt8.service.CategoryService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping(path = "/api/category", produces = MediaType.APPLICATION_JSON_VALUE)
@RequiredArgsConstructor
@Tag(name = "Category", description = "CRUD danh mục sản phẩm")
public class CategoryApiController {
    private final CategoryService service;

    @GetMapping
    @Operation(summary = "Lấy danh sách danh mục")
    public ApiResponse<List<CategoryDTO>> getAllCategory() {
        return new ApiResponse<>(true, "Thành công", service.findAll());
    }

    @PostMapping("/getCategory")
    @Operation(summary = "Lấy danh mục theo ID", responses = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", useReturnTypeSchema = true),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "ID không hợp lệ",
                    content = @Content(schema = @Schema(implementation = ApiResponse.class))),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Không tìm thấy danh mục",
                    content = @Content(schema = @Schema(implementation = ApiResponse.class)))
    })
    public ApiResponse<CategoryDTO> getCategory(@RequestParam("id") Long id) {
        return new ApiResponse<>(true, "Thành công", service.findById(id));
    }

    @PostMapping(path = "/addCategory", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Thêm danh mục và ảnh đại diện tùy chọn", responses = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "201", useReturnTypeSchema = true),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Dữ liệu hoặc ảnh không hợp lệ",
                    content = @Content(schema = @Schema(implementation = ApiResponse.class))),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "409", description = "Tên danh mục đã tồn tại",
                    content = @Content(schema = @Schema(implementation = ApiResponse.class)))
    })
    public ApiResponse<CategoryDTO> addCategory(
            @RequestPart @NotBlank @Size(max = 200) String categoryName,
            @RequestPart(required = false) MultipartFile icon) {
        return new ApiResponse<>(true, "Thêm thành công", service.create(categoryName, icon));
    }

    @PutMapping(path = "/updateCategory", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @Operation(summary = "Cập nhật danh mục, giữ ảnh cũ nếu không tải ảnh mới", responses = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", useReturnTypeSchema = true),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Dữ liệu hoặc ảnh không hợp lệ",
                    content = @Content(schema = @Schema(implementation = ApiResponse.class))),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Không tìm thấy danh mục",
                    content = @Content(schema = @Schema(implementation = ApiResponse.class))),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "409", description = "Tên đã tồn tại hoặc danh mục vừa thay đổi",
                    content = @Content(schema = @Schema(implementation = ApiResponse.class)))
    })
    public ApiResponse<CategoryDTO> updateCategory(
            @RequestParam Long categoryId,
            @RequestPart @NotBlank @Size(max = 200) String categoryName,
            @RequestPart(required = false) MultipartFile icon) {
        return new ApiResponse<>(true, "Cập nhật thành công", service.update(categoryId, categoryName, icon));
    }

    @DeleteMapping("/deleteCategory")
    @Operation(summary = "Xóa danh mục chưa có sản phẩm", responses = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", useReturnTypeSchema = true),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "ID không hợp lệ",
                    content = @Content(schema = @Schema(implementation = ApiResponse.class))),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Không tìm thấy danh mục",
                    content = @Content(schema = @Schema(implementation = ApiResponse.class))),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "409", description = "Danh mục có sản phẩm hoặc vừa thay đổi",
                    content = @Content(schema = @Schema(implementation = ApiResponse.class)))
    })
    public ApiResponse<CategoryDTO> deleteCategory(@RequestParam Long categoryId) {
        return new ApiResponse<>(true, "Xóa thành công", service.delete(categoryId));
    }
}
