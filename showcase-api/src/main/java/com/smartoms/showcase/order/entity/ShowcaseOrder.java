package com.smartoms.showcase.order.entity;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "showcase_orders", uniqueConstraints = @UniqueConstraint(columnNames = "order_number"))
public class ShowcaseOrder {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "public_id", nullable = false, unique = true, length = 36)
    private String publicId;

    @Column(name = "order_number", length = 24, unique = true)
    private String orderNumber;

    @Column(nullable = false, length = 32)
    private String status;

    @Column(nullable = false)
    private Instant createdAt;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal total = BigDecimal.ZERO;

    @OneToMany(mappedBy = "order", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("id ASC")
    private List<ShowcaseOrderLine> items = new ArrayList<>();

    public ShowcaseOrder() {
        this.publicId = UUID.randomUUID().toString();
        this.status = "DEMO_CONFIRMED";
        this.createdAt = Instant.now();
    }

    public void addItem(ShowcaseOrderLine item) {
        items.add(item);
        item.setOrder(this);
    }

    public void setOrderNumber(String orderNumber) { this.orderNumber = orderNumber; }
    public void setTotal(BigDecimal total) { this.total = total; }
    public Long getId() { return id; }
    public String getPublicId() { return publicId; }
    public String getOrderNumber() { return orderNumber; }
    public String getStatus() { return status; }
    public Instant getCreatedAt() { return createdAt; }
    public BigDecimal getTotal() { return total; }
    public List<ShowcaseOrderLine> getItems() { return items; }
}
