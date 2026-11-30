package in.stonedelivery.fencingpaymentservice;

import java.math.BigDecimal;
import java.math.RoundingMode;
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

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.client.HttpStatusCodeException;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.util.UriComponentsBuilder;

@RestController
@RequestMapping("/api/payments")
public class RazorpayTestController {

    private final PaymentRepository repository;

    private final RestTemplate restTemplate = new RestTemplate();

    private final String orderServiceUrl;

    private final String internalServiceKey;

    private final String razorpayKeyId;

    private final String razorpayKeySecret;

    public RazorpayTestController(
            PaymentRepository repository,

            @Value("${app.order-service.url:http://localhost:8085}")
            String orderServiceUrl,

            @Value("${app.internal.service-key}")
            String internalServiceKey,

            @Value("${app.razorpay.key-id}")
            String razorpayKeyId,

            @Value("${app.razorpay.key-secret}")
            String razorpayKeySecret) {

        this.repository = repository;
        this.orderServiceUrl = orderServiceUrl;
        this.internalServiceKey = internalServiceKey;
        this.razorpayKeyId = razorpayKeyId;
        this.razorpayKeySecret = razorpayKeySecret;
    }

    /*
     * ============================================================
     * EXISTING MOCK PAYMENT FLOW
     * ============================================================
     */

    @PostMapping("/test-order")
    public ResponseEntity<?> createMockPayment(
            @Valid @RequestBody MockPaymentRequest request,
            Authentication authentication,
            HttpServletRequest incomingRequest) {

        String authorization =
                incomingRequest.getHeader(HttpHeaders.AUTHORIZATION);

        if (authorization == null
                || !authorization.startsWith("Bearer ")
                || authentication == null) {

            return error(
                    HttpStatus.UNAUTHORIZED,
                    "A valid login token is required.");
        }

        String orderId = request.getOrderId().trim();

        if (orderId.isBlank()) {

            return error(
                    HttpStatus.BAD_REQUEST,
                    "Order ID is required.");
        }

        OrderDetails order;

        try {

            order = getOrderDetails(
                    orderId,
                    authorization);

        } catch (PaymentControllerException exception) {

            return error(
                    exception.getStatus(),
                    exception.getMessage());
        }

        if (order == null
                || order.getId() == null
                || !orderId.equals(order.getId())
                || order.getCustomerEmail() == null
                || !order.getCustomerEmail().equalsIgnoreCase(
                        authentication.getName())
                || order.getTotalPrice() == null
                || order.getTotalPrice().signum() <= 0
                || !"INR".equals(order.getCurrency())) {

            return error(
                    HttpStatus.CONFLICT,
                    "Order details are incomplete or do not match your account.");
        }

        PaymentRecord existing =
                repository.findByOrderId(order.getId()).orElse(null);

        if (existing != null) {

            return ResponseEntity.ok(
                    paymentResponse(existing, false));
        }

        long amountPaise;

        try {

            amountPaise = order.getTotalPrice()
                    .movePointRight(2)
                    .setScale(0, RoundingMode.UNNECESSARY)
                    .longValueExact();

        } catch (ArithmeticException exception) {

            return error(
                    HttpStatus.CONFLICT,
                    "Order total is not a valid currency amount.");
        }

        if (amountPaise <= 0) {

            return error(
                    HttpStatus.CONFLICT,
                    "Order total must be greater than zero.");
        }

        Instant now = Instant.now();

        PaymentRecord payment = new PaymentRecord();

        payment.setOrderId(order.getId());
        payment.setCustomerEmail(order.getCustomerEmail());
        payment.setAmountPaise(amountPaise);
        payment.setCurrency("INR");
        payment.setStatus("MOCK_CREATED");
        payment.setProviderPaymentId("NOT_CONNECTED");
        payment.setCreatedAt(now);
        payment.setUpdatedAt(now);

        PaymentRecord saved =
                repository.save(payment);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(paymentResponse(saved, true));
    }

    /*
     * ============================================================
     * REAL RAZORPAY - CREATE ORDER
     * ============================================================
     *
     * This endpoint:
     *
     * Customer
     *     ↓
     * Website
     *     ↓
     * Payment Service
     *     ↓
     * Razorpay
     *     ↓
     * Razorpay Order ID
     *
     * Amount is taken from the existing order.
     *
     * For example:
     *
     * ₹10.00
     * =
     * 1000 paise
     */

    @PostMapping("/razorpay/create-order/{orderId}")
    public ResponseEntity<?> createRazorpayOrder(
            @PathVariable String orderId,
            Authentication authentication,
            HttpServletRequest incomingRequest) {

        String authorization =
                incomingRequest.getHeader(HttpHeaders.AUTHORIZATION);

        if (authorization == null
                || !authorization.startsWith("Bearer ")
                || authentication == null) {

            return error(
                    HttpStatus.UNAUTHORIZED,
                    "A valid login token is required.");
        }

        if (orderId == null || orderId.isBlank()) {

            return error(
                    HttpStatus.BAD_REQUEST,
                    "Order ID is required.");
        }

        OrderDetails order;

        try {

            order = getOrderDetails(
                    orderId.trim(),
                    authorization);

        } catch (PaymentControllerException exception) {

            return error(
                    exception.getStatus(),
                    exception.getMessage());
        }

        if (order == null
                || order.getId() == null
                || order.getCustomerEmail() == null
                || order.getTotalPrice() == null) {

            return error(
                    HttpStatus.CONFLICT,
                    "Order details are incomplete.");
        }

        if (!order.getCustomerEmail()
                .equalsIgnoreCase(authentication.getName())) {

            return error(
                    HttpStatus.FORBIDDEN,
                    "You cannot pay for another customer's order.");
        }

        if (!"INR".equalsIgnoreCase(order.getCurrency())) {

            return error(
                    HttpStatus.CONFLICT,
                    "Only INR payments are supported.");
        }

        if (order.getTotalPrice().signum() <= 0) {

            return error(
                    HttpStatus.CONFLICT,
                    "Order amount must be greater than zero.");
        }

        long amountPaise;

        try {

            amountPaise = order.getTotalPrice()
                    .movePointRight(2)
                    .setScale(0, RoundingMode.UNNECESSARY)
                    .longValueExact();

        } catch (ArithmeticException exception) {

            return error(
                    HttpStatus.CONFLICT,
                    "Order total is not a valid currency amount.");
        }

        if (amountPaise <= 0) {

            return error(
                    HttpStatus.CONFLICT,
                    "Order amount must be greater than zero.");
        }

        /*
         * Check whether this order already has a payment record.
         */

        PaymentRecord existing =
                repository.findByOrderId(order.getId()).orElse(null);

        if (existing != null
                && existing.getProviderPaymentId() != null
                && !"NOT_CONNECTED".equals(
                        existing.getProviderPaymentId())
                && !"".equals(
                        existing.getProviderPaymentId())) {

            Map<String, Object> existingResponse =
                    new LinkedHashMap<>();

            existingResponse.put(
                    "success",
                    true);

            existingResponse.put(
                    "alreadyCreated",
                    true);

            existingResponse.put(
                    "razorpayKeyId",
                    razorpayKeyId);

            existingResponse.put(
                    "razorpayOrderId",
                    existing.getProviderPaymentId());

            existingResponse.put(
                    "paymentRecordId",
                    existing.getId());

            existingResponse.put(
                    "orderId",
                    existing.getOrderId());

            existingResponse.put(
                    "amount",
                    existing.getAmountPaise());

            existingResponse.put(
                    "amountRupees",
                    BigDecimal.valueOf(
                            existing.getAmountPaise(),
                            2));

            existingResponse.put(
                    "currency",
                    existing.getCurrency());

            return ResponseEntity.ok(existingResponse);
        }

        /*
         * Make sure Razorpay credentials are configured.
         */

        if (razorpayKeyId == null
                || razorpayKeyId.isBlank()
                || razorpayKeySecret == null
                || razorpayKeySecret.isBlank()) {

            return error(
                    HttpStatus.INTERNAL_SERVER_ERROR,
                    "Razorpay Test API keys are not configured in Payment Service.");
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
                    amountPaise);

            orderRequest.put(
                    "currency",
                    "INR");

            orderRequest.put(
                    "receipt",
                    order.getId());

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
                        order.getId());

                payment.setCustomerEmail(
                        order.getCustomerEmail());

                payment.setAmountPaise(
                        amountPaise);

                payment.setCurrency(
                        "INR");

                payment.setCreatedAt(
                        now);
            }

            payment.setStatus(
                    "RAZORPAY_ORDER_CREATED");

            payment.setProviderPaymentId(
                    razorpayOrderId);

            payment.setUpdatedAt(
                    now);

            PaymentRecord saved =
                    repository.save(payment);

            Map<String, Object> result =
                    new LinkedHashMap<>();

            result.put(
                    "success",
                    true);

            result.put(
                    "testMode",
                    true);

            result.put(
                    "razorpayKeyId",
                    razorpayKeyId);

            result.put(
                    "razorpayOrderId",
                    razorpayOrderId);

            result.put(
                    "paymentRecordId",
                    saved.getId());

            result.put(
                    "orderId",
                    saved.getOrderId());

            result.put(
                    "amount",
                    amountPaise);

            result.put(
                    "amountRupees",
                    BigDecimal.valueOf(
                            amountPaise,
                            2));

            result.put(
                    "currency",
                    "INR");

            result.put(
                    "status",
                    saved.getStatus());

            result.put(
                    "message",
                    "Razorpay Test Order created successfully.");

            return ResponseEntity
                    .status(HttpStatus.CREATED)
                    .body(result);

        } catch (Exception exception) {

            exception.printStackTrace();

            return error(
                    HttpStatus.BAD_GATEWAY,
                    "Could not create Razorpay Test Order.");
        }
    }

    /*
     * ============================================================
     * REAL RAZORPAY - VERIFY PAYMENT
     * ============================================================
     *
     * Razorpay sends:
     *
     * razorpay_order_id
     * razorpay_payment_id
     * razorpay_signature
     *
     * The backend verifies the signature.
     *
     * Only after successful verification:
     *
     * Payment = PAID
     * Order   = CONFIRMED
     */

    @PostMapping("/razorpay/verify")
    public ResponseEntity<?> verifyRazorpayPayment(
            @Valid @RequestBody RazorpayVerifyRequest request,
            Authentication authentication,
            HttpServletRequest incomingRequest) {

        String authorization =
                incomingRequest.getHeader(HttpHeaders.AUTHORIZATION);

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
                    "Razorpay Test Secret is not configured.");
        }

        PaymentRecord payment =
                repository.findById(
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

        if (payment.getOrderId() == null
                || payment.getOrderId().isBlank()) {

            return error(
                    HttpStatus.CONFLICT,
                    "Payment is not linked to an order.");
        }

        if (!request.getRazorpayOrderId()
                .equals(payment.getProviderPaymentId())) {

            return error(
                    HttpStatus.CONFLICT,
                    "Razorpay Order ID does not match the payment record.");
        }

        /*
         * If this payment was already successfully verified,
         * return the existing successful result.
         */

        if ("PAID".equals(payment.getStatus())
                || "RAZORPAY_VERIFIED".equals(
                        payment.getStatus())) {

            Map<String, Object> alreadyPaid =
                    new LinkedHashMap<>();

            alreadyPaid.put(
                    "success",
                    true);

            alreadyPaid.put(
                    "alreadyVerified",
                    true);

            alreadyPaid.put(
                    "paymentRecordId",
                    payment.getId());

            alreadyPaid.put(
                    "orderId",
                    payment.getOrderId());

            alreadyPaid.put(
                    "razorpayOrderId",
                    request.getRazorpayOrderId());

            alreadyPaid.put(
                    "razorpayPaymentId",
                    request.getRazorpayPaymentId());

            alreadyPaid.put(
                    "paymentStatus",
                    "PAID");

            alreadyPaid.put(
                    "orderStatus",
                    "CONFIRMED");

            return ResponseEntity.ok(
                    alreadyPaid);
        }

        /*
         * Verify Razorpay cryptographic signature.
         */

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

                repository.save(payment);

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

        /*
         * Signature is valid.
         *
         * Save the real Razorpay payment ID.
         */

        payment.setStatus(
                "RAZORPAY_VERIFIED");

        payment.setProviderPaymentId(
                request.getRazorpayOrderId());

        payment.setUpdatedAt(
                Instant.now());

        PaymentRecord saved =
                repository.save(payment);

        /*
         * Tell Order Service that the real payment succeeded.
         */

        var confirmationUri =
                UriComponentsBuilder
                        .fromUriString(
                                orderServiceUrl)
                        .pathSegment(
                                "api",
                                "internal",
                                "orders",
                                payment.getOrderId(),
                                "real-payment-confirmation")
                        .build()
                        .encode()
                        .toUri();

        HttpHeaders headers =
                new HttpHeaders();

        headers.set(
                "X-Internal-Service-Key",
                internalServiceKey);

        headers.set(
                HttpHeaders.CONTENT_TYPE,
                "application/json");

        try {

            ResponseEntity<String> orderResponse =
                    restTemplate.exchange(
                            confirmationUri,
                            HttpMethod.POST,
                            new HttpEntity<Void>(
                                    headers),
                            String.class);

            if (!orderResponse.getStatusCode()
                    .is2xxSuccessful()) {

                return error(
                        HttpStatus.BAD_GATEWAY,
                        "Payment verified but Order Service did not confirm the order.");
            }

        } catch (HttpStatusCodeException exception) {

            exception.printStackTrace();

            return error(
                    HttpStatus.BAD_GATEWAY,
                    "Payment was verified but Order Service rejected order confirmation.");

        } catch (RestClientException exception) {

            exception.printStackTrace();

            return error(
                    HttpStatus.BAD_GATEWAY,
                    "Payment was verified but Order Service is unavailable.");
        }

        /*
         * Everything succeeded.
         */

        saved.setStatus(
                "PAID");

        saved.setUpdatedAt(
                Instant.now());

        saved =
                repository.save(saved);

        Map<String, Object> result =
                new LinkedHashMap<>();

        result.put(
                "success",
                true);

        result.put(
                "testMode",
                true);

        result.put(
                "paymentRecordId",
                saved.getId());

        result.put(
                "orderId",
                saved.getOrderId());

        result.put(
                "razorpayOrderId",
                request.getRazorpayOrderId());

        result.put(
                "razorpayPaymentId",
                request.getRazorpayPaymentId());

        result.put(
                "paymentStatus",
                "PAID");

        result.put(
                "orderStatus",
                "CONFIRMED");

        result.put(
                "amount",
                BigDecimal.valueOf(
                        saved.getAmountPaise(),
                        2));

        result.put(
                "currency",
                saved.getCurrency());

        result.put(
                "message",
                "Payment successful. Order confirmed.");

        return ResponseEntity.ok(result);
    }

    /*
     * ============================================================
     * GET ORDER FROM ORDER SERVICE
     * ============================================================
     */

    private OrderDetails getOrderDetails(
            String orderId,
            String authorization) {

        var orderUri =
                UriComponentsBuilder
                        .fromUriString(
                                orderServiceUrl)
                        .pathSegment(
                                "api",
                                "orders",
                                orderId)
                        .build()
                        .encode()
                        .toUri();

        HttpHeaders headers =
                new HttpHeaders();

        headers.set(
                HttpHeaders.AUTHORIZATION,
                authorization);

        try {

            ResponseEntity<OrderDetails> response =
                    restTemplate.exchange(
                            orderUri,
                            HttpMethod.GET,
                            new HttpEntity<Void>(
                                    headers),
                            OrderDetails.class);

            return response.getBody();

        } catch (HttpStatusCodeException exception) {

            HttpStatus status =
                    HttpStatus.valueOf(
                            exception.getStatusCode()
                                    .value());

            if (status == HttpStatus.NOT_FOUND) {

                throw new PaymentControllerException(
                        HttpStatus.NOT_FOUND,
                        "Order was not found.");
            }

            if (status == HttpStatus.FORBIDDEN
                    || status == HttpStatus.UNAUTHORIZED) {

                throw new PaymentControllerException(
                        status,
                        "You cannot access this order.");
            }

            throw new PaymentControllerException(
                    HttpStatus.BAD_GATEWAY,
                    "Could not verify the order.");

        } catch (RestClientException exception) {

            throw new PaymentControllerException(
                    HttpStatus.BAD_GATEWAY,
                    "Order Service is unavailable.");
        }
    }

    /*
     * ============================================================
     * MOCK RESPONSE
     * ============================================================
     */

    private Map<String, Object> paymentResponse(
            PaymentRecord payment,
            boolean created) {

        Map<String, Object> result =
                new LinkedHashMap<>();

        result.put(
                "simulated",
                true);

        result.put(
                "paymentMode",
                "MOCK");

        result.put(
                "paymentId",
                payment.getId());

        result.put(
                "orderId",
                payment.getOrderId());

        result.put(
                "amount",
                BigDecimal.valueOf(
                        payment.getAmountPaise(),
                        2));

        result.put(
                "currency",
                payment.getCurrency());

        result.put(
                "status",
                payment.getStatus());

        result.put(
                "created",
                created);

        result.put(
                "message",
                "Simulation only. No real payment was made.");

        return result;
    }

    /*
     * ============================================================
     * ERROR RESPONSE
     * ============================================================
     */

    private ResponseEntity<Map<String, String>> error(
            HttpStatus status,
            String message) {

        return ResponseEntity
                .status(status)
                .body(
                        Map.of(
                                "message",
                                message));
    }

    /*
     * ============================================================
     * MOCK PAYMENT REQUEST
     * ============================================================
     */

    public static class MockPaymentRequest {

        @NotBlank
        private String orderId;

        public MockPaymentRequest() {
        }

        public String getOrderId() {
            return orderId;
        }

        public void setOrderId(
                String orderId) {

            this.orderId = orderId;
        }
    }

    /*
     * ============================================================
     * REAL RAZORPAY VERIFY REQUEST
     * ============================================================
     */

    public static class RazorpayVerifyRequest {

        @NotBlank
        private String paymentRecordId;

        @NotBlank
        private String razorpayOrderId;

        @NotBlank
        private String razorpayPaymentId;

        @NotBlank
        private String razorpaySignature;

        public RazorpayVerifyRequest() {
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

    /*
     * ============================================================
     * ORDER DETAILS
     * ============================================================
     */

    public static class OrderDetails {

        private String id;

        private String customerEmail;

        private BigDecimal totalPrice;

        private String currency;

        public OrderDetails() {
        }

        public String getId() {
            return id;
        }

        public void setId(
                String id) {

            this.id = id;
        }

        public String getCustomerEmail() {
            return customerEmail;
        }

        public void setCustomerEmail(
                String customerEmail) {

            this.customerEmail =
                    customerEmail;
        }

        public BigDecimal getTotalPrice() {
            return totalPrice;
        }

        public void setTotalPrice(
                BigDecimal totalPrice) {

            this.totalPrice =
                    totalPrice;
        }

        public String getCurrency() {
            return currency;
        }

        public void setCurrency(
                String currency) {

            this.currency =
                    currency;
        }
    }

    /*
     * ============================================================
     * INTERNAL CONTROLLER EXCEPTION
     * ============================================================
     */

    private static class PaymentControllerException
            extends RuntimeException {

        private final HttpStatus status;

        public PaymentControllerException(
                HttpStatus status,
                String message) {

            super(message);

            this.status =
                    status;
        }

        public HttpStatus getStatus() {
            return status;
        }
    }
}