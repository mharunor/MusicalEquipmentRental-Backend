package com.musical.equipment.rental.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

public record BookingResponse(Long id, EquipmentResponse equipment, String customer, LocalDate startDate,
		LocalDate endDate, BigDecimal totalCost) {
}
