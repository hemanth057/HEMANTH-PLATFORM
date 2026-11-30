package in.stonedelivery.product;

import java.util.LinkedHashMap;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/delivery")
public class DeliveryController {

    @PostMapping("/quote")
    public ResponseEntity<Map<String, Object>> getDeliveryQuote(
            @RequestBody DeliveryRequest request) {

        if (request == null
                || request.getPickupAddress() == null
                || request.getDeliveryAddress() == null
                || request.getDistanceKm() < 0) {

            return new ResponseEntity<>(
                    HttpStatus.BAD_REQUEST);
        }

        double distanceKm =
                request.getDistanceKm();

        long baseChargePaise = 5000;
        long perKmPaise = 1500;

        long distanceChargePaise =
                Math.round(distanceKm * perKmPaise);

        long totalChargePaise =
                baseChargePaise
                + distanceChargePaise;

        Map<String, Object> response =
                new LinkedHashMap<>();

        response.put("orderId",
                request.getOrderId());

        response.put("pickupAddress",
                request.getPickupAddress());

        response.put("deliveryAddress",
                request.getDeliveryAddress());

        response.put("distanceKm",
                distanceKm);

        response.put("baseChargePaise",
                baseChargePaise);

        response.put("distanceChargePaise",
                distanceChargePaise);

        response.put("deliveryChargePaise",
                totalChargePaise);

        response.put("currency", "INR");

        response.put("status", "QUOTE_READY");

        return new ResponseEntity<>(
                response,
                HttpStatus.OK);
    }
}