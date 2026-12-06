package com.stockflow.repository;

import com.stockflow.entity.Unit;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UnitRepository extends JpaRepository<Unit, Long> {
    List<Unit> findAllByOrderByNameAsc();
}
