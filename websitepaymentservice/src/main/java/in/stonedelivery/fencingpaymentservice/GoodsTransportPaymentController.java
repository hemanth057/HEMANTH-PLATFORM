package in.stonedelivery.fencingpaymentservice;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.Map;

import org.json.JSONObject;

import com.razorpay.Order;
import com.razorpay.RazorpayClient;
import com.razorpay.Utils;

import in.stonedelivery.fencingpaymentservice.model.PaymentRecord;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.client.RestClient;

@RestController
@RequestMapping("/api/payments/goods-transport")
public class GoodsTransportPaymentController {

    private final PaymentRepository paymentRepository;

    private final String razorpayKeyId;

    private final String razorpayKeySecret;

    private final RestClient restClient;

    public GoodsTransportPaymentController(
            PaymentRepository paymentRepository,
            @Value("${app.razorpay.key-id}") String razorpayKeyId,
            @Value("${app.razorpay.key-secret}") String razorpayKeySecret) {

        this.paymentRepository = paymentRepository;
        this.razorpayKeyId = razorpayKeyId;
        this.razorpayKeySecret = razorpayKeySecret;

        this.restClient = RestClient.create();
    }

    // =========================================================
    // CREATE RAZORPAY ORDER
    // =========================================================

    @PostMapping("/create-order")
    public ResponseEntity<?> createPaymentOrder(
            @Valid @RequestBody GoodsTransportPaymentRequest request,
            Authentication authentication,
            HttpServletRequest incomingRequest) {

        String authorization =
                incomingRequest.getHeader(
                        HttpHeaders.AUTHORIZATION);

        if (authorization == null
                || !authorization.startsWith("Bearer ")
                || authentication == null) {

            return error(
                    HttpStatus.UNAUTHORIZED,
                    "A valid login token is required.");
        }

        if (!request.getCustomerEmail()
                .equalsIgnoreCase(authentication.getName())) {

            return error(
                    HttpStatus.FORBIDDEN,
                    "You cannot create payment for another customer.");
        }

        if (razorpayKeyId == null
                || razorpayKeyId.isBlank()
                || razorpayKeySecret == null
                || razorpayKeySecret.isBlank()) {

            return error(
                    HttpStatus.INTERNAL_SERVER_ERROR,
                    "Razorpay API keys are not configured.");
        }

        PaymentRecord existing =
                paymentRepository
                        .findByOrderId(
                                request.getBookingId())
                        .orElse(null);

        if (existing != null
                && existing.getProviderPaymentId() != null
                && !existing.getProviderPaymentId().isBlank()
                && !"NOT_CONNECTED".equals(
                        existing.getProviderPaymentId())) {

            return paymentResponse(
                    existing,
                    true);
        }

        try {

            RazorpayClient razorpayClient =
                    new RazorpayClient(
                            razorpayKeyId,
                            razorpayKeySecret);

            JSONObject orderRequest =
                    new JSONObject();

            orderRequest.put(
                    "amount",
                    request.getAmountPaise());

            orderRequest.put(
                    "currency",
                    "INR");

            orderRequest.put(
                    "receipt",
                    request.getBookingId());

            orderRequest.put(
                    "payment_capture",
                    1);

            Order razorpayOrder =
                    razorpayClient.orders.create(
                            orderRequest);

            String razorpayOrderId =
                    razorpayOrder.get("id");

            if (razorpayOrderId == null
                    || razorpayOrderId.isBlank()) {

                return error(
                        HttpStatus.BAD_GATEWAY,
                        "Razorpay did not return an order ID.");
            }

            Instant now = Instant.now();

            PaymentRecord payment;

            if (existing != null) {

                payment = existing;

            } else {

                payment = new PaymentRecord();

                payment.setOrderId(
                        request.getBookingId());

                payment.setCustomerEmail(
                        request.getCustomerEmail());

                payment.setAmountPaise(
                        request.getAmountPaise());

                payment.setCurrency("INR");

                payment.setCreatedAt(now);
            }

            payment.setStatus(
                    "GOODS_TRANSPORT_PAYMENT_CREATED");

            payment.setProviderPaymentId(
                    razorpayOrderId);

            payment.setUpdatedAt(now);

            PaymentRecord saved =
                    paymentRepository.save(payment);

            Map<String, Object> response =
                    new LinkedHashMap<>();

            response.put(
                    "success",
                    true);

            response.put(
                    "paymentType",
                    "GOODS_TRANSPORT");

            response.put(
                    "bookingId",
                    saved.getOrderId());

            response.put(
                    "paymentRecordId",
                    saved.getId());

            response.put(
                    "razorpayKeyId",
                    razorpayKeyId);

            response.put(
                    "razorpayOrderId",
                    razorpayOrderId);

            response.put(
                    "amountPaise",
                    saved.getAmountPaise());

            response.put(
                    "amountRupees",
                    BigDecimal.valueOf(
                            saved.getAmountPaise(),
                            2));

            response.put(
                    "currency",
                    saved.getCurrency());

            response.put(
                    "status",
                    saved.getStatus());

            return new ResponseEntity<>(
                    response,
                    HttpStatus.CREATED);

        } catch (Exception exception) {

            exception.printStackTrace();

            return error(
                    HttpStatus.BAD_GATEWAY,
                    "Could not create Goods Transport Razorpay order.");
        }
    }

    // =========================================================
    // VERIFY RAZORPAY PAYMENT
    // =========================================================

    @PostMapping("/verify")
    public ResponseEntity<?> verifyPayment(
            @Valid @RequestBody GoodsTransportVerifyRequest request,
            Authentication authentication,
            HttpServletRequest incomingRequest) {

        String authorization =
                incomingRequest.getHeader(
                        HttpHeaders.AUTHORIZATION);

        if (authorization == null
                || !authorization.startsWith("Bearer ")
                || authentication == null) {

            return error(
                    HttpStatus.UNAUTHORIZED,
                    "A valid login token is required.");
        }

        if (razorpayKeySecret == null
                || razorpayKeySecret.isBlank()) {

            return error(
                    HttpStatus.INTERNAL_SERVER_ERROR,
                    "Razorpay secret is not configured.");
        }

        PaymentRecord payment =
                paymentRepository
                        .findById(
                                request.getPaymentRecordId())
                        .orElse(null);

        if (payment == null) {

            return error(
                    HttpStatus.NOT_FOUND,
                    "Payment record was not found.");
        }

        if (payment.getCustomerEmail() == null
                || !payment.getCustomerEmail()
                        .equalsIgnoreCase(
                                authentication.getName())) {

            return error(
                    HttpStatus.FORBIDDEN,
                    "You cannot verify another customer's payment.");
        }

        if (!request.getRazorpayOrderId()
                .equals(
                        payment.getProviderPaymentId())) {

            return error(
                    HttpStatus.CONFLICT,
                    "Razorpay Order ID does not match the payment record.");
        }

        // Already verified
        if ("PAID".equals(payment.getStatus())
                || "GOODS_TRANSPORT_PAYMENT_VERIFIED"
                        .equals(payment.getStatus())) {

            boolean bookingMarkedPaid =
                    markBookingPaid(
                            payment.getOrderId(),
                            authorization);

            return paymentResponseWithBookingStatus(
                    payment,
                    true,
                    bookingMarkedPaid);
        }

        try {

            JSONObject attributes =
                    new JSONObject();

            attributes.put(
                    "razorpay_order_id",
                    request.getRazorpayOrderId());

            attributes.put(
                    "razorpay_payment_id",
                    request.getRazorpayPaymentId());

            attributes.put(
                    "razorpay_signature",
                    request.getRazorpaySignature());

            boolean valid =
                    Utils.verifyPaymentSignature(
                            attributes,
                            razorpayKeySecret);

            if (!valid) {

                payment.setStatus(
                        "VERIFICATION_FAILED");

                payment.setUpdatedAt(
                        Instant.now());

                paymentRepository.save(payment);

                return error(
                        HttpStatus.BAD_REQUEST,
                        "Razorpay payment signature verification failed.");
            }

        } catch (Exception exception) {

            exception.printStackTrace();

            return error(
                    HttpStatus.BAD_REQUEST,
                    "Could not verify Razorpay payment.");
        }

        payment.setStatus(
                "GOODS_TRANSPORT_PAYMENT_VERIFIED");

        payment.setProviderPaymentId(
                request.getRazorpayOrderId());

        payment.setUpdatedAt(
                Instant.now());

        PaymentRecord saved =
                paymentRepository.save(payment);

        // Mark Goods Transport booking as PAID
        boolean bookingMarkedPaid =
                markBookingPaid(
                        saved.getOrderId(),
                        authorization);

        Map<String, Object> response =
                new LinkedHashMap<>();

        response.put(
                "success",
                true);

        response.put(
                "paymentType",
                "GOODS_TRANSPORT");

        response.put(
                "paymentStatus",
                "PAID");

        response.put(
                "bookingMarkedPaid",
                bookingMarkedPaid);

        response.put(
                "bookingId",
                saved.getOrderId());

        response.put(
                "paymentRecordId",
                saved.getId());

        response.put(
                "razorpayOrderId",
                request.getRazorpayOrderId());

        response.put(
                "razorpayPaymentId",
                request.getRazorpayPaymentId());

        response.put(
                "amountPaise",
                saved.getAmountPaise());

        response.put(
                "amountRupees",
                BigDecimal.valueOf(
                        saved.getAmountPaise(),
                        2));

        response.put(
                "currency",
                saved.getCurrency());

        return new ResponseEntity<>(
                response,
                HttpStatus.OK);
    }

    // =========================================================
    // MARK GOODS TRANSPORT BOOKING AS PAID
    // =========================================================

    private boolean markBookingPaid(
            String bookingId,
            String authorization) {

        try {

            restClient.put()
                    .uri(
                            "http://localhost:8084"
                                    + "/api/goods-transport/payment/"
                                    + bookingId
                                    + "/paid")
                    .header(
                            HttpHeaders.AUTHORIZATION,
                            authorization)
                    .header(
                            HttpHeaders.CONTENT_TYPE,
                            "application/json")
                    .retrieve()
                    .toBodilessEntity();

            return true;

        } catch (Exception exception) {

            exception.printStackTrace();

            return false;
        }
    }

    // =========================================================
    // EXISTING PAYMENT RESPONSE
    // =========================================================

    private ResponseEntity<Map<String, Object>>
            paymentResponse(
                    PaymentRecord payment,
                    boolean alreadyCreated) {

        Map<String, Object> response =
                new LinkedHashMap<>();

        response.put(
                "success",
                true);

        response.put(
                "paymentType",
                "GOODS_TRANSPORT");

        response.put(
                "alreadyCreated",
                alreadyCreated);

        response.put(
                "bookingId",
                payment.getOrderId());

        response.put(
                "paymentRecordId",
                payment.getId());

        response.put(
                "razorpayKeyId",
                razorpayKeyId);

        response.put(
                "razorpayOrderId",
                payment.getProviderPaymentId());

        response.put(
                "amountPaise",
                payment.getAmountPaise());

        response.put(
                "amountRupees",
                BigDecimal.valueOf(
                        payment.getAmountPaise(),
                        2));

        response.put(
                "currency",
                payment.getCurrency());

        response.put(
                "status",
                payment.getStatus());

        return ResponseEntity.ok(response);
    }

    // =========================================================
    // PAYMENT RESPONSE WITH BOOKING STATUS
    // =========================================================

    private ResponseEntity<Map<String, Object>>
            paymentResponseWithBookingStatus(
                    PaymentRecord payment,
                    boolean alreadyVerified,
                    boolean bookingMarkedPaid) {

        Map<String, Object> response =
                new LinkedHashMap<>();

        response.put(
                "success",
                true);

        response.put(
                "paymentType",
                "GOODS_TRANSPORT");

        response.put(
                "paymentStatus",
                "PAID");

        response.put(
                "alreadyVerified",
                alreadyVerified);

        response.put(
                "bookingMarkedPaid",
                bookingMarkedPaid);

        response.put(
                "bookingId",
                payment.getOrderId());

        response.put(
                "paymentRecordId",
                payment.getId());

        response.put(
                "razorpayKeyId",
                razorpayKeyId);

        response.put(
                "razorpayOrderId",
                payment.getProviderPaymentId());

        response.put(
                "amountPaise",
                payment.getAmountPaise());

        response.put(
                "amountRupees",
                BigDecimal.valueOf(
                        payment.getAmountPaise(),
                        2));

        response.put(
                "currency",
                payment.getCurrency());

        response.put(
                "status",
                payment.getStatus());

        return ResponseEntity.ok(response);
    }

    // =========================================================
    // ERROR RESPONSE
    // =========================================================

    private ResponseEntity<Map<String, Object>>
            error(
                    HttpStatus status,
                    String message) {

        Map<String, Object> response =
                new LinkedHashMap<>();

        response.put(
                "success",
                false);

        response.put(
                "message",
                message);

        return new ResponseEntity<>(
                response,
                status);
    }

    // =========================================================
    // CREATE PAYMENT REQUEST
    // =========================================================

    public static class GoodsTransportPaymentRequest {

        @NotBlank
        private String bookingId;

        @NotBlank
        private String customerEmail;

        @Positive
        private long amountPaise;

        public GoodsTransportPaymentRequest() {
        }

        public String getBookingId() {
            return bookingId;
        }

        public void setBookingId(
                String bookingId) {

            this.bookingId = bookingId;
        }

        public String getCustomerEmail() {
            return customerEmail;
        }

        public void setCustomerEmail(
                String customerEmail) {

            this.customerEmail = customerEmail;
        }

        public long getAmountPaise() {
            return amountPaise;
        }

        public void setAmountPaise(
                long amountPaise) {

            this.amountPaise = amountPaise;
        }
    }

    // =========================================================
    // VERIFY PAYMENT REQUEST
    // =========================================================

    public static class GoodsTransportVerifyRequest {

        @NotBlank
        private String paymentRecordId;

        @NotBlank
        private String razorpayOrderId;

        @NotBlank
        private String razorpayPaymentId;

        @NotBlank
        private String razorpaySignature;

        public GoodsTransportVerifyRequest() {
        }

        public String getPaymentRecordId() {
            return paymentRecordId;
        }

        public void setPaymentRecordId(
                String paymentRecordId) {

            this.paymentRecordId =
                    paymentRecordId;
        }

        public String getRazorpayOrderId() {
            return razorpayOrderId;
        }

        public void setRazorpayOrderId(
                String razorpayOrderId) {

            this.razorpayOrderId =
                    razorpayOrderId;
        }

        public String getRazorpayPaymentId() {
            return razorpayPaymentId;
        }

        public void setRazorpayPaymentId(
                String razorpayPaymentId) {

            this.razorpayPaymentId =
                    razorpayPaymentId;
        }

        public String getRazorpaySignature() {
            return razorpaySignature;
        }

        public void setRazorpaySignature(
                String razorpaySignature) {

            this.razorpaySignature =
                    razorpaySignature;
        }
    }
}