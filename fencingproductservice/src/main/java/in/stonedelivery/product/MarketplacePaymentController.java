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
@RequestMapping("/api/marketplace/payment")
public class MarketplacePaymentController {

    @PostMapping("/prepare")
    public ResponseEntity<Map<String, Object>> preparePayment(
            @RequestBody MarketplacePaymentRequest request) {

        if (request == null
                || request.getUserId() == null
                || request.getUserId().trim().isEmpty()
                || request.getOrderId() == null
                || request.getOrderId().trim().isEmpty()
                || request.getAmountPaise() <= 0) {

            return new ResponseEntity<>(
                    HttpStatus.BAD_REQUEST);
        }

        Map<String, Object> response =
                new LinkedHashMap<>();

        response.put("userId",
                request.getUserId());
        response.put("orderId",
                request.getOrderId());
        response.put("amountPaise",
                request.getAmountPaise());
        response.put("currency", "INR");
        response.put("paymentStatus", "READY");
        response.put(
                "message",
                "Payment request prepared");

        return new ResponseEntity<>(
                response,
                HttpStatus.OK);
    }
}