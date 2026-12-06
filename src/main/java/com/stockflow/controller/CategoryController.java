package com.stockflow.controller;

import com.stockflow.common.CurrentUser;
import com.stockflow.dto.CategoryRequest;
import com.stockflow.dto.CategoryResponse;
import com.stockflow.service.CategoryService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/organizations/{organizationId}/categories")
public class CategoryController {
    private final CategoryService categoryService;

    public CategoryController(CategoryService categoryService) {
        this.categoryService = categoryService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public CategoryResponse create(@AuthenticationPrincipal Jwt jwt,
                                   @PathVariable Long organizationId,
                                   @Valid @RequestBody CategoryRequest request) {
        return categoryService.create(organizationId, CurrentUser.id(jwt), request);
    }

    @GetMapping
    public List<CategoryResponse> list(@AuthenticationPrincipal Jwt jwt,
                                       @PathVariable Long organizationId) {
        return categoryService.list(organizationId, CurrentUser.id(jwt));
    }

    @GetMapping("/{categoryId}")
    public CategoryResponse get(@AuthenticationPrincipal Jwt jwt,
                                @PathVariable Long organizationId,
                                @PathVariable Long categoryId) {
        return categoryService.get(organizationId, CurrentUser.id(jwt), categoryId);
    }

    @PutMapping("/{categoryId}")
    public CategoryResponse update(@AuthenticationPrincipal Jwt jwt,
                                   @PathVariable Long organizationId,
                                   @PathVariable Long categoryId,
                                   @Valid @RequestBody CategoryRequest request) {
        return categoryService.update(organizationId, CurrentUser.id(jwt), categoryId, request);
    }
}
