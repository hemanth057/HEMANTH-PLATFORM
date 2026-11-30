package in.stonedelivery.order;

import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

@Component
public class OrderEventPublisher {

    private static final Logger logger =
            LoggerFactory.getLogger(OrderEventPublisher.class);

    private final KafkaTemplate<String, String> kafkaTemplate;
    private final ObjectMapper objectMapper;
    private final String topic;

    public OrderEventPublisher(
            KafkaTemplate<String, String> kafkaTemplate,
            ObjectMapper objectMapper,
            @Value("${app.kafka.order-events-topic:fencing-order-events}")
            String topic) {

        this.kafkaTemplate = kafkaTemplate;
        this.objectMapper = objectMapper;
        this.topic = topic;
    }

    /*
     * Existing event:
     * Published when a normal single-product order is created.
     */
    public void publishOrderCreated(OrderRecord order) {
        publishOrderEvent("ORDER_CREATED", order);
    }

    /*
     * Existing event:
     * Published when a normal order status changes.
     */
    public void publishOrderStatusChanged(OrderRecord order) {
        publishOrderEvent("ORDER_STATUS_CHANGED", order);
    }

    /*
     * New marketplace event:
     * Published when a marketplace order is created.
     */
    public void publishMarketplaceOrderCreated(
            MarketplaceOrder order) {

        if (order == null || order.getId() == null) {
            logger.warn(
                    "Cannot publish marketplace order event: "
                    + "order or ID is missing.");
            return;
        }

        Map<String, Object> event = new LinkedHashMap<>();

        event.put("eventId", UUID.randomUUID().toString());
        event.put("eventType", "MARKETPLACE_ORDER_CREATED");
        event.put("occurredAt", Instant.now().toString());

        event.put("orderId", order.getId());
        event.put("customerEmail", order.getCustomerEmail());
        event.put("customerName", order.getCustomerName());

        event.put("status", order.getStatus());
        event.put("paymentStatus", order.getPaymentStatus());

        event.put("totalPaise", order.getTotalPaise());
        event.put("currency", order.getCurrency());

        event.put("items", order.getItems());

        publishEvent(
                "MARKETPLACE_ORDER_CREATED",
                order.getId(),
                event);
    }

    /*
     * Existing normal-order event builder.
     */
    private void publishOrderEvent(
            String eventType,
            OrderRecord order) {

        if (order == null || order.getId() == null) {
            logger.warn(
                    "Cannot publish {} event: "
                    + "order or ID is missing.",
                    eventType);
            return;
        }

        Map<String, Object> event = new LinkedHashMap<>();

        event.put("eventId", UUID.randomUUID().toString());
        event.put("eventType", eventType);
        event.put("occurredAt", Instant.now().toString());

        event.put("orderId", order.getId());
        event.put("customerEmail", order.getCustomerEmail());

        event.put("productId", order.getProductId());
        event.put("productName", order.getProductName());

        event.put("quantity", order.getQuantity());
        event.put("size", order.getSize());
        event.put("deliveryTown", order.getDeliveryTown());

        event.put("status", order.getStatus());
        event.put("paymentStatus", order.getPaymentStatus());

        event.put("totalPrice", order.getTotalPrice());
        event.put("currency", order.getCurrency());

        publishEvent(
                eventType,
                order.getId(),
                event);
    }

    /*
     * Common Kafka publishing method.
     */
    private void publishEvent(
            String eventType,
            String orderId,
            Map<String, Object> event) {

        try {
            String message =
                    objectMapper.writeValueAsString(event);

            kafkaTemplate.send(
                    topic,
                    orderId,
                    message
            ).whenComplete((result, exception) -> {

                if (exception != null) {
                    logger.error(
                            "Kafka publish failed for event {} "
                            + "and order {}. The order remains saved.",
                            eventType,
                            orderId,
                            exception);

                } else {
                    logger.info(
                            "Published Kafka event {} for order {}",
                            eventType,
                            orderId);
                }
            });

        } catch (JsonProcessingException | RuntimeException exception) {

            logger.error(
                    "Could not publish Kafka event {} for order {}. "
                    + "The order remains saved.",
                    eventType,
                    orderId,
                    exception);
        }
    }
}