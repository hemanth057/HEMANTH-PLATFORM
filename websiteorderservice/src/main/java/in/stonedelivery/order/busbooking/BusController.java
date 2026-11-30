
package in.stonedelivery.order.busbooking;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/bus/operators")
public class BusController {

    private final BusRepository busRepository;
    private final BusOperatorRepository operatorRepository;

    public BusController(
            BusRepository busRepository,
            BusOperatorRepository operatorRepository) {

        this.busRepository = busRepository;
        this.operatorRepository = operatorRepository;
    }

    // ADD BUS FOR APPROVED OPERATOR
    @PostMapping("/my-buses")
    public ResponseEntity<?> addBus(
            @RequestBody Bus bus,
            Authentication authentication) {

        if (authentication == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body("Please login first.");
        }

        String email = authentication.getName();

        BusOperator operator =
                operatorRepository.findByEmail(email);

        if (operator == null) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body("Please register as a bus operator first.");
        }

        if (!"APPROVED".equalsIgnoreCase(operator.getApprovalStatus())
                || !operator.isActive()) {

            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body("Your bus operator account is not approved yet.");
        }

        if (bus.getBusName() == null
                || bus.getBusName().trim().isEmpty()
                || bus.getBusNumber() == null
                || bus.getBusNumber().trim().isEmpty()
                || bus.getFromCity() == null
                || bus.getFromCity().trim().isEmpty()
                || bus.getToCity() == null
                || bus.getToCity().trim().isEmpty()
                || bus.getFare() <= 0
                || bus.getTotalSeats() <= 0) {

            return ResponseEntity.badRequest()
                    .body("Please provide valid bus details.");
        }

        // Assign bus to the logged-in operator
        bus.setId(null);
        bus.setOperatorId(operator.getId());
        bus.setActive(true);

        Bus savedBus = busRepository.save(bus);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(savedBus);
    }

    // VIEW LOGGED-IN OPERATOR'S BUSES
    @GetMapping("/my-buses")
    public ResponseEntity<?> getMyBuses(
            Authentication authentication) {

        if (authentication == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body("Please login first.");
        }

        BusOperator operator =
                operatorRepository.findByEmail(authentication.getName());

        if (operator == null) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body("Bus operator account not found.");
        }

        return ResponseEntity.ok(
                busRepository.findByOperatorId(operator.getId()));
    }
}
