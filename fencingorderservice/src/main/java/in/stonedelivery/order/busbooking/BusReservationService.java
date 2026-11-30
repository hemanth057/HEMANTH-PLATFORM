
package in.stonedelivery.order.busbooking;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.UUID;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import in.stonedelivery.order.BusInventoryProvider;
import in.stonedelivery.order.BusTripResponse;

@Service
public class BusReservationService {

    private static final int RESERVATION_MINUTES = 10;
    private static final int MAX_SEATS_PER_BOOKING = 6;

    private static final ZoneId INDIA_ZONE =
            ZoneId.of("Asia/Kolkata");

    private final BusBookingRepository bookingRepository;
    private final BusSeatAllocationRepository seatAllocationRepository;
    private final BusInventoryProvider busInventoryProvider;

    public BusReservationService(
            BusBookingRepository bookingRepository,
            BusSeatAllocationRepository seatAllocationRepository,
            BusInventoryProvider busInventoryProvider) {

        this.bookingRepository = bookingRepository;
        this.seatAllocationRepository = seatAllocationRepository;
        this.busInventoryProvider = busInventoryProvider;
    }

    @Transactional(rollbackFor = Exception.class)
    public BusReservationResponse reserveSeats(
            BusReservationRequest request,
            String customerEmail) {

        validateRequest(request, customerEmail);

        String email = customerEmail.trim().toLowerCase(Locale.ROOT);

        String from = request.getFrom().trim();
        String to = request.getTo().trim();
        String tripId = request.getTripId().trim();

        LocalDate journeyDate = request.getJourneyDate();

        List<String> seatNumbers =
                normalizeSeatNumbers(request.getSeatNumbers());

        /*
         * Find the selected trip again using the provider.
         * The customer cannot submit their own fare or operator details.
         */
        List<BusTripResponse> availableTrips =
                busInventoryProvider.search(
                        from,
                        to,
                        journeyDate,
                        seatNumbers.size()
                );

        if (availableTrips == null || availableTrips.isEmpty()) {
            throw new IllegalStateException(
                    "No bus services are currently available for this route and date."
            );
        }

        BusTripResponse selectedTrip = availableTrips.stream()
                .filter(trip -> trip != null)
                .filter(trip ->
                        tripId.equals(trip.providerTripId()))
                .findFirst()
                .orElseThrow(() -> new IllegalStateException(
                        "The selected bus service is no longer available. Please search again."
                ));

        /*
         * Validate provider trip information.
         */
        if (selectedTrip.farePaise() <= 0) {
            throw new IllegalStateException(
                    "The selected bus has an invalid fare."
            );
        }

        if (selectedTrip.availableSeats() < seatNumbers.size()) {
            throw new IllegalStateException(
                    "There are not enough available seats on this bus."
            );
        }

        /*
         * farePaise is the fare for one passenger.
         * Calculate the total for all selected seats.
         */
        long totalFarePaise;

        try {
            totalFarePaise = Math.multiplyExact(
                    selectedTrip.farePaise(),
                    (long) seatNumbers.size()
            );
        } catch (ArithmeticException exception) {
            throw new IllegalStateException(
                    "The total booking fare is too large.",
                    exception
            );
        }

        Instant now = Instant.now();

        Instant expiresAt =
                now.plusSeconds(RESERVATION_MINUTES * 60L);

        String bookingReference =
                "HEM-BUS-" +
                UUID.randomUUID()
                        .toString()
                        .substring(0, 8)
                        .toUpperCase(Locale.ROOT);

        /*
         * Create the booking.
         */
        BusBooking booking = new BusBooking();

        booking.setBookingReference(bookingReference);
        booking.setCustomerEmail(email);

        booking.setCustomerName(
                request.getCustomerName().trim()
        );

        booking.setPhone(
                request.getPhone().trim()
        );

        booking.setTripId(tripId);

        booking.setOperatorName(
                selectedTrip.operatorName()
        );

        booking.setSource(from);
        booking.setDestination(to);

        booking.setJourneyDate(
                journeyDate.toString()
        );

        booking.setSeatNumbers(
                new ArrayList<>(seatNumbers)
        );

        booking.setTotalFarePaise(totalFarePaise);
        booking.setCurrency("INR");

        /*
         * Identify inventory source.
         */
        String providerSource = selectedTrip.source();

        String inventoryMode =
                providerSource != null
                        && providerSource.equalsIgnoreCase("MOCK")
                        ? "DEVELOPMENT"
                        : "LIVE_PROVIDER";

        booking.setInventoryMode(inventoryMode);

        booking.setBookingStatus("PENDING_PAYMENT");
        booking.setPaymentStatus("PENDING");

        /*
         * A reservation is not a supplier-confirmed ticket.
         */
        booking.setSupplierStatus("NOT_CONFIRMED");

        booking.setReservationExpiresAt(expiresAt);

        booking.setCreatedAt(now);
        booking.setUpdatedAt(now);

        try {

            /*
             * Save booking first to obtain its MongoDB ID.
             */
            BusBooking savedBooking =
                    bookingRepository.save(booking);

            /*
             * Hold each requested seat for 10 minutes.
             * The unique tripId + seatNumber index prevents
             * two bookings from holding the same seat.
             */
            for (String seatNumber : seatNumbers) {

                /*
                 * Remove an expired allocation for this seat,
                 * if one exists.
                 */
                seatAllocationRepository
                        .deleteByTripIdAndSeatNumberAndStatusAndExpiresAtLessThanEqual(
                                tripId,
                                seatNumber,
                                "HELD",
                                now
                        );

                BusSeatAllocation allocation =
                        new BusSeatAllocation();

                allocation.setTripId(tripId);
                allocation.setSeatNumber(seatNumber);
                allocation.setBookingId(savedBooking.getId());

                allocation.setStatus("HELD");
                allocation.setExpiresAt(expiresAt);
                allocation.setCreatedAt(now);

                seatAllocationRepository.save(allocation);
            }

            /*
             * Return reservation details for payment integration.
             * Payment is not confirmed at this stage.
             */
            return new BusReservationResponse(
                    true,
                    savedBooking.getId(),
                    savedBooking.getBookingReference(),
                    savedBooking.getTripId(),
                    new ArrayList<>(seatNumbers),
                    savedBooking.getBookingStatus(),
                    "Seats held for 10 minutes. Complete payment to continue.",
                    savedBooking.getReservationExpiresAt(),
                    savedBooking.getTotalFarePaise(),
                    savedBooking.getCurrency()
            );

        } catch (DataIntegrityViolationException exception) {

            throw new IllegalStateException(
                    "One or more selected seats have just been reserved by another customer. Please refresh the seat layout and try again.",
                    exception
            );
        }
    }

    private void validateRequest(
            BusReservationRequest request,
            String customerEmail) {

        if (request == null) {
            throw new IllegalArgumentException(
                    "Reservation request is required."
            );
        }

        if (customerEmail == null || customerEmail.isBlank()) {
            throw new IllegalArgumentException(
                    "Authenticated customer email is required."
            );
        }

        if (request.getTripId() == null
                || request.getTripId().isBlank()) {

            throw new IllegalArgumentException(
                    "Bus trip ID is required."
            );
        }

        if (request.getFrom() == null
                || request.getFrom().isBlank()) {

            throw new IllegalArgumentException(
                    "Departure city is required."
            );
        }

        if (request.getTo() == null
                || request.getTo().isBlank()) {

            throw new IllegalArgumentException(
                    "Destination city is required."
            );
        }

        if (request.getFrom().trim()
                .equalsIgnoreCase(request.getTo().trim())) {

            throw new IllegalArgumentException(
                    "Departure and destination cannot be the same."
            );
        }

        if (request.getJourneyDate() == null) {
            throw new IllegalArgumentException(
                    "Journey date is required."
            );
        }

        LocalDate today =
                LocalDate.now(INDIA_ZONE);

        if (request.getJourneyDate().isBefore(today)) {
            throw new IllegalArgumentException(
                    "Journey date cannot be in the past."
            );
        }

        if (request.getCustomerName() == null
                || request.getCustomerName().isBlank()) {

            throw new IllegalArgumentException(
                    "Passenger name is required."
            );
        }

        if (request.getPhone() == null
                || !request.getPhone().trim().matches("[0-9]{10}")) {

            throw new IllegalArgumentException(
                    "Enter a valid 10-digit mobile number."
            );
        }

        if (request.getSeatNumbers() == null
                || request.getSeatNumbers().isEmpty()) {

            throw new IllegalArgumentException(
                    "Please select at least one seat."
            );
        }

        if (request.getSeatNumbers().size()
                > MAX_SEATS_PER_BOOKING) {

            throw new IllegalArgumentException(
                    "You can reserve a maximum of 6 seats per booking."
            );
        }
    }

    private List<String> normalizeSeatNumbers(
            List<String> requestedSeats) {

        List<String> normalizedSeats =
                new ArrayList<>();

        Set<String> uniqueSeats =
                new HashSet<>();

        for (String requestedSeat : requestedSeats) {

            if (requestedSeat == null
                    || requestedSeat.isBlank()) {

                throw new IllegalArgumentException(
                        "Seat number cannot be empty."
                );
            }

            String seatNumber =
                    requestedSeat.trim().toUpperCase(Locale.ROOT);

            if (!seatNumber.matches("[A-Z0-9-]{1,10}")) {
                throw new IllegalArgumentException(
                        "Invalid seat number: " + seatNumber
                );
            }

            if (!uniqueSeats.add(seatNumber)) {
                throw new IllegalArgumentException(
                        "Duplicate seat selected: " + seatNumber
                );
            }

            normalizedSeats.add(seatNumber);
        }

        return normalizedSeats;
    }
}
