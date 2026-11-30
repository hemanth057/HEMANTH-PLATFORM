package in.stonedelivery.product;

import java.util.List;
import java.util.Map;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/local-delivery/notifications")
public class DeliveryNotificationController {

    private final DeliveryNotificationService service;

    public DeliveryNotificationController(DeliveryNotificationService service) {
        this.service = service;
    }

    @GetMapping("/customer/{customerId}")
    public List<DeliveryNotification> getCustomerNotifications(
            @PathVariable String customerId) {
        return service.getCustomerNotifications(customerId);
    }

    @GetMapping("/customer/{customerId}/unread")
    public List<DeliveryNotification> getUnreadNotifications(
            @PathVariable String customerId) {
        return service.getUnreadNotifications(customerId);
    }

    @PutMapping("/{notificationId}/read")
    public ResponseEntity<?> markAsRead(
            @PathVariable String notificationId,
            @RequestBody Map<String, String> body) {

        String customerId = body == null ? null : body.get("customerId");

        if (customerId == null || customerId.trim().isEmpty()) {
            return ResponseEntity.badRequest().body(
                    Map.of("message", "customerId is required"));
        }

        boolean updated = service.markAsRead(notificationId, customerId);

        if (!updated) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok(
                Map.of("message", "Notification marked as read"));
    }
}