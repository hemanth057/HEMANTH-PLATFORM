package in.stonedelivery.product;

import java.time.Instant;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

/**
 * Builds seller-specific pickup groups for one customer delivery.
 * A delivery becomes visible to agents only after every assigned seller
 * has confirmed preparation and marked their items ready for pickup.
 */
@Service
public class MarketplaceSellerFulfilmentService {

    private final ProductRepository productRepository;
    private final SellerRepository sellerRepository;

    public MarketplaceSellerFulfilmentService(
            ProductRepository productRepository,
            SellerRepository sellerRepository) {
        this.productRepository = productRepository;
        this.sellerRepository = sellerRepository;
    }

    public void attachSellerPickups(
            MarketplaceDeliveryOrder delivery,
            List<String> productIds) {

        if (delivery == null || productIds == null || productIds.isEmpty()) {
            return;
        }

        Map<String, MarketplaceDeliveryOrder.SellerPickup> groups =
                new LinkedHashMap<>();

        List<MarketplaceDeliveryOrder.Item> items =
                delivery.getItems() == null
                        ? new ArrayList<>()
                        : delivery.getItems();

        int count = Math.min(items.size(), productIds.size());
        for (int i = 0; i < count; i++) {
            MarketplaceDeliveryOrder.Item item = items.get(i);
            String productId = productIds.get(i);
            if (item == null || !StringUtils.hasText(productId)) {
                continue;
            }

            Product product = productRepository.findById(productId.trim()).orElse(null);
            if (product == null) {
                continue;
            }

            String sellerId = product.getSellerId();
            if (!StringUtils.hasText(sellerId)) {
                // Keep the order out of the agent queue; it needs seller linkage first.
                sellerId = "UNASSIGNED";
            }

            MarketplaceDeliveryOrder.SellerPickup pickup = groups.get(sellerId);
            if (pickup == null) {
                pickup = new MarketplaceDeliveryOrder.SellerPickup();
                pickup.setSellerId(sellerId);
                pickup.setSellerName(StringUtils.hasText(product.getSellerName())
                        ? product.getSellerName() : "HEMANTH seller");

                Seller seller = "UNASSIGNED".equals(sellerId)
                        ? null
                        : sellerRepository.findById(sellerId).orElse(null);

                if (seller != null) {
                    if (StringUtils.hasText(seller.getName())) {
                        pickup.setSellerName(seller.getName());
                    } else if (StringUtils.hasText(seller.getBusinessName())) {
                        pickup.setSellerName(seller.getBusinessName());
                    }
                    pickup.setSellerPhone(seller.getMobile());
                    pickup.setPickupAddress(firstText(
                            seller.getAddress(),
                            joinAddress(seller.getCity(), seller.getState()),
                            product.getLocation(),
                            joinAddress(product.getCity(), product.getState())));
                } else {
                    pickup.setPickupAddress(firstText(
                            product.getLocation(),
                            joinAddress(product.getCity(), product.getState()),
                            "Seller pickup address pending"));
                }
                pickup.setStatus("AWAITING_SELLER");
                pickup.setUpdatedAt(Instant.now());
                groups.put(sellerId, pickup);
            }

            pickup.getItems().add(new MarketplaceDeliveryOrder.Item(
                    product.getName(), item.getQuantity()));
        }

        delivery.setSellerPickups(new ArrayList<>(groups.values()));

        // Legacy/non-seller-linked local courier requests keep their existing flow.
        if (groups.isEmpty()) {
            delivery.setStatus("REQUESTED");
        } else {
            delivery.setStatus("AWAITING_SELLER");
        }
        delivery.setUpdatedAt(Instant.now());
    }

    private String joinAddress(String city, String state) {
        if (StringUtils.hasText(city) && StringUtils.hasText(state)) {
            return city.trim() + ", " + state.trim();
        }
        return firstText(city, state, "");
    }

    private String firstText(String... values) {
        for (String value : values) {
            if (StringUtils.hasText(value)) {
                return value.trim();
            }
        }
        return "";
    }
}
