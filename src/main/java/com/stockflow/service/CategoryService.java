package com.stockflow.service;

import com.stockflow.common.ConflictException;
import com.stockflow.common.ResourceNotFoundException;
import com.stockflow.dto.CategoryRequest;
import com.stockflow.dto.CategoryResponse;
import com.stockflow.entity.Category;
import com.stockflow.entity.Role;
import com.stockflow.repository.CategoryRepository;
import java.util.ArrayList;
import java.util.List;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CategoryService {
    private final CategoryRepository categoryRepository;
    private final OrganizationAccessService access;

    public CategoryService(CategoryRepository categoryRepository, OrganizationAccessService access) {
        this.categoryRepository = categoryRepository;
        this.access = access;
    }

    @Transactional
    public CategoryResponse create(Long organizationId, Long userId, CategoryRequest request) {
        access.requireRole(organizationId, userId, Role.OWNER, Role.ADMIN);
        String name = request.name().trim();
        if (categoryRepository.findByOrganizationIdAndName(organizationId, name).isPresent()) {
            throw new ConflictException("This organization already has a category with this name");
        }
        try {
            Category saved = categoryRepository.saveAndFlush(new Category(organizationId, name));
            return CategoryResponse.from(saved);
        } catch (DataIntegrityViolationException e) {
            throw new ConflictException("This organization already has a category with this name");
        }
    }

    @Transactional(readOnly = true)
    public List<CategoryResponse> list(Long organizationId, Long userId) {
        access.requireMember(organizationId, userId);
        List<CategoryResponse> result = new ArrayList<>();
        for (Category category : categoryRepository.findByOrganizationIdOrderByNameAsc(organizationId)) {
            result.add(CategoryResponse.from(category));
        }
        return result;
    }

    @Transactional(readOnly = true)
    public CategoryResponse get(Long organizationId, Long userId, Long categoryId) {
        access.requireMember(organizationId, userId);
        return CategoryResponse.from(findCategory(organizationId, categoryId));
    }

    @Transactional
    public CategoryResponse update(Long organizationId, Long userId, Long categoryId, CategoryRequest request) {
        access.requireRole(organizationId, userId, Role.OWNER, Role.ADMIN);
        Category category = findCategory(organizationId, categoryId);
        String name = request.name().trim();

        Category sameName = categoryRepository.findByOrganizationIdAndName(organizationId, name).orElse(null);
        if (sameName != null && !sameName.getId().equals(category.getId())) {
            throw new ConflictException("This organization already has a category with this name");
        }
        category.rename(name);
        try {
            categoryRepository.saveAndFlush(category);
        } catch (DataIntegrityViolationException e) {
            throw new ConflictException("This organization already has a category with this name");
        }
        return CategoryResponse.from(category);
    }

    private Category findCategory(Long organizationId, Long categoryId) {
        return categoryRepository.findByIdAndOrganizationId(categoryId, organizationId)
                .orElseThrow(() -> new ResourceNotFoundException("Category not found"));
    }
}
