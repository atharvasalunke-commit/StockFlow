package com.stockflow.dto;

import com.stockflow.entity.Product;
import com.stockflow.entity.ProductStatus;
import java.math.BigDecimal;
import java.time.Instant;

public record ProductResponse(Long id, String sku, String name, Long categoryId, Long unitId,
                              BigDecimal price, ProductStatus status, Instant createdAt) {
    public static ProductResponse from(Product product) {
        return new ProductResponse(product.getId(), product.getSku(), product.getName(),
                product.getCategoryId(), product.getUnitId(), product.getPrice(),
                product.getStatus(), product.getCreatedAt());
    }
}
