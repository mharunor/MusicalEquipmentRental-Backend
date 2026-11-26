package com.musical.equipment.rental.mapper;

import com.musical.equipment.rental.entity.*;
import com.musical.equipment.rental.dto.*;
import java.math.BigDecimal;

public final class RentalMapper {

	private RentalMapper() {
	}

	public static EquipmentResponse toResponse(Equipment e) {
		return new EquipmentResponse(e.id, e.name, e.category, e.dailyRate);
	}

	public static BookingResponse toResponse(Booking b) {
		return new BookingResponse(b.id, toResponse(b.equipment), b.customer, b.startDate, b.endDate, b.totalCost);
	}

	public static void apply(Equipment e, EquipmentRequest request) {

		e.name = request.name();
		e.category = request.category();
		e.dailyRate = request.dailyRate();
	}

	public static void apply(Booking b, BookingRequest request, Equipment equipment, BigDecimal total) {

		b.equipment = equipment;
		b.customer = request.customer();
		b.startDate = request.startDate();
		b.endDate = request.endDate();
		b.totalCost = total;
	}
}