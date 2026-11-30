package in.stonedelivery.product;

import java.time.Instant;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/drivers/documents")
public class DriverDocumentController {

    private final DriverRepository driverRepository;

    public DriverDocumentController(
            DriverRepository driverRepository) {
        this.driverRepository = driverRepository;
    }

    @PutMapping("/{driverId}/submit")
    public ResponseEntity<?> submitDocuments(
            @PathVariable String driverId) {

        Driver driver =
                driverRepository.findById(driverId).orElse(null);

        if (driver == null) {
            return ResponseEntity
                    .notFound()
                    .build();
        }

        driver.setDocumentsSubmitted(true);
        driver.setVerificationStatus("UNDER_REVIEW");
        driver.setUpdatedAt(Instant.now());

        return ResponseEntity.ok(
                driverRepository.save(driver));
    }
}