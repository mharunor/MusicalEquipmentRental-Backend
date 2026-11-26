package com.musical.equipment.rental.controller;

import org.springframework.web.bind.annotation.*;

import com.musical.equipment.rental.dto.BookingRequest;
import com.musical.equipment.rental.dto.BookingResponse;
import com.musical.equipment.rental.dto.EquipmentRequest;
import com.musical.equipment.rental.dto.EquipmentResponse;
import com.musical.equipment.rental.entity.Booking;
import com.musical.equipment.rental.entity.Equipment;
import com.musical.equipment.rental.service.RentalService;

import org.springframework.http.HttpStatus;
import jakarta.validation.Valid;
import java.util.List;

@RestController
@RequestMapping("/api")
public class RentalController {

	private final RentalService service;

	public RentalController(RentalService service) {
		this.service = service;
	}

	@GetMapping("/equipment")
	public List<EquipmentResponse> equipment() {
		return service.equipments();
	}

	@GetMapping("/equipment/{id}")
	public EquipmentResponse equipment(@PathVariable Long id) {

		return service.equipment(id);
	}

	@PostMapping("/equipment")
	@ResponseStatus(HttpStatus.CREATED)
	public EquipmentResponse create(@Valid @RequestBody EquipmentRequest request) {

		return service.saveEquipment(null, request);
	}

	@PutMapping("/equipment/{id}")
	public EquipmentResponse update(@PathVariable Long id, @Valid @RequestBody EquipmentRequest request) {

		return service.saveEquipment(id, request);
	}

	@DeleteMapping("/equipment/{id}")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	public void delete(@PathVariable Long id) {
		service.deleteEquipment(id);
	}

	@GetMapping("/bookings")
	public List<BookingResponse> bookings() {
		return service.bookings();
	}

	@GetMapping("/bookings/{id}")
	public BookingResponse booking(@PathVariable Long id) {
		return service.booking(id);
	}

	@PostMapping("/bookings")
	@ResponseStatus(HttpStatus.CREATED)
	public BookingResponse createBooking(@Valid @RequestBody BookingRequest request) {

		return service.saveBooking(null, request);
	}

	@PutMapping("/bookings/{id}")
	public BookingResponse updateBooking(@PathVariable Long id, @Valid @RequestBody BookingRequest request) {

		return service.saveBooking(id, request);
	}

	@DeleteMapping("/bookings/{id}")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	public void deleteBooking(@PathVariable Long id) {
		service.deleteBooking(id);
	}

}