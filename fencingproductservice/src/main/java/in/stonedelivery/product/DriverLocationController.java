package in.stonedelivery.product;

import java.time.Instant;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/drivers")
public class DriverLocationController {

    private final DriverRepository driverRepository;

    public DriverLocationController(
            DriverRepository driverRepository) {

        this.driverRepository = driverRepository;
    }

    @PutMapping("/{driverId}/location")
    public ResponseEntity<Driver> updateLocation(
            @PathVariable String driverId,
            @RequestBody DriverLocationRequest request) {

        Driver driver =
                driverRepository.findById(driverId)
                        .orElse(null);

        if (driver == null) {
            return new ResponseEntity<>(
                    HttpStatus.NOT_FOUND);
        }

        driver.setLatitude(request.getLatitude());
        driver.setLongitude(request.getLongitude());
        driver.setUpdatedAt(Instant.now());

        Driver savedDriver =
                driverRepository.save(driver);

        return new ResponseEntity<>(
                savedDriver,
                HttpStatus.OK);
    }

    public static class DriverLocationRequest {

        private double latitude;
        private double longitude;

        public DriverLocationRequest() {
        }

        public double getLatitude() {
            return latitude;
        }

        public void setLatitude(double latitude) {
            this.latitude = latitude;
        }

        public double getLongitude() {
            return longitude;
        }

        public void setLongitude(double longitude) {
            this.longitude = longitude;
        }
    }
}