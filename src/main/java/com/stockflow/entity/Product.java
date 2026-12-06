package com.stockflow.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.Instant;

@Entity
@Table(name = "products")
public class Product {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "organization_id", nullable = false, updatable = false)
    private Long organizationId;

    @Column(nullable = false, updatable = false, length = 50)
    private String sku;

    @Column(nullable = false, length = 200)
    private String name;

    @Column(name = "category_id")
    private Long categoryId;

    @Column(name = "unit_id", nullable = false)
    private Long unitId;

    @Column(nullable = false, precision = 19, scale = 4)
    private BigDecimal price;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private ProductStatus status;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    protected Product() {
    }

    public Product(Long organizationId, String sku, String name, Long categoryId, Long unitId, BigDecimal price) {
        this.organizationId = organizationId;
        this.sku = sku;
        this.name = name;
        this.categoryId = categoryId;
        this.unitId = unitId;
        this.price = price;
        this.status = ProductStatus.ACTIVE;
    }

    @PrePersist
    void onCreate() {
        Instant now = Instant.now();
        this.createdAt = now;
        this.updatedAt = now;
    }

    @PreUpdate
    void onUpdate() {
        this.updatedAt = Instant.now();
    }

    public void update(String name, Long categoryId, Long unitId, BigDecimal price) {
        this.name = name;
        this.categoryId = categoryId;
        this.unitId = unitId;
        this.price = price;
    }

    public void archive() {
        this.status = ProductStatus.ARCHIVED;
    }

    public void unarchive() {
        this.status = ProductStatus.ACTIVE;
    }

    public Long getId() { return id; }
    public Long getOrganizationId() { return organizationId; }
    public String getSku() { return sku; }
    public String getName() { return name; }
    public Long getCategoryId() { return categoryId; }
    public Long getUnitId() { return unitId; }
    public BigDecimal getPrice() { return price; }
    public ProductStatus getStatus() { return status; }
    public Instant getCreatedAt() { return createdAt; }
    public Instant getUpdatedAt() { return updatedAt; }
}
