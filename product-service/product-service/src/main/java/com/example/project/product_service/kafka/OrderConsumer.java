package com.example.project.product_service.kafka;

import com.example.project.product_service.entity.ProductEntity;
import com.example.project.product_service.entity.InventoryReservation;
import com.example.project.product_service.repository.InventoryReservationRepository;
import com.example.project.product_service.repository.ProductRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.Locale;
import java.util.concurrent.TimeUnit;

@Component
public class OrderConsumer {

    private static final Logger log = LoggerFactory.getLogger(OrderConsumer.class);

    private final ProductRepository productRepository;
        private final InventoryReservationRepository reservationRepository;
    private final KafkaTemplate<String, InventoryStatusEvent> kafkaTemplate;

    @Value("${spring.kafka.inventory.topic:inventory-events}")
    private String inventoryTopic;

        @Value("${app.kafka.send-timeout-ms:10000}")
        private long sendTimeoutMs;

    public OrderConsumer(ProductRepository productRepository,
                                                 InventoryReservationRepository reservationRepository,
                         KafkaTemplate<String, InventoryStatusEvent> kafkaTemplate) {
        this.productRepository = productRepository;
                this.reservationRepository = reservationRepository;
        this.kafkaTemplate = kafkaTemplate;
    }

    @Transactional
        @KafkaListener(topics = "${spring.kafka.consumer.topic:order-events}",
                        groupId = "${spring.kafka.consumer.group-id:product-group}")
    public void consumeOrder(OrderEvent orderEvent) {
                if (orderEvent == null || orderEvent.getOrderId() == null) {
                        throw new IllegalArgumentException("Order event must include an order ID");
                }

                long eventVersion = orderEvent.getEventVersion() == null ? 1L : orderEvent.getEventVersion();
                String eventType = orderEvent.getEventType() == null
                                ? "CREATED"
                                : orderEvent.getEventType().trim().toUpperCase(Locale.ROOT);
                if (eventVersion < 1 || !eventType.equals("CREATED")
                                && !eventType.equals("UPDATED") && !eventType.equals("DELETED")) {
                        throw new IllegalArgumentException("Order event has an invalid version or event type");
                }

                InventoryReservation reservation = reservationRepository.findById(orderEvent.getOrderId())
                                .orElseGet(() -> new InventoryReservation(orderEvent.getOrderId()));
                if (reservation.getEventVersion() != null && eventVersion <= reservation.getEventVersion()) {
                        publishInventoryResult(reservation);
                        return;
                }

                if (eventType.equals("DELETED")) {
                        releaseExistingReservation(reservation);
                        reservation.setEventVersion(eventVersion);
                        reservation.setStatus("CANCELLED");
                        reservation.setReason("Order deleted");
                        reservation.setActive(false);
                        reservation.setRemainingQuantity(readQuantity(reservation.getProductId()));
                        saveAndPublish(reservation);
                        return;
                }

                Long requestedProductId = orderEvent.getProductId();
                Integer requestedQuantity = orderEvent.getQuantity();
                if (requestedProductId == null || requestedProductId <= 0
                                || requestedQuantity == null || requestedQuantity <= 0) {
                        releaseExistingReservation(reservation);
                        setOutcome(reservation, orderEvent, eventVersion, "REJECTED", "Invalid product or quantity", false);
                        saveAndPublish(reservation);
                        return;
                }

                reconcileReservation(reservation, orderEvent, eventVersion);
                saveAndPublish(reservation);
    }

        private void reconcileReservation(InventoryReservation reservation, OrderEvent event, long eventVersion) {
                Long requestedProductId = event.getProductId();
                int requestedQuantity = event.getQuantity();
                boolean hasReservation = reservation.isActive() && reservation.getProductId() != null
                                && reservation.getQuantity() != null && reservation.getQuantity() > 0;
                int previouslyReserved = hasReservation ? reservation.getQuantity() : 0;

                if (!productRepository.existsById(requestedProductId)) {
                        releaseExistingReservation(reservation);
                        setOutcome(reservation, event, eventVersion, "REJECTED", "Product not found", false);
                        return;
                }

                if (hasReservation && requestedProductId.equals(reservation.getProductId())) {
                        int difference = requestedQuantity - previouslyReserved;
                        if (difference > 0 && productRepository.decrementStockIfAvailable(requestedProductId, difference) == 0) {
                                releaseExistingReservation(reservation);
                                setOutcome(reservation, event, eventVersion, "REJECTED", "Insufficient stock", false);
                                return;
                        }
                        if (difference < 0) {
                                incrementStock(requestedProductId, -difference);
                        }
                } else {
                        if (productRepository.decrementStockIfAvailable(requestedProductId, requestedQuantity) == 0) {
                                releaseExistingReservation(reservation);
                                setOutcome(reservation, event, eventVersion, "REJECTED", "Insufficient stock", false);
                                return;
                        }
                        releaseExistingReservation(reservation);
                }

                setOutcome(reservation, event, eventVersion, "CONFIRMED", null, true);
                reservation.setRemainingQuantity(readQuantity(requestedProductId));
    }

        private void releaseExistingReservation(InventoryReservation reservation) {
                if (reservation.isActive() && reservation.getProductId() != null
                                && reservation.getQuantity() != null && reservation.getQuantity() > 0) {
                        incrementStock(reservation.getProductId(), reservation.getQuantity());
                        reservation.setRemainingQuantity(readQuantity(reservation.getProductId()));
                        reservation.setActive(false);
                }
        }

        private void incrementStock(Long productId, int quantity) {
                if (productRepository.incrementStock(productId, quantity) != 1) {
                        throw new IllegalStateException("Unable to release reserved inventory for product " + productId);
                }
        }

        private Integer readQuantity(Long productId) {
                if (productId == null) {
                        return null;
                }
                return productRepository.findById(productId).map(ProductEntity::getQuantity).orElse(null);
        }

        private void setOutcome(InventoryReservation reservation, OrderEvent event, long eventVersion,
                                                        String status, String reason, boolean active) {
                reservation.setProductId(event.getProductId());
                reservation.setQuantity(event.getQuantity());
                reservation.setEventVersion(eventVersion);
                reservation.setStatus(status);
                reservation.setReason(reason);
                reservation.setActive(active);
                if (!active) {
                        reservation.setRemainingQuantity(readQuantity(event.getProductId()));
                }
        }

        private void saveAndPublish(InventoryReservation reservation) {
                reservationRepository.save(reservation);
                publishInventoryResult(reservation);
        }

        private void publishInventoryResult(InventoryReservation reservation) {
                InventoryStatusEvent event = new InventoryStatusEvent(
                                reservation.getOrderId(), reservation.getProductId(), reservation.getStatus(),
                                reservation.getReason(), reservation.getRemainingQuantity(), reservation.getEventVersion());
                try {
                        kafkaTemplate.send(inventoryTopic, String.valueOf(reservation.getOrderId()), event)
                                        .get(sendTimeoutMs, TimeUnit.MILLISECONDS);
                } catch (InterruptedException exception) {
                        Thread.currentThread().interrupt();
                        throw new IllegalStateException("Interrupted while publishing inventory status", exception);
                } catch (Exception exception) {
                        throw new IllegalStateException("Failed to publish inventory status for order "
                                        + reservation.getOrderId(), exception);
                }
    }
}