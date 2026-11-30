package in.stonedelivery.product;

import java.util.List;

import org.springframework.stereotype.Service;

@Service
public class DeliveryNotificationService {

    private final DeliveryNotificationRepository repository;

    public DeliveryNotificationService(
            DeliveryNotificationRepository repository) {
        this.repository = repository;
    }

    public DeliveryNotification notifyCustomer(
            MarketplaceDeliveryOrder order,
            String title,
            String message) {

        if (order == null || isBlank(order.getCustomerId())) {
            return null;
        }

        DeliveryNotification notification = new DeliveryNotification(
                order.getCustomerId(),
                order.getOrderId(),
                title,
                message);

        return repository.save(notification);
    }

    public DeliveryNotification notifyOrder(
            MarketplaceDeliveryOrder order,
            String title,
            String message) {
        return notifyCustomer(order, title, message);
    }

    public List<DeliveryNotification> getCustomerNotifications(
            String customerId) {
        return repository.findByCustomerIdOrderByCreatedAtDesc(customerId);
    }

    public List<DeliveryNotification> getUnreadNotifications(
            String customerId) {
        return repository.findByCustomerIdAndReadFalseOrderByCreatedAtDesc(
                customerId);
    }

    public boolean markAsRead(String notificationId, String customerId) {
        DeliveryNotification notification =
                repository.findById(notificationId).orElse(null);

        if (notification == null
                || !customerId.equals(notification.getCustomerId())) {
            return false;
        }

        notification.setRead(true);
        repository.save(notification);
        return true;
    }

    private boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }
}