package com.example.order_service.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "deleted_orders")
public class DeletedOrderTombstone {

    @Id
    @Column(name = "order_id")
    private Long orderId;

    @Column(name = "event_version", nullable = false)
    private Long eventVersion;

    protected DeletedOrderTombstone() {
    }

    public DeletedOrderTombstone(Long orderId, Long eventVersion) {
        this.orderId = orderId;
        this.eventVersion = eventVersion;
    }

    public Long getOrderId() {
        return orderId;
    }

    public Long getEventVersion() {
        return eventVersion;
    }
}