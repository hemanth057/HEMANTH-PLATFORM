package in.stonedelivery.product;

import java.time.Instant;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.UUID;

import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;

@Service
public class MovieBookingService {

    public static final int HOLD_MINUTES = 10;

    private final MovieBookingRepository bookings;
    private final MovieShowRepository shows;
    private final MovieSeatReservationRepository reservations;

    public MovieBookingService(
            MovieBookingRepository bookings,
            MovieShowRepository shows,
            MovieSeatReservationRepository reservations) {
        this.bookings = bookings;
        this.shows = shows;
        this.reservations = reservations;
    }

    public MovieBooking reserveSeats(
            String showId,
            List<String> requestedSeats,
            String customerEmail) {

        if (customerEmail == null || customerEmail.isBlank())
            throw new IllegalArgumentException("Login is required.");

        if (showId == null || showId.isBlank())
            throw new IllegalArgumentException("Show ID is required.");

        if (requestedSeats == null
                || requestedSeats.isEmpty()
                || requestedSeats.size() > 10) {
            throw new IllegalArgumentException(
                    "Select between 1 and 10 seats.");
        }

        Set<String> seats = new LinkedHashSet<>();

        for (String raw : requestedSeats) {
            if (raw == null
                    || !raw.trim().toUpperCase(Locale.ROOT)
                    .matches("[A-Z][1-9][0-9]?")) {
                throw new IllegalArgumentException(
                        "Invalid seat number: " + raw);
            }

            if (!seats.add(raw.trim().toUpperCase(Locale.ROOT))) {
                throw new IllegalArgumentException(
                        "Duplicate seat selected: " + raw);
            }
        }

        MovieShow show = shows.findById(showId.trim())
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Movie show not found."));

        if (!show.isActive())
            throw new IllegalArgumentException(
                    "This show is not active.");

        if (show.getShowDate() == null
                || show.getShowDate().isBefore(
                        java.time.LocalDate.now())) {
            throw new IllegalArgumentException(
                    "This show date has passed.");
        }

        if (show.getTicketPricePaise() <= 0)
            throw new IllegalArgumentException(
                    "Ticket price is not configured for this show.");

        int rowCount = Math.max(1, show.getSeatRows());
        int seatsPerRow = Math.max(1, show.getSeatsPerRow());

        for (String seat : seats) {
            int row = seat.charAt(0) - 'A' + 1;
            int number = Integer.parseInt(seat.substring(1));

            if (row < 1 || row > rowCount
                    || number < 1 || number > seatsPerRow) {
                throw new IllegalArgumentException(
                        "Seat " + seat
                                + " is outside this screen layout.");
            }
        }

        Instant now = Instant.now();
        Instant expiry = now.plusSeconds(HOLD_MINUTES * 60L);

        MovieBooking booking = new MovieBooking();

        booking.setBookingNumber(
                "MB-" + UUID.randomUUID()
                        .toString()
                        .substring(0, 8)
                        .toUpperCase(Locale.ROOT));

        booking.setCustomerEmail(
                customerEmail.trim().toLowerCase(Locale.ROOT));

        booking.setMovieId(show.getMovieId());
        booking.setMovieTitle(show.getMovieTitle());
        booking.setShowId(show.getId());
        booking.setCity(show.getCity());
        booking.setTheatre(show.getTheatre());
        booking.setScreen(show.getScreen());
        booking.setShowDate(show.getShowDate());
        booking.setShowTime(show.getShowTime());

        booking.setSelectedSeats(new ArrayList<>(seats));
        booking.setNumberOfSeats(seats.size());

        booking.setTicketPricePaise(show.getTicketPricePaise());

        booking.setTotalAmountPaise(
                Math.multiplyExact(
                        show.getTicketPricePaise(),
                        seats.size()));

        booking.setBookingStatus("PENDING_PAYMENT");
        booking.setPaymentStatus("PENDING");
        booking.setBookingTime(now);
        booking.setExpiresAt(expiry);

        bookings.save(booking);

        try {
            for (String seat : seats) {

                if (show.getBookedSeats() != null
                        && show.getBookedSeats().contains(seat)) {
                    throw new IllegalStateException(
                            "Seat " + seat + " is already booked.");
                }

                var existing =
                        reservations.findByShowIdAndSeatNumber(
                                show.getId(), seat);

                if (existing.isPresent()) {
                    MovieSeatReservation old = existing.get();

                    if ("CONFIRMED".equals(old.getStatus())
                            || old.getExpiresAt() == null
                            || old.getExpiresAt().isAfter(now)) {
                        throw new IllegalStateException(
                                "Seat " + seat
                                        + " is currently unavailable.");
                    }

                    reservations.delete(old);
                }

                MovieSeatReservation reservation =
                        new MovieSeatReservation();

                reservation.setShowId(show.getId());
                reservation.setSeatNumber(seat);
                reservation.setBookingId(booking.getId());
                reservation.setCustomerEmail(
                        booking.getCustomerEmail());
                reservation.setStatus("HELD");
                reservation.setReservedAt(now);
                reservation.setExpiresAt(expiry);

                // A unique MongoDB index on showId + seatNumber
                // is required to arbitrate concurrent reservations.
                reservations.save(reservation);
            }

        } catch (DuplicateKeyException | IllegalStateException ex) {
            reservations.deleteByBookingId(booking.getId());
            bookings.deleteById(booking.getId());

            throw new IllegalStateException(
                    ex.getMessage() == null
                            ? "One or more seats are no longer available."
                            : ex.getMessage());

        } catch (RuntimeException ex) {
            reservations.deleteByBookingId(booking.getId());
            bookings.deleteById(booking.getId());
            throw ex;
        }

        return booking;
    }

    public MovieBooking getBookingById(String bookingId) {

        MovieBooking booking = bookings.findById(bookingId)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Booking not found."));

        if ("PENDING_PAYMENT".equals(
                booking.getBookingStatus())
                && booking.getExpiresAt() != null
                && booking.getExpiresAt().isBefore(Instant.now())) {

            expireBooking(booking);
        }

        return bookings.findById(bookingId).orElse(booking);
    }

    public List<MovieBooking> getMyBookings(String email) {
        return bookings.findByCustomerEmailOrderByBookingTimeDesc(
                email.toLowerCase(Locale.ROOT));
    }

    public List<String> getUnavailableSeats(String showId) {

        MovieShow show = shows.findById(showId)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Movie show not found."));

        Set<String> unavailable = new LinkedHashSet<>();

        if (show.getBookedSeats() != null) {
            unavailable.addAll(show.getBookedSeats());
        }

        Instant now = Instant.now();

        for (MovieSeatReservation reservation
                : reservations.findByShowId(showId)) {

            if ("CONFIRMED".equals(reservation.getStatus())
                    || ("HELD".equals(reservation.getStatus())
                    && reservation.getExpiresAt() != null
                    && reservation.getExpiresAt().isAfter(now))) {

                unavailable.add(reservation.getSeatNumber());

            } else if ("HELD".equals(reservation.getStatus())) {
                reservations.delete(reservation);
            }
        }

        return new ArrayList<>(unavailable);
    }

    public MovieBooking cancelPendingBooking(
            String bookingId,
            String customerEmail) {

        MovieBooking booking = getBookingById(bookingId);

        if (!booking.getCustomerEmail()
                .equalsIgnoreCase(customerEmail)) {
            throw new SecurityException(
                    "You cannot cancel another customer's booking.");
        }

        if (!"PENDING_PAYMENT".equals(
                booking.getBookingStatus())) {
            throw new IllegalStateException(
                    "Only unpaid reservations can be cancelled here.");
        }

        reservations.deleteByBookingId(bookingId);

        booking.setBookingStatus("CANCELLED");
        booking.setPaymentStatus("CANCELLED");
        booking.setExpiresAt(null);

        return bookings.save(booking);
    }

    public MovieBooking getInternalBooking(String bookingId) {
        return getBookingById(bookingId);
    }

    public MovieBooking saveRazorpayOrder(
            String bookingId,
            String orderId) {

        MovieBooking booking = getBookingById(bookingId);

        ensurePendingAndOwnedHold(booking);

        if (orderId == null || orderId.isBlank()) {
            throw new IllegalArgumentException(
                    "Razorpay order ID is required.");
        }

        booking.setRazorpayOrderId(orderId);

        return bookings.save(booking);
    }

    public MovieBooking confirmPayment(
            String bookingId,
            String orderId,
            String paymentId,
            long amountPaise,
            String currency) {

        MovieBooking booking = getBookingById(bookingId);

        if ("CONFIRMED".equals(booking.getBookingStatus())
                && paymentId.equals(
                        booking.getRazorpayPaymentId())) {
            return booking;
        }

        ensurePendingAndOwnedHold(booking);

        if (!orderId.equals(booking.getRazorpayOrderId())) {
            throw new IllegalArgumentException(
                    "Razorpay order does not match this booking.");
        }

        if (amountPaise != booking.getTotalAmountPaise()
                || !"INR".equalsIgnoreCase(currency)) {
            throw new IllegalArgumentException(
                    "Payment amount or currency does not match booking.");
        }

        List<MovieSeatReservation> held =
                reservations.findByBookingIdAndStatus(
                        bookingId, "HELD");

        if (held.size()
                != booking.getSelectedSeats().size()) {
            throw new IllegalStateException(
                    "Seat reservation expired. "
                    + "Contact support if payment was captured.");
        }

        for (MovieSeatReservation reservation : held) {
            reservation.setStatus("CONFIRMED");
            reservation.setExpiresAt(null);
            reservations.save(reservation);
        }

        MovieShow show = shows.findById(booking.getShowId())
                .orElseThrow(() ->
                        new IllegalStateException(
                                "Show no longer exists."));

        List<String> booked = show.getBookedSeats() == null
                ? new ArrayList<>()
                : new ArrayList<>(show.getBookedSeats());

        for (String seat : booking.getSelectedSeats()) {
            if (!booked.contains(seat)) {
                booked.add(seat);
            }
        }

        show.setBookedSeats(booked);
        shows.save(show);

        booking.setRazorpayPaymentId(paymentId);
        booking.setPaymentStatus("PAID");
        booking.setBookingStatus("CONFIRMED");
        booking.setExpiresAt(null);

        return bookings.save(booking);
    }

    public MovieBooking confirmDemoPayment(
            String bookingId,
            String customerEmail) {

        MovieBooking booking = getBookingById(bookingId);

        if (customerEmail == null || customerEmail.isBlank()
                || !booking.getCustomerEmail()
                        .equalsIgnoreCase(customerEmail)) {
            throw new SecurityException(
                    "You cannot pay for another customer's booking.");
        }

        ensurePendingAndOwnedHold(booking);

        List<MovieSeatReservation> held =
                reservations.findByBookingIdAndStatus(
                        bookingId, "HELD");

        if (held.size() != booking.getSelectedSeats().size()) {
            throw new IllegalStateException(
                    "Seat reservation is no longer valid.");
        }

        for (MovieSeatReservation reservation : held) {
            reservation.setStatus("CONFIRMED");
            reservation.setExpiresAt(null);
            reservations.save(reservation);
        }

        MovieShow show = shows.findById(booking.getShowId())
                .orElseThrow(() ->
                        new IllegalStateException(
                                "Show no longer exists."));

        List<String> booked = show.getBookedSeats() == null
                ? new ArrayList<>()
                : new ArrayList<>(show.getBookedSeats());

        for (String seat : booking.getSelectedSeats()) {
            if (!booked.contains(seat)) {
                booked.add(seat);
            }
        }

        show.setBookedSeats(booked);
        shows.save(show);

        booking.setPaymentStatus("PAID");
        booking.setBookingStatus("CONFIRMED");
        booking.setExpiresAt(null);

        return bookings.save(booking);
    }

    private void ensurePendingAndOwnedHold(
            MovieBooking booking) {

        if (!"PENDING_PAYMENT".equals(
                booking.getBookingStatus())) {
            throw new IllegalStateException(
                    "Booking is not awaiting payment.");
        }

        if (booking.getExpiresAt() == null
                || !booking.getExpiresAt().isAfter(Instant.now())) {

            expireBooking(booking);

            throw new IllegalStateException(
                    "Seat reservation expired. Please book again.");
        }

        if (reservations.findByBookingIdAndStatus(
                booking.getId(), "HELD").size()
                != booking.getSelectedSeats().size()) {

            throw new IllegalStateException(
                    "Seat reservation is no longer valid.");
        }
    }

    private void expireBooking(MovieBooking booking) {

        if (!"PENDING_PAYMENT".equals(
                booking.getBookingStatus())) {
            return;
        }

        for (MovieSeatReservation reservation
                : reservations.findByBookingId(booking.getId())) {

            if ("HELD".equals(reservation.getStatus())) {
                reservations.delete(reservation);
            }
        }

        booking.setBookingStatus("EXPIRED");
        booking.setPaymentStatus("EXPIRED");

        bookings.save(booking);
    }
}