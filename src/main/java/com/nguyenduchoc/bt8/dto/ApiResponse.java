package com.nguyenduchoc.bt8.dto;

public record ApiResponse<T>(boolean status, String message, T body) {
}
