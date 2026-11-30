
package in.stonedelivery.order;

import java.time.LocalDate;
import java.util.List;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

@Component
@ConditionalOnProperty(
        name = "app.bus.provider",
        havingValue = "unavailable"
)
public class UnavailableBusInventoryProvider
        implements BusInventoryProvider {

    @Override
    public List<BusTripResponse> search(
            String from,
            String to,
            LocalDate journeyDate,
            int passengers) {

        throw new BusProviderUnavailableException(
                "Live bus inventory is not connected yet."
        );
    }
}
