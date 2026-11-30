package in.stonedelivery.product;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/admin/marketplace/delivery")
public class MarketplaceDeliveryAdminController {

    private final MarketplaceDeliveryOrderRepository orders;
    private final DriverRepository drivers;

    public MarketplaceDeliveryAdminController(
            MarketplaceDeliveryOrderRepository orders,
            DriverRepository drivers) {
        this.orders = orders;
        this.drivers = drivers;
    }

    @GetMapping("/overview")
    public Map<String, Object> overview() {
        List<MarketplaceDeliveryOrder> allOrders = orders.findAll();
        List<Driver> allDrivers = drivers.findAll();

        Map<String, Object> result = new LinkedHashMap<>();

        result.put("totalOrders", allOrders.size());

        result.put(
                "requested",
                allOrders.stream()
                        .filter(order -> "REQUESTED".equals(order.getStatus()))
                        .count());

        result.put(
                "active",
                allOrders.stream()
                        .filter(order -> List.of(
                                "ACCEPTED",
                                "PICKED_UP",
                                "OUT_FOR_DELIVERY"
                        ).contains(order.getStatus()))
                        .count());

        result.put(
                "delivered",
                allOrders.stream()
                        .filter(order -> "DELIVERED".equals(order.getStatus()))
                        .count());

        result.put(
                "cancelled",
                allOrders.stream()
                        .filter(order -> "CANCELLED".equals(order.getStatus()))
                        .count());

        result.put("totalAgents", allDrivers.size());

        result.put(
                "availableAgents",
                allDrivers.stream()
                        .filter(Driver::isAvailable)
                        .count());

        result.put("orders", allOrders);
        result.put("agents", allDrivers);

        return result;
    }
}