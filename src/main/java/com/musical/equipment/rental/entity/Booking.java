package com.musical.equipment.rental.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
public class Booking {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	public Long id;
	@ManyToOne(optional = false)
	public Equipment equipment;
	@Column(nullable = false)
	public String customer;
	@Column(nullable = false)
	public LocalDate startDate;
	@Column(nullable = false)
	public LocalDate endDate;
	@Column(nullable = false, precision = 19, scale = 2)
	public BigDecimal totalCost;
}
