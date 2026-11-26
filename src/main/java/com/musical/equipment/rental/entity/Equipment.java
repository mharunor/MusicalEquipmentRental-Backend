package com.musical.equipment.rental.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;

@Entity
public class Equipment {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	public Long id;
	@Column(nullable = false)
	public String name;
	public String category;
	@Column(nullable = false, precision = 12, scale = 2)
	public BigDecimal dailyRate;
}