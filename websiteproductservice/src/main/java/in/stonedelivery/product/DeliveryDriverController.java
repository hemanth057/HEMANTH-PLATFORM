package in.stonedelivery.product;

import java.time.Instant;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/delivery/bookings")
public class DeliveryDriverController {

    private final DeliveryBookingRepository deliveryBookingRepository;
    private final DriverRepository driverRepository;

    public DeliveryDriverController(
            DeliveryBookingRepository deliveryBookingRepository,
            DriverRepository driverRepository) {

        this.deliveryBookingRepository =
                deliveryBookingRepository;

        this.driverRepository =
                driverRepository;
    }

    @PutMapping("/{bookingId}/assign-driver/{driverId}")
    public ResponseEntity<DeliveryBooking> assignDriver(
            @PathVariable String bookingId,
            @PathVariable String driverId) {

        DeliveryBooking booking =
                deliveryBookingRepository
                        .findById(bookingId)
                        .orElse(null);

        if (booking == null) {
            return new ResponseEntity<>(
                    HttpStatus.NOT_FOUND);
        }

        Driver driver =
                driverRepository
                        .findById(driverId)
                        .orElse(null);

        if (driver == null) {
            return new ResponseEntity<>(
                    HttpStatus.NOT_FOUND);
        }

        if (!driver.isAvailable()) {
            return new ResponseEntity<>(
                    HttpStatus.CONFLICT);
        }

        booking.setStatus("DRIVER_ASSIGNED");
        booking.setUpdatedAt(Instant.now());

        driver.setAvailable(false);
        driver.setUpdatedAt(Instant.now());

        deliveryBookingRepository.save(booking);
        driverRepository.save(driver);

        return new ResponseEntity<>(
                booking,
                HttpStatus.OK);
    }
}