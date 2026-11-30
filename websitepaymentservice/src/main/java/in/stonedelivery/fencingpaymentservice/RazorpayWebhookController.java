
package in.stonedelivery.fencingpaymentservice;

import java.time.Instant;

import org.json.JSONObject;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.razorpay.Utils;

import in.stonedelivery.fencingpaymentservice.model.PaymentRecord;

@RestController
@RequestMapping("/api/payments")
public class RazorpayWebhookController {

    private final PaymentRepository repository;
    private final String webhookSecret;

    public RazorpayWebhookController(
            PaymentRepository repository,
            @Value("${app.razorpay.webhook-secret:}")
            String webhookSecret) {

        this.repository = repository;
        this.webhookSecret = webhookSecret;
    }

    @PostMapping("/webhook")
    public ResponseEntity<String> handleWebhook(
            @RequestBody String payload,
            @RequestHeader(
                    name = "X-Razorpay-Signature",
                    required = false)
            String signature) {

        // 1. Check webhook configuration.
        if (webhookSecret == null || webhookSecret.isBlank()) {
            return ResponseEntity.status(
                    HttpStatus.SERVICE_UNAVAILABLE)
                    .body("Webhook secret is not configured.");
        }

        // 2. Verify Razorpay signature using the original body.
        if (signature == null || signature.isBlank()) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body("Missing webhook signature.");
        }

        try {
            if (!Utils.verifyWebhookSignature(
                    payload, signature, webhookSecret)) {

                return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                        .body("Invalid webhook signature.");
            }
        } catch (Exception exception) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body("Webhook signature verification failed.");
        }

        try {
            // 3. Read the Razorpay event.
            JSONObject eventBody = new JSONObject(payload);

            String event = eventBody.optString("event", "");

            // Process only the events we currently support.
            if (!"payment.captured".equals(event)
                    && !"payment.failed".equals(event)) {

                return ResponseEntity.ok("Event ignored.");
            }

            JSONObject payloadObject =
                    eventBody.optJSONObject("payload");

            if (payloadObject == null) {
                return ResponseEntity.badRequest()
                        .body("Missing event payload.");
            }

            JSONObject paymentWrapper =
                    payloadObject.optJSONObject("payment");

            if (paymentWrapper == null) {
                return ResponseEntity.badRequest()
                        .body("Missing payment object.");
            }

            JSONObject paymentEntity =
                    paymentWrapper.optJSONObject("entity");

            if (paymentEntity == null) {
                return ResponseEntity.badRequest()
                        .body("Missing payment entity.");
            }

            // 4. Extract Razorpay payment details.
            String razorpayOrderId =
                    paymentEntity.optString("order_id", "");

            String razorpayPaymentId =
                    paymentEntity.optString("id", "");

            String currency =
                    paymentEntity.optString("currency", "");

            long amount =
                    paymentEntity.optLong("amount", -1);

            if (razorpayOrderId.isBlank()
                    || razorpayPaymentId.isBlank()
                    || amount < 0
                    || currency.isBlank()) {

                return ResponseEntity.badRequest()
                        .body("Incomplete payment details.");
            }

            // 5. Find our payment using Razorpay Order ID.
            PaymentRecord record = repository
                    .findByProviderOrderId(razorpayOrderId)
                    .orElse(null);

            if (record == null) {
                return ResponseEntity.ok(
                        "No matching payment record.");
            }

            // 6. Verify amount and currency against our database.
            if (record.getAmountPaise() != amount
                    || !currency.equalsIgnoreCase(
                            record.getCurrency())) {

                return ResponseEntity.status(HttpStatus.CONFLICT)
                        .body("Payment amount or currency mismatch.");
            }

            // 7. Never downgrade an already captured payment.
            if ("CAPTURED".equalsIgnoreCase(record.getStatus())) {
                return ResponseEntity.ok(
                        "Payment already captured.");
            }

            if ("payment.captured".equals(event)) {
                record.setStatus("CAPTURED");
            } else {
                record.setStatus("FAILED");
            }

            record.setProviderPaymentId(razorpayPaymentId);
            record.setWebhookVerified(true);
            record.setUpdatedAt(Instant.now());

            repository.save(record);

            return ResponseEntity.ok("Webhook processed.");

        } catch (Exception exception) {
            return ResponseEntity.status(
                    HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Webhook processing failed.");
        }
    }
}
