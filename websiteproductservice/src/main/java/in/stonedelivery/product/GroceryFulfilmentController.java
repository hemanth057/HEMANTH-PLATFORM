
package in.stonedelivery.product;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/grocery/fulfilment")
public class GroceryFulfilmentController {

    private static final String GROCERY_CATEGORY =
            "Grocery & Daily Needs";

    private static final double QUICK_RADIUS_KM = 5.0;

    private static final int MAX_QUICK_MINUTES = 30;

    private final ProductRepository productRepository;

    public GroceryFulfilmentController(
            ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    @GetMapping
    public ResponseEntity<Map<String, Object>> getGroceryProducts(
            @RequestParam double latitude,
            @RequestParam double longitude) {

        if (!Double.isFinite(latitude)
                || !Double.isFinite(longitude)
                || latitude < -90 || latitude > 90
                || longitude < -180 || longitude > 180) {
            return ResponseEntity.badRequest().build();
        }

        List<Product> quickProducts = new ArrayList<>();
        List<Product> standardProducts = new ArrayList<>();

        for (Product product : productRepository.findByActiveTrue()) {

            if (product.getCategory() == null
                    || !GROCERY_CATEGORY.equalsIgnoreCase(
                            product.getCategory().trim())) {
                continue;
            }

            if (product.getStock() <= 0
                    || !product.isDeliveryAvailable()) {
                continue;
            }

            boolean hasCoordinates =
                    product.getLatitude() != null
                    && product.getLongitude() != null;

            boolean hasValidQuickTime =
                    product.getEstimatedDeliveryMinutes() != null
                    && product.getEstimatedDeliveryMinutes() > 0
                    && product.getEstimatedDeliveryMinutes()
                            <= MAX_QUICK_MINUTES;

            boolean isNearby = hasCoordinates
                    && distanceKm(
                            latitude,
                            longitude,
                            product.getLatitude(),
                            product.getLongitude())
                    <= QUICK_RADIUS_KM;

            if (isNearby && hasValidQuickTime) {
                quickProducts.add(product);
            } else {
                standardProducts.add(product);
            }
        }

        Map<String, Object> result = new LinkedHashMap<>();

        result.put("quickDeliveryRadiusKm", QUICK_RADIUS_KM);
        result.put("quickDeliveryMaxMinutes", MAX_QUICK_MINUTES);
        result.put("quickDeliveryProducts", quickProducts);
        result.put("standardDeliveryProducts", standardProducts);

        return ResponseEntity.ok(result);
    }

    private double distanceKm(
            double lat1,
            double lon1,
            double lat2,
            double lon2) {

        double earthRadius = 6371.0;

        double dLat = Math.toRadians(lat2 - lat1);
        double dLon = Math.toRadians(lon2 - lon1);

        double a =
                Math.sin(dLat / 2) * Math.sin(dLat / 2)
                + Math.cos(Math.toRadians(lat1))
                * Math.cos(Math.toRadians(lat2))
                * Math.sin(dLon / 2) * Math.sin(dLon / 2);

        return earthRadius * 2 * Math.atan2(
                Math.sqrt(a),
                Math.sqrt(1 - a));
    }
}
