package in.stonedelivery.product;

import java.time.Instant;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/goods-transport/payment")
public class GoodsTransportPaymentController {

    private final GoodsTransportBookingRepository repository;

    public GoodsTransportPaymentController(
            GoodsTransportBookingRepository repository) {
        this.repository = repository;
    }

    @PutMapping("/{bookingId}/paid")
    public ResponseEntity<?> markPaymentPaid(
            @PathVariable String bookingId) {

        GoodsTransportBooking booking =
                repository.findById(bookingId).orElse(null);

        if (booking == null) {
            return new ResponseEntity<>(
                    "Booking not found",
                    HttpStatus.NOT_FOUND);
        }

        booking.setPaymentStatus("PAID");
        booking.setUpdatedAt(Instant.now());

        GoodsTransportBooking saved =
                repository.save(booking);

        return new ResponseEntity<>(
                saved,
                HttpStatus.OK);
    }
}