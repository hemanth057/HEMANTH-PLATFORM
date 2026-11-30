
package in.stonedelivery.fencingpaymentservice;

import java.util.Map;

import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientResponseException;

import com.razorpay.Order;
import com.razorpay.Payment;
import com.razorpay.RazorpayClient;
import com.razorpay.RazorpayException;
import com.razorpay.Utils;

@RestController
@RequestMapping("/api/payments/bus")
public class BusPaymentController {

    private final RestClient restClient;
    private final String orderServiceUrl;
    private final String internalServiceKey;
    private final String razorpayKeyId;
    private final String razorpayKeySecret;

    public BusPaymentController(
            RestClient.Builder restClientBuilder,
            @Value("${app.order-service.url}") String orderServiceUrl,
            @Value("${app.internal.service-key}") String internalServiceKey,
            @Value("${app.razorpay.key-id}") String razorpayKeyId,
            @Value("${app.razorpay.key-secret}") String razorpayKeySecret) {

        this.restClient = restClientBuilder.build();
        this.orderServiceUrl = orderServiceUrl;
        this.internalServiceKey = internalServiceKey;
        this.razorpayKeyId = razorpayKeyId;
        this.razorpayKeySecret = razorpayKeySecret;
    }

    @PostMapping("/create-order")
    public ResponseEntity<?> createOrder(
            @RequestBody CreateOrderRequest request) {

        try {
            if (request == null || isBlank(request.bookingId())) {
                return error(HttpStatus.BAD_REQUEST,
                        "Booking ID is required.");
            }

            if (isBlank(razorpayKeyId) || isBlank(razorpayKeySecret)) {
                return error(HttpStatus.SERVICE_UNAVAILABLE,
                        "Razorpay credentials are not configured.");
            }

            Map<?, ?> booking =
                    getBookingPaymentDetails(request.bookingId());

            if (booking == null
                    || !Boolean.TRUE.equals(booking.get("success"))) {
                return error(HttpStatus.BAD_REQUEST,
                        "Unable to validate bus booking.");
            }

            Object amountValue = booking.get("amountPaise");

            if (!(amountValue instanceof Number)) {
                return error(HttpStatus.BAD_REQUEST,
                        "Booking amount is invalid.");
            }

            long amountPaise = ((Number) amountValue).longValue();

            if (amountPaise <= 0
                    || !"INR".equalsIgnoreCase(
                            String.valueOf(booking.get("currency")))) {
                return error(HttpStatus.BAD_REQUEST,
                        "Invalid booking amount or currency.");
            }

            RazorpayClient razorpay =
                    new RazorpayClient(razorpayKeyId, razorpayKeySecret);

            JSONObject options = new JSONObject();
            options.put("amount", amountPaise);
            options.put("currency", "INR");
            options.put("receipt",
                    String.valueOf(booking.get("bookingReference")));

            Order order = razorpay.orders.create(options);
            String razorpayOrderId = order.get("id");

            Map<?, ?> saveResponse = restClient.post()
                    .uri(orderServiceUrl
                            + "/api/internal/bus-bookings/"
                            + request.bookingId()
                            + "/razorpay-order")
                    .header("X-Internal-Service-Key", internalServiceKey)
                    .body(Map.of("razorpayOrderId", razorpayOrderId))
                    .retrieve()
                    .body(Map.class);

            if (saveResponse == null
                    || !Boolean.TRUE.equals(saveResponse.get("success"))) {
                return error(HttpStatus.BAD_GATEWAY,
                        "Razorpay order could not be saved against the booking.");
            }

            return ResponseEntity.ok(Map.of(
                    "success", true,
                    "keyId", razorpayKeyId,
                    "orderId", razorpayOrderId,
                    "amount", amountPaise,
                    "currency", "INR",
                    "bookingId", request.bookingId(),
                    "bookingReference",
                    String.valueOf(booking.get("bookingReference"))
            ));

        } catch (RestClientResponseException e) {
            return error(HttpStatus.BAD_GATEWAY,
                    "Order Service rejected the booking.");
        } catch (RazorpayException e) {
            return error(HttpStatus.BAD_GATEWAY,
                    "Unable to create Razorpay order.");
        } catch (Exception e) {
            return error(HttpStatus.INTERNAL_SERVER_ERROR,
                    "Payment order creation failed.");
        }
    }

    @PostMapping("/verify")
    public ResponseEntity<?> verifyPayment(
            @RequestBody VerifyPaymentRequest request) {

        try {
            if (request == null
                    || isBlank(request.bookingId())
                    || isBlank(request.razorpayOrderId())
                    || isBlank(request.razorpayPaymentId())
                    || isBlank(request.razorpaySignature())) {
                return error(HttpStatus.BAD_REQUEST,
                        "Payment details are incomplete.");
            }

            if (isBlank(razorpayKeyId) || isBlank(razorpayKeySecret)) {
                return error(HttpStatus.SERVICE_UNAVAILABLE,
                        "Razorpay credentials are not configured.");
            }

            // Verify Razorpay signature.
            String signaturePayload =
                    request.razorpayOrderId()
                    + "|"
                    + request.razorpayPaymentId();

            boolean validSignature = Utils.verifySignature(
                    signaturePayload,
                    request.razorpaySignature(),
                    razorpayKeySecret
            );

            if (!validSignature) {
                return error(HttpStatus.BAD_REQUEST,
                        "Invalid Razorpay payment signature.");
            }

            // Get trusted booking details.
            Map<?, ?> booking =
                    getBookingPaymentDetails(request.bookingId());

            if (booking == null
                    || !Boolean.TRUE.equals(booking.get("success"))) {
                return error(HttpStatus.BAD_REQUEST,
                        "Unable to validate booking.");
            }

            Object expectedAmountValue = booking.get("amountPaise");

            if (!(expectedAmountValue instanceof Number)) {
                return error(HttpStatus.BAD_REQUEST,
                        "Booking amount is invalid.");
            }

            long expectedAmount =
                    ((Number) expectedAmountValue).longValue();

            String expectedCurrency =
                    String.valueOf(booking.get("currency"));

            // Fetch payment directly from Razorpay.
            RazorpayClient razorpay =
                    new RazorpayClient(razorpayKeyId, razorpayKeySecret);

            Payment payment =
                    razorpay.payments.fetch(request.razorpayPaymentId());

            String actualOrderId =
                    String.valueOf(payment.get("order_id"));

            Object actualAmountValue = payment.get("amount");

            if (!(actualAmountValue instanceof Number)) {
                return error(HttpStatus.BAD_REQUEST,
                        "Razorpay payment amount is invalid.");
            }

            long actualAmount =
                    ((Number) actualAmountValue).longValue();

            String actualCurrency =
                    String.valueOf(payment.get("currency"));

            String paymentStatus =
                    String.valueOf(payment.get("status"));

            boolean captured = Boolean.TRUE.equals(
                    payment.get("captured"));

            // Validate order, amount, currency and captured status.
            if (!request.razorpayOrderId().equals(actualOrderId)) {
                return error(HttpStatus.BAD_REQUEST,
                        "Razorpay order ID does not match.");
            }

            if (actualAmount != expectedAmount) {
                return error(HttpStatus.BAD_REQUEST,
                        "Payment amount does not match booking amount.");
            }

            if (!expectedCurrency.equalsIgnoreCase(actualCurrency)
                    || !"INR".equalsIgnoreCase(actualCurrency)) {
                return error(HttpStatus.BAD_REQUEST,
                        "Payment currency does not match booking currency.");
            }

            if (!"captured".equalsIgnoreCase(paymentStatus) || !captured) {
                return error(HttpStatus.BAD_REQUEST,
                        "Razorpay payment has not been captured.");
            }

            /*
             * IMPORTANT:
             * The Order Service must provide a matching
             * /razorpay-confirmation internal endpoint before
             * this call can complete booking confirmation.
             */
            Map<?, ?> confirmationResponse = restClient.post()
                    .uri(orderServiceUrl
                            + "/api/internal/bus-bookings/"
                            + request.bookingId()
                            + "/razorpay-confirmation")
                    .header("X-Internal-Service-Key", internalServiceKey)
                    .body(Map.of(
                            "razorpayOrderId", request.razorpayOrderId(),
                            "razorpayPaymentId", request.razorpayPaymentId(),
                            "razorpaySignature", request.razorpaySignature(),
                            "amountPaise", actualAmount,
                            "currency", actualCurrency
                    ))
                    .retrieve()
                    .body(Map.class);

            if (confirmationResponse == null
                    || !Boolean.TRUE.equals(
                            confirmationResponse.get("success"))) {
                return error(HttpStatus.BAD_GATEWAY,
                        "Payment was captured, but booking confirmation failed. Contact support.");
            }

            return ResponseEntity.ok(Map.of(
                    "success", true,
                    "signatureVerified", true,
                    "paymentCaptured", true,
                    "booking", confirmationResponse,
                    "message", "Payment verified and booking confirmed successfully."
            ));

        } catch (RestClientResponseException e) {
            return error(HttpStatus.BAD_GATEWAY,
                    "Order Service rejected payment confirmation.");
        } catch (RazorpayException e) {
            return error(HttpStatus.BAD_GATEWAY,
                    "Unable to verify payment with Razorpay.");
        } catch (Exception e) {
            return error(HttpStatus.INTERNAL_SERVER_ERROR,
                    "Payment verification failed.");
        }
    }

    private Map<?, ?> getBookingPaymentDetails(String bookingId) {

        return restClient.get()
                .uri(orderServiceUrl
                        + "/api/internal/bus-bookings/"
                        + bookingId
                        + "/payment-details")
                .header("X-Internal-Service-Key", internalServiceKey)
                .retrieve()
                .body(Map.class);
    }

    private boolean isBlank(String value) {
        return value == null || value.isBlank();
    }

    private ResponseEntity<Map<String, Object>> error(
            HttpStatus status,
            String message) {

        return ResponseEntity.status(status).body(Map.of(
                "success", false,
                "message", message
        ));
    }

    public record CreateOrderRequest(String bookingId) {
    }

    public record VerifyPaymentRequest(
            String bookingId,
            String razorpayOrderId,
            String razorpayPaymentId,
            String razorpaySignature) {
    }
}
