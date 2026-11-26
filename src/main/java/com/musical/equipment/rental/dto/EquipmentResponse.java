package com.musical.equipment.rental.dto;

import java.math.BigDecimal;

public record EquipmentResponse(Long id, String name, String category, BigDecimal dailyRate) {
}
