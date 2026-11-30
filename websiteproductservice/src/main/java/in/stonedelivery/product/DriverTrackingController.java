package in.stonedelivery.product;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/drivers")
public class DriverTrackingController {

    private final DriverRepository driverRepository;

    public DriverTrackingController(
            DriverRepository driverRepository) {

        this.driverRepository = driverRepository;
    }

    @GetMapping("/{driverId}/tracking")
    public ResponseEntity<Driver> getDriverTracking(
            @PathVariable String driverId) {

        Driver driver =
                driverRepository.findById(driverId)
                        .orElse(null);

        if (driver == null) {
            return new ResponseEntity<>(
                    HttpStatus.NOT_FOUND);
        }

        return new ResponseEntity<>(
                driver,
                HttpStatus.OK);
    }
}