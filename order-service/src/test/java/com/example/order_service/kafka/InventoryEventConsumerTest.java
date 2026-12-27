package com.example.order_service.kafka;

import com.example.order_service.bean.InventoryStatusEvent;
import com.example.order_service.entity.DeletedOrderTombstone;
import com.example.order_service.entity.Order;
import com.example.order_service.entity.OrderStatus;
import com.example.order_service.repository.DeletedOrderTombstoneRepository;
import com.example.order_service.repository.OrderRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class InventoryEventConsumerTest {

    @Mock
    private OrderRepository orderRepository;

    @Mock
    private DeletedOrderTombstoneRepository deletedOrderTombstoneRepository;

    @InjectMocks
    private InventoryEventConsumer consumer;

    @Test
    void statusIsAppliedOnceForMatchingOrderVersion() {
        Order order = new Order(81L, 9L, 2, OrderStatus.PENDING);
        order.setEventVersion(1L);
        when(orderRepository.findById(81L)).thenReturn(Optional.of(order));
        when(orderRepository.save(any(Order.class))).thenReturn(order);
        InventoryStatusEvent event = event(81L, "CONFIRMED", 1L);

        consumer.handleInventoryEvent(event);
        consumer.handleInventoryEvent(event);

        assertEquals(OrderStatus.CONFIRMED, order.getStatus());
        verify(orderRepository).save(order);
    }

    @Test
    void malformedAndFutureVersionEventsRemainRetryable() {
        assertThrows(IllegalArgumentException.class, () -> consumer.handleInventoryEvent(null));

        Order order = new Order(82L, 9L, 2, OrderStatus.PENDING);
        order.setEventVersion(1L);
        when(orderRepository.findById(82L)).thenReturn(Optional.of(order));

        assertThrows(IllegalStateException.class,
                () -> consumer.handleInventoryEvent(event(82L, "CONFIRMED", 2L)));
        verify(orderRepository, never()).save(any(Order.class));
    }

    @Test
    void staleInventoryStatusForDeletedOrderIsIgnored() {
        when(orderRepository.findById(83L)).thenReturn(Optional.empty());
        when(deletedOrderTombstoneRepository.findById(83L))
                .thenReturn(Optional.of(new DeletedOrderTombstone(83L, 4L)));

        consumer.handleInventoryEvent(event(83L, "CONFIRMED", 3L));

        verify(orderRepository, never()).save(any(Order.class));
    }

    private InventoryStatusEvent event(Long orderId, String status, Long version) {
        InventoryStatusEvent event = new InventoryStatusEvent();
        event.setOrderId(orderId);
        event.setStatus(status);
        event.setEventVersion(version);
        return event;
    }
}