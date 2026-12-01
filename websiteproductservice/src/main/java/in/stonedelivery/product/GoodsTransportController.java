package in.stonedelivery.product;

import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/goods-transport")
public class GoodsTransportController {

    private final GoodsTransportBookingRepository repository;
    private final GoogleMapsService googleMapsService;
    private final GoodsTransportKafkaPublisher kafkaPublisher;

    public GoodsTransportController(
            GoodsTransportBookingRepository repository,
            GoogleMapsService googleMapsService,
            GoodsTransportKafkaPublisher kafkaPublisher) {

        this.repository = repository;
        this.googleMapsService = googleMapsService;
        this.kafkaPublisher = kafkaPublisher;
    }

    @PostMapping("/quote")
    public ResponseEntity<Map<String, Object>> getQuote(
            @RequestBody TransportQuoteRequest request) {

        if (request.getDistanceKm() <= 0) {
            return new ResponseEntity<>(
                    Map.of(
                            "error",
                            "Distance must be greater than zero"),
                    HttpStatus.BAD_REQUEST);
        }

        long totalFarePaise =
                calculateFare(
                        request.getDistanceKm(),
                        request.getWeightKg(),
                        request.getVehicleType());

        Map<String, Object> response =
                new LinkedHashMap<>();

        response.put("vehicleType", request.getVehicleType());
        response.put("distanceKm", request.getDistanceKm());
        response.put(
                "estimatedTravelMinutes",
                request.getEstimatedTravelMinutes());
        response.put("estimatedFarePaise", totalFarePaise);
        response.put(
                "estimatedFareRupees",
                totalFarePaise / 100.0);

        return new ResponseEntity<>(
                response,
                HttpStatus.OK);
    }

    @PostMapping("/quote/map")
    public ResponseEntity<?> getGoogleMapsQuote(
            @RequestBody MapQuoteRequest request) {

        if (isBlank(request.getPickupLocation())
                || isBlank(request.getDropLocation())
                || isBlank(request.getVehicleType())) {

            return new ResponseEntity<>(
                    "Pickup, destination and vehicle type are required",
                    HttpStatus.BAD_REQUEST);
        }

        if (request.getWeightKg() < 0) {
            return new ResponseEntity<>(
                    "Weight cannot be negative",
                    HttpStatus.BAD_REQUEST);
        }

        try {

            Map<String, Object> mapResult =
                    googleMapsService.getDistanceAndDuration(
                            request.getPickupLocation(),
                            request.getDropLocation());

            double distanceKm =
                    ((Number) mapResult.get("distanceKm"))
                            .doubleValue();

            int estimatedTravelMinutes =
                    ((Number) mapResult.get(
                            "estimatedTravelMinutes"))
                            .intValue();

            long totalFarePaise =
                    calculateFare(
                            distanceKm,
                            request.getWeightKg(),
                            request.getVehicleType());

            Map<String, Object> response =
                    new LinkedHashMap<>();

            response.put(
                    "pickupLocation",
                    request.getPickupLocation());

            response.put(
                    "dropLocation",
                    request.getDropLocation());

            response.put(
                    "vehicleType",
                    request.getVehicleType());

            response.put(
                    "weightKg",
                    request.getWeightKg());

            response.put(
                    "distanceKm",
                    distanceKm);

            response.put(
                    "estimatedTravelMinutes",
                    estimatedTravelMinutes);

            response.put(
                    "estimatedFarePaise",
                    totalFarePaise);

            response.put(
                    "estimatedFareRupees",
                    totalFarePaise / 100.0);

            return new ResponseEntity<>(
                    response,
                    HttpStatus.OK);

        } catch (Exception e) {

            return new ResponseEntity<>(
                    Map.of(
                            "error",
                            "Unable to calculate route",
                            "message",
                            e.getMessage()),
                    HttpStatus.BAD_GATEWAY);
        }
    }

    @PostMapping("/bookings")
    public ResponseEntity<?> createBooking(
            @RequestBody GoodsTransportBooking booking,
            Authentication authentication) {

        if (!isAuthenticatedCustomer(authentication)) {
            return new ResponseEntity<>(
                    Map.of("message", "Please log in before booking goods transport."),
                    HttpStatus.UNAUTHORIZED);
        }

        if (booking == null
                || isBlank(booking.getPickupLocation())
                || isBlank(booking.getDropLocation())
                || isBlank(booking.getGoodsType())
                || isBlank(booking.getVehicleType())) {

            return new ResponseEntity<>(
                    "Required booking information is missing",
                    HttpStatus.BAD_REQUEST);
        }

        if (booking.getDistanceKm() <= 0) {
            return new ResponseEntity<>(
                    "Distance must be greater than zero",
                    HttpStatus.BAD_REQUEST);
        }

        if (booking.getWeightKg() < 0) {
            return new ResponseEntity<>(
                    "Weight cannot be negative",
                    HttpStatus.BAD_REQUEST);
        }

        booking.setCustomerId(authentication.getName().trim().toLowerCase());

        long totalFarePaise =
                calculateFare(
                        booking.getDistanceKm(),
                        booking.getWeightKg(),
                        booking.getVehicleType());

        booking.setEstimatedFarePaise(
                totalFarePaise);

        booking.setStatus("PENDING");

        if (booking.getPaymentStatus() == null
                || booking.getPaymentStatus().isBlank()) {

            booking.setPaymentStatus("UNPAID");
        }

        booking.setCreatedAt(Instant.now());
        booking.setUpdatedAt(Instant.now());

        GoodsTransportBooking saved =
                repository.save(booking);

        // Publish booking event to Kafka
        kafkaPublisher.publish(
                "GOODS_TRANSPORT_BOOKED",
                saved.getId(),
                saved.getCustomerId(),
                saved.getStatus());

        return new ResponseEntity<>(
                saved,
                HttpStatus.CREATED);
    }

    @GetMapping("/bookings/{bookingId}")
    public ResponseEntity<GoodsTransportBooking>
            getBooking(
                    @PathVariable String bookingId) {

        return repository.findById(bookingId)
                .map(booking ->
                        new ResponseEntity<>(
                                booking,
                                HttpStatus.OK))
                .orElseGet(() ->
                        new ResponseEntity<>(
                                HttpStatus.NOT_FOUND));
    }

    @GetMapping("/bookings/my")
    public ResponseEntity<?> getMyBookings(Authentication authentication) {
        if (!isAuthenticatedCustomer(authentication)) {
            return new ResponseEntity<>(
                    Map.of("message", "Please log in to view your goods transport bookings."),
                    HttpStatus.UNAUTHORIZED);
        }
        return ResponseEntity.ok(
                repository.findByCustomerIdOrderByCreatedAtDesc(
                        authentication.getName().trim().toLowerCase()));
    }

    private boolean isAuthenticatedCustomer(Authentication authentication) {
        return authentication != null && authentication.isAuthenticated()
                && authentication.getName() != null
                && !authentication.getName().trim().isEmpty();
    }

    @GetMapping("/bookings/status/{status}")
    public ResponseEntity<List<GoodsTransportBooking>>
            getBookingsByStatus(
                    @PathVariable String status) {

        return new ResponseEntity<>(
                repository
                        .findByStatusOrderByCreatedAtAsc(
                                status.toUpperCase()),
                HttpStatus.OK);
    }

    @PutMapping("/bookings/{bookingId}/status")
    public ResponseEntity<?> updateStatus(
            @PathVariable String bookingId,
            @RequestParam String status) {

        GoodsTransportBooking booking =
                repository.findById(bookingId)
                        .orElse(null);

        if (booking == null) {
            return new ResponseEntity<>(
                    HttpStatus.NOT_FOUND);
        }

        String newStatus =
                status.toUpperCase();

        booking.setStatus(newStatus);
        booking.setUpdatedAt(Instant.now());

        GoodsTransportBooking saved =
                repository.save(booking);

        // Publish status change event to Kafka
        kafkaPublisher.publish(
                "GOODS_TRANSPORT_STATUS_CHANGED",
                saved.getId(),
                saved.getCustomerId(),
                saved.getStatus());

        return new ResponseEntity<>(
                saved,
                HttpStatus.OK);
    }

    private long calculateFare(
            double distanceKm,
            double weightKg,
            String vehicleType) {

        long baseFarePaise = 10000;

        long perKmPaise =
                getVehicleRate(vehicleType);

        long distanceFarePaise =
                Math.round(
                        distanceKm * perKmPaise);

        long weightChargePaise =
                Math.round(
                        Math.max(
                                0,
                                weightKg - 500)
                        * 200);

        return baseFarePaise
                + distanceFarePaise
                + weightChargePaise;
    }

    private long getVehicleRate(
            String vehicleType) {

        if (vehicleType == null) {
            return 2500;
        }

        switch (vehicleType
                .trim()
                .toUpperCase()) {

            case "TRACTOR_TROLLEY":
                return 2200;

            case "MINI_LORRY":
                return 2800;

            case "6_WHEEL":
                return 3500;

            case "10_WHEEL":
                return 4500;

            case "12_WHEEL":
                return 5200;

            case "14_WHEEL":
                return 6000;

            case "16_WHEEL":
                return 7000;

            default:
                return 2500;
        }
    }

    private boolean isBlank(String value) {

        return value == null
                || value.trim().isEmpty();
    }

    public static class TransportQuoteRequest {

        private double distanceKm;
        private double weightKg;
        private String vehicleType;
        private int estimatedTravelMinutes;

        public TransportQuoteRequest() {
        }

        public double getDistanceKm() {
            return distanceKm;
        }

        public void setDistanceKm(
                double distanceKm) {
            this.distanceKm = distanceKm;
        }

        public double getWeightKg() {
            return weightKg;
        }

        public void setWeightKg(
                double weightKg) {
            this.weightKg = weightKg;
        }

        public String getVehicleType() {
            return vehicleType;
        }

        public void setVehicleType(
                String vehicleType) {
            this.vehicleType = vehicleType;
        }

        public int getEstimatedTravelMinutes() {
            return estimatedTravelMinutes;
        }

        public void setEstimatedTravelMinutes(
                int estimatedTravelMinutes) {
            this.estimatedTravelMinutes =
                    estimatedTravelMinutes;
        }
    }

    public static class MapQuoteRequest {

        private String pickupLocation;
        private String dropLocation;
        private double weightKg;
        private String vehicleType;

        public MapQuoteRequest() {
        }

        public String getPickupLocation() {
            return pickupLocation;
        }

        public void setPickupLocation(
                String pickupLocation) {
            this.pickupLocation =
                    pickupLocation;
        }

        public String getDropLocation() {
            return dropLocation;
        }

        public void setDropLocation(
                String dropLocation) {
            this.dropLocation =
                    dropLocation;
        }

        public double getWeightKg() {
            return weightKg;
        }

        public void setWeightKg(
                double weightKg) {
            this.weightKg = weightKg;
        }

        public String getVehicleType() {
            return vehicleType;
        }

        public void setVehicleType(
                String vehicleType) {
            this.vehicleType = vehicleType;
        }
    }
}