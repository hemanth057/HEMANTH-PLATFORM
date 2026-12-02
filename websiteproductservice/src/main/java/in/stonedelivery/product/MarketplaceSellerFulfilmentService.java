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

            String productSellerId = product.getSellerId();
            Seller seller = StringUtils.hasText(productSellerId)
                    ? sellerRepository.findById(productSellerId).orElse(null)
                    : null;

            // Older/admin-managed listings may not have a seller account.
            // Keep those items in the legacy pickup path rather than blocking checkout.
            String sellerId = seller != null && seller.isActive()
                    ? seller.getId()
                    : "UNASSIGNED";

            MarketplaceDeliveryOrder.SellerPickup pickup = groups.get(sellerId);
            if (pickup == null) {
                pickup = new MarketplaceDeliveryOrder.SellerPickup();
                pickup.setSellerId(sellerId);
                pickup.setSellerName(StringUtils.hasText(product.getSellerName())
                        ? product.getSellerName() : "HEMANTH seller");

                if (seller != null && seller.isActive()) {
                    if (StringUtils.hasText(seller.getBusinessName())) {
                        pickup.setSellerName(seller.getBusinessName());
                    } else if (StringUtils.hasText(seller.getName())) {
                        pickup.setSellerName(seller.getName());
                    }
                    pickup.setSellerPhone(seller.getMobile());
                    pickup.setPickupAddress(firstText(
                            seller.getAddress(),
                            joinAddress(seller.getCity(), seller.getState()),
                            product.getLocation(),
                            joinAddress(product.getCity(), product.getState())));
                    pickup.setStatus("AWAITING_SELLER");
                } else {
                    pickup.setPickupAddress(firstText(
                            product.getLocation(),
                            joinAddress(product.getCity(), product.getState()),
                            "Marketplace pickup location"));
                    pickup.setStatus("READY_FOR_PICKUP");
                }
                pickup.setUpdatedAt(Instant.now());
                groups.put(sellerId, pickup);
            }

            pickup.getItems().add(new MarketplaceDeliveryOrder.Item(
                    product.getName(), item.getQuantity()));
        }

        delivery.setSellerPickups(new ArrayList<>(groups.values()));

        boolean hasRegisteredSeller = groups.keySet().stream()
                .anyMatch(id -> !"UNASSIGNED".equals(id));

        // If no seller account is linked, preserve the existing courier pickup flow.
        // For mixed orders, registered sellers must be ready; legacy items are already staged.
        delivery.setStatus(hasRegisteredSeller ? "AWAITING_SELLER" : "REQUESTED");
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
