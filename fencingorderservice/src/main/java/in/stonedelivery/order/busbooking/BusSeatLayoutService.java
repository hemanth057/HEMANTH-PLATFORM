
package in.stonedelivery.order.busbooking;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;

@Service
public class BusSeatLayoutService {

    private final BusSeatAllocationRepository seatRepository;

    public BusSeatLayoutService(
            BusSeatAllocationRepository seatRepository) {
        this.seatRepository = seatRepository;
    }

    public BusSeatLayoutResponse getLayout(
            String tripId,
            String layoutType) {

        if (tripId == null || tripId.isBlank()) {
            throw new IllegalArgumentException("Trip ID is required.");
        }

        if (layoutType == null || layoutType.isBlank()) {
            throw new IllegalArgumentException("Layout type is required.");
        }

        String type = layoutType.trim().toUpperCase();

        List<BusSeatView> seats = new ArrayList<>();

        switch (type) {

            case "2_PLUS_1_SEATER":
                addSeaterSeats(seats, 2, 1);
                break;

            case "2_PLUS_2_SEATER":
                addSeaterSeats(seats, 2, 2);
                break;

            case "2_PLUS_1_SLEEPER":
                addSleeperSeats(seats, 2, 1, "LOWER");
                addSleeperSeats(seats, 2, 1, "UPPER");
                break;

            case "2_PLUS_2_SLEEPER":
                addSleeperSeats(seats, 2, 2, "LOWER");
                addSleeperSeats(seats, 2, 2, "UPPER");
                break;

            default:
                throw new IllegalArgumentException(
                        "Unsupported layout type: " + type);
        }

        List<BusSeatAllocation> allocations =
                seatRepository.findByTripId(tripId);

        Map<String, BusSeatAllocation> allocationMap =
                allocations.stream()
                        .collect(Collectors.toMap(
                                BusSeatAllocation::getSeatNumber,
                                Function.identity(),
                                (first, second) ->
                                        second.getCreatedAt() != null
                                                && first.getCreatedAt() != null
                                                && second.getCreatedAt()
                                                        .isAfter(first.getCreatedAt())
                                                        ? second : first
                        ));

        Instant now = Instant.now();

        for (BusSeatView seat : seats) {

            BusSeatAllocation allocation =
                    allocationMap.get(seat.getSeatNumber());

            String status = "AVAILABLE";

            if (allocation != null) {

                if ("BOOKED".equals(allocation.getStatus())) {
                    status = "BOOKED";

                } else if ("HELD".equals(allocation.getStatus())
                        && allocation.getExpiresAt() != null
                        && allocation.getExpiresAt().isAfter(now)) {

                    status = "HELD";
                }
            }

            seat.setStatus(status);
        }

        return new BusSeatLayoutResponse(
                tripId,
                type,
                "DEVELOPMENT",
                seats
        );
    }

    private void addSeaterSeats(
            List<BusSeatView> seats,
            int leftCount,
            int rightCount) {

        for (int row = 1; row <= 10; row++) {

            for (int column = 1;
                    column <= leftCount + rightCount;
                    column++) {

                String seatNumber = "S" + row + "-" + column;

                seats.add(new BusSeatView(
                        seatNumber,
                        row,
                        column,
                        "SEATER",
                        "MAIN",
                        "AVAILABLE"
                ));
            }
        }
    }

    private void addSleeperSeats(
            List<BusSeatView> seats,
            int leftCount,
            int rightCount,
            String deck) {

        for (int row = 1; row <= 8; row++) {

            for (int column = 1;
                    column <= leftCount + rightCount;
                    column++) {

                String seatNumber =
                        deck.substring(0, 1)
                        + row + "-" + column;

                seats.add(new BusSeatView(
                        seatNumber,
                        row,
                        column,
                        "SLEEPER",
                        deck,
                        "AVAILABLE"
                ));
            }
        }
    }
}
