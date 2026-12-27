package com.example.order_service.service.impl;

import com.example.order_service.bean.OrderEvent;
import com.example.order_service.bean.OrderRequest;
import com.example.order_service.bean.OrderResponse;
import com.example.order_service.dao.OrderDao;
import com.example.order_service.entity.Order;
import com.example.order_service.entity.OrderStatus;
import com.example.order_service.entity.DeletedOrderTombstone;
import com.example.order_service.kafka.OrderProducer;
import com.example.order_service.repository.DeletedOrderTombstoneRepository;
import com.example.order_service.service.OrderService;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class OrderServiceImpl implements OrderService {

    private final OrderDao orderDao;
    private final OrderProducer orderProducer;
    private final DeletedOrderTombstoneRepository deletedOrderTombstoneRepository;

    public OrderServiceImpl(OrderDao orderDao, OrderProducer orderProducer,
                            DeletedOrderTombstoneRepository deletedOrderTombstoneRepository) {
        this.orderDao = orderDao;
        this.orderProducer = orderProducer;
        this.deletedOrderTombstoneRepository = deletedOrderTombstoneRepository;
    }

    @Override
    @Transactional
    public OrderResponse createOrder(OrderRequest orderRequest) {
        Order order = new Order();
        order.setProductId(orderRequest.getProductId());
        order.setQuantity(orderRequest.getQuantity());
        order.setStatus(OrderStatus.PENDING);
        order.setEventVersion(1L);
        Order saved = orderDao.save(order);
        orderProducer.sendOrderEvent(new OrderEvent(
                saved.getId(), saved.getProductId(), saved.getQuantity(),
                saved.getStatus().name(), "CREATED", saved.getEventVersion()));
        return mapToResponse(saved);
    }

    @Override
    public OrderResponse getOrderById(Long id) {
        Order order = orderDao.findById(id)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
                "Order not found with id: " + id));
        return mapToResponse(order);
    }

    @Override
    public List<OrderResponse> getAllOrders() {
        return orderDao.findAll().stream().map(this::mapToResponse).collect(Collectors.toList());
    }

    @Override
        @Transactional
    public OrderResponse updateOrder(Long id, OrderRequest orderRequest) {
        Order order = orderDao.findById(id)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
                "Order not found with id: " + id));
        order.setProductId(orderRequest.getProductId());
        order.setQuantity(orderRequest.getQuantity());
        order.setStatus(OrderStatus.PENDING);
        order.setEventVersion(order.getEventVersion() + 1);
        Order updated = orderDao.save(order);
        orderProducer.sendOrderEvent(new OrderEvent(
                updated.getId(), updated.getProductId(), updated.getQuantity(),
            updated.getStatus().name(), "UPDATED", updated.getEventVersion()));
        return mapToResponse(updated);
    }

    @Override
    @Transactional
    public void deleteOrder(Long id) {
        Order order = orderDao.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
                        "Order not found with id: " + id));
        long eventVersion = order.getEventVersion() + 1;
        deletedOrderTombstoneRepository.save(new DeletedOrderTombstone(id, eventVersion));
        orderProducer.sendOrderEvent(new OrderEvent(id, order.getProductId(), order.getQuantity(),
                "DELETED", "DELETED", eventVersion));
        orderDao.deleteById(id);
    }

    private OrderResponse mapToResponse(Order order) {
        return new OrderResponse(order.getId(), order.getProductId(), order.getQuantity(), order.getStatus());
    }
}