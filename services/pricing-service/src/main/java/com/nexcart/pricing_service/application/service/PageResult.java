package com.nexcart.pricing_service.application.service;
import java.util.List;
public record PageResult<T>(List<T> content, int page, int size, long totalElements, long totalPages) {
    public PageResult { content = List.copyOf(content); }
    public static <T> PageResult<T> of(List<T> content, int page, int size, long total) {
        return new PageResult<>(content, page, size, total, (total + size - 1) / size);
    }
}
