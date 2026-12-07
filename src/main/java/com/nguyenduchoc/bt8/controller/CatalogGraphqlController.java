package com.nguyenduchoc.bt8.controller;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.data.domain.Page;
import org.springframework.graphql.data.method.annotation.Argument;
import org.springframework.graphql.data.method.annotation.GraphQlExceptionHandler;
import org.springframework.graphql.data.method.annotation.MutationMapping;
import org.springframework.graphql.data.method.annotation.QueryMapping;
import org.springframework.graphql.execution.ErrorType;
import org.springframework.stereotype.Controller;
import org.springframework.validation.BindException;
import org.springframework.web.server.ResponseStatusException;

import com.nguyenduchoc.bt8.dto.CategoryDTO;
import com.nguyenduchoc.bt8.dto.ProductDTO;
import com.nguyenduchoc.bt8.dto.ProductView;
import com.nguyenduchoc.bt8.service.CategoryService;
import com.nguyenduchoc.bt8.service.ProductNotFoundException;
import com.nguyenduchoc.bt8.service.ProductService;

import graphql.GraphQLError;
import graphql.GraphqlErrorBuilder;
import jakarta.validation.ConstraintViolationException;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.RequiredArgsConstructor;

@Controller
@RequiredArgsConstructor
public class CatalogGraphqlController {
    private final ProductService products;
    private final CategoryService categories;

    @QueryMapping
    public List<ProductView> productsByPrice() {
        return pricedProducts(null);
    }

    @QueryMapping
    public List<ProductView> productsByCategory(@Argument Long categoryId) {
        return pricedProducts(categoryId);
    }

    private List<ProductView> pricedProducts(Long categoryId) {
        return products.findByPriceAscending(categoryId).stream().map(ProductView::from).toList();
    }

    @QueryMapping
    public List<CategoryDTO> categoryOptions() {
        return categories.findAll();
    }

    @QueryMapping
    public CatalogPage<ProductView> products(@Argument String keyword, @Argument int page, @Argument int size) {
        return CatalogPage.from(products.findAll(keyword, page, size).map(ProductView::from));
    }

    @QueryMapping
    public CatalogPage<CategoryDTO> categories(@Argument String keyword, @Argument int page, @Argument int size) {
        return CatalogPage.from(categories.findPage(keyword, page, size));
    }

    @QueryMapping
    public ProductView product(@Argument Long id) {
        return ProductView.from(products.findById(id));
    }

    @QueryMapping
    public CategoryDTO category(@Argument Long id) {
        return categories.findById(id);
    }

    @MutationMapping
    public ProductView createProduct(@Argument @Valid ProductInput input) {
        return ProductView.from(products.create(input.toDto()));
    }

    @MutationMapping
    public ProductView updateProduct(@Argument Long id, @Argument @Valid ProductInput input) {
        return ProductView.from(products.update(id, input.toDto()));
    }

    @MutationMapping
    public Long deleteProduct(@Argument Long id) {
        products.delete(id);
        return id;
    }

    @MutationMapping
    public CategoryDTO createCategory(@Argument @Valid CategoryInput input) {
        return categories.create(input.categoryName(), null);
    }

    @MutationMapping
    public CategoryDTO updateCategory(@Argument Long id, @Argument @Valid CategoryInput input) {
        return categories.update(id, input.categoryName(), null);
    }

    @MutationMapping
    public Long deleteCategory(@Argument Long id) {
        return categories.delete(id).categoryId();
    }

    @GraphQlExceptionHandler
    GraphQLError onRequestError(ResponseStatusException exception, GraphqlErrorBuilder<?> error) {
        int status = exception.getStatusCode().value();
        return error.errorType(status == 404 ? ErrorType.NOT_FOUND : ErrorType.BAD_REQUEST)
                .message(exception.getReason()).extensions(Map.of("status", status)).build();
    }

    @GraphQlExceptionHandler
    GraphQLError onMissingProduct(ProductNotFoundException exception, GraphqlErrorBuilder<?> error) {
        return error.errorType(ErrorType.NOT_FOUND).message(exception.getMessage()).build();
    }

    @GraphQlExceptionHandler
    GraphQLError onInvalidInput(ConstraintViolationException exception, GraphqlErrorBuilder<?> error) {
        String message = exception.getConstraintViolations().stream()
                .map(violation -> violation.getMessage())
                .sorted()
                .findFirst()
                .orElse("Dữ liệu không hợp lệ");
        return error.errorType(ErrorType.BAD_REQUEST).message(message).build();
    }

    @GraphQlExceptionHandler(BindException.class)
    GraphQLError onBindingError(GraphqlErrorBuilder<?> error) {
        return error.errorType(ErrorType.BAD_REQUEST).message("Tham số GraphQL không hợp lệ").build();
    }

    @GraphQlExceptionHandler(OptimisticLockingFailureException.class)
    GraphQLError onConcurrentUpdate(GraphqlErrorBuilder<?> error) {
        return error.errorType(ErrorType.BAD_REQUEST).message("Dữ liệu vừa thay đổi. Vui lòng thử lại.")
                .extensions(Map.of("status", 409)).build();
    }

    public record CatalogPage<T>(List<T> items, int page, int size, int totalPages, long totalItems) {
        static <T> CatalogPage<T> from(Page<T> result) {
            return new CatalogPage<>(result.getContent(), result.getNumber(), result.getSize(),
                    result.getTotalPages(), result.getTotalElements());
        }
    }

    public record ProductInput(
            @NotBlank(message = "Vui lòng nhập tên sản phẩm")
            @Size(max = 200, message = "Tên sản phẩm tối đa 200 ký tự") String name,
            @Pattern(regexp = "[0-9]{1,16}(\\.[0-9]{1,2})?",
                    message = "Giá phải từ 0, tối đa 16 chữ số nguyên và 2 chữ số thập phân") String price,
            @Min(value = 0, message = "Số lượng phải lớn hơn hoặc bằng 0") int quantity,
            @Size(max = 1000, message = "Mô tả tối đa 1000 ký tự") String description,
            Long categoryId) {
        ProductDTO toDto() {
            ProductDTO dto = new ProductDTO();
            dto.setName(name.strip());
            dto.setPrice(new BigDecimal(price));
            dto.setQuantity(quantity);
            dto.setDescription(description);
            dto.setCategoryId(categoryId);
            return dto;
        }
    }

    public record CategoryInput(
            @NotBlank(message = "Vui lòng nhập tên danh mục")
            @Size(max = 200, message = "Tên danh mục tối đa 200 ký tự") String categoryName) {
    }
}
