package com.musical.equipment.rental.repository;

import org.springframework.data.jpa.repository.*;

import com.musical.equipment.rental.entity.Equipment;

import jakarta.persistence.LockModeType;
import java.util.Optional;

public interface EquipmentRepository extends JpaRepository<Equipment, Long> {
	@Lock(LockModeType.PESSIMISTIC_WRITE)
	@Query("select e from Equipment e where e.id = :id")
	Optional<Equipment> lockById(@org.springframework.data.repository.query.Param("id") Long id);

}
