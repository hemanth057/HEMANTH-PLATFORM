package in.stonedelivery.product;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

@Service
public class MarketplaceCheckoutDeliveryService {

    private final MarketplaceDeliveryOrderRepository deliveryRepository;

    public MarketplaceCheckoutDeliveryService(
            MarketplaceDeliveryOrderRepository deliveryRepository) {
        this.deliveryRepository = deliveryRepository;
    }

    public MarketplaceDeliveryOrder createDelivery(
            String orderId,
            String serviceType,
            String customerId,
            String customerName,
            String phone,
            String pickupAddress,
            String deliveryAddress,
            List<CheckoutDeliveryItem> checkoutItems) {

        requireText(orderId, "Order ID");
        requireText(serviceType, "Service type");
        requireText(customerId, "Customer ID");
        requireText(customerName, "Customer name");
        requireText(phone, "Phone");
        requireText(pickupAddress, "Pickup address");
        requireText(deliveryAddress, "Delivery address");

        String normalizedServiceType =
                serviceType.trim().toUpperCase(Locale.ROOT);

        if (!List.of(
                "GROCERY",
                "FASHION",
                "ELECTRONICS",
                "HOME LIVING",
                "RESTAURANT"
        ).contains(normalizedServiceType)) {
            throw new IllegalArgumentException("Unsupported service type.");
        }

        MarketplaceDeliveryOrder existing =
                deliveryRepository.findByOrderId(orderId.trim()).orElse(null);

        if (existing != null) {
            return existing;
        }

        if (checkoutItems == null || checkoutItems.isEmpty()) {
            throw new IllegalArgumentException("Delivery items are required.");
        }

        List<MarketplaceDeliveryOrder.Item> deliveryItems =
                new ArrayList<>();

        for (CheckoutDeliveryItem checkoutItem : checkoutItems) {
            if (checkoutItem == null
                    || !StringUtils.hasText(checkoutItem.getName())
                    || checkoutItem.getQuantity() <= 0) {
                throw new IllegalArgumentException(
                        "Each delivery item needs a name and positive quantity.");
            }

            deliveryItems.add(
                    new MarketplaceDeliveryOrder.Item(
                            checkoutItem.getName().trim(),
                            checkoutItem.getQuantity()));
        }

        Instant now = Instant.now();

        MarketplaceDeliveryOrder delivery =
                new MarketplaceDeliveryOrder();

        delivery.setOrderId(orderId.trim());
        delivery.setServiceType(normalizedServiceType);
        delivery.setCustomerId(customerId.trim());
        delivery.setCustomerName(customerName.trim());
        delivery.setPhone(phone.trim());
        delivery.setPickupAddress(pickupAddress.trim());
        delivery.setDeliveryAddress(deliveryAddress.trim());
        delivery.setItems(deliveryItems);
        delivery.setStatus("REQUESTED");
        delivery.setCreatedAt(now);
        delivery.setUpdatedAt(now);

        return deliveryRepository.save(delivery);
    }

    private void requireText(String value, String fieldName) {
        if (!StringUtils.hasText(value)) {
            throw new IllegalArgumentException(fieldName + " is required.");
        }
    }

    public static class CheckoutDeliveryItem {

        private String name;
        private int quantity;

        public CheckoutDeliveryItem() {
        }

        public CheckoutDeliveryItem(String name, int quantity) {
            this.name = name;
            this.quantity = quantity;
        }

        public String getName() {
            return name;
        }

        public void setName(String name) {
            this.name = name;
        }

        public int getQuantity() {
            return quantity;
        }

        public void setQuantity(int quantity) {
            this.quantity = quantity;
        }
    }
}