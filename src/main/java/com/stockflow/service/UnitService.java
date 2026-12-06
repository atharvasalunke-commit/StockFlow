package com.stockflow.service;

import com.stockflow.dto.UnitResponse;
import com.stockflow.entity.Unit;
import com.stockflow.repository.UnitRepository;
import java.util.ArrayList;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UnitService {
    private final UnitRepository unitRepository;

    public UnitService(UnitRepository unitRepository) {
        this.unitRepository = unitRepository;
    }

    @Transactional(readOnly = true)
    public List<UnitResponse> listAll() {
        List<UnitResponse> result = new ArrayList<>();
        for (Unit unit : unitRepository.findAllByOrderByNameAsc()) {
            result.add(UnitResponse.from(unit));
        }
        return result;
    }
}
