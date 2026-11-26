package com.musical.equipment.rental;

import org.junit.jupiter.api.Test;
import java.time.LocalDate;
import java.math.BigDecimal;
import java.util.Optional;
import org.springframework.web.server.ResponseStatusException;

import com.musical.equipment.rental.dto.BookingRequest;
import com.musical.equipment.rental.entity.Equipment;
import com.musical.equipment.rental.repository.BookingRepository;
import com.musical.equipment.rental.repository.EquipmentRepository;
import com.musical.equipment.rental.service.RentalService;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class RentalApplicationTests {
	EquipmentRepository equipment = mock(EquipmentRepository.class);
	BookingRepository bookings = mock(BookingRepository.class);
	RentalService service = new RentalService(equipment, bookings);
	LocalDate day = LocalDate.of(2026, 12, 1);

	Equipment setup() {
		Equipment e = new Equipment();
		e.id = 1L;
		e.dailyRate = new BigDecimal("25.00");
		when(equipment.lockById(1L)).thenReturn(Optional.of(e));
		return e;
	}

	@Test
	void inclusiveCost() {
		assertEquals(new BigDecimal("75.00"), RentalService.cost(new BigDecimal("25.00"), day, day.plusDays(2)));
	}

	@Test
	void invalidDates() {
		assertThrows(ResponseStatusException.class, () -> RentalService.cost(BigDecimal.ONE, day, day.minusDays(1)));
	}

	@Test
	void overlapRejected() {

		setup();

		when(bookings.overlaps(1L, day, day, null)).thenReturn(1L);

		assertEquals(409,
				assertThrows(ResponseStatusException.class,
						() -> service.saveBooking(null, new BookingRequest(1L, "Customer", day, day))).getStatusCode()
						.value());

		verify(bookings, never()).save(any());
	}

	@Test
	void deletionRestricted() {
		setup();
		when(bookings.existsByEquipmentId(1L)).thenReturn(true);
		assertEquals(409,
				assertThrows(ResponseStatusException.class, () -> service.deleteEquipment(1L)).getStatusCode().value());
		verify(equipment, never()).delete(any());
	}

	@Test
	void deletionAllowed() {
		Equipment e = setup();
		service.deleteEquipment(1L);
		verify(equipment).delete(e);
	}

	@Test
	void validBooking() {

		setup();

		when(bookings.save(any())).thenAnswer(i -> i.getArgument(0));

		assertEquals(new BigDecimal("25.00"),
				service.saveBooking(null, new BookingRequest(1L, "Customer", day, day)).totalCost());
	}

}