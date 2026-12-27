package com.example.project.product_service.kafka;

import com.example.project.product_service.entity.InventoryReservation;
import com.example.project.product_service.entity.ProductEntity;
import com.example.project.product_service.repository.InventoryReservationRepository;
import com.example.project.product_service.repository.ProductRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.test.util.ReflectionTestUtils;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class OrderConsumerTest {

    @Mock
    private ProductRepository productRepository;

    @Mock
    private InventoryReservationRepository reservationRepository;

    @Mock
    private KafkaTemplate<String, InventoryStatusEvent> kafkaTemplate;

    private OrderConsumer consumer;

    @BeforeEach
    void setUp() {
        consumer = new OrderConsumer(productRepository, reservationRepository, kafkaTemplate);
        ReflectionTestUtils.setField(consumer, "inventoryTopic", "inventory-events");
        ReflectionTestUtils.setField(consumer, "sendTimeoutMs", 1000L);
    }

    @Test
    void duplicateCreateEventDeductsInventoryOnlyOnce() {
        AtomicReference<InventoryReservation> storedReservation = new AtomicReference<>();
        when(reservationRepository.findById(41L))
                .thenAnswer(invocation -> Optional.ofNullable(storedReservation.get()));
        when(reservationRepository.save(any(InventoryReservation.class))).thenAnswer(invocation -> {
            InventoryReservation reservation = invocation.getArgument(0);
            storedReservation.set(reservation);
            return reservation;
        });
        when(productRepository.existsById(7L)).thenReturn(true);
        when(productRepository.decrementStockIfAvailable(7L, 3)).thenReturn(1);
        when(productRepository.findById(7L)).thenReturn(Optional.of(
                ProductEntity.builder().id(7L).quantity(7).build()));
        when(kafkaTemplate.send(anyString(), anyString(), any(InventoryStatusEvent.class)))
                .thenReturn(CompletableFuture.completedFuture(null));

        OrderEvent event = new OrderEvent(41L, 7L, 3, "PENDING", "CREATED", 1L);
        consumer.consumeOrder(event);
        consumer.consumeOrder(event);

        verify(productRepository, times(1)).decrementStockIfAvailable(7L, 3);
        verify(kafkaTemplate, times(2)).send(eq("inventory-events"), eq("41"), any(InventoryStatusEvent.class));
        assertEquals("CONFIRMED", storedReservation.get().getStatus());
        assertEquals(1L, storedReservation.get().getEventVersion());
    }

    @Test
    void deleteEventReleasesExistingReservationOnce() {
        InventoryReservation reservation = new InventoryReservation(55L);
        reservation.setProductId(11L);
        reservation.setQuantity(4);
        reservation.setEventVersion(1L);
        reservation.setStatus("CONFIRMED");
        reservation.setActive(true);
        when(reservationRepository.findById(55L)).thenReturn(Optional.of(reservation));
        when(productRepository.incrementStock(11L, 4)).thenReturn(1);
        when(productRepository.findById(11L)).thenReturn(Optional.of(
                ProductEntity.builder().id(11L).quantity(9).build()));
        when(reservationRepository.save(any(InventoryReservation.class))).thenReturn(reservation);
        when(kafkaTemplate.send(anyString(), anyString(), any(InventoryStatusEvent.class)))
                .thenReturn(CompletableFuture.completedFuture(null));

        consumer.consumeOrder(new OrderEvent(55L, 11L, 4, "DELETED", "DELETED", 2L));

        verify(productRepository).incrementStock(11L, 4);
        assertFalse(reservation.isActive());
        assertEquals("CANCELLED", reservation.getStatus());
        assertEquals(2L, reservation.getEventVersion());
    }
}