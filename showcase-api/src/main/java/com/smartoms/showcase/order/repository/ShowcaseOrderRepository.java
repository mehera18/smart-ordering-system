package com.smartoms.showcase.order.repository;

import com.smartoms.showcase.order.entity.ShowcaseOrder;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ShowcaseOrderRepository extends JpaRepository<ShowcaseOrder, Long> {
	java.util.Optional<ShowcaseOrder> findByPublicId(String publicId);
}
