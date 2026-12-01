package in.stonedelivery.product;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.Locale;
import org.springframework.security.core.Authentication;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/agriculture")
public class AgricultureController {
    private final AgricultureBookingRepository bookings;

    public AgricultureController(AgricultureBookingRepository bookings) {
        this.bookings = bookings;
    }

    @GetMapping("/health")
    public Map<String, String> health() {
        return Map.of("service", "agriculture", "status", "ok");
    }


    @GetMapping("/my-bookings")
    public List<AgricultureBooking> myBookings(Authentication authentication) {
        String email = customerEmail(authentication);
        if (email == null) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED,
                    "Please log in to view your agriculture bookings.");
        }
        return bookings.findAllByOrderByCreatedAtDesc().stream()
                .filter(booking -> booking.getCustomerEmail() != null
                        && email.equalsIgnoreCase(booking.getCustomerEmail().trim()))
                .toList();
    }

    @PostMapping("/bookings")
    @ResponseStatus(HttpStatus.CREATED)
    public AgricultureBooking create(@RequestBody BookingRequest request, Authentication authentication) {
        if (customerEmail(authentication) == null) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED,
                    "Please log in before placing an agriculture booking.");
        }
        if (request == null || blank(request.cropId()) || blank(request.cropName())
                || request.quantityKg() == null || request.quantityKg() < 1
                || request.pricePaisePerKg() == null || request.pricePaisePerKg() < 1
                || blank(request.customerName()) || blank(request.contact())
                || blank(request.deliveryLocation())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Valid crop, quantity, price and customer details are required.");
        }
        if (request.quantityKg() > 100000) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Quantity exceeds the order limit.");
        }
        long total;
        try {
            total = Math.multiplyExact(request.quantityKg().longValue(), request.pricePaisePerKg());
        } catch (ArithmeticException ex) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Order total is too large.");
        }
        AgricultureBooking booking = new AgricultureBooking();
        booking.setOrderId("AG-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase());
        booking.setCropId(request.cropId().trim());
        booking.setCropName(request.cropName().trim());
        booking.setQuantityKg(request.quantityKg());
        booking.setPricePaisePerKg(request.pricePaisePerKg());
        booking.setTotalPaise(total);
        booking.setCustomerName(request.customerName().trim());
        booking.setContact(request.contact().trim());
        booking.setCustomerEmail(customerEmail(authentication));
        booking.setDeliveryLocation(request.deliveryLocation().trim());
        booking.setPaymentStatus("DEMO_CONFIRMED");
        booking.setCreatedAt(Instant.now());
        return bookings.save(booking);
    }

    private String customerEmail(Authentication authentication) {
        if (authentication == null || authentication.getName() == null
                || authentication.getName().isBlank()) return null;
        return authentication.getName().trim().toLowerCase(Locale.ROOT);
    }

    private boolean blank(String value) { return value == null || value.trim().isEmpty(); }

    public record BookingRequest(String cropId, String cropName, Integer quantityKg,
            Long pricePaisePerKg, String customerName, String contact, String deliveryLocation) {}
}