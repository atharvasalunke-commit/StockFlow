package com.stockflow.repository;

import com.stockflow.entity.Product;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ProductRepository extends JpaRepository<Product, Long> {
    Optional<Product> findByIdAndOrganizationId(Long id, Long organizationId);

    boolean existsByOrganizationIdAndSku(Long organizationId, String sku);

    @Query("""
            select p from Product p
            where p.organizationId = :organizationId
              and (:categoryId is null or p.categoryId = :categoryId)
              and (:includeArchived = true or p.status = com.stockflow.entity.ProductStatus.ACTIVE)
            """)
    Page<Product> search(@Param("organizationId") Long organizationId,
                         @Param("categoryId") Long categoryId,
                         @Param("includeArchived") boolean includeArchived,
                         Pageable pageable);
}
