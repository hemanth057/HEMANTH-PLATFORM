package in.stonedelivery.product;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/drivers/verification")
public class DriverVerificationStatusController {

    private final DriverRepository driverRepository;

    public DriverVerificationStatusController(
            DriverRepository driverRepository) {
        this.driverRepository = driverRepository;
    }

    @GetMapping("/{driverId}")
    public ResponseEntity<?> getVerificationStatus(
            @PathVariable String driverId) {

        Driver driver =
                driverRepository.findById(driverId).orElse(null);

        if (driver == null) {
            return ResponseEntity
                    .notFound()
                    .build();
        }

        return ResponseEntity.ok(driver);
    }
}