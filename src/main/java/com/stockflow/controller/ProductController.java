package com.stockflow.controller;

import com.stockflow.common.CurrentUser;
import com.stockflow.dto.CreateProductRequest;
import com.stockflow.dto.PageResponse;
import com.stockflow.dto.ProductResponse;
import com.stockflow.dto.UpdateProductRequest;
import com.stockflow.service.ProductService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/organizations/{organizationId}/products")
public class ProductController {
    private final ProductService productService;

    public ProductController(ProductService productService) {
        this.productService = productService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ProductResponse create(@AuthenticationPrincipal Jwt jwt,
                                  @PathVariable Long organizationId,
                                  @Valid @RequestBody CreateProductRequest request) {
        return productService.create(organizationId, CurrentUser.id(jwt), request);
    }

    @GetMapping
    public PageResponse<ProductResponse> list(@AuthenticationPrincipal Jwt jwt,
                                              @PathVariable Long organizationId,
                                              @RequestParam(required = false) Long categoryId,
                                              @RequestParam(defaultValue = "false") boolean includeArchived,
                                              @RequestParam(defaultValue = "0") int page,
                                              @RequestParam(defaultValue = "20") int size) {
        return productService.list(organizationId, CurrentUser.id(jwt), categoryId, includeArchived, page, size);
    }

    @GetMapping("/{productId}")
    public ProductResponse get(@AuthenticationPrincipal Jwt jwt,
                               @PathVariable Long organizationId,
                               @PathVariable Long productId) {
        return productService.get(organizationId, CurrentUser.id(jwt), productId);
    }

    @PutMapping("/{productId}")
    public ProductResponse update(@AuthenticationPrincipal Jwt jwt,
                                  @PathVariable Long organizationId,
                                  @PathVariable Long productId,
                                  @Valid @RequestBody UpdateProductRequest request) {
        return productService.update(organizationId, CurrentUser.id(jwt), productId, request);
    }

    @PostMapping("/{productId}/archive")
    public ProductResponse archive(@AuthenticationPrincipal Jwt jwt,
                                   @PathVariable Long organizationId,
                                   @PathVariable Long productId) {
        return productService.archive(organizationId, CurrentUser.id(jwt), productId);
    }

    @PostMapping("/{productId}/unarchive")
    public ProductResponse unarchive(@AuthenticationPrincipal Jwt jwt,
                                     @PathVariable Long organizationId,
                                     @PathVariable Long productId) {
        return productService.unarchive(organizationId, CurrentUser.id(jwt), productId);
    }
}
