package com.stockflow.dto;

import com.stockflow.entity.Category;
import java.time.Instant;

public record CategoryResponse(Long id, String name, Instant createdAt) {
    public static CategoryResponse from(Category category) {
        return new CategoryResponse(category.getId(), category.getName(), category.getCreatedAt());
    }
}
