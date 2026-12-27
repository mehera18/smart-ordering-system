package com.example.order_service.kafka;

import com.example.order_service.bean.InventoryStatusEvent;
import com.example.order_service.entity.Order;
import com.example.order_service.entity.OrderStatus;
import com.example.order_service.entity.DeletedOrderTombstone;
import com.example.order_service.repository.DeletedOrderTombstoneRepository;
import com.example.order_service.repository.OrderRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.Locale;
import java.util.Optional;

@Component
public class InventoryEventConsumer {

    private static final Logger log = LoggerFactory.getLogger(InventoryEventConsumer.class);

    private final OrderRepository orderRepository;
    private final DeletedOrderTombstoneRepository deletedOrderTombstoneRepository;

    public InventoryEventConsumer(OrderRepository orderRepository,
                                  DeletedOrderTombstoneRepository deletedOrderTombstoneRepository) {
        this.orderRepository = orderRepository;
        this.deletedOrderTombstoneRepository = deletedOrderTombstoneRepository;
    }

    @KafkaListener(
            topics = "${app.kafka.topics.inventory-events}",
            groupId = "${spring.kafka.consumer.group-id:order-service-group}",
            containerFactory = "inventoryKafkaListenerContainerFactory"
    )
    @Transactional
    public void handleInventoryEvent(InventoryStatusEvent event) {
        if (event == null || event.getOrderId() == null || event.getStatus() == null) {
            throw new IllegalArgumentException("Inventory event must include order ID and status");
        }

        String status = event.getStatus().trim().toUpperCase(Locale.ROOT);
        if (status.equals("CANCELLED")) {
            log.info("Inventory reservation released for deleted order {}", event.getOrderId());
            return;
        }
        if (!status.equals("CONFIRMED") && !status.equals("REJECTED")) {
            throw new IllegalArgumentException("Unknown inventory status: " + event.getStatus());
        }

        Optional<Order> optionalOrder = orderRepository.findById(event.getOrderId());
        if (optionalOrder.isEmpty()) {
            Optional<DeletedOrderTombstone> tombstone = deletedOrderTombstoneRepository.findById(event.getOrderId());
            if (tombstone.isPresent() && (event.getEventVersion() == null
                    || event.getEventVersion() <= tombstone.get().getEventVersion())) {
                log.info("Ignoring stale inventory status for deleted order {}", event.getOrderId());
                return;
            }
            throw new IllegalStateException("Order not found for inventory event " + event.getOrderId());
        }

        Order order = optionalOrder.get();
        long eventVersion = event.getEventVersion() == null
                ? order.getEventVersion()
                : event.getEventVersion();
        if (eventVersion < order.getEventVersion()) {
            log.info("Ignoring stale inventory status for order {} version {}", order.getId(), eventVersion);
            return;
        }
        if (eventVersion > order.getEventVersion()) {
            throw new IllegalStateException("Inventory status version is ahead of order " + order.getId());
        }
        if (order.getStatus() != OrderStatus.PENDING) {
            log.info("Ignoring duplicate inventory status for order {} in state {}", order.getId(), order.getStatus());
            return;
        }

        order.setStatus(status.equals("CONFIRMED") ? OrderStatus.CONFIRMED : OrderStatus.REJECTED);
        orderRepository.save(order);
        log.info("Order {} changed to {} from inventory event version {}",
                order.getId(), order.getStatus(), eventVersion);
    }
}
