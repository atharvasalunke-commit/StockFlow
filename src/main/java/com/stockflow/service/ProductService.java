package com.stockflow.service;

import com.stockflow.common.BadRequestException;
import com.stockflow.common.ConflictException;
import com.stockflow.common.ResourceNotFoundException;
import com.stockflow.dto.CreateProductRequest;
import com.stockflow.dto.PageResponse;
import com.stockflow.dto.ProductResponse;
import com.stockflow.dto.UpdateProductRequest;
import com.stockflow.entity.Product;
import com.stockflow.entity.Role;
import com.stockflow.repository.CategoryRepository;
import com.stockflow.repository.ProductRepository;
import com.stockflow.repository.UnitRepository;
import java.util.ArrayList;
import java.util.List;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ProductService {
    private static final int MAX_PAGE_SIZE = 100;

    private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository;
    private final UnitRepository unitRepository;
    private final OrganizationAccessService access;

    public ProductService(ProductRepository productRepository, CategoryRepository categoryRepository,
                          UnitRepository unitRepository, OrganizationAccessService access) {
        this.productRepository = productRepository;
        this.categoryRepository = categoryRepository;
        this.unitRepository = unitRepository;
        this.access = access;
    }

    @Transactional
    public ProductResponse create(Long organizationId, Long userId, CreateProductRequest request) {
        access.requireRole(organizationId, userId, Role.OWNER, Role.ADMIN);
        requireCategoryInOrganization(organizationId, request.categoryId());
        requireUnit(request.unitId());

        String sku = request.sku().trim();
        if (productRepository.existsByOrganizationIdAndSku(organizationId, sku)) {
            throw new ConflictException("This organization already has a product with this SKU");
        }
        Product product = new Product(organizationId, sku, request.name().trim(),
                request.categoryId(), request.unitId(), request.price());
        try {
            return ProductResponse.from(productRepository.saveAndFlush(product));
        } catch (DataIntegrityViolationException e) {
            String reason = String.valueOf(e.getMostSpecificCause().getMessage());
            if (reason.contains("uk_products_org_sku")) {
                throw new ConflictException("This organization already has a product with this SKU");
            }
            throw e;
        }
    }

    @Transactional(readOnly = true)
    public PageResponse<ProductResponse> list(Long organizationId, Long userId, Long categoryId, boolean includeArchived, int page, int size) {
        access.requireMember(organizationId, userId);
        if (page < 0) {
            throw new BadRequestException("page must be 0 or more");
        }
        if (size < 1 || size > MAX_PAGE_SIZE) {
            throw new BadRequestException("size must be between 1 and " + MAX_PAGE_SIZE);
        }
        PageRequest pageRequest = PageRequest.of(page, size, Sort.by("name", "id"));
        Page<Product> result = productRepository.search(organizationId, categoryId, includeArchived, pageRequest);

        List<ProductResponse> items = new ArrayList<>();
        for (Product product : result.getContent()) {
            items.add(ProductResponse.from(product));
        }
        return new PageResponse<>(items, page, size, result.getTotalElements(), result.getTotalPages());
    }

    @Transactional(readOnly = true)
    public ProductResponse get(Long organizationId, Long userId, Long productId) {
        access.requireMember(organizationId, userId);
        return ProductResponse.from(findProduct(organizationId, productId));
    }

    @Transactional
    public ProductResponse update(Long organizationId, Long userId, Long productId, UpdateProductRequest request) {
        access.requireRole(organizationId, userId, Role.OWNER, Role.ADMIN);
        Product product = findProduct(organizationId, productId);
        requireCategoryInOrganization(organizationId, request.categoryId());
        requireUnit(request.unitId());

        product.update(request.name().trim(), request.categoryId(), request.unitId(), request.price());
        return ProductResponse.from(product);
    }

    @Transactional
    public ProductResponse archive(Long organizationId, Long userId, Long productId) {
        access.requireRole(organizationId, userId, Role.OWNER, Role.ADMIN);
        Product product = findProduct(organizationId, productId);
        product.archive();
        return ProductResponse.from(product);
    }

    @Transactional
    public ProductResponse unarchive(Long organizationId, Long userId, Long productId) {
        access.requireRole(organizationId, userId, Role.OWNER, Role.ADMIN);
        Product product = findProduct(organizationId, productId);
        product.unarchive();
        return ProductResponse.from(product);
    }

    private Product findProduct(Long organizationId, Long productId) {
        return productRepository.findByIdAndOrganizationId(productId, organizationId)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found"));
    }

    private void requireCategoryInOrganization(Long organizationId, Long categoryId) {
        if (categoryId != null && !categoryRepository.existsByIdAndOrganizationId(categoryId, organizationId)) {
            throw new ResourceNotFoundException("Category not found");
        }
    }

    private void requireUnit(Long unitId) {
        if (!unitRepository.existsById(unitId)) {
            throw new ResourceNotFoundException("Unit not found");
        }
    }
}
