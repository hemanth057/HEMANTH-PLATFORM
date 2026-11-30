
package in.stonedelivery.order;

import java.time.LocalDate;
import java.util.List;

public interface BusInventoryProvider {

    List<BusTripResponse> search(
            String from,
            String to,
            LocalDate journeyDate,
            int passengerCount
    );
}
