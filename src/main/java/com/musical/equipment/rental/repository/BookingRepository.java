package com.musical.equipment.rental.repository;

import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;

import com.musical.equipment.rental.entity.Booking;

import java.time.LocalDate;

public interface BookingRepository extends JpaRepository<Booking, Long> {
	boolean existsByEquipmentId(Long id);

	@Query("select count(b) from Booking b " + "where b.equipment.id = :equipmentId " + "and b.startDate <= :end "
			+ "and b.endDate >= :start " + "and (:exclude is null or b.id <> :exclude)")
	long overlaps(@Param("equipmentId") Long equipmentId, @Param("start") LocalDate start, @Param("end") LocalDate end,
			@Param("exclude") Long exclude);

}
