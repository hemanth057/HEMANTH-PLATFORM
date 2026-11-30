package in.stonedelivery.product;

import java.time.Instant;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/goods-transport/driver")
public class GoodsTransportDriverController {

    private final GoodsTransportBookingRepository bookingRepository;
    private final DriverRepository driverRepository;
    private final GoodsTransportKafkaPublisher kafkaPublisher;

    public GoodsTransportDriverController(
            GoodsTransportBookingRepository bookingRepository,
            DriverRepository driverRepository,
            GoodsTransportKafkaPublisher kafkaPublisher) {

        this.bookingRepository = bookingRepository;
        this.driverRepository = driverRepository;
        this.kafkaPublisher = kafkaPublisher;
    }

    @GetMapping("/jobs")
    public ResponseEntity<List<GoodsTransportBooking>>
            getAvailableJobs() {

        return new ResponseEntity<>(
                bookingRepository
                        .findByStatusOrderByCreatedAtAsc("PENDING"),
                HttpStatus.OK);
    }

    @GetMapping("/jobs/{driverId}")
    public ResponseEntity<List<GoodsTransportBooking>>
            getDriverJobs(
                    @PathVariable String driverId) {

        return new ResponseEntity<>(
                bookingRepository
                        .findByDriverIdOrderByCreatedAtDesc(
                                driverId),
                HttpStatus.OK);
    }

    @PutMapping("/jobs/{bookingId}/accept/{driverId}")
    public ResponseEntity<?> acceptJob(
            @PathVariable String bookingId,
            @PathVariable String driverId) {

        GoodsTransportBooking booking =
                bookingRepository.findById(bookingId)
                        .orElse(null);

        if (booking == null) {
            return new ResponseEntity<>(
                    "Booking not found",
                    HttpStatus.NOT_FOUND);
        }

        Driver driver =
                driverRepository.findById(driverId)
                        .orElse(null);

        if (driver == null) {
            return new ResponseEntity<>(
                    "Driver not found",
                    HttpStatus.NOT_FOUND);
        }

        if (!driver.isAvailable()) {
            return new ResponseEntity<>(
                    "Driver is not available",
                    HttpStatus.CONFLICT);
        }

        if (!"PENDING".equalsIgnoreCase(
                booking.getStatus())) {

            return new ResponseEntity<>(
                    "Booking is not available",
                    HttpStatus.CONFLICT);
        }

        booking.setDriverId(
                driver.getId());

        booking.setDriverName(
                driver.getName());

        booking.setVehicleNumber(
                driver.getVehicleNumber());

        booking.setStatus(
                "DRIVER_ASSIGNED");

        booking.setUpdatedAt(
                Instant.now());

        driver.setAvailable(false);

        driver.setUpdatedAt(
                Instant.now());

        GoodsTransportBooking savedBooking =
                bookingRepository.save(booking);

        driverRepository.save(driver);

        // Notify customer that a driver has been assigned
        kafkaPublisher.publish(
                "DRIVER_ASSIGNED",
                savedBooking.getId(),
                savedBooking.getCustomerId(),
                savedBooking.getStatus());

        return new ResponseEntity<>(
                savedBooking,
                HttpStatus.OK);
    }

    @PutMapping("/jobs/{bookingId}/pickup")
    public ResponseEntity<?> pickupGoods(
            @PathVariable String bookingId) {

        return updateBookingStatus(
                bookingId,
                "PICKUP");
    }

    @PutMapping("/jobs/{bookingId}/start")
    public ResponseEntity<?> startTrip(
            @PathVariable String bookingId) {

        return updateBookingStatus(
                bookingId,
                "IN_TRANSIT");
    }

    @PutMapping("/jobs/{bookingId}/deliver")
    public ResponseEntity<?> deliverGoods(
            @PathVariable String bookingId) {

        GoodsTransportBooking booking =
                bookingRepository.findById(bookingId)
                        .orElse(null);

        if (booking == null) {
            return new ResponseEntity<>(
                    "Booking not found",
                    HttpStatus.NOT_FOUND);
        }

        booking.setStatus("DELIVERED");

        booking.setUpdatedAt(
                Instant.now());

        GoodsTransportBooking savedBooking =
                bookingRepository.save(booking);

        if (booking.getDriverId() != null) {

            Driver driver =
                    driverRepository.findById(
                            booking.getDriverId())
                            .orElse(null);

            if (driver != null) {

                driver.setAvailable(true);

                driver.setUpdatedAt(
                        Instant.now());

                driverRepository.save(driver);
            }
        }

        // Notify customer that goods were delivered
        kafkaPublisher.publish(
                "GOODS_TRANSPORT_DELIVERED",
                savedBooking.getId(),
                savedBooking.getCustomerId(),
                savedBooking.getStatus());

        return new ResponseEntity<>(
                savedBooking,
                HttpStatus.OK);
    }

    private ResponseEntity<?> updateBookingStatus(
            String bookingId,
            String status) {

        GoodsTransportBooking booking =
                bookingRepository.findById(bookingId)
                        .orElse(null);

        if (booking == null) {
            return new ResponseEntity<>(
                    "Booking not found",
                    HttpStatus.NOT_FOUND);
        }

        booking.setStatus(status);

        booking.setUpdatedAt(
                Instant.now());

        GoodsTransportBooking savedBooking =
                bookingRepository.save(booking);

        // Notify customer about transport status change
        kafkaPublisher.publish(
                "GOODS_TRANSPORT_STATUS_CHANGED",
                savedBooking.getId(),
                savedBooking.getCustomerId(),
                savedBooking.getStatus());

        return new ResponseEntity<>(
                savedBooking,
                HttpStatus.OK);
    }
}