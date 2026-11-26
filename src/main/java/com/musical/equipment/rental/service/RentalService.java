package com.musical.equipment.rental.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.musical.equipment.rental.mapper.RentalMapper;
import com.musical.equipment.rental.dto.BookingRequest;
import com.musical.equipment.rental.dto.BookingResponse;
import com.musical.equipment.rental.dto.EquipmentRequest;
import com.musical.equipment.rental.dto.EquipmentResponse;
import com.musical.equipment.rental.entity.Booking;
import com.musical.equipment.rental.entity.Equipment;
import com.musical.equipment.rental.repository.BookingRepository;
import com.musical.equipment.rental.repository.EquipmentRepository;

import org.springframework.http.HttpStatus;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;

@Service
public class RentalService {

	public record EquipmentInput(@NotBlank @Size(max = 120) String name, @Size(max = 120) String category,
			@NotNull @DecimalMin("0.01") @Digits(integer = 10, fraction = 2) BigDecimal dailyRate) {
	}

	public record BookingInput(@NotNull Long equipmentId, @NotBlank @Size(max = 120) String customer,
			@NotNull LocalDate startDate, @NotNull LocalDate endDate) {
	}

	private final EquipmentRepository equipment;
	private final BookingRepository bookings;

	public RentalService(EquipmentRepository equipment, BookingRepository bookings) {
		this.equipment = equipment;
		this.bookings = bookings;
	}

	private ResponseStatusException missing() {
		return new ResponseStatusException(HttpStatus.NOT_FOUND, "Record not found");
	}

	private ResponseStatusException conflict(String message) {
		return new ResponseStatusException(HttpStatus.CONFLICT, message);
	}

	@Transactional(readOnly = true)
	public List<BookingResponse> bookings() {

		return bookings.findAll().stream().map(RentalMapper::toResponse).toList();
	}

	@Transactional(readOnly = true)
	public BookingResponse booking(Long id) {

		return bookings.findById(id).map(RentalMapper::toResponse).orElseThrow(this::missing);
	}

	@Transactional
	public void deleteBooking(Long id) {

		Booking booking = bookings.findById(id).orElseThrow(this::missing);

		bookings.delete(booking);
	}

	@Transactional(readOnly = true)
	public EquipmentResponse equipment(Long id) {

		Equipment entity = equipment.findById(id).orElseThrow(this::missing);

		return RentalMapper.toResponse(entity);
	}

	@Transactional
	public EquipmentResponse saveEquipment(Long id, EquipmentRequest request) {

		Equipment e = id == null ? new Equipment() : equipment.lockById(id).orElseThrow(this::missing);

		RentalMapper.apply(e, request);

		Equipment savedEquipment = equipment.save(e);

		return RentalMapper.toResponse(savedEquipment);
	}

	@Transactional
	public void deleteEquipment(Long id) {
		Equipment e = equipment.lockById(id).orElseThrow(this::missing);

		if (bookings.existsByEquipmentId(id))
			throw conflict("Equipment has bookings");

		equipment.delete(e);
	}

	public static BigDecimal cost(BigDecimal rate, LocalDate start, LocalDate end) {
		if (end.isBefore(start))
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "End date must not precede start date");
		return rate.multiply(BigDecimal.valueOf(ChronoUnit.DAYS.between(start, end) + 1));
	}

	@Transactional
	public BookingResponse saveBooking(Long id, BookingRequest request) {

		Equipment e = equipment.lockById(request.equipmentId()).orElseThrow(this::missing);

		Booking b = id == null ? new Booking() : findBooking(id);

		BigDecimal total = cost(e.dailyRate, request.startDate(), request.endDate());

		if (bookings.overlaps(e.id, request.startDate(), request.endDate(), id) > 0) {

			throw conflict("Rental dates overlap an existing booking");
		}

		RentalMapper.apply(b, request, e, total);

		return RentalMapper.toResponse(bookings.save(b));
	}

	@Transactional(readOnly = true)
	public List<EquipmentResponse> equipments() {

		return equipment.findAll().stream().map(RentalMapper::toResponse).toList();
	}

	private Booking findBooking(Long id) {
		return bookings.findById(id).orElseThrow(
				() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Booking not found with ID: " + id));
	}
}
