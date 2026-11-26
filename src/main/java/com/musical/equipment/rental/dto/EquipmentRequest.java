package com.musical.equipment.rental.dto;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;

public record EquipmentRequest(

		@NotBlank 
		@Size(max = 120) 
		String name,

		@Size(max = 120) 
		String category,

		@NotNull 
		@DecimalMin("0.01") 
		@Digits(integer = 10, fraction = 2) 
		BigDecimal dailyRate

) {
}