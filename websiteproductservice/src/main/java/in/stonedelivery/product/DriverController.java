package in.stonedelivery.product;

import java.time.Instant;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/drivers")
public class DriverController {

    private final DriverRepository driverRepository;

    public DriverController(
            DriverRepository driverRepository) {
        this.driverRepository = driverRepository;
    }

    @GetMapping
    public List<Driver> getAllDrivers() {
        return driverRepository.findAll();
    }

    @GetMapping("/{driverId}")
    public ResponseEntity<Driver> getDriver(
            @PathVariable String driverId) {

        return driverRepository.findById(driverId)
                .map(driver ->
                        new ResponseEntity<>(
                                driver,
                                HttpStatus.OK))
                .orElseGet(() ->
                        new ResponseEntity<>(
                                HttpStatus.NOT_FOUND));
    }

    @GetMapping("/available")
    public List<Driver> getAvailableDrivers() {
        return driverRepository
                .findByAvailableTrue();
    }

    @GetMapping("/city/{city}")
    public List<Driver> getAvailableDriversByCity(
            @PathVariable String city) {

        return driverRepository
                .findByCityAndAvailableTrue(city);
    }

    @PostMapping
    public ResponseEntity<Driver> createDriver(
            @RequestBody Driver driver) {

        driver.setId(null);
        driver.setAvailable(true);
        driver.setCreatedAt(Instant.now());
        driver.setUpdatedAt(Instant.now());

        Driver saved =
                driverRepository.save(driver);

        return new ResponseEntity<>(
                saved,
                HttpStatus.CREATED);
    }

    @PutMapping("/{driverId}")
    public ResponseEntity<Driver> updateDriver(
            @PathVariable String driverId,
            @RequestBody Driver driver) {

        Driver existing =
                driverRepository.findById(driverId)
                        .orElse(null);

        if (existing == null) {
            return new ResponseEntity<>(
                    HttpStatus.NOT_FOUND);
        }

        driver.setId(driverId);
        driver.setCreatedAt(
                existing.getCreatedAt());
        driver.setUpdatedAt(Instant.now());

        Driver updated =
                driverRepository.save(driver);

        return new ResponseEntity<>(
                updated,
                HttpStatus.OK);
    }

    @PutMapping("/{driverId}/availability")
    public ResponseEntity<Driver> updateAvailability(
            @PathVariable String driverId,
            @RequestParam boolean available) {

        Driver driver =
                driverRepository.findById(driverId)
                        .orElse(null);

        if (driver == null) {
            return new ResponseEntity<>(
                    HttpStatus.NOT_FOUND);
        }

        driver.setAvailable(available);
        driver.setUpdatedAt(Instant.now());

        Driver updated =
                driverRepository.save(driver);

        return new ResponseEntity<>(
                updated,
                HttpStatus.OK);
    }

    @DeleteMapping("/{driverId}")
    public ResponseEntity<Void> deleteDriver(
            @PathVariable String driverId) {

        if (!driverRepository.existsById(driverId)) {
            return new ResponseEntity<>(
                    HttpStatus.NOT_FOUND);
        }

        driverRepository.deleteById(driverId);

        return new ResponseEntity<>(
                HttpStatus.NO_CONTENT);
    }
}