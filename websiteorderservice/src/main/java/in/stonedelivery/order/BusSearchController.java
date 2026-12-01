
package in.stonedelivery.order;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/bus")
@CrossOrigin(origins = {"http://localhost:8081", "https://websiteproductservice.onrender.com"})
public class BusSearchController {

    private final BusInventoryProvider busInventoryProvider;

    public BusSearchController(
            BusInventoryProvider busInventoryProvider) {

        this.busInventoryProvider = busInventoryProvider;

        System.out.println(
                "ACTIVE BUS PROVIDER: "
                + busInventoryProvider.getClass().getSimpleName()
        );
    }

    @GetMapping("/search")
    public List<BusTripResponse> searchBuses(
            @RequestParam String from,
            @RequestParam String to,
            @RequestParam
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate date,
            @RequestParam(defaultValue = "1") int passengers) {

        if (from == null || from.isBlank()
                || to == null || to.isBlank()) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Departure and destination are required"
            );
        }

        if (from.trim().equalsIgnoreCase(to.trim())) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Departure and destination cannot be the same"
            );
        }

        if (date == null || date.isBefore(
                LocalDate.now(ZoneId.of("Asia/Kolkata")))) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Please select a valid future journey date"
            );
        }

        if (passengers < 1 || passengers > 6) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Passengers must be between 1 and 6"
            );
        }

        System.out.println(
                "BUS SEARCH REQUEST: "
                + from + " -> " + to
                + ", Date: " + date
                + ", Passengers: " + passengers
        );

        List<BusTripResponse> results =
                busInventoryProvider.search(
                        from.trim(),
                        to.trim(),
                        date,
                        passengers
                );

        System.out.println(
                "BUS SEARCH RESULTS: " + results.size()
        );

        return results;
    }
}
