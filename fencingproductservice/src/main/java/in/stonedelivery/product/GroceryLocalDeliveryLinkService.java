package in.stonedelivery.product;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;

@Service
public class GroceryLocalDeliveryLinkService {

    private final MarketplaceDeliveryOrderRepository marketplaceDeliveryOrderRepository;

    public GroceryLocalDeliveryLinkService(
            MarketplaceDeliveryOrderRepository marketplaceDeliveryOrderRepository) {
        this.marketplaceDeliveryOrderRepository = marketplaceDeliveryOrderRepository;
    }

    /**
     * Creates the Local Delivery record for a saved Grocery order if one
     * does not already exist.
     *
     * The Grocery order number is reused as the delivery orderId so the
     * original Grocery order and its Local Delivery record remain linked.
     */
    public Optional<MarketplaceDeliveryOrder> createIfMissing(
            GroceryOrder groceryOrder) {

        if (groceryOrder == null || isBlank(groceryOrder.getOrderNumber())) {
            return Optional.empty();
        }

        String orderId = groceryOrder.getOrderNumber().trim();

        Optional<MarketplaceDeliveryOrder> existing =
                marketplaceDeliveryOrderRepository.findByOrderId(orderId);

        if (existing.isPresent()) {
            return existing;
        }

        MarketplaceDeliveryOrder deliveryOrder =
                new MarketplaceDeliveryOrder();

        deliveryOrder.setOrderId(orderId);
        deliveryOrder.setServiceType("GROCERY");
        deliveryOrder.setCustomerId(groceryOrder.getCustomerEmail());
        deliveryOrder.setStatus("REQUESTED");

        GroceryOrder.Address groceryAddress =
                groceryOrder.getDeliveryAddress();

        if (groceryAddress != null) {
            deliveryOrder.setCustomerName(groceryAddress.getReceiverName());
            deliveryOrder.setPhone(groceryAddress.getMobile());
            deliveryOrder.setDeliveryAddress(formatDeliveryAddress(groceryAddress));
        }

        deliveryOrder.setPickupAddress("Grocery seller pickup location");
        deliveryOrder.setItems(convertItems(groceryOrder.getItems()));

        Instant now = Instant.now();

        deliveryOrder.setCreatedAt(
                groceryOrder.getCreatedAt() == null
                        ? now
                        : groceryOrder.getCreatedAt());

        deliveryOrder.setUpdatedAt(now);

        try {
            return Optional.of(marketplaceDeliveryOrderRepository.save(deliveryOrder));
        } catch (DuplicateKeyException exception) {
            /*
             * Another request may have created the delivery record after
             * the initial lookup. Return that record rather than creating
             * a duplicate.
             */
            return marketplaceDeliveryOrderRepository.findByOrderId(orderId);
        }
    }

    private List<MarketplaceDeliveryOrder.Item> convertItems(
            List<GroceryOrder.Item> groceryItems) {

        List<MarketplaceDeliveryOrder.Item> deliveryItems = new ArrayList<>();

        if (groceryItems == null || groceryItems.isEmpty()) {
            return deliveryItems;
        }

        for (GroceryOrder.Item groceryItem : groceryItems) {
            if (groceryItem == null) {
                continue;
            }

            String productName = groceryItem.getProductName();
            int quantity = groceryItem.getQuantity();

            if (isBlank(productName) || quantity <= 0) {
                continue;
            }

            deliveryItems.add(
                    new MarketplaceDeliveryOrder.Item(
                            productName.trim(),
                            quantity));
        }

        return deliveryItems;
    }

    private String formatDeliveryAddress(GroceryOrder.Address address) {
        List<String> parts = new ArrayList<>();

        addIfPresent(parts, address.getHouse());
        addIfPresent(parts, address.getStreet());
        addIfPresent(parts, address.getVillage());
        addIfPresent(parts, address.getCity());
        addIfPresent(parts, address.getState());
        addIfPresent(parts, address.getPincode());

        return String.join(", ", parts);
    }

    private void addIfPresent(List<String> parts, String value) {
        if (!isBlank(value)) {
            parts.add(value.trim());
        }
    }

    private boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }
}