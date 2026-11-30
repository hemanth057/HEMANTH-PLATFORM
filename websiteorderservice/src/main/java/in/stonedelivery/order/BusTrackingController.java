package in.stonedelivery.order;

import java.time.Duration;
import java.time.Instant;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/tracking")
@CrossOrigin(origins = {
        "http://localhost:8081",
        "http://localhost:8085"
})
public class BusTrackingController {

    private final BusLiveLocationRepository repository;

    @Value("${app.tracking.driver-token:}")
    private String driverToken;

    public BusTrackingController(
            BusLiveLocationRepository repository) {
        this.repository = repository;
    }

    /*
     * DRIVER GPS UPDATE
     *
     * POST /api/tracking/driver/{tripId}/location
     */

    @PostMapping("/driver/{tripId}/location")
    public BusTrackingResponse updateLocation(
            @PathVariable String tripId,
            @RequestHeader(
                    value = "X-Driver-Token",
                    required = false
            ) String suppliedToken,
            @Valid @RequestBody DriverLocationRequest request) {

        if (driverToken == null ||
                driverToken.isBlank() ||
                !driverToken.equals(suppliedToken)) {

            throw new org.springframework.web.server
                    .ResponseStatusException(
                            HttpStatus.UNAUTHORIZED,
                            "Invalid driver credentials"
                    );
        }

        if (tripId == null ||
                !tripId.matches("[A-Za-z0-9_-]{1,100}")) {

            throw new org.springframework.web.server
                    .ResponseStatusException(
                            HttpStatus.BAD_REQUEST,
                            "Invalid trip ID"
                    );
        }

        if (request.getLatitude() == null ||
                request.getLongitude() == null) {

            throw new org.springframework.web.server
                    .ResponseStatusException(
                            HttpStatus.BAD_REQUEST,
                            "GPS coordinates are required"
                    );
        }

        if (request.getRecordedAt().isAfter(
                Instant.now().plusSeconds(30))) {

            throw new org.springframework.web.server
                    .ResponseStatusException(
                            HttpStatus.BAD_REQUEST,
                            "Invalid future GPS timestamp"
                    );
        }

        if (request.getRecordedAt().isBefore(
                Instant.now().minus(Duration.ofMinutes(5)))) {

            throw new org.springframework.web.server
                    .ResponseStatusException(
                            HttpStatus.BAD_REQUEST,
                            "GPS update is too old"
                    );
        }

        BusLiveLocation location =
                repository.findByTripId(tripId)
                        .orElseGet(BusLiveLocation::new);

        if (location.getTrackingCode() == null) {
            location.setTrackingCode(
                    UUID.randomUUID().toString()
                            .replace("-", "")
            );
        }

        location.setTripId(tripId);
        location.setLatitude(request.getLatitude());
        location.setLongitude(request.getLongitude());

        location.setAccuracy(
                request.getAccuracy() == null
                        ? 0
                        : request.getAccuracy()
        );

        location.setSpeed(
                request.getSpeed() == null
                        ? 0
                        : request.getSpeed()
        );

        location.setHeading(
                request.getHeading() == null
                        ? 0
                        : request.getHeading()
        );

        location.setRecordedAt(request.getRecordedAt());
        location.setReceivedAt(Instant.now());
        location.setActive(true);

        repository.save(location);

        return createResponse(location);
    }

    /*
     * CUSTOMER LIVE LOCATION
     *
     * GET /api/tracking/public/{trackingCode}
     */

    @GetMapping("/public/{trackingCode}")
    public BusTrackingResponse getLocation(
            @PathVariable String trackingCode) {

        BusLiveLocation location =
                repository.findByTrackingCode(trackingCode)
                        .orElseThrow(() ->
                                new org.springframework.web.server
                                        .ResponseStatusException(
                                                HttpStatus.NOT_FOUND,
                                                "Tracking information not found"
                                        )
                        );

        return createResponse(location);
    }

    /*
     * DRIVER STOPS SHARING GPS
     */

    @PostMapping("/driver/{tripId}/stop")
    public String stopTracking(
            @PathVariable String tripId,
            @RequestHeader(
                    value = "X-Driver-Token",
                    required = false
            ) String suppliedToken) {

        if (driverToken == null ||
                driverToken.isBlank() ||
                !driverToken.equals(suppliedToken)) {

            throw new org.springframework.web.server
                    .ResponseStatusException(
                            HttpStatus.UNAUTHORIZED,
                            "Invalid driver credentials"
                    );
        }

        BusLiveLocation location =
                repository.findByTripId(tripId)
                        .orElseThrow(() ->
                                new org.springframework.web.server
                                        .ResponseStatusException(
                                                HttpStatus.NOT_FOUND,
                                                "Trip not found"
                                        )
                        );

        location.setActive(false);
        location.setReceivedAt(Instant.now());

        repository.save(location);

        return "GPS tracking stopped";
    }

    private BusTrackingResponse createResponse(
            BusLiveLocation location) {

        boolean fresh =
                Duration.between(
                        location.getReceivedAt(),
                        Instant.now()
                ).getSeconds() <= 60;

        boolean active =
                location.isActive() && fresh;

        return new BusTrackingResponse(
                location.getTripId(),
                location.getLatitude(),
                location.getLongitude(),
                location.getAccuracy(),
                location.getSpeed(),
                location.getHeading(),
                location.getRecordedAt(),
                location.getReceivedAt(),
                active,
                fresh,
                active
                        ? "LIVE LOCATION"
                        : "LOCATION NOT CURRENTLY LIVE"
        );
    }
}