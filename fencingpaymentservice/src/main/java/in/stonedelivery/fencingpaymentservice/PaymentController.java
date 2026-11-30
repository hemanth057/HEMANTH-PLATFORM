
package in.stonedelivery.fencingpaymentservice;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import in.stonedelivery.fencingpaymentservice.model.PaymentRecord;

@RestController
@RequestMapping("/api/payments")
public class PaymentController {

    private final PaymentRepository repository;

    public PaymentController(PaymentRepository repository) {
        this.repository = repository;
    }

    // =====================================================
    // 1. CREATE DEMO PAYMENT
    // POST /api/payments/create-order
    // =====================================================

    @PostMapping("/create-order")
    public ResponseEntity<?> createDemoPayment(
            @RequestBody DemoPaymentRequest request,
            Authentication authentication) {

        if (authentication == null
                || !authentication.isAuthenticated()) {

            return error(
                    HttpStatus.UNAUTHORIZED,
                    "Please log in first.");
        }

        if (request == null
                || isBlank(request.getOrderId())
                || request.getAmount() == null
                || request.getAmount().signum() <= 0) {

            return error(
                    HttpStatus.BAD_REQUEST,
                    "Valid order ID and amount are required.");
        }

        String orderId = request.getOrderId().trim();
        String email = authentication.getName();

        // Check whether payment already exists.
        PaymentRecord existing =
                repository.findByOrderId(orderId).orElse(null);

        if (existing != null) {

            if (!email.equalsIgnoreCase(
                    existing.getCustomerEmail())) {

                return error(
                        HttpStatus.FORBIDDEN,
                        "This order belongs to another customer.");
            }

            if ("MOCK_CONFIRMED".equalsIgnoreCase(
                    existing.getStatus())) {

                return error(
                        HttpStatus.CONFLICT,
                        "This demo payment is already confirmed.");
            }

            if ("MOCK_CREATED".equalsIgnoreCase(
                    existing.getStatus())) {

                return ResponseEntity.ok(
                        paymentResponse(existing));
            }
        }

        long amountPaise;

        try {
            amountPaise = request.getAmount()
                    .movePointRight(2)
                    .longValueExact();

        } catch (ArithmeticException exception) {

            return error(
                    HttpStatus.BAD_REQUEST,
                    "Invalid payment amount.");
        }

        if (amountPaise < 100) {
            return error(
                    HttpStatus.BAD_REQUEST,
                    "Minimum demo payment amount is Rs. 1.");
        }

        Instant now = Instant.now();

        PaymentRecord payment = new PaymentRecord();

        payment.setOrderId(orderId);
        payment.setCustomerEmail(email);
        payment.setAmountPaise(amountPaise);
        payment.setCurrency("INR");

        // DEMO ONLY - no real payment gateway.
        payment.setStatus("MOCK_CREATED");
        payment.setPaymentMethod("DEMO");

        payment.setProviderOrderId(null);
        payment.setProviderPaymentId("NOT_CONNECTED");
        payment.setProviderSignature(null);
        payment.setWebhookVerified(false);

        payment.setCreatedAt(now);
        payment.setUpdatedAt(now);

        PaymentRecord saved = repository.save(payment);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(paymentResponse(saved));
    }

    // =====================================================
    // 2. CONFIRM DEMO PAYMENT
    // POST /api/payments/{id}/confirm-mock
    // =====================================================

    @PostMapping("/{id}/confirm-mock")
    public ResponseEntity<?> confirmDemoPayment(
            @PathVariable String id,
            Authentication authentication) {

        if (authentication == null
                || !authentication.isAuthenticated()) {

            return error(
                    HttpStatus.UNAUTHORIZED,
                    "Please log in first.");
        }

        PaymentRecord payment =
                repository.findById(id).orElse(null);

        if (payment == null) {

            return error(
                    HttpStatus.NOT_FOUND,
                    "Payment record not found.");
        }

        if (isBlank(payment.getCustomerEmail())
                || !payment.getCustomerEmail()
                        .equalsIgnoreCase(authentication.getName())) {

            return error(
                    HttpStatus.FORBIDDEN,
                    "You cannot confirm another customer's payment.");
        }

        if (!"NOT_CONNECTED".equals(
                payment.getProviderPaymentId())) {

            return error(
                    HttpStatus.CONFLICT,
                    "This is not a demo payment.");
        }

        if ("MOCK_CONFIRMED".equalsIgnoreCase(
                payment.getStatus())) {

            return ResponseEntity.ok(
                    confirmationResponse(payment));
        }

        if (!"MOCK_CREATED".equalsIgnoreCase(
                payment.getStatus())) {

            return error(
                    HttpStatus.CONFLICT,
                    "This payment cannot be confirmed.");
        }

        // Simulate successful payment.
        // NO MONEY IS CHARGED.
        payment.setStatus("MOCK_CONFIRMED");
        payment.setPaymentMethod("DEMO");
        payment.setUpdatedAt(Instant.now());

        PaymentRecord saved = repository.save(payment);

        return ResponseEntity.ok(
                confirmationResponse(saved));
    }

    // =====================================================
    // 3. DEMO PAYMENT HISTORY
    // GET /api/payments/my
    // =====================================================

    @GetMapping("/my")
    public ResponseEntity<?> getMyPayments(
            Authentication authentication) {

        if (authentication == null
                || !authentication.isAuthenticated()) {

            return error(
                    HttpStatus.UNAUTHORIZED,
                    "Please log in first.");
        }

        List<Map<String, Object>> result =
                repository
                        .findByCustomerEmailOrderByCreatedAtDesc(
                                authentication.getName())
                        .stream()
                        .map(this::paymentResponse)
                        .toList();

        return ResponseEntity.ok(result);
    }

    // =====================================================
    // 4. GET PAYMENT BY ID
    // GET /api/payments/{id}
    // =====================================================

    @GetMapping("/{id}")
    public ResponseEntity<?> getPayment(
            @PathVariable String id,
            Authentication authentication) {

        if (authentication == null
                || !authentication.isAuthenticated()) {

            return error(
                    HttpStatus.UNAUTHORIZED,
                    "Please log in first.");
        }

        PaymentRecord payment =
                repository.findById(id).orElse(null);

        if (payment == null) {
            return error(
                    HttpStatus.NOT_FOUND,
                    "Payment not found.");
        }

        if (!authentication.getName().equalsIgnoreCase(
                payment.getCustomerEmail())) {

            return error(
                    HttpStatus.FORBIDDEN,
                    "You cannot view another customer's payment.");
        }

        return ResponseEntity.ok(paymentResponse(payment));
    }

    // =====================================================
    // 5. PAYMENT RESPONSE
    // =====================================================

    private Map<String, Object> paymentResponse(
            PaymentRecord payment) {

        Map<String, Object> result =
                new LinkedHashMap<>();

        result.put("success", true);
        result.put("simulated", true);
        result.put("paymentRecordId", payment.getId());
        result.put("orderId", payment.getOrderId());

        result.put(
                "amount",
                BigDecimal.valueOf(
                        payment.getAmountPaise(), 2));

        result.put("amountPaise", payment.getAmountPaise());
        result.put("currency", payment.getCurrency());
        result.put("paymentStatus", payment.getStatus());
        result.put("paymentMethod", "DEMO");

        result.put(
                "message",
                "Demo payment created. No real money was charged.");

        return result;
    }

    // =====================================================
    // 6. CONFIRMATION RESPONSE
    // =====================================================

    private Map<String, Object> confirmationResponse(
            PaymentRecord payment) {

        Map<String, Object> result =
                new LinkedHashMap<>();

        result.put("success", true);
        result.put("simulated", true);
        result.put("paymentId", payment.getId());
        result.put("orderId", payment.getOrderId());

        result.put(
                "amount",
                BigDecimal.valueOf(
                        payment.getAmountPaise(), 2));

        result.put("currency", payment.getCurrency());
        result.put("paymentStatus", "MOCK_CONFIRMED");
        result.put("paymentMethod", "DEMO");

        result.put(
                "message",
                "Demo payment successful! No real money was charged.");

        return result;
    }

    // =====================================================
    // 7. ERROR RESPONSE
    // =====================================================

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

    // =====================================================
    // 8. COMMON VALIDATION
    // =====================================================

    private boolean isBlank(String value) {
        return value == null || value.isBlank();
    }

    // =====================================================
    // 9. DEMO PAYMENT REQUEST
    // =====================================================

    public static class DemoPaymentRequest {

        private String orderId;
        private BigDecimal amount;

        public DemoPaymentRequest() {
        }

        public String getOrderId() {
            return orderId;
        }

        public void setOrderId(String orderId) {
            this.orderId = orderId;
        }

        public BigDecimal getAmount() {
            return amount;
        }

        public void setAmount(BigDecimal amount) {
            this.amount = amount;
        }
    }
}
