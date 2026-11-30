
package in.stonedelivery.order;

import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Component;

@Component
@Primary
public class MockBusInventoryProvider implements BusInventoryProvider {

    @Override
    public List<BusTripResponse> search(
            String from,
            String to,
            LocalDate journeyDate,
            int passengers) {

        System.out.println("MOCK PROVIDER IS RUNNING!");

        String routeDate = from.trim().toUpperCase()
                + "|" + to.trim().toUpperCase()
                + "|" + journeyDate;

        List<BusTripResponse> buses = List.of(
            new BusTripResponse(
                createTripId(routeDate, "001"),
                "HEMANTH Demo Travels",
                "AC Sleeper 2+1",
                "21:30", "06:15", "8h 45m",
                89900, 12,
                from + " Main Bus Stand",
                to + " Central Bus Stand",
                "MOCK"
            ),
            new BusTripResponse(
                createTripId(routeDate, "002"),
                "Sample Express",
                "Non-AC Sleeper",
                "22:15", "07:30", "9h 15m",
                69900, 8,
                from + " Bus Station",
                to + " Bus Station",
                "MOCK"
            ),
            new BusTripResponse(
                createTripId(routeDate, "003"),
                "Demo Royal Coaches",
                "AC Seater 2+2",
                "20:45", "05:50", "9h 05m",
                59900, 16,
                from + " Central Point",
                to + " Central Point",
                "MOCK"
            ),
            new BusTripResponse(
                createTripId(routeDate, "004"),
                "Test Line Travels",
                "AC Sleeper 2+1",
                "23:00", "08:10", "9h 10m",
                99900, 6,
                from + " Pickup Point",
                to + " Drop Point",
                "MOCK"
            )
        );

        List<BusTripResponse> results = buses.stream()
                .filter(bus -> bus.availableSeats() >= passengers)
                .toList();

        System.out.println("MOCK BUS RESULTS: " + results.size());

        return results;
    }

    private String createTripId(String routeDate, String serviceNumber) {

        String uniqueValue = routeDate + "|" + serviceNumber;

        String hash = UUID.nameUUIDFromBytes(
                uniqueValue.getBytes(StandardCharsets.UTF_8)
        ).toString()
         .replace("-", "")
         .substring(0, 12)
         .toUpperCase();

        return "HEM-" + hash;
    }
}
