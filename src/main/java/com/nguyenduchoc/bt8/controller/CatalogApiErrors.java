package com.nguyenduchoc.bt8.controller;

import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.multipart.support.MissingServletRequestPartException;
import org.springframework.web.server.ResponseStatusException;

import com.nguyenduchoc.bt8.dto.ApiResponse;
import com.nguyenduchoc.bt8.service.ProductNotFoundException;

@RestControllerAdvice(assignableTypes = {CategoryApiController.class, ProductApiController.class})
class CatalogApiErrors {
    @ExceptionHandler(ResponseStatusException.class)
    ResponseEntity<ApiResponse<Void>> statusError(ResponseStatusException exception) {
        return ResponseEntity.status(exception.getStatusCode())
                .body(new ApiResponse<>(false, exception.getReason(), null));
    }

    @ExceptionHandler(IllegalArgumentException.class)
    ResponseEntity<ApiResponse<Void>> invalidInput(IllegalArgumentException exception) {
        return ResponseEntity.badRequest().body(new ApiResponse<>(false, exception.getMessage(), null));
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    ResponseEntity<ApiResponse<Void>> invalidForm(MethodArgumentNotValidException exception) {
        var error = exception.getFieldError();
        String message = error == null || error.isBindingFailure()
                ? "Dữ liệu biểu mẫu không hợp lệ" : error.getDefaultMessage();
        return ResponseEntity.badRequest().body(new ApiResponse<>(false, message, null));
    }

    @ExceptionHandler(ProductNotFoundException.class)
    ResponseEntity<ApiResponse<Void>> missingProduct(ProductNotFoundException exception) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(new ApiResponse<>(false, exception.getMessage(), null));
    }

    @ExceptionHandler(MissingServletRequestPartException.class)
    ResponseEntity<ApiResponse<Void>> missingPart(MissingServletRequestPartException exception) {
        return ResponseEntity.badRequest()
                .body(new ApiResponse<>(false, "Thiếu trường " + exception.getRequestPartName(), null));
    }

    @ExceptionHandler(MissingServletRequestParameterException.class)
    ResponseEntity<ApiResponse<Void>> missingParameter(MissingServletRequestParameterException exception) {
        return ResponseEntity.badRequest()
                .body(new ApiResponse<>(false, "Thiếu tham số " + exception.getParameterName(), null));
    }

    @ExceptionHandler(OptimisticLockingFailureException.class)
    ResponseEntity<ApiResponse<Void>> concurrentUpdate() {
        return ResponseEntity.status(HttpStatus.CONFLICT)
                .body(new ApiResponse<>(false, "Danh mục vừa thay đổi. Vui lòng thử lại.", null));
    }
}
