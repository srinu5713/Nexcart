package com.nexcart.seller_service.domain.repository;

import java.util.List;

public record PageResult<T>(List<T> items, int page, int size, long totalElements) {
}
