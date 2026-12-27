package com.example.project.product_service.repository;

import com.example.project.product_service.entity.InventoryReservation;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;

import java.util.Optional;

public interface InventoryReservationRepository extends JpaRepository<InventoryReservation, Long> {

    @Override
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<InventoryReservation> findById(Long orderId);
}