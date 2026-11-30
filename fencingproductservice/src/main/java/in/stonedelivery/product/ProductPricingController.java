
package in.stonedelivery.product;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.LinkedHashMap;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/products")
public class ProductPricingController {

    private static final int MIN_AUTO_QUOTE_QUANTITY = 50;

    private static final BigDecimal REFERENCE_TRIP_COST =
            new BigDecimal("75000");

    private static final BigDecimal REFERENCE_DISTANCE_KM =
            new BigDecimal("200");

    private final ProductRepository repository;

    public ProductPricingController(ProductRepository repository) {
        this.repository = repository;
    }

    @GetMapping("/quote")
    public ResponseEntity<Map<String, Object>> calculateQuote(
            @RequestParam String productId,
            @RequestParam int quantity,
            @RequestParam BigDecimal distanceKm) {

        if (productId == null || productId.isBlank()) {
            return error(
                    HttpStatus.BAD_REQUEST,
                    "Product ID is required.");
        }

        if (quantity < 1 || quantity > 10000) {
            return error(
                    HttpStatus.BAD_REQUEST,
                    "Quantity must be between 1 and 10000.");
        }

        if (distanceKm == null
                || distanceKm.compareTo(BigDecimal.ZERO) < 0
                || distanceKm.compareTo(
                        new BigDecimal("1000")) > 0) {

            return error(
                    HttpStatus.BAD_REQUEST,
                    "Distance must be between 0 and 1000 km.");
        }

        if (quantity < MIN_AUTO_QUOTE_QUANTITY) {
            return error(
                    HttpStatus.BAD_REQUEST,
                    "Automatic price estimates are available for "
                    + MIN_AUTO_QUOTE_QUANTITY
                    + " stones or more. For smaller orders, please "
                    + "submit the manual quotation form. "
                    + "No order or payment has been created.");
        }

        Product product = repository.findById(productId)
                .filter(Product::isActive)
                .orElse(null);

        if (product == null) {
            return error(
                    HttpStatus.NOT_FOUND,
                    "Active product not found.");
        }

        long startingPricePaise = product.getPricePaise();

        if (startingPricePaise <= 0) {
            return error(
                    HttpStatus.CONFLICT,
                    "Product does not have a valid starting price.");
        }

        BigDecimal estimatedTripCost = REFERENCE_TRIP_COST
                .multiply(distanceKm)
                .divide(
                        REFERENCE_DISTANCE_KM,
                        2,
                        RoundingMode.HALF_UP);

        BigDecimal extraPaisePerStone = estimatedTripCost
                .movePointRight(2)
                .divide(
                        BigDecimal.valueOf(quantity),
                        0,
                        RoundingMode.CEILING);

        long finalPricePaise = Math.addExact(
                startingPricePaise,
                extraPaisePerStone.longValueExact());

        long totalPricePaise = Math.multiplyExact(
                finalPricePaise,
                (long) quantity);

        Map<String, Object> result = new LinkedHashMap<>();

        result.put("productId", product.getId());
        result.put("productName", product.getName());
        result.put("size", product.getSize());
        result.put("quantity", quantity);
        result.put("distanceKm", distanceKm);

        result.put("category", product.getCategory());
        result.put("subcategory", product.getSubcategory());
        result.put("productType", product.getProductType());
        result.put("unit", product.getUnit());

        result.put(
                "startingPrice",
                rupees(startingPricePaise));

        result.put(
                "finalPricePerStone",
                rupees(finalPricePaise));

        result.put(
                "totalPrice",
                rupees(totalPricePaise));

        result.put("currency", "INR");
        result.put("estimate", true);

        result.put(
                "minimumAutomaticQuoteQuantity",
                MIN_AUTO_QUOTE_QUANTITY);

        result.put(
                "message",
                "This is an estimate, not a confirmed final quotation. "
                + "The stone price includes estimated trip expenses. "
                + "Confirm the distance and final price with the business.");

        return ResponseEntity.ok(result);
    }

    private BigDecimal rupees(long paise) {
        return BigDecimal.valueOf(paise, 2);
    }

    private ResponseEntity<Map<String, Object>> error(
            HttpStatus status,
            String message) {

        return ResponseEntity.status(status)
                .body(Map.of("message", message));
    }
}
