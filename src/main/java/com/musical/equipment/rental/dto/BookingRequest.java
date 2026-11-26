package com.musical.equipment.rental.dto;

import jakarta.validation.constraints.*;
import java.time.LocalDate;

public record BookingRequest(

		@NotNull 
		@Positive 
		Long equipmentId,

		@NotBlank 
		@Size(max = 120) 
		String customer,

		@NotNull 
		LocalDate startDate,

		@NotNull 
		LocalDate endDate

) {
}