
package in.stonedelivery.order.busbooking;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/bus")
public class BusSeatLayoutController {

    private final BusSeatLayoutService layoutService;

    public BusSeatLayoutController(
            BusSeatLayoutService layoutService) {
        this.layoutService = layoutService;
    }

    @GetMapping("/trips/{tripId}/seats")
    public ResponseEntity<?> getSeats(
            @PathVariable String tripId,
            @RequestParam String layout) {

        try {
            return ResponseEntity.ok(
                    layoutService.getLayout(tripId, layout)
            );

        } catch (IllegalArgumentException exception) {
            return ResponseEntity.badRequest()
                    .body(exception.getMessage());

        } catch (Exception exception) {
            return ResponseEntity.internalServerError()
                    .body("Unable to retrieve seat availability.");
        }
    }
}
