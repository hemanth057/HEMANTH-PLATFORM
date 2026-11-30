
package in.stonedelivery.product;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/cart/movie-ticket")
public class MovieTicketCartController {

    private final CartRepository cartRepository;
    private final MovieShowRepository movieShowRepository;

    public MovieTicketCartController(
            CartRepository cartRepository,
            MovieShowRepository movieShowRepository) {
        this.cartRepository = cartRepository;
        this.movieShowRepository = movieShowRepository;
    }

    @PostMapping
    public ResponseEntity<?> addMovieTicket(
            Authentication authentication,
            @RequestBody MovieTicketRequest request) {

        String email = getEmail(authentication);

        if (email == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("message", "Please log in first."));
        }

        if (request == null
                || blank(request.getShowId())
                || request.getSelectedSeats() == null
                || request.getSelectedSeats().isEmpty()
                || request.getSelectedSeats().size() > 10) {
            return ResponseEntity.badRequest()
                    .body(Map.of("message",
                            "Select between 1 and 10 seats."));
        }

        Set<String> uniqueSeats =
                new LinkedHashSet<>(request.getSelectedSeats());

        if (uniqueSeats.size() != request.getSelectedSeats().size()) {
            return ResponseEntity.badRequest()
                    .body(Map.of("message",
                            "The same seat cannot be selected twice."));
        }

        Optional<MovieShow> found =
                movieShowRepository.findById(request.getShowId().trim());

        if (found.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("message", "Movie show not found."));
        }

        MovieShow show = found.get();

        if (!show.isActive()) {
            return ResponseEntity.badRequest()
                    .body(Map.of("message", "This show is not active."));
        }

        List<String> booked = show.getBookedSeats() == null
                ? new ArrayList<>()
                : show.getBookedSeats();

        for (String seat : uniqueSeats) {
            if (seat == null || seat.isBlank()) {
                return ResponseEntity.badRequest()
                        .body(Map.of("message", "Invalid seat number."));
            }
            if (booked.contains(seat)) {
                return ResponseEntity.status(HttpStatus.CONFLICT)
                        .body(Map.of("message",
                                "Seat " + seat + " is already marked booked."));
            }
        }

        Cart cart = cartRepository.findByUserId(email)
                .orElseGet(() -> {
                    Cart newCart = new Cart();
                    newCart.setUserId(email);
                    newCart.setItems(new ArrayList<>());
                    return newCart;
                });

        if (cart.getItems() == null) {
            cart.setItems(new ArrayList<>());
        }

        // Prevent adding the same show twice as separate entries.
        for (Cart.CartItem oldItem : cart.getItems()) {
            if ("MOVIE_TICKET".equals(oldItem.getItemType())
                    && show.getId().equals(oldItem.getShowId())) {
                return ResponseEntity.status(HttpStatus.CONFLICT)
                        .body(Map.of("message",
                                "Tickets for this show are already in your cart. "
                                + "Remove the existing ticket item first."));
            }
        }

        Cart.CartItem item = new Cart.CartItem();
        item.setItemType("MOVIE_TICKET");
        item.setShowId(show.getId());
        item.setMovieTitle(show.getMovieTitle());
        item.setCity(show.getCity());
        item.setTheatre(show.getTheatre());
        item.setScreen(show.getScreen());
        item.setShowDate(show.getShowDate() == null
                ? "" : show.getShowDate().toString());
        item.setShowTime(show.getShowTime());
        item.setSelectedSeats(new ArrayList<>(uniqueSeats));
        item.setQuantity(uniqueSeats.size());
        item.setPricePaise(show.getTicketPricePaise());
        item.setProductName(show.getMovieTitle());

        cart.getItems().add(item);
        recalculate(cart);

        return ResponseEntity.ok(cartRepository.save(cart));
    }

    private void recalculate(Cart cart) {
        long total = 0;
        for (Cart.CartItem item : cart.getItems()) {
            total += item.getPricePaise() * item.getQuantity();
        }
        cart.setTotalPaise(total);
    }

    private String getEmail(Authentication authentication) {
        if (authentication == null
                || !authentication.isAuthenticated()
                || authentication.getName() == null
                || authentication.getName().isBlank()) {
            return null;
        }
        return authentication.getName().trim().toLowerCase();
    }

    private boolean blank(String value) {
        return value == null || value.trim().isEmpty();
    }

    public static class MovieTicketRequest {
        private String showId;
        private List<String> selectedSeats;

        public MovieTicketRequest() {}

        public String getShowId() { return showId; }
        public void setShowId(String showId) { this.showId = showId; }

        public List<String> getSelectedSeats() { return selectedSeats; }
        public void setSelectedSeats(List<String> selectedSeats) {
            this.selectedSeats = selectedSeats;
        }
    }
}
