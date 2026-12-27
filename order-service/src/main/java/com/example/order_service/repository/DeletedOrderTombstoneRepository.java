package com.example.order_service.repository;

import com.example.order_service.entity.DeletedOrderTombstone;
import org.springframework.data.jpa.repository.JpaRepository;

public interface DeletedOrderTombstoneRepository extends JpaRepository<DeletedOrderTombstone, Long> {
}