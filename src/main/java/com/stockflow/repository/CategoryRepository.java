package com.stockflow.repository;

import com.stockflow.entity.Category;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CategoryRepository extends JpaRepository<Category, Long> {
    Optional<Category> findByIdAndOrganizationId(Long id, Long organizationId);

    boolean existsByIdAndOrganizationId(Long id, Long organizationId);

    Optional<Category> findByOrganizationIdAndName(Long organizationId, String name);

    List<Category> findByOrganizationIdOrderByNameAsc(Long organizationId);
}
