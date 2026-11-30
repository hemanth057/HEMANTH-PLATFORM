package in.stonedelivery.product;

import java.util.LinkedHashMap;
import java.util.Map;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;

@Service
public class GoodsTransportKafkaPublisher {

    private final KafkaTemplate<String, String> kafkaTemplate;
    private final ObjectMapper objectMapper;

    @Value("${app.kafka.goods-transport-topic}")
    private String topic;

    public GoodsTransportKafkaPublisher(
            KafkaTemplate<String, String> kafkaTemplate,
            ObjectMapper objectMapper) {

        this.kafkaTemplate = kafkaTemplate;
        this.objectMapper = objectMapper;
    }

    public void publish(
            String eventType,
            String bookingId,
            String customerId,
            String status) {

        Map<String, Object> event =
                new LinkedHashMap<>();

        event.put("eventType", eventType);
        event.put("orderId", bookingId);
        event.put("customerId", customerId);
        event.put("status", status);

        try {

            String message =
                    objectMapper.writeValueAsString(event);

            kafkaTemplate.send(
                    topic,
                    bookingId,
                    message
            );

        } catch (JsonProcessingException exception) {

            throw new IllegalStateException(
                    "Failed to create Goods Transport Kafka event",
                    exception
            );
        }
    }
}