
package in.stonedelivery.order;

import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.Map;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/internal/marketplace-orders")
public class MarketplacePaymentStatusController {

    private final MarketplaceOrderRepository repository;
    private final String internalServiceKey;

    public MarketplacePaymentStatusController(
            MarketplaceOrderRepository repository,
            @Value("${app.internal.service-key:}")
            String internalServiceKey) {

        this.repository = repository;
        this.internalServiceKey = internalServiceKey;
    }

    /*
     * DEMO PAYMENT ONLY
     *
     * POST /api/internal/marketplace-orders/{orderId}/payment-status
     *
     * Called internally by Payment Service after the customer
     * confirms the simulated demo payment.
     *
     * No real money is charged.
     */

    @PostMapping("/{orderId}/payment-status")
    public ResponseEntity<?> updatePaymentStatus(
            @PathVariable String orderId,

            @RequestHeader(
                    value = "X-Internal-Service-Key",
                    required = false)
            String providedServiceKey,

            @RequestBody PaymentStatusRequest request) {

        // 1. Verify internal service credentials.
        if (internalServiceKey == null
                || internalServiceKey.isBlank()
                || providedServiceKey == null
                || !internalServiceKey.equals(providedServiceKey)) {

            return error(
                    HttpStatus.UNAUTHORIZED,
                    "Invalid internal service credentials.");
        }

        // 2. Validate request.
        if (request == null
                || isBlank(request.getPaymentStatus())
                || isBlank(request.getPaymentMethod())
                || isBlank(request.getProviderPaymentId())
                || request.getAmountPaise() <= 0
                || isBlank(request.getCustomerEmail())) {

            return error(
                    HttpStatus.BAD_REQUEST,
                    "Complete demo payment details are required.");
        }

        // 3. Only accept demo confirmation.
        if (!"MOCK_CONFIRMED".equalsIgnoreCase(
                request.getPaymentStatus().trim())) {

            return error(
                    HttpStatus.BAD_REQUEST,
                    "Only MOCK_CONFIRMED demo payments are accepted.");
        }

        if (!"DEMO".equalsIgnoreCase(
                request.getPaymentMethod().trim())) {

            return error(
                    HttpStatus.BAD_REQUEST,
                    "Only DEMO payment method is supported.");
        }

        // 4. Find marketplace order.
        MarketplaceOrder order =
                repository.findById(orderId).orElse(null);

        if (order == null) {
            return error(
                    HttpStatus.NOT_FOUND,
                    "Marketplace order not found.");
        }

        // 5. Verify customer ownership.
        if (isBlank(order.getCustomerEmail())
                || !order.getCustomerEmail().equalsIgnoreCase(
                        request.getCustomerEmail().trim())) {

            return error(
                    HttpStatus.FORBIDDEN,
                    "Customer does not own this marketplace order.");
        }

        // 6. Verify amount against saved order.
        if (order.getTotalPaise() != request.getAmountPaise()) {
            return error(
                    HttpStatus.CONFLICT,
                    "Demo payment amount does not match order total.");
        }

        // 7. Idempotency: do not downgrade or duplicate confirmation.
        if ("MOCK_CONFIRMED".equalsIgnoreCase(
                order.getPaymentStatus())) {

            return ResponseEntity.ok(
                    successResponse(
                            order,
                            "Demo payment was already confirmed."));
        }

        // 8. Do not overwrite an unexpected payment state.
        if (!"PENDING".equalsIgnoreCase(order.getPaymentStatus())) {
            return error(
                    HttpStatus.CONFLICT,
                    "This order is not waiting for demo payment.");
        }

        // 9. Record demo confirmation.
        order.setPaymentStatus("MOCK_CONFIRMED");
        order.setStatus("CONFIRMED");
        order.setUpdatedAt(Instant.now());

        MarketplaceOrder savedOrder =
                repository.save(order);

        return ResponseEntity.ok(
                successResponse(
                        savedOrder,
                        "Demo payment confirmed. No real money was charged."));
    }

    private Map<String, Object> successResponse(
            MarketplaceOrder order,
            String message) {

        Map<String, Object> result =
                new LinkedHashMap<>();

        result.put("success", true);
        result.put("simulated", true);
        result.put("orderId", order.getId());
        result.put("orderStatus", order.getStatus());
        result.put("paymentStatus", order.getPaymentStatus());
        result.put("totalPaise", order.getTotalPaise());
        result.put("paymentMethod", "DEMO");
        result.put("message", message);

        return result;
    }

    private ResponseEntity<Map<String, Object>> error(
            HttpStatus status,
            String message) {

        Map<String, Object> result =
                new LinkedHashMap<>();

        result.put("success", false);
        result.put("simulated", true);
        result.put("message", message);

        return ResponseEntity.status(status).body(result);
    }

    private boolean isBlank(String value) {
        return value == null || value.isBlank();
    }

    public static class PaymentStatusRequest {

        private String paymentStatus;
        private String paymentMethod;
        private String providerPaymentId;
        private String customerEmail;
        private long amountPaise;

        public PaymentStatusRequest() {
        }

        public String getPaymentStatus() {
            return paymentStatus;
        }

        public void setPaymentStatus(String paymentStatus) {
            this.paymentStatus = paymentStatus;
        }

        public String getPaymentMethod() {
            return paymentMethod;
        }

        public void setPaymentMethod(String paymentMethod) {
            this.paymentMethod = paymentMethod;
        }

        public String getProviderPaymentId() {
            return providerPaymentId;
        }

        public void setProviderPaymentId(String providerPaymentId) {
            this.providerPaymentId = providerPaymentId;
        }

        public String getCustomerEmail() {
            return customerEmail;
        }

        public void setCustomerEmail(String customerEmail) {
            this.customerEmail = customerEmail;
        }

        public long getAmountPaise() {
            return amountPaise;
        }

        public void setAmountPaise(long amountPaise) {
            this.amountPaise = amountPaise;
        }
    }
}
