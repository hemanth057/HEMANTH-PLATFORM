
package in.stonedelivery.order;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

import in.stonedelivery.order.busbooking.Bus;
import in.stonedelivery.order.busbooking.BusOperator;
import in.stonedelivery.order.busbooking.BusOperatorRepository;
import in.stonedelivery.order.busbooking.BusRepository;

@Component
@ConditionalOnProperty(
    name = "app.bus.provider",
    havingValue = "operator"
)
public class OperatorBusInventoryProvider implements BusInventoryProvider {

    private final BusRepository busRepository;
    private final BusOperatorRepository busOperatorRepository;

    public OperatorBusInventoryProvider(
            BusRepository busRepository,
            BusOperatorRepository busOperatorRepository) {

        this.busRepository = busRepository;
        this.busOperatorRepository = busOperatorRepository;
    }

    @Override
    public List<BusTripResponse> search(
            String from,
            String to,
            LocalDate journeyDate,
            int passengerCount) {

        List<BusTripResponse> results = new ArrayList<>();

        List<Bus> buses =
                busRepository.findByFromCityIgnoreCaseAndToCityIgnoreCaseAndActiveTrue(
                        from.trim(),
                        to.trim()
                );

        for (Bus bus : buses) {

            if (bus.getTotalSeats() < passengerCount) {
                continue;
            }

            if (bus.getOperatorId() == null
                    || bus.getOperatorId().isBlank()) {
                continue;
            }

            BusOperator operator = busOperatorRepository
                    .findById(bus.getOperatorId())
                    .orElse(null);

            if (operator == null) {
                continue;
            }

            if (!operator.isActive()
                    || !"APPROVED".equalsIgnoreCase(
                            operator.getApprovalStatus())) {
                continue;
            }

            results.add(new BusTripResponse(
                    bus.getId(),
                    operator.getBusinessName(),
                    bus.getBusType(),
                    bus.getDepartureTime(),
                    bus.getArrivalTime(),
                    "Not specified",
                    Math.round(bus.getFare() * 100),
                    bus.getTotalSeats(),
                    bus.getFromCity(),
                    bus.getToCity(),
                    "OPERATOR"
            ));
        }

        return results;
    }
}
