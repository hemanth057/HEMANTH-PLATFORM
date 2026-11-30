package in.stonedelivery.product;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/goods-transport/return-loads")
public class ReturnLoadController {

    private final GoodsTransportBookingRepository bookingRepository;

    public ReturnLoadController(
            GoodsTransportBookingRepository bookingRepository) {
        this.bookingRepository = bookingRepository;
    }

    @GetMapping("/search")
    public ResponseEntity<?> searchReturnLoads(
            @RequestParam String destination) {

        if (destination == null
                || destination.isBlank()) {

            return ResponseEntity
                    .badRequest()
                    .body("Destination is required.");
        }

        String searchLocation =
                destination.trim().toLowerCase();

        List<GoodsTransportBooking> bookings =
                bookingRepository
                        .findByStatusOrderByCreatedAtAsc(
                                "PENDING");

        List<GoodsTransportBooking> matchingLoads =
                bookings.stream()
                        .filter(booking ->
                                booking.getPickupLocation() != null
                                && booking.getPickupLocation()
                                        .toLowerCase()
                                        .contains(searchLocation))
                        .toList();

        return ResponseEntity.ok(matchingLoads);
    }
}