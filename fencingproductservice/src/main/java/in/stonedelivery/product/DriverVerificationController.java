package in.stonedelivery.product;

import java.time.Instant;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/drivers/verification")
public class DriverVerificationController {

    private final DriverRepository driverRepository;

    public DriverVerificationController(
            DriverRepository driverRepository) {
        this.driverRepository = driverRepository;
    }

    @PutMapping("/{driverId}/approve")
    public ResponseEntity<?> approveDriver(
            @PathVariable String driverId) {

        Driver driver =
                driverRepository.findById(driverId).orElse(null);

        if (driver == null) {
            return ResponseEntity
                    .notFound()
                    .build();
        }

        driver.setLicenseVerified(true);
        driver.setDocumentsSubmitted(true);
        driver.setVerificationStatus("APPROVED");
        driver.setAvailable(true);
        driver.setUpdatedAt(Instant.now());

        return ResponseEntity.ok(
                driverRepository.save(driver));
    }

    @PutMapping("/{driverId}/reject")
    public ResponseEntity<?> rejectDriver(
            @PathVariable String driverId) {

        Driver driver =
                driverRepository.findById(driverId).orElse(null);

        if (driver == null) {
            return ResponseEntity
                    .notFound()
                    .build();
        }

        driver.setLicenseVerified(false);
        driver.setDocumentsSubmitted(false);
        driver.setVerificationStatus("REJECTED");
        driver.setAvailable(false);
        driver.setUpdatedAt(Instant.now());

        return ResponseEntity.ok(
                driverRepository.save(driver));
    }
}