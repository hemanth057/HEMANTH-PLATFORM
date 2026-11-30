
package in.stonedelivery.fencingpaymentservice;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.Map;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.client.RestTemplate;

import in.stonedelivery.fencingpaymentservice.model.PaymentRecord;

@RestController
@RequestMapping("/api/marketplace-payments")
public class MarketplaceDemoPaymentController {

    private final PaymentRepository repository;
    private final RestTemplate restTemplate;

    private final String orderServiceUrl;
    private final String internalServiceKey;

    public MarketplaceDemoPaymentController(
            PaymentRepository repository,

            @Value("${app.order-service.url:http://localhost:8085}")
            String orderServiceUrl,

            @Value("${app.internal.service-key:}")
            String internalServiceKey) {

        this.repository = repository;
        this.restTemplate = new RestTemplate();

        this.orderServiceUrl = orderServiceUrl;
        this.internalServiceKey = internalServiceKey;
    }

    /*
     * =====================================================
     * 1. CREATE GROCERY DEMO PAYMENT
     *
     * POST /api/marketplace-payments/create
     *
     * No real payment gateway is used.
     * No money is charged.
     * =====================================================
     */

    @PostMapping("/create")
    public ResponseEntity<?> createPayment(
            @RequestBody CreatePaymentRequest request,
            Authentication authentication) {

        if (!isAuthenticated(authentication)) {
            return error(
                    HttpStatus.UNAUTHORIZED,
                    "Please log in first.");
        }

        if (request == null
                || isBlank(request.getOrderId())
                || request.getAmountPaise() < 100) {

            return error(
                    HttpStatus.BAD_REQUEST,
                    "Valid grocery order ID and amount are required. Minimum amount is Rs. 1.");
        }

        String email = authentication.getName().trim();
        String orderId = request.getOrderId().trim();

        // Check for an existing payment for this order.
        PaymentRecord existing =
                repository.findByOrderId(orderId).orElse(null);

        if (existing != null) {

            if (isBlank(existing.getCustomerEmail())
                    || !email.equalsIgnoreCase(
                            existing.getCustomerEmail())) {

                return error(
                        HttpStatus.FORBIDDEN,
                        "This order belongs to another customer.");
            }

            if (!"DEMO".equalsIgnoreCase(
                    existing.getPaymentMethod())) {

                return error(
                        HttpStatus.CONFLICT,
                        "A different payment record already exists for this order.");
            }

            if (existing.getAmountPaise()
                    != request.getAmountPaise()) {

                return error(
                        HttpStatus.CONFLICT,
                        "Payment amount does not match the existing payment.");
            }

            return ResponseEntity.ok(
                    paymentResponse(existing));
        }

        Instant now = Instant.now();

        PaymentRecord payment = new PaymentRecord();

        payment.setOrderId(orderId);
        payment.setCustomerEmail(email);
        payment.setAmountPaise(request.getAmountPaise());
        payment.setCurrency("INR");

        payment.setStatus("MOCK_CREATED");
        payment.setPaymentMethod("DEMO");

        payment.setProviderOrderId(null);
        payment.setProviderPaymentId("DEMO_PENDING");
        payment.setProviderSignature(null);
        payment.setWebhookVerified(false);

        payment.setCreatedAt(now);
        payment.setUpdatedAt(now);

        PaymentRecord saved =
                repository.save(payment);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(paymentResponse(saved));
    }

    /*
     * =====================================================
     * 2. CONFIRM GROCERY DEMO PAYMENT
     *
     * POST /api/marketplace-payments/{paymentId}/confirm
     *
     * The customer must be authenticated.
     * Payment Service calls Order Service internally.
     * =====================================================
     */

    @PostMapping("/{paymentId}/confirm")
    public ResponseEntity<?> confirmPayment(
            @PathVariable String paymentId,
            Authentication authentication) {

        if (!isAuthenticated(authentication)) {
            return error(
                    HttpStatus.UNAUTHORIZED,
                    "Please log in first.");
        }

        PaymentRecord payment =
                repository.findById(paymentId).orElse(null);

        if (payment == null) {
            return error(
                    HttpStatus.NOT_FOUND,
                    "Grocery payment record not found.");
        }

        String email = authentication.getName().trim();

        // Verify payment ownership.
        if (isBlank(payment.getCustomerEmail())
                || !email.equalsIgnoreCase(
                        payment.getCustomerEmail())) {

            return error(
                    HttpStatus.FORBIDDEN,
                    "You cannot confirm another customer's payment.");
        }

        // Only marketplace DEMO payments are supported here.
        if (!"DEMO".equalsIgnoreCase(
                    payment.getPaymentMethod())
                || isBlank(payment.getOrderId())) {

            return error(
                    HttpStatus.CONFLICT,
                    "This is not a grocery demo payment.");
        }

        if (!"MOCK_CREATED".equalsIgnoreCase(
                    payment.getStatus())
                && !"MOCK_CONFIRMED".equalsIgnoreCase(
                    payment.getStatus())) {

            return error(
                    HttpStatus.CONFLICT,
                    "This payment cannot be confirmed.");
        }

        /*
         * Use a stable demo payment ID.
         * The Order Service accepts this only as a demo record,
         * not as proof of a real gateway transaction.
         */
        String demoPaymentId =
                "DEMO-" + payment.getId();

        Map<String, Object> orderUpdate =
                new LinkedHashMap<>();

        orderUpdate.put(
                "paymentStatus",
                "MOCK_CONFIRMED");

        orderUpdate.put(
                "paymentMethod",
                "DEMO");

        orderUpdate.put(
                "providerPaymentId",
                demoPaymentId);

        orderUpdate.put(
                "customerEmail",
                email);

        orderUpdate.put(
                "amountPaise",
                payment.getAmountPaise());

        String url =
                orderServiceUrl.replaceAll("/+$", "")
                + "/api/internal/marketplace-orders/"
                + payment.getOrderId()
                + "/payment-status";

        HttpHeaders headers = new HttpHeaders();

        headers.setContentType(MediaType.APPLICATION_JSON);

        headers.set(
                "X-Internal-Service-Key",
                internalServiceKey);

        HttpEntity<Map<String, Object>> entity =
                new HttpEntity<>(orderUpdate, headers);

        try {

            /*
             * First update the Order Service.
             * It checks customer email and exact order amount.
             *
             * If the Order Service rejects the update,
             * this PaymentRecord remains MOCK_CREATED.
             */
            ResponseEntity<Map> orderResponse =
                    restTemplate.exchange(
                            url,
                            HttpMethod.POST,
                            entity,
                            Map.class);

            if (!orderResponse.getStatusCode().is2xxSuccessful()) {
                return error(
                        HttpStatus.BAD_GATEWAY,
                        "Order Service could not confirm the demo payment.");
            }

            // Save the demo confirmation after Order Service accepts it.
            if (!"MOCK_CONFIRMED".equalsIgnoreCase(
                    payment.getStatus())) {

                payment.setStatus("MOCK_CONFIRMED");
                payment.setPaymentMethod("DEMO");
                payment.setProviderPaymentId(demoPaymentId);
                payment.setWebhookVerified(false);
                payment.setUpdatedAt(Instant.now());

                payment = repository.save(payment);
            }

            Map<String, Object> result =
                    paymentResponse(payment);

            result.put("orderStatus", "CONFIRMED");

            result.put(
                    "message",
                    "Grocery demo payment confirmed. No real money was charged.");

            return ResponseEntity.ok(result);

        } catch (Exception exception) {

            /*
             * Do not claim success if Order Service is unavailable
             * or rejects the request.
             */
            return error(
                    HttpStatus.BAD_GATEWAY,
                    "Could not update grocery order payment status. Please retry. "
                            + safeMessage(exception));
        }
    }

    /*
     * =====================================================
     * 3. RESPONSE
     * =====================================================
     */

    private Map<String, Object> paymentResponse(
            PaymentRecord payment) {

        Map<String, Object> result =
                new LinkedHashMap<>();

        result.put("success", true);
        result.put("simulated", true);

        result.put(
                "paymentRecordId",
                payment.getId());

        result.put(
                "orderId",
                payment.getOrderId());

        result.put(
                "amount",
                BigDecimal.valueOf(
                        payment.getAmountPaise(), 2));

        result.put(
                "amountPaise",
                payment.getAmountPaise());

        result.put(
                "currency",
                payment.getCurrency());

        result.put(
                "paymentStatus",
                payment.getStatus());

        result.put(
                "paymentMethod",
                "DEMO");

        result.put(
                "message",
                "Demo payment only. No real money was charged.");

        return result;
    }

    /*
     * =====================================================
     * 4. ERROR RESPONSE
     * =====================================================
     */

    private ResponseEntity<Map<String, Object>> error(
            HttpStatus status,
            String message) {

        Map<String, Object> result =
                new LinkedHashMap<>();

        result.put("success", false);
        result.put("simulated", true);
        result.put("message", message);

        return ResponseEntity
                .status(status)
                .body(result);
    }

    /*
     * =====================================================
     * 5. COMMON HELPERS
     * =====================================================
     */

    private boolean isAuthenticated(
            Authentication authentication) {

        return authentication != null
                && authentication.isAuthenticated()
                && !isBlank(authentication.getName());
    }

    private boolean isBlank(String value) {
        return value == null || value.isBlank();
    }

    private String safeMessage(Exception exception) {

        String message = exception.getMessage();

        if (message == null || message.isBlank()) {
            return "Order Service connection error.";
        }

        return message.length() > 180
                ? message.substring(0, 180)
                : message;
    }

    /*
     * =====================================================
     * 6. CREATE REQUEST
     * =====================================================
     */

    public static class CreatePaymentRequest {

        private String orderId;
        private long amountPaise;

        public CreatePaymentRequest() {
        }

        public String getOrderId() {
            return orderId;
        }

        public void setOrderId(String orderId) {
            this.orderId = orderId;
        }

        public long getAmountPaise() {
            return amountPaise;
        }

        public void setAmountPaise(long amountPaise) {
            this.amountPaise = amountPaise;
        }
    }
}
