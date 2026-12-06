package com.stockflow.dto;

import com.stockflow.entity.Unit;

public record UnitResponse(Long id, String name, String symbol) {
    public static UnitResponse from(Unit unit) {
        return new UnitResponse(unit.getId(), unit.getName(), unit.getSymbol());
    }
}
