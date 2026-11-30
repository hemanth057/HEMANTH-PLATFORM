package in.stonedelivery.product;

import java.time.Instant;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/drivers/registration")
public class DriverRegistrationController {

    private final DriverRepository driverRepository;

    public DriverRegistrationController(
            DriverRepository driverRepository) {
        this.driverRepository = driverRepository;
    }

    @PostMapping
    public ResponseEntity<?> registerDriver(
            @RequestBody Driver driver) {

        if (driver.getName() == null
                || driver.getName().isBlank()) {
            return ResponseEntity
                    .badRequest()
                    .body("Driver name is required.");
        }

        if (driver.getPhone() == null
                || driver.getPhone().isBlank()) {
            return ResponseEntity
                    .badRequest()
                    .body("Phone number is required.");
        }

        if (driver.getVehicleNumber() == null
                || driver.getVehicleNumber().isBlank()) {
            return ResponseEntity
                    .badRequest()
                    .body("Vehicle number is required.");
        }

        if (driver.getVehicleType() == null
                || driver.getVehicleType().isBlank()) {
            return ResponseEntity
                    .badRequest()
                    .body("Vehicle type is required.");
        }

        if (driver.getCity() == null
                || driver.getCity().isBlank()) {
            return ResponseEntity
                    .badRequest()
                    .body("City is required.");
        }

        if (driver.getLicenseNumber() == null
                || driver.getLicenseNumber().isBlank()) {
            return ResponseEntity
                    .badRequest()
                    .body("License number is required.");
        }

        driver.setAvailable(false);
        driver.setLicenseVerified(false);
        driver.setDocumentsSubmitted(false);
        driver.setVerificationStatus("PENDING");

        Instant now = Instant.now();
        driver.setCreatedAt(now);
        driver.setUpdatedAt(now);

        Driver savedDriver =
                driverRepository.save(driver);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(savedDriver);
    }
}