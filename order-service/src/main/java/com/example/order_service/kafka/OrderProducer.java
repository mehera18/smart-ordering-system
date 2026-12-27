package com.example.order_service.kafka;

import com.example.order_service.bean.OrderEvent;
import com.example.order_service.config.KafkaConfig;
import org.springframework.beans.factory.annotation.Value;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

import java.util.concurrent.TimeUnit;

@Component
public class OrderProducer {

    private static final Logger log = LoggerFactory.getLogger(OrderProducer.class);

    private final KafkaTemplate<String, OrderEvent> kafkaTemplate;
    private final KafkaConfig kafkaConfig;

    @Value("${app.kafka.send-timeout-ms:10000}")
    private long sendTimeoutMs;

    public OrderProducer(KafkaTemplate<String, OrderEvent> kafkaTemplate, KafkaConfig kafkaConfig) {
        this.kafkaTemplate = kafkaTemplate;
        this.kafkaConfig = kafkaConfig;
    }

    public void sendOrderEvent(OrderEvent event) {
        try {
            log.info("Order Event Sent: {}", event);
            kafkaTemplate.send(kafkaConfig.orderTopic, String.valueOf(event.getOrderId()), event)
                    .get(sendTimeoutMs, TimeUnit.MILLISECONDS);
        } catch (InterruptedException exception) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("Interrupted while publishing order event", exception);
        } catch (Exception exception) {
            throw new IllegalStateException("Failed to publish order event for order "
                    + event.getOrderId(), exception);
        }
    }
}

