package in.stonedelivery.notification;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
public class OrderNotificationListener {

    private static final Logger logger =
            LoggerFactory.getLogger(OrderNotificationListener.class);

    private final ObjectMapper objectMapper;
    private final EmailNotificationService emailService;

    public OrderNotificationListener(
            ObjectMapper objectMapper,
            EmailNotificationService emailService) {

        this.objectMapper = objectMapper;
        this.emailService = emailService;
    }

    @KafkaListener(
            topics = {
                    "${app.kafka.order-events-topic}",
                    "${app.kafka.goods-transport-topic}"
            },
            groupId = "${spring.kafka.consumer.group-id}"
    )
    public void receiveOrderEvent(String message) {

        try {

            JsonNode event =
                    objectMapper.readTree(message);

            String eventType =
                    getText(event, "eventType");

            String orderId =
                    getText(event, "orderId");

            String customerEmail =
                    getText(event, "customerEmail");

            String status =
                    getText(event, "status");

            String totalPrice =
                    getText(event, "totalPrice");

            String currency =
                    getText(event, "currency");

            String customerId =
                    getText(event, "customerId");

            // ================================
            // Normal Order Events
            // ================================

            if ("ORDER_CREATED".equals(eventType)) {

                logger.info(
                        "SIMULATED NOTIFICATION | To: {} | "
                                + "Order {} received. Total: {} {} | Status: {}",
                        customerEmail,
                        orderId,
                        currency,
                        totalPrice,
                        status
                );

                emailService.sendOrderCreatedNotification(
                        customerEmail,
                        orderId,
                        totalPrice,
                        currency,
                        status
                );

            } else if ("ORDER_STATUS_CHANGED".equals(eventType)) {

                logger.info(
                        "SIMULATED NOTIFICATION | To: {} | "
                                + "Order {} status changed to {}",
                        customerEmail,
                        orderId,
                        status
                );

                emailService.sendOrderStatusChangedNotification(
                        customerEmail,
                        orderId,
                        status
                );

            }

            // ================================
            // Goods Transport Events
            // ================================

            else if ("GOODS_TRANSPORT_BOOKED"
                    .equals(eventType)) {

                logger.info(
                        "GOODS TRANSPORT NOTIFICATION | "
                                + "Customer: {} | Booking: {} | "
                                + "Status: {}",
                        customerId,
                        orderId,
                        status
                );

            } else if ("GOODS_TRANSPORT_STATUS_CHANGED"
                    .equals(eventType)) {

                logger.info(
                        "GOODS TRANSPORT STATUS NOTIFICATION | "
                                + "Customer: {} | Booking: {} | "
                                + "Status changed to {}",
                        customerId,
                        orderId,
                        status
                );

            } else if ("DRIVER_ASSIGNED"
                    .equals(eventType)) {

                logger.info(
                        "DRIVER ASSIGNED NOTIFICATION | "
                                + "Customer: {} | Booking: {}",
                        customerId,
                        orderId
                );

            } else if ("GOODS_TRANSPORT_DELIVERED"
                    .equals(eventType)) {

                logger.info(
                        "GOODS TRANSPORT DELIVERED NOTIFICATION | "
                                + "Customer: {} | Booking: {}",
                        customerId,
                        orderId
                );

            } else {

                logger.info(
                        "Received Kafka event: {}",
                        message
                );
            }

        } catch (Exception exception) {

            logger.error(
                    "Failed to process Kafka event",
                    exception
            );

            // Keep retry and DLT behavior
            throw new IllegalStateException(
                    "Failed to process Kafka event",
                    exception
            );
        }
    }

    private String getText(
            JsonNode event,
            String field) {

        JsonNode value =
                event.get(field);

        if (value == null || value.isNull()) {
            return "unknown";
        }

        return value.asText();
    }
}